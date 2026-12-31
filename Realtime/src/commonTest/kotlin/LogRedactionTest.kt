import io.ktor.client.plugins.ConnectTimeoutException
import io.supabase.realtime.withoutQueryStrings
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class LogRedactionTest {

    private val url = "wss://project.supabase.co/realtime/v1/websocket?apikey=sb_secret_key&vsn=2.0.0"

    @Test
    fun testQueryStringIsRemovedFromUrl() {
        assertEquals("URL: wss://project.supabase.co/realtime/v1/websocket\nnext line", "URL: $url\nnext line".withoutQueryStrings())
    }

    @Test
    fun testQueryStringIsRemovedFromKtorTimeoutException() {
        val exception = IllegalStateException("Connecting failed", ConnectTimeoutException(url, 1000))
        val text = exception.stackTraceToString()
        assertContains(text, "sb_secret_key")
        val redacted = text.withoutQueryStrings()
        assertFalse(redacted.contains("sb_secret_key"))
        assertContains(redacted, "[url=wss://project.supabase.co/realtime/v1/websocket, connect_timeout=1000 ms]")
    }

}
