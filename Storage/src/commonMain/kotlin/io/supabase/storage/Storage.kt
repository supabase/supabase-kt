package io.supabase.storage

import io.supabase.SupabaseClient
import io.supabase.SupabaseSerializer
import io.supabase.annotations.SupabaseExperimental
import io.supabase.annotations.SupabaseInternal
import io.supabase.auth.AuthDependentPluginConfig
import io.supabase.auth.api.AuthenticatedSupabaseApi
import io.supabase.auth.api.authenticatedSupabaseApi
import io.supabase.bodyOrNull
import io.supabase.exceptions.HttpRequestException
import io.supabase.exceptions.RestException
import io.supabase.logging.SupabaseLogger
import io.supabase.logging.createLogger
import io.supabase.logging.w
import io.supabase.plugins.CustomSerializationConfig
import io.supabase.plugins.CustomSerializationPlugin
import io.supabase.plugins.MainConfig
import io.supabase.plugins.MainPlugin
import io.supabase.plugins.SupabasePluginProvider
import io.supabase.safeBody
import io.supabase.storage.Storage.Companion.DEFAULT_CHUNK_SIZE
import io.supabase.storage.analytics.StorageAnalyticsClient
import io.supabase.storage.analytics.StorageAnalyticsClientImpl
import io.supabase.storage.resumable.ResumableCache
import io.supabase.storage.resumable.createDefaultResumableCache
import io.supabase.storage.vectors.StorageVectorsClient
import io.supabase.storage.vectors.StorageVectorsClientImpl
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Plugin for interacting with the Supabase Storage API
 *
 * To use it you need to install it to the [SupabaseClient]:
 * ```kotlin
 * val supabase = createSupabaseClient(supabaseUrl, supabaseKey) {
 *    install(Storage)
 * }
 * ```
 *
 * then you have to interact with the Storage API like this:
 * ```kotlin
 * val bucket = supabase.storage.from("icons")
 * val bytes = bucket.downloadAuthenticated("icon.png")
 * ```
 */
interface Storage : MainPlugin<Storage.Config>, CustomSerializationPlugin {

    /**
     * Access analytics storage operations using Iceberg tables.
     *
     * **Public alpha:** This API is part of a public alpha release and may not be available to your account type.
     *
     * @returns A [StorageAnalyticsClient] instance configured with the current storage settings.
     */
    @SupabaseExperimental
    val analytics: StorageAnalyticsClient

    /**
     * Access vector storage operations.
     *
     * **Public alpha:** This API is part of a public alpha release and may not be available to your account type.
     *
     * @returns A [StorageVectorsClient] instance configured with the current storage settings.
     */
    @SupabaseExperimental
    val vectors: StorageVectorsClient

    /**
     * The API used for network requests.
     */
    @SupabaseInternal
    val api: AuthenticatedSupabaseApi

    /**
     * Creates a new bucket in the storage
     * @param id the id of the bucket
     * @param builder overrides bucket config options (like whether the bucket should be public,
     * file size limit, etc.)
     * @throws StorageRestException containing an error code, if receiving an error response
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues     */
    suspend fun createBucket(id: String, builder: BucketBuilder.() -> Unit = {})

    /**
     * Updates a bucket in the storage
     * @param id the id of the bucket
     * @param builder the builder for the bucket
     * @throws StorageRestException containing an error code, if receiving an error response
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     * @throws IllegalArgumentException if [id] contains a `.` or `..` segment
     */
    suspend fun updateBucket(id: String, builder: BucketBuilder.() -> Unit = {})

    /**
     * Returns all buckets in the storage
     * @throws StorageRestException containing an error code, if receiving an error response
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues     */
    suspend fun listBuckets(filter: StorageListFilter.Buckets.() -> Unit = {}): List<Bucket>

    /**
     * Retrieves a bucket by its [bucketId]
     * @throws StorageRestException containing an error code, if receiving an error response
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     * @throws IllegalArgumentException if [bucketId] contains a `.` or `..` segment
     */
    suspend fun getBucket(bucketId: String): Bucket?

    /**
     * Empties a bucket by its [bucketId]
     * @throws StorageRestException containing an error code, if receiving an error response
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     * @throws IllegalArgumentException if [bucketId] contains a `.` or `..` segment
     */
    suspend fun emptyBucket(bucketId: String)

    /**
     * Deletes a bucket by its [bucketId]
     * @throws StorageRestException containing an error code, if receiving an error response
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     * @throws IllegalArgumentException if [bucketId] contains a `.` or `..` segment
     */
    suspend fun deleteBucket(bucketId: String)

