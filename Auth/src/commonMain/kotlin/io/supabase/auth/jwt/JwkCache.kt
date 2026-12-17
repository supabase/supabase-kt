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
 * Interface responsible to cache JWKs.
 *
 * Entries are keyed by the URL of the JWK Set they were fetched from, so one cache can hold the keys of several projects.
 */
interface JwkCache {

    /**
     * Returns the [JwkCacheEntry] for the JWK Set at [jwksUrl], or null if no cache entry was found
     */
    suspend fun get(jwksUrl: String): JwkCacheEntry?

    /**
     * Updates the cache entry for the JWK Set at [jwksUrl] with [entry]
     */
    suspend fun set(jwksUrl: String, entry: JwkCacheEntry)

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

    private val entries: AtomicReference<Map<String, JwkCacheEntry>> = AtomicReference(emptyMap())

    override suspend fun get(jwksUrl: String): JwkCacheEntry? = entries.load()[jwksUrl]

    override suspend fun set(jwksUrl: String, entry: JwkCacheEntry) {
        entries.update { it + (jwksUrl to entry) }
    }

}
