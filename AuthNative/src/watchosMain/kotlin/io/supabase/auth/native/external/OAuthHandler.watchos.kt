package io.supabase.auth.native.external

import io.supabase.SupabaseClient

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    throw UnsupportedOperationException("Not supported on watchOS")
}