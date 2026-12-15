import io.supabase.auth.shellQuote
import kotlin.test.Test
import kotlin.test.assertEquals

class ShellQuoteTest {

    @Test
    fun testQuotesUrlWithQueryParameters() {
        val url = "https://projectref.supabase.co/auth/v1/authorize?provider=google&redirect_to=http://localhost:4242&code_challenge=abc"
        assertEquals("'$url'", shellQuote(url))
    }

    @Test
    fun testEscapesSingleQuotes() {
        assertEquals("'a'\\''b'", shellQuote("a'b"))
    }

    @Test
    fun testKeepsShellMetacharactersLiteral() {
        assertEquals("'\$(touch pwned);`id`|x>y'", shellQuote("\$(touch pwned);`id`|x>y"))
    }
}