    /**
     * Builder function for interacting with a bucket with the given [bucketId]
     *
     * Calls on the returned [BucketApi] throw an [IllegalArgumentException] if [bucketId] contains a `.` or `..` segment.
     */
    operator fun get(bucketId: String): BucketApi

    /**
     * Builder function for interacting with a bucket with the given [bucketId]
     *
     * Calls on the returned [BucketApi] throw an [IllegalArgumentException] if [bucketId] contains a `.` or `..` segment.
     */
    fun from(bucketId: String): BucketApi = get(bucketId)

    /**
     * Purges the CDN cache for an entire bucket.
     *
     * Maps to `DELETE /cdn/{bucket}` on the Storage API. The server
     * issues a CDN invalidation for the bucket.
     *
     * **Requires the `service_role` key.** The underlying endpoint enforces
     * `service_role` JWT — calls made with the anon key or a user JWT will be
     * rejected by the server.
     *
     * **Hosted CDN feature.** On self-hosted Supabase, the Storage service must
     * have `CDN_PURGE_ENDPOINT_URL` configured and the `purgeCache` tenant
     * feature enabled, otherwise the server returns an error.
     *
     * @param id The unique identifier of the bucket you would like to purge from cache.
     * @param options Optional purge cache options.
     * @throws IllegalArgumentException if [id] is empty or contains a `.` or `..` segment
     */
    suspend fun purgeBucketCache(
        id: String,
        options: PurgeCacheOptions.() -> Unit = {}
    )

    /**
     * Config for the storage plugin
     * @param transferTimeout the maximum total duration of an upload or download. Defaults to [Duration.INFINITE], since how long a transfer takes depends on the file size and connection speed. Stalled transfers are caught by [transferIdleTimeout] instead.
     * @param transferIdleTimeout the maximum duration without any data being sent or received before an upload or download fails (default: 60 seconds). Not supported by the JS engine.
     * @param resumable the resume settings to use for the storage api
     * @param serializer the serializer to use for the storage api, use null to use the default serializer
     */
    data class Config(
        var transferTimeout: Duration = Duration.INFINITE,
        var transferIdleTimeout: Duration = 60.seconds,
        @PublishedApi internal var resumable: Resumable = Resumable(),
        override var serializer: SupabaseSerializer? = null,
        override var requireValidSession: Boolean = false,
    ) : MainConfig(), CustomSerializationConfig, AuthDependentPluginConfig {

        /**
         * @param cache the cache for caching resumable upload urls
         * @param retryTimeout the timeout for retrying resumable uploads when uploading a chunk fails
         * @param onlyUpdateStateAfterChunk whether the state should only be updated after a chunk was uploaded successfully or also when the chunk is currently being uploaded
         */
        data class Resumable(
            var cache: ResumableCache? = null,
            var retryTimeout: Duration = 5.seconds,
            var onlyUpdateStateAfterChunk: Boolean = false
        ) {

            /**
             * The default chunk size for resumable uploads. **Supabase currently only supports a chunk size of 6MB, so be careful when changing this value**
             */
            var defaultChunkSize: Long = DEFAULT_CHUNK_SIZE

        }

        /**
         * Config for resumable uploads
         */
        inline fun resumable(builder: Resumable.() -> Unit) {
            resumable = Resumable().apply(builder)
        }

    }

    companion object : SupabasePluginProvider<Config, Storage> {

        override val key: String = "storage"

        /**
         * The tag for the Storage logger.
         */
        const val LOGGING_TAG = "Supabase-Storage"

        /**
         * The api version of the storage plugin
         */
        const val API_VERSION = 1

        /**
         * The default chunk size for resumable uploads.
         */
        const val DEFAULT_CHUNK_SIZE = 6L * 1024L * 1024L

        override fun createConfig(init: Config.() -> Unit) = Config().apply(init)
        override fun create(supabaseClient: SupabaseClient, config: Config): Storage {
            return StorageImpl(supabaseClient, config)
        }

    }

}

internal class StorageImpl(override val supabaseClient: SupabaseClient, override val config: Storage.Config) : Storage {

    override val pluginKey: String
        get() = Storage.key

    override val apiVersion: Int
        get() = Storage.API_VERSION

    override val serializer: SupabaseSerializer = config.serializer ?: supabaseClient.defaultSerializer
    override val logger: SupabaseLogger = supabaseClient.createLogger(Storage.LOGGING_TAG, config)

