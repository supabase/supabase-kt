package io.supabase.auth

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.atomics.AtomicReference

/**
 * A cache for the code verifier used in the PKCE flow.
 */
@Suppress("DEPRECATION")
interface CodeVerifierCache {

    /**
     * Stores the given code verifier.
     * @param flowId a unique identifier for the flow
     * @param verifier the code verifier to store
     * @param onEvictFlow a callback to be invoked when the flow is evicted
     */
    suspend fun storePKCEVerifier(flowId: String, verifier: String, onEvictFlow: (String) -> Unit = {}) =
        saveCodeVerifier(verifier)

    /**
     * Saves the given code verifier.
     */
    @Deprecated("Use storePKCEVerifier instead", replaceWith = ReplaceWith("storePKCEVerifier(flowId, codeVerifier)"))
    suspend fun saveCodeVerifier(codeVerifier: String)

    /**
     * Retrieves the code verifier for the given flow.
     * @param flowId a unique identifier for the flow. Leave null to retrieve a legacy PKCE verifier.
     * @return the code verifier, or null if not found
     */
    suspend fun retrievePKCEVerifier(flowId: String?): String? = loadCodeVerifier()

    /**
     * Loads the saved code verifier from the cache.
     */
    @Deprecated("Use retrievePKCEVerifier instead", replaceWith = ReplaceWith("retrievePKCEVerifier(flowId)"))
    suspend fun loadCodeVerifier(): String?

    /**
     * Removes the code verifier for the given flow.
     * @param flowId a unique identifier for the flow. Leave null to remove legacy PKCE verifier.
     */
    suspend fun removePKCEVerifier(flowId: String?) = deleteCodeVerifier()

    /**
     * Removes all code verifiers from the cache.
     */
    suspend fun removeAllPKCEVerifiers() = deleteCodeVerifier()

    /**
     * Deletes the saved code verifier from the cache.
     */
    @Deprecated("Use removePKCEVerifier instead", replaceWith = ReplaceWith("removePKCEVerifier(flowId)"))
    suspend fun deleteCodeVerifier()

}

/**
 * A [CodeVerifierCache] that uses the [AtomicReference] API.
 * @param initialVerifiers A map of `flowId` to `codeVerifier`.
 */
class MemoryCodeVerifierCache(initialVerifiers: Map<String, String> = emptyMap()): CodeVerifierCache {

    @Deprecated("Use the constructor that takes a Map instead")
    constructor(codeVerifier: String?): this(
        if(codeVerifier != null) mapOf(LEGACY_KEY to codeVerifier) else emptyMap()
    )

    private val verifiers = mutableMapOf<String, String>().apply { putAll(initialVerifiers) }
    private val mutex = Mutex()

    override suspend fun removeAllPKCEVerifiers() {
        mutex.withLock {
            verifiers.clear()
        }
    }

    @Deprecated("Use removePKCEVerifier instead", replaceWith = ReplaceWith("removePKCEVerifier(flowId)"))
    override suspend fun deleteCodeVerifier() = removePKCEVerifier(null)

    override suspend fun removePKCEVerifier(flowId: String?) {
        mutex.withLock {
            verifiers.remove(flowId ?: LEGACY_KEY)
        }
    }

    override suspend fun retrievePKCEVerifier(flowId: String?): String? {
        return mutex.withLock {
            verifiers[flowId ?: LEGACY_KEY]
        }
    }

    @Deprecated("Use retrievePKCEVerifier instead", replaceWith = ReplaceWith("retrievePKCEVerifier(flowId)"))
    override suspend fun loadCodeVerifier(): String? = retrievePKCEVerifier(null)

    override suspend fun storePKCEVerifier(flowId: String, verifier: String, onEvictFlow: (String) -> Unit) {
        mutex.withLock {
            verifiers[flowId] = verifier
        }
    }

    @Deprecated("Use storePKCEVerifier instead", replaceWith = ReplaceWith("storePKCEVerifier(flowId, codeVerifier)"))
    override suspend fun saveCodeVerifier(codeVerifier: String) = storePKCEVerifier(LEGACY_KEY, codeVerifier)


    companion object {
        private const val LEGACY_KEY = ""
    }

}