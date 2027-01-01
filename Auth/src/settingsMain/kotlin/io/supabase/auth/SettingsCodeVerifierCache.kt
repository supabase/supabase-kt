package io.supabase.auth

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.Settings
import com.russhwolf.settings.coroutines.toSuspendSettings
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecodingException

/**
 * A [CodeVerifierCache] that uses the [Settings] API.
 *
 * @param settings The [Settings] instance to use. Defaults to [createDefaultSettings].
 * @param key The key to use for saving the code verifier.
 */
@OptIn(ExperimentalSettingsApi::class)
class SettingsCodeVerifierCache(
    private val settings: Settings = createDefaultSettings(),
    val key: String = SETTINGS_KEY,
) : CodeVerifierCache {

    private val suspendSettings = settings.toSuspendSettings()
    private val mutex = Mutex()

    @OptIn(ExperimentalSerializationApi::class)
    internal suspend fun getPKCEFlowIndex(): List<String> {
        val value = suspendSettings.getString(pkceFlowIndexKey(key), "[]")
        return try {
            Json.decodeFromString(value)
        } catch (e: JsonDecodingException) {
            emptyList()
        }
    }

    private suspend fun writePKCEFlowIndex(newValue: List<String>) {
        suspendSettings.putString(pkceFlowIndexKey(key), Json.encodeToString(newValue))
    }

    private suspend fun retrieveLatestPKCEVerifier(): String? {
        suspendSettings.getStringOrNull(key)?.let { return it }
        val index = getPKCEFlowIndex()
        for (flowId in index.asReversed()) {
            val verifier = suspendSettings.getStringOrNull(pkceVerifierSlotKey(key, flowId))
            if (verifier != null) return verifier
        }
        return null
    }

    override suspend fun storePKCEVerifier(flowId: String, verifier: String, onEvictFlow: (String) -> Unit) {
        mutex.withLock {
            val index = getPKCEFlowIndex().toMutableList()
            index.remove(flowId)
            index.add(flowId)

            val evictedFlows = mutableListOf<String>()
            while (index.size > PKCEConstants.PKCE_MAX_CONCURRENT_FLOWS) {
                evictedFlows.add(index.removeFirst())
            }

            writePKCEFlowIndex(index)
            suspendSettings.putString(pkceVerifierSlotKey(key, flowId), verifier)

            for (evicted in evictedFlows) {
                suspendSettings.remove(pkceVerifierSlotKey(key, evicted))
                onEvictFlow(evicted)
            }

            suspendSettings.putString(key, verifier) // for legacy compatibility
        }
    }

    @Deprecated("Use storePKCEVerifier instead", replaceWith = ReplaceWith("storePKCEVerifier(flowId, codeVerifier)"))
    override suspend fun saveCodeVerifier(codeVerifier: String) {
        mutex.withLock {
            suspendSettings.putString(key, codeVerifier)
        }
    }

    override suspend fun retrievePKCEVerifier(flowId: String?): String? {
        return mutex.withLock {
            if (flowId != null) {
                if (!getPKCEFlowIndex().contains(flowId)) return@withLock null
                suspendSettings.getStringOrNull(pkceVerifierSlotKey(key, flowId))
            } else {
                retrieveLatestPKCEVerifier()
            }
        }
    }

    @Deprecated("Use retrievePKCEVerifier instead", replaceWith = ReplaceWith("retrievePKCEVerifier(flowId)"))
    override suspend fun loadCodeVerifier(): String? {
        return mutex.withLock {
            retrieveLatestPKCEVerifier()
        }
    }

    override suspend fun removePKCEVerifier(flowId: String?) {
        mutex.withLock {
            if (flowId == null) {
                return suspendSettings.remove(key)
            }
            val slotKey = pkceVerifierSlotKey(key, flowId)
            val slotValue = suspendSettings.getStringOrNull(slotKey)
            suspendSettings.remove(slotKey)

            val index = getPKCEFlowIndex()
            val remaining = index.filter { it != flowId }
            if (remaining.size != index.size) {
                if (remaining.isNotEmpty()) {
                    writePKCEFlowIndex(remaining)
                } else {
                    suspendSettings.remove(pkceFlowIndexKey(key))
                }
            }

            if (slotValue != null && slotValue == suspendSettings.getStringOrNull(key)) {
                suspendSettings.remove(key)
            }
        }
    }

    override suspend fun removeAllPKCEVerifiers() {
        mutex.withLock {
            val index = getPKCEFlowIndex()
            for (flowId in index) {
                suspendSettings.remove(pkceVerifierSlotKey(key, flowId))
            }
            suspendSettings.remove(pkceFlowIndexKey(key))
            suspendSettings.remove(key)
        }
    }

    @Deprecated("Use removePKCEVerifier instead", replaceWith = ReplaceWith("removePKCEVerifier(flowId)"))
    override suspend fun deleteCodeVerifier() {
        mutex.withLock {
            suspendSettings.remove(key)
        }
    }

    companion object {

        /**
         * The key used to store the code verifier in the [Settings].
         */
        const val SETTINGS_KEY = "supabase_code_verifier"

    }

}