package io.supabase.auth.native.external

import io.supabase.SupabaseClient
import platform.posix.system

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    system("xdg-open ${shellQuote(url)}")
}

/**
 * Wraps [value] in single quotes so `/bin/sh` passes it as one literal argument.
 * Embedded single quotes are closed, escaped and reopened (`'` becomes `'\''`).
 */
internal fun shellQuote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
