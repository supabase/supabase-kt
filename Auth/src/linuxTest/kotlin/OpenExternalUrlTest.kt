import io.supabase.auth.Auth
import io.supabase.auth.minimalConfig
import io.supabase.auth.openExternalUrl
import io.supabase.testing.createMockedSupabaseClient
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.cstr
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.toKString
import kotlinx.coroutines.test.runTest
import platform.posix.F_OK
import platform.posix.access
import platform.posix.chmod
import platform.posix.fclose
import platform.posix.fgets
import platform.posix.fopen
import platform.posix.fputs
import platform.posix.getenv
import platform.posix.mkdtemp
import platform.posix.remove
import platform.posix.setenv
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalForeignApi::class)
class OpenExternalUrlTest {

    private lateinit var dir: String
    private var path: String? = null

    @BeforeTest
    fun setUp() {
        dir = memScoped { mkdtemp("/tmp/xdg-open-test-XXXXXX".cstr.getPointer(this))!!.toKString() }
        // A stand-in for xdg-open, first on PATH, that records how many arguments it got and the first one.
        writeFile("$dir/xdg-open", "#!/bin/sh\nprintf '%s\\n%s' \"\$#\" \"\$1\" > \"$dir/received\"\n")
        chmod("$dir/xdg-open", 493u.convert()) // 0755
        path = getenv("PATH")?.toKString()
        setenv("PATH", "$dir:$path", 1)
    }

    @AfterTest
    fun tearDown() {
        setenv("PATH", path.orEmpty(), 1)
        listOf("received", "pwned", "xdg-open").forEach { remove("$dir/$it") }
        remove(dir)
    }

    @Test
    fun testUrlWithQueryParametersReachesXdgOpenIntact() = runTest {
        val url = "https://projectref.supabase.co/auth/v1/authorize?provider=google&redirect_to=http://localhost:4242&code_challenge=abc"
        assertEquals("1\n$url", open(url))
    }

    @Test
    fun testShellMetacharactersInTheUrlRunNothing() = runTest {
        val url = "https://x.co/?a=1;touch $dir/pwned&b='c'\$(touch $dir/pwned)`touch $dir/pwned`"
        assertEquals("1\n$url", open(url))
        assertFalse(access("$dir/pwned", F_OK) == 0, "A command in the url ran")
    }

    private suspend fun open(url: String): String {
        val client = createMockedSupabaseClient(configuration = { install(Auth) { minimalConfig() } })
        try {
            client.openExternalUrl(url)
        } finally {
            client.close()
        }
        return readFile("$dir/received")
    }

    private fun writeFile(path: String, content: String) {
        val file = fopen(path, "w") ?: error("Can't write $path")
        fputs(content, file)
        fclose(file)
    }

    private fun readFile(path: String): String = memScoped {
        val file = fopen(path, "r") ?: return@memScoped ""
        val buffer = allocArray<ByteVar>(BUFFER_SIZE)
        val text = StringBuilder()
        while (fgets(buffer, BUFFER_SIZE, file) != null) text.append(buffer.toKString())
        fclose(file)
        text.toString()
    }

    private companion object {
        const val BUFFER_SIZE = 4096
    }
}
