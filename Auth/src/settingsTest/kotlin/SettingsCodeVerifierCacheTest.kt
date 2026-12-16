import com.russhwolf.settings.MapSettings
import io.supabase.auth.PKCEConstants
import io.supabase.auth.SettingsCodeVerifierCache
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsCodeVerifierCacheTest {

    @Test
    @Suppress("DEPRECATION")
    fun testMemoryCodeVerifierCacheLegacy() {
        runTest {
            val codeVerifier = "codeVerifier"
            val legacyKey = SettingsCodeVerifierCache.SETTINGS_KEY
            val settings = MapSettings(legacyKey to codeVerifier)
            val codeVerifierCache = SettingsCodeVerifierCache(settings)
            assertEquals(codeVerifier, codeVerifierCache.loadCodeVerifier())
            assertEquals(codeVerifier, settings.getString(legacyKey, ""))
            val newCodeVerifier = "newCodeVerifier"
            codeVerifierCache.saveCodeVerifier(newCodeVerifier)
            assertEquals(newCodeVerifier, codeVerifierCache.loadCodeVerifier())
            assertEquals(newCodeVerifier, settings.getString(legacyKey, ""))
            codeVerifierCache.deleteCodeVerifier()
            assertNull(codeVerifierCache.loadCodeVerifier())
            assertFalse(settings.hasKey(legacyKey))
        }
    }

    @Test
    fun testStoreAndRetrieveMultipleFlows() {
        runTest {
            val cache = SettingsCodeVerifierCache(MapSettings())
            cache.storePKCEVerifier("flow-1", "verifier-1")
            cache.storePKCEVerifier("flow-2", "verifier-2")

            assertEquals("verifier-1", cache.retrievePKCEVerifier("flow-1"))
            assertEquals("verifier-2", cache.retrievePKCEVerifier("flow-2"))
            assertNull(cache.retrievePKCEVerifier("flow-unknown"))
            assertContentEquals(listOf("flow-1", "flow-2"), cache.getPKCEFlowIndex())
        }
    }

    @Test
    fun testEvictsOldestFlowWhenExceedingMaxConcurrentFlows() {
        runTest {
            val settings = MapSettings()
            val cache = SettingsCodeVerifierCache(settings)
            val evictedFlows = mutableListOf<String>()

            repeat(PKCEConstants.PKCE_MAX_CONCURRENT_FLOWS + 1) { index ->
                val flowId = "flow-$index"
                cache.storePKCEVerifier(flowId, "verifier-$index") { evicted ->
                    evictedFlows.add(evicted)
                }
            }

            assertContentEquals(listOf("flow-0"), evictedFlows)
            assertNull(cache.retrievePKCEVerifier("flow-0"))
            assertFalse(settings.hasKey("${SettingsCodeVerifierCache.SETTINGS_KEY}-flow-flow-0-code-verifier"))
            assertEquals("verifier-1", cache.retrievePKCEVerifier("flow-1"))
            assertEquals("verifier-5", cache.retrievePKCEVerifier("flow-5"))
        }
    }

    @Test
    fun testRemovePKCEVerifierAndRemoveAllPKCEVerifiers() {
        runTest {
            val settings = MapSettings()
            val cache = SettingsCodeVerifierCache(settings)
            cache.storePKCEVerifier("flow-1", "verifier-1")
            cache.storePKCEVerifier("flow-2", "verifier-2")

            cache.removePKCEVerifier("flow-1")
            assertNull(cache.retrievePKCEVerifier("flow-1"))
            assertEquals("verifier-2", cache.retrievePKCEVerifier("flow-2"))
            assertContentEquals(listOf("flow-2"), cache.getPKCEFlowIndex())

            cache.removeAllPKCEVerifiers()
            assertNull(cache.retrievePKCEVerifier("flow-2"))
            assertTrue(cache.getPKCEFlowIndex().isEmpty())
            assertFalse(settings.hasKey("${SettingsCodeVerifierCache.SETTINGS_KEY}-flows-code-verifier"))
        }
    }

    @Test
    fun testRetrievePKCEVerifierNullFallsBackToLegacyAndBareKey() {
        runTest {
            val bareKey = "custom_cache_key"
            val settings = MapSettings(bareKey to "bare-verifier")
            val cache = SettingsCodeVerifierCache(settings, key = bareKey)

            assertEquals("bare-verifier", cache.retrievePKCEVerifier(null))

            cache.storePKCEVerifier("flow-1", "latest-verifier")
            assertEquals("latest-verifier", cache.retrievePKCEVerifier(null))
        }
    }

}