package io.supabase.auth.native.external

import io.supabase.auth.Auth
import io.supabase.auth.native.platformConfig
import io.supabase.auth.user.UserSession

internal actual suspend fun Auth.startOAuthSession(
    redirectUrl: String?,
    getUrl: suspend (redirectTo: String?) -> String,
    onSessionSuccess: suspend (UserSession) -> Unit
) {
    config.platformConfig().urlLauncher.openUrl(supabaseClient, getUrl(redirectUrl))
}