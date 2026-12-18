package io.supabase.logging

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter

/**
 * The [LogWriter.Platform] implementation, backed by Kermit.
 */
internal object KermitLogWriter : LogWriter {

    // Filtering happens in SupabaseLogger, so let every message through here.
    private val logger = Logger(loggerConfigInit(platformLogWriter(), minSeverity = Severity.Verbose))

    override fun write(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        val severity = when (level) {
            LogLevel.VERBOSE -> Severity.Verbose
            LogLevel.DEBUG -> Severity.Debug
            LogLevel.INFO -> Severity.Info
            LogLevel.WARNING -> Severity.Warn
            LogLevel.ERROR -> Severity.Error
        }
        logger.processLog(severity, tag, throwable, message)
    }

}
