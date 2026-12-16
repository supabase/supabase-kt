package io.supabase.auth.native.external

import io.supabase.auth.Auth
import io.supabase.auth.auth
import io.supabase.auth.native.external.server.createServer
import io.supabase.auth.native.platformConfig
import io.supabase.auth.user.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

internal actual suspend fun Auth.startOAuthSession(
    redirectUrl: String?,
    getUrl: suspend (redirectTo: String?) -> String,
    onSessionSuccess: suspend (UserSession) -> Unit
) {
    withContext(Dispatchers.IO) {
        if(redirectUrl != null) {
            config.platformConfig().urlLauncher.openUrl(supabaseClient, getUrl(redirectUrl))
            return@withContext
        }
        createServer({
            getUrl(it)
        }, supabaseClient.auth, onSessionSuccess)
    }
}