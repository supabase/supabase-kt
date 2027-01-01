import app.cash.turbine.test
import io.supabase.storage.Storage
import io.supabase.storage.UploadStatus
import io.supabase.storage.resumable.MemoryResumableCache
import io.supabase.storage.resumable.ResumableUpload
import io.supabase.storage.storage
import io.supabase.testing.createMockedSupabaseClient
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class ResumableUploadTest {

    private val bucketId = "bucketId"

    @Test
    fun testChunkSizeOfAFileLargerThanIntMaxValue() {
        runTest {
            val chunkSize = 1024L
            val size = Int.MAX_VALUE.toLong() + chunkSize
            val firstChunkLength = CompletableDeferred<Long>()
            val firstChunkTimeout = CompletableDeferred<HttpTimeoutConfig?>()
            val client = createMockedSupabaseClient(
                configuration = {
                    install(Storage) {
                        resumable {
                            cache = MemoryResumableCache()
                            defaultChunkSize = chunkSize
                        }
                    }
                }
            ) { request ->
                when (request.method) {
                    HttpMethod.Post -> respond(
                        "",
                        HttpStatusCode.Created,
                        headersOf(HttpHeaders.Location, "https://projectref.supabase.co/upload")
                    )
                    HttpMethod.Patch -> {
                        firstChunkLength.complete(request.body.contentLength ?: -1)
                        firstChunkTimeout.complete(request.getCapabilityOrNull(HttpTimeoutCapability))
                        respond(
                            "",
                            HttpStatusCode.NoContent,
                            headersOf("Upload-Offset", chunkSize.toString())
                        )
                    }
                    else -> respondError(HttpStatusCode.BadRequest)
                }
            }
            val upload = client.storage[bucketId].resumable.createOrContinueUpload(
                channel = { ByteReadChannel(ByteArray((chunkSize * 2).toInt())) },
                source = "source",
                size = size,
                path = "path"
            )
            upload.startOrResumeUploading()
            val length = withContext(Dispatchers.Default) {
                withTimeout(10.seconds) { firstChunkLength.await() }
            }
            upload.pause()
            assertEquals(chunkSize, length)
            val timeout = assertNotNull(firstChunkTimeout.await())
            assertEquals(HttpTimeoutConfig.INFINITE_TIMEOUT_MS, timeout.requestTimeoutMillis)
            assertEquals(60.seconds.inWholeMilliseconds, timeout.socketTimeoutMillis)
        }
    }

    @Test
    fun testEveryChunkIsSentWithTheUpsertOption() {
        runTest {
            val chunkSize = 1024L
            val size = chunkSize * 2
            val upsertHeaders = mutableListOf<String?>()
            val client = createMockedSupabaseClient(
                configuration = {
                    install(Storage) {
                        resumable {
                            cache = MemoryResumableCache()
                            defaultChunkSize = chunkSize
                        }
                    }
                }
            ) { request ->
                when (request.method) {
                    HttpMethod.Post -> respond(
                        "",
                        HttpStatusCode.Created,
                        headersOf(HttpHeaders.Location, "https://projectref.supabase.co/upload")
                    )
                    HttpMethod.Patch -> {
                        upsertHeaders += request.headers["x-upsert"]
                        respond(
                            "",
                            HttpStatusCode.NoContent,
                            headersOf("Upload-Offset", (chunkSize * upsertHeaders.size).toString())
                        )
                    }
                    else -> respondError(HttpStatusCode.BadRequest)
                }
            }
            val upload = client.storage[bucketId].resumable.createOrContinueUpload(
                data = ByteArray(size.toInt()),
                source = "source",
                path = "path"
            ) {
                upsert = true
            }
            upload.startOrResumeUploading()
            upload.stateFlow.test {
                do {
                    val state = awaitItem()
                } while (state.status !is UploadStatus.Success)
            }
            assertEquals(listOf<String?>("true", "true"), upsertHeaders)
        }
    }

    @Test
    fun testAConflictingChunkIsResentFromTheServerOffset() {
        runTest {
            val patches = uploadTwoChunks(firstPatchStatus = HttpStatusCode.Conflict)
            assertEquals(listOf(0L to 1.toByte(), 0L to 1.toByte(), 1024L to 2.toByte()), patches)
        }
    }

    @Test
    fun testAFailedChunkIsResentFromTheServerOffset() {
        runTest {
            val patches = uploadTwoChunks(firstPatchStatus = HttpStatusCode.BadGateway)
            assertEquals(listOf(0L to 1.toByte(), 0L to 1.toByte(), 1024L to 2.toByte()), patches)
        }
    }

    @Test
    fun testResumingDuringAChunkDoesNotSendASecondChunk() {
        runTest {
            assertChunksAreSentOneAtATime { upload ->
                upload.pause()
                upload.startOrResumeUploading()
            }
        }
    }

    @Test
    fun testStartingTwiceDoesNotSendASecondChunk() {
        runTest {
            assertChunksAreSentOneAtATime { upload -> upload.startOrResumeUploading() }
        }
    }

    @Test
    fun testResumingAfterAFailedChunkStartsFromTheServerOffset() {
        runTest {
            val patches = uploadTwoChunks(firstPatchStatus = HttpStatusCode.BadGateway, pauseDuringFirstChunk = true)
            assertEquals(listOf(0L to 1.toByte(), 0L to 1.toByte(), 1024L to 2.toByte()), patches)
        }
    }

    /**
     * Runs [duringFirstChunk] while the server still handles the first of three chunks
     */
    private suspend fun assertChunksAreSentOneAtATime(duringFirstChunk: suspend (ResumableUpload) -> Unit) {
        val chunkSize = 1024
        val firstChunkStarted = CompletableDeferred<Unit>()
        val secondChunkStarted = CompletableDeferred<Unit>()
        val patches = mutableListOf<Pair<Long, Byte>>()
        val overlapped = CompletableDeferred<Boolean>()
        val client = createMockedSupabaseClient(
            configuration = {
                install(Storage) {
                    resumable {
                        cache = MemoryResumableCache()
                        defaultChunkSize = chunkSize.toLong()
                        retryTimeout = 10.milliseconds
                    }
                }
            }
        ) { request ->
            when (request.method) {
                HttpMethod.Post -> respond(
                    "",
                    HttpStatusCode.Created,
                    headersOf(HttpHeaders.Location, "https://projectref.supabase.co/upload")
                )
                HttpMethod.Patch -> {
                    val offset = request.headers["Upload-Offset"]!!.toLong()
                    if (firstChunkStarted.complete(Unit)) {
                        withContext(Dispatchers.Default) {
                            overlapped.complete(withTimeoutOrNull(500.milliseconds) { secondChunkStarted.await() } != null)
                        }
                    } else {
                        secondChunkStarted.complete(Unit)
                    }
                    val body = request.body.toByteArray()
                    patches += offset to body.first()
                    respond("", HttpStatusCode.NoContent, headersOf("Upload-Offset", (offset + body.size).toString()))
                }
                else -> respondError(HttpStatusCode.BadRequest)
            }
        }
        val upload = client.storage[bucketId].resumable.createOrContinueUpload(
            data = ByteArray(chunkSize) { 1 } + ByteArray(chunkSize) { 2 } + ByteArray(chunkSize) { 3 },
            source = "source",
            path = "path"
        )
        upload.startOrResumeUploading()
        firstChunkStarted.await()
        duringFirstChunk(upload)
        assertFalse(overlapped.await(), "A second chunk was sent before the first one was finished")
        upload.stateFlow.test {
            do {
                val state = awaitItem()
            } while (state.status !is UploadStatus.Success)
        }
        assertEquals(listOf(0L to 1.toByte(), 1024L to 2.toByte(), 2048L to 3.toByte()), patches)
    }

    private suspend fun uploadTwoChunks(
        firstPatchStatus: HttpStatusCode,
        pauseDuringFirstChunk: Boolean = false
    ): List<Pair<Long, Byte>> {
        val chunkSize = 1024
        val firstChunkStarted = CompletableDeferred<Unit>()
        val firstChunkCanFail = CompletableDeferred<Unit>()
        val patches = mutableListOf<Pair<Long, Byte>>()
        var serverOffset = 0L
        val client = createMockedSupabaseClient(
            configuration = {
                install(Storage) {
                    resumable {
                        cache = MemoryResumableCache()
                        defaultChunkSize = chunkSize.toLong()
                        retryTimeout = 10.milliseconds
                    }
                }
            }
        ) { request ->
            when (request.method) {
                HttpMethod.Post -> respond(
                    "",
                    HttpStatusCode.Created,
                    headersOf(HttpHeaders.Location, "https://projectref.supabase.co/upload")
                )
                HttpMethod.Head -> respond("", HttpStatusCode.OK, headersOf("Upload-Offset", serverOffset.toString()))
                HttpMethod.Patch -> {
                    val offset = request.headers["Upload-Offset"]!!.toLong()
                    val body = request.body.toByteArray()
                    patches += offset to body.first()
                    when {
                        patches.size == 1 -> {
                            firstChunkStarted.complete(Unit)
                            firstChunkCanFail.await()
                            respondError(firstPatchStatus)
                        }
                        offset != serverOffset -> respondError(HttpStatusCode.Conflict)
                        else -> {
                            serverOffset += body.size
                            respond("", HttpStatusCode.NoContent, headersOf("Upload-Offset", serverOffset.toString()))
                        }
                    }
                }
                else -> respondError(HttpStatusCode.BadRequest)
            }
        }
        val upload = client.storage[bucketId].resumable.createOrContinueUpload(
            data = ByteArray(chunkSize) { 1 } + ByteArray(chunkSize) { 2 },
            source = "source",
            path = "path"
        )
        upload.startOrResumeUploading()
        firstChunkStarted.await()
        if (pauseDuringFirstChunk) upload.pause()
        firstChunkCanFail.complete(Unit)
        if (pauseDuringFirstChunk) {
            withContext(Dispatchers.Default) { delay(300.milliseconds) } //the upload stops after the retry timeout
            upload.startOrResumeUploading()
        }
        upload.stateFlow.test {
            do {
                val state = awaitItem()
            } while (state.status !is UploadStatus.Success)
        }
        return patches
    }

}
