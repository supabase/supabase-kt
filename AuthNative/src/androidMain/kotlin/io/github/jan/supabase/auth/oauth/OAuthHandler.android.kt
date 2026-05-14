<<<<<<<< HEAD:Auth/src/androidMain/kotlin/io/supabase/auth/ExternalAuth.android.kt
@file:Suppress("RedundantSuspendModifier")
package io.supabase.auth

import android.content.Intent
import android.net.Uri
import io.supabase.SupabaseClient
import io.supabase.auth.user.UserSession
========
package io.github.jan.supabase.auth.oauth

import android.content.Intent
import android.net.Uri
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.user.UserSession
>>>>>>>> b7c6d76 (more work):AuthNative/src/androidMain/kotlin/io/github/jan/supabase/auth/oauth/OAuthHandler.android.kt

internal actual suspend fun SupabaseClient.openOAuthUrl(url: String) {
    val context = applicationContext()
    val intent = Intent(context, SupabaseAuthDispatcherActivity::class.java).apply {
        putExtra("auth_url", Uri.parse(url))
        putExtra("action", auth.config.defaultExternalAuthAction)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

internal actual suspend fun Auth.startOAuthSession(
    redirectUrl: String?,
    getUrl: suspend (redirectTo: String?) -> String,
    onSessionSuccess: suspend (UserSession) -> Unit
) {
    config.urlLauncher.openUrl(supabaseClient, getUrl(redirectUrl))
}