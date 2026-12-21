package io.supabase.auth.jwt

import io.supabase.auth.Auth
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.update
import kotlin.time.Instant

/**
 * Represents a cache entry used in [JwkCache]
 * @param jwks A list of [JWK]s
 * @param cachedAt The time the entry was cached at
 */
data class JwkCacheEntry(
    val jwks: List<JWK>,
    val cachedAt: Instant
)

/**
 * Interface responsible to cache JWKs
 */
interface JwkCache {

    /**
     * Returns the current [JwkCacheEntry], or null if no cache entry was found
     */
    suspend fun get(): JwkCacheEntry?

    /**
     * Updates the current cache entry with [entry]
     */
    suspend fun set(entry: JwkCacheEntry)

    /**
     * Returns the [JwkCacheEntry] for the JWK Set at [jwksUrl], or null if no cache entry was found.
     * Override this to keep the keys of several projects apart. Defaults to [get].
     */
    suspend fun get(jwksUrl: String): JwkCacheEntry? = get()

    /**
     * Updates the cache entry for the JWK Set at [jwksUrl] with [entry].
     * Override this to keep the keys of several projects apart. Defaults to [set].
     */
    suspend fun set(jwksUrl: String, entry: JwkCacheEntry) = set(entry)

}

/**
 * Caches JWKS values for all clients created in the same environment. This is
 * especially useful for shared-memory execution environments such as Vercel's
 * Fluid Compute, AWS Lambda or Supabase's Edge Functions. Regardless of how
 * many clients are created, clients of the same project will use the same JWKS
 * cache, significantly speeding up [Auth.getClaims] with asymmetric JWTs.
 * Clients of different projects never see each other's keys.
 */
object SharedJwkCache: JwkCache {

    private val entry: AtomicReference<JwkCacheEntry?> = AtomicReference(null)
    private val entries: AtomicReference<Map<String, JwkCacheEntry>> = AtomicReference(emptyMap())

    override suspend fun get(): JwkCacheEntry? = entry.load()

    override suspend fun set(entry: JwkCacheEntry) {
        this.entry.store(entry)
    }

    override suspend fun get(jwksUrl: String): JwkCacheEntry? = entries.load()[jwksUrl]

    override suspend fun set(jwksUrl: String, entry: JwkCacheEntry) {
        entries.update { it + (jwksUrl to entry) }
    }

}