    @OptIn(SupabaseInternal::class)
    override val api = supabaseClient.authenticatedSupabaseApi(this, defaultRequest = {
        transferTimeouts(config)
    })

    override val analytics: StorageAnalyticsClient = StorageAnalyticsClientImpl(api.resolve("iceberg"))
    override val vectors: StorageVectorsClient = StorageVectorsClientImpl(api.resolve("vector"))

    init {
        if(config.resumable.defaultChunkSize != DEFAULT_CHUNK_SIZE) {
            logger.w { "Supabase currently only supports a chunk size of 6MB" }
        }
    }

    override suspend fun listBuckets(filter: StorageListFilter.Buckets.() -> Unit): List<Bucket> {
        val response = api.get("bucket") {
            url.parameters.appendAll(StorageListFilter.Buckets().apply(filter).buildParameters())
        }
        return response.safeBody()
    }

    override suspend fun getBucket(bucketId: String): Bucket? = api.get("bucket/${storagePath(bucketId)}").safeBody()

    override suspend fun deleteBucket(bucketId: String) {
        api.delete("bucket/${storagePath(bucketId)}")
    }

    override suspend fun createBucket(id: String, builder: BucketBuilder.() -> Unit) {
        val bucketBuilder = BucketBuilder().apply(builder)
        val body = buildJsonObject {
            put("name", id)
            put("id", id)
            put("public", bucketBuilder.public ?: false)
            bucketBuilder.allowedMimeTypes?.let {
                put("allowed_mime_types", JsonArray(it.map { type -> JsonPrimitive(type) }))
            }
            bucketBuilder.fileSizeLimit?.let {
                put("file_size_limit", it.value)
            }
        }
        api.postJson("bucket", body)
    }

    override suspend fun updateBucket(id: String, builder: BucketBuilder.() -> Unit) {
        val bucketBuilder = BucketBuilder().apply(builder)
        val body = buildJsonObject {
            put("name", id)
            put("id", id)
            bucketBuilder.public?.let {
                put("public", bucketBuilder.public)
            }
            bucketBuilder.allowedMimeTypes?.let {
                put("allowed_mime_types", JsonArray(it.map { type -> JsonPrimitive(type) }))
            }
            bucketBuilder.fileSizeLimit?.let {
                put("file_size_limit", it.value)
            }
        }
        api.putJson("bucket/${storagePath(id)}", body)
    }

    override suspend fun emptyBucket(bucketId: String) {
        api.post("bucket/${storagePath(bucketId)}/empty")
    }

    override fun get(bucketId: String): BucketApi = BucketApiImpl(bucketId, this, api.resolve("object"), config.resumable.cache ?: createDefaultResumableCache())

    override suspend fun parseErrorResponse(response: HttpResponse): RestException {
        val statusCode = response.status
        val error = supabaseClient.bodyOrNull<StorageErrorResponse>(response) ?: StorageErrorResponse(
            response.status.value,
            "Unknown error",
            "",
            ""
        )
        throw StorageRestException(
            error.error,
            error.message,
            response,
            error.statusCode,
            error.code ?: error.error
        )
    }

    override suspend fun purgeBucketCache(id: String, options: PurgeCacheOptions.() -> Unit) {
        // `DELETE /cdn/` purges every bucket of the project, and the server answers with a success
        require(id.isNotEmpty()) { "The bucket id must not be empty" }
        val options = PurgeCacheOptions().apply(options)
        api.delete("cdn/${storagePath(id)}") {
            if(options.transformations) {
                parameter("transformations", true)
            }
        }
    }

}

/**
 * Supabase Storage is a simple way to store large files for various purposes
 */
val SupabaseClient.storage: Storage
    get() = pluginManager.getPlugin(Storage)

/**
 * Fills in the transfer timeouts the request doesn't set. Ktor's `timeout {}` replaces the whole timeout config and
 * unset fields fall back to the client-wide values, so this runs again after user overrides to keep the storage defaults.
 */
internal fun HttpRequestBuilder.transferTimeouts(config: Storage.Config) {
    val timeout = getCapabilityOrNull(HttpTimeoutCapability) ?: HttpTimeoutConfig()
    timeout.requestTimeoutMillis = timeout.requestTimeoutMillis ?: config.transferTimeout.inWholeMilliseconds
    timeout.socketTimeoutMillis = timeout.socketTimeoutMillis ?: config.transferIdleTimeout.inWholeMilliseconds
    setCapability(HttpTimeoutCapability, timeout)
}
