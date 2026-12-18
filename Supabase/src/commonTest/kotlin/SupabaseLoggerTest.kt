import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.supabase.SupabaseClient
import io.supabase.createSupabaseClient
import io.supabase.logging.LogLevel
import io.supabase.logging.LogWriter
import io.supabase.logging.SupabaseLogger
import io.supabase.logging.d
import io.supabase.logging.e
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class SupabaseLoggerTest {

    private data class Entry(val level: LogLevel, val tag: String, val message: String, val throwable: Throwable?)

    private class RecordingWriter : LogWriter {
        val entries = mutableListOf<Entry>()
        override fun write(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
            entries += Entry(level, tag, message, throwable)
        }
    }

    @Test
    fun testLogging() {
        val writer = RecordingWriter()
        val logger = SupabaseLogger("MyTag", LogLevel.DEBUG, writer)
        val exception = IllegalStateException()
        logger.d(exception) { "Test" }
        assertEquals(listOf(Entry(LogLevel.DEBUG, "MyTag", "Test", exception)), writer.entries)
    }

    @Test
    fun testLogLevelFiltering() {
        val writer = RecordingWriter()
        val logger = SupabaseLogger("Tag", LogLevel.INFO, writer)
        var evaluated = false
        logger.d { evaluated = true; "Lower priority" }
        logger.e { "Higher priority" }
        assertEquals(listOf("Higher priority"), writer.entries.map { it.message })
        assertTrue(!evaluated, "Messages below the level should not be built")
    }

    @Test
    fun testClientWritesToConfiguredWriter() {
        val writer = RecordingWriter()
        createSupabaseClient("https://projectref.supabase.co", "project-anon-key") {
            defaultLogLevel = LogLevel.INFO
            logWriter = writer
            httpEngine = MockEngine { respond("") }
        }
        assertTrue(writer.entries.any { it.tag == SupabaseClient.LOGGING_TAG && it.level == LogLevel.INFO })
    }

    @Test
    fun testNoneWriterDiscardsMessages() {
        val logger = SupabaseLogger("Tag", LogLevel.VERBOSE, LogWriter.None)
        var evaluated = false
        logger.e { evaluated = true; "Msg" }
        assertTrue(evaluated, "Messages above the level are still built; the writer discards them")
    }

    @Test
    fun testChild() {
        val writer = RecordingWriter()
        val child = SupabaseLogger("Supabase-Realtime", LogLevel.INFO, writer).child("realtime:room")
        assertEquals("Supabase-Realtime [realtime:room]", child.tag)
        assertEquals(LogLevel.INFO, child.level)
        assertSame(writer, child.writer)
    }

}
