package io.supabase.logging

/**
 * Receives the log messages of a [io.supabase.SupabaseClient] and its plugins.
 *
 * Messages are filtered by level before they reach the writer, so an implementation only has to send them somewhere,
 * for example to Timber, SLF4J or a file:
 * ```kotlin
 * createSupabaseClient(supabaseUrl, supabaseKey) {
 *     logWriter = LogWriter { level, tag, message, throwable ->
 *         Timber.tag(tag).log(level.toPriority(), throwable, message)
 *     }
 * }
 * ```
 * To turn logging off, use [LogWriter.None].
 */
fun interface LogWriter {

    /**
     * Writes a log message.
     * @param level The level of the message
     * @param tag The tag of the logger that logged the message, for example `Supabase-Auth`
     * @param message The message
     * @param throwable The throwable logged with the message, if any
     */
    fun write(level: LogLevel, tag: String, message: String, throwable: Throwable?)

    companion object {

        /**
         * Writes to the platform's log: Logcat on Android, the unified logging system on Apple platforms,
         * the console on JS and Wasm, and standard output on the JVM.
         */
        val Platform: LogWriter = KermitLogWriter

        /**
         * Discards every message, which turns logging off:
         * ```kotlin
         * createSupabaseClient(supabaseUrl, supabaseKey) {
         *     logWriter = LogWriter.None
         * }
         * ```
         */
        val None: LogWriter = LogWriter { _, _, _, _ -> }

    }

}
