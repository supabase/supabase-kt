import io.supabase.auth.native.setupNativePlatform
import io.supabase.auth.setupPlatform
import io.supabase.auth.status.SessionStatus
import kotlinx.coroutines.test.runTest
import kotlin.test.assertIs

class PlatformSetupTest {

    @kotlin.test.Test
    fun testPlatformSetupTestNoAutoLoad() = runTest {
        createMinimalAuthClient(autoSetup = false) {
            it.setupNativePlatform()
            assertIs<SessionStatus.NotAuthenticated>(it.sessionStatus.value)
        }
    }

}