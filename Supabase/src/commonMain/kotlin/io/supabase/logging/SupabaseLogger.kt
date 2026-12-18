package io.supabase.logging

import io.supabase.SupabaseClient
import io.supabase.annotations.SupabaseInternal
import io.supabase.plugins.MainConfig

/**
 * The logger used by the [SupabaseClient] and its plugins. It drops messages below [level] and passes the rest to
 * [writer].
 *
 * To change where logs go, set a [LogWriter] in the client builder instead of using this class.
 * @param tag The tag of the logger, shown in the output
 * @param level The minimum level of the messages to write
 * @param writer The writer that receives the messages
 */
@SupabaseInternal
class SupabaseLogger(
    val tag: String,
    val level: LogLevel,
    @PublishedApi internal val writer: LogWriter,
) {

    /**
     * Returns whether messages at the given [level] are written.
     * @param level The log level
     */
    fun isEnabled(level: LogLevel): Boolean = level >= this.level

    /**
     * Log a message with the given [level]. Only invokes [message] if the level [isEnabled].
     * @param level The log level
     * @param throwable An optional throwable
     * @param message The message to log
     */
    inline fun log(level: LogLevel, throwable: Throwable? = null, message: () -> String) {
        if (isEnabled(level)) {
            writer.write(level, tag, message(), throwable)
        }
    }

    /**
     * Creates a logger for a part of this one, with the same level and writer. Its tag is this tag followed by
     * [name] in brackets, for example `Supabase-Realtime [realtime:room]`.
     * @param name The name of the part
     */
    fun child(name: String) = SupabaseLogger("$tag [$name]", level, writer)

}

/**
 * Log a verbose message with an optional [throwable]
 * @param throwable An optional throwable
 * @param message The message to log
 */
@SupabaseInternal
inline fun SupabaseLogger.v(throwable: Throwable? = null, message: () -> String) {
    log(LogLevel.VERBOSE, throwable, message)
}

/**
 * Log a debug message with an optional [throwable]
 * @param throwable An optional throwable
 * @param message The message to log
 */
@SupabaseInternal
inline fun SupabaseLogger.d(throwable: Throwable? = null, message: () -> String) {
    log(LogLevel.DEBUG, throwable, message)
}

/**
 * Log an info message with an optional [throwable]
 * @param throwable An optional throwable
 * @param message The message to log
 */
@SupabaseInternal
inline fun SupabaseLogger.i(throwable: Throwable? = null, message: () -> String) {
    log(LogLevel.INFO, throwable, message)
}

/**
 * Log a warning message with an optional [throwable]
 * @param throwable An optional throwable
 * @param message The message to log
 */
@SupabaseInternal
inline fun SupabaseLogger.w(throwable: Throwable? = null, message: () -> String) {
    log(LogLevel.WARNING, throwable, message)
}

/**
 * Log an error message with an optional [throwable]
 * @param throwable An optional throwable
 * @param message The message to log
 */
@SupabaseInternal
inline fun SupabaseLogger.e(throwable: Throwable? = null, message: () -> String) {
    log(LogLevel.ERROR, throwable, message)
}

/**
 * Creates a logger with the given [tag] that writes to the client's [LogWriter].
 * @param tag The tag of the logger
 * @param level The minimum level, or null to use the client's default level
 */
@SupabaseInternal
fun SupabaseClient.createLogger(tag: String, level: LogLevel? = null) = SupabaseLogger(
    tag = tag,
    level = level ?: config.loggingConfig.defaultLogLevel,
    writer = config.loggingConfig.logWriter
)

/**
 * Creates a logger for a plugin, using the level set in its [config].
 * @param tag The tag of the logger
 * @param config The plugin's config
 */
@SupabaseInternal
fun SupabaseClient.createLogger(tag: String, config: MainConfig) = createLogger(tag, config.logLevel)
