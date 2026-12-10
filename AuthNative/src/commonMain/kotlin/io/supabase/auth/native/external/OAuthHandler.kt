package io.supabase.auth.native.external

import io.supabase.SupabaseClient
import io.supabase.auth.Auth
import io.supabase.auth.user.UserSession

internal expect suspend fun SupabaseClient.openExternalUrl(url: String)

internal expect suspend fun Auth.startOAuthSession(
    redirectUrl: String?,
    getUrl: suspend (redirectTo: String?) -> String,
    onSessionSuccess: suspend (UserSession) -> Unit
)