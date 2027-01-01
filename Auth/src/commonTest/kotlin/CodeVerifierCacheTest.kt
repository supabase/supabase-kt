import io.supabase.auth.MemoryCodeVerifierCache
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CodeVerifierCacheTest {

    @Test
    @Suppress("DEPRECATION")
    fun testMemoryCodeVerifierCache() {
        runTest {
            val codeVerifier = "codeVerifier"
            val codeVerifierCache = MemoryCodeVerifierCache(codeVerifier)
            assertEquals(codeVerifier, codeVerifierCache.loadCodeVerifier())
            val newCodeVerifier = "newCodeVerifier"
            codeVerifierCache.saveCodeVerifier(newCodeVerifier)
            assertEquals(newCodeVerifier, codeVerifierCache.loadCodeVerifier())
            codeVerifierCache.deleteCodeVerifier()
            assertNull(codeVerifierCache.loadCodeVerifier())
        }
    }

    @Test
    fun testInitialVerifiersAndRetrieveMultipleFlows() {
        runTest {
            val cache = MemoryCodeVerifierCache(
                mapOf(
                    "flow-1" to "verifier-1",
                    "flow-2" to "verifier-2"
                )
            )

            assertEquals("verifier-1", cache.retrievePKCEVerifier("flow-1"))
            assertEquals("verifier-2", cache.retrievePKCEVerifier("flow-2"))
            assertNull(cache.retrievePKCEVerifier("flow-missing"))
        }
    }

    @Test
    fun testStoreOverwriteAndRemoveFlows() {
        runTest {
            val cache = MemoryCodeVerifierCache()

            cache.storePKCEVerifier("flow-1", "verifier-1")
            cache.storePKCEVerifier("flow-2", "verifier-2")
            assertEquals("verifier-1", cache.retrievePKCEVerifier("flow-1"))

            // Overwrite existing flow verifier
            cache.storePKCEVerifier("flow-1", "verifier-1-updated")
            assertEquals("verifier-1-updated", cache.retrievePKCEVerifier("flow-1"))

            // Remove single flow without affecting others
            cache.removePKCEVerifier("flow-1")
            assertNull(cache.retrievePKCEVerifier("flow-1"))
            assertEquals("verifier-2", cache.retrievePKCEVerifier("flow-2"))

            // Remove all flows
            cache.removeAllPKCEVerifiers()
            assertNull(cache.retrievePKCEVerifier("flow-2"))
        }
    }

    @Test
    @Suppress("DEPRECATION")
    fun testNullFlowIdUsesLegacyEntry() {
        runTest {
            val cache = MemoryCodeVerifierCache()

            cache.saveCodeVerifier("legacy-verifier")
            assertEquals("legacy-verifier", cache.retrievePKCEVerifier(null))

            cache.removePKCEVerifier(null)
            assertNull(cache.loadCodeVerifier())
            assertNull(cache.retrievePKCEVerifier(null))
        }
    }

}