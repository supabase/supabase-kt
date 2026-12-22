package io.supabase.logging

/**
 * The severity of a log message, and the threshold below which messages are dropped.
 *
 * To turn logging off, set [LogWriter.None] as the client's log writer.
 */
enum class LogLevel {
    /**
     * Fine-grained detail, such as the content of requests and responses
     */
    VERBOSE,

    /**
     * Debug log level
     */
    DEBUG,

    /**
     * Info log level
     */
    INFO,

    /**
     * Warning log level
     */
    WARNING,

    /**
     * Error log level
     */
    ERROR,
}
