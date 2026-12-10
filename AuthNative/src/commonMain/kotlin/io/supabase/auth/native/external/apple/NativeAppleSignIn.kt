package io.supabase.auth.native.external.apple

import io.supabase.auth.Auth
import io.supabase.auth.providers.OAuthProviders
import io.supabase.auth.native.external.signInWithOAuth
import io.supabase.auth.user.UserSession

expect class AppleCredential

sealed interface AppleSignInResult {

    class Success(val session: UserSession, val credential: AppleCredential): AppleSignInResult
    data object OAuthInitiated: AppleSignInResult
    data object Cancelled: AppleSignInResult

}

expect suspend fun Auth.signInWithApple(
    config: AppleSignInConfig.() -> Unit = {}
): AppleSignInResult

internal suspend fun Auth.signInWithAppleFallback(config: AppleSignInConfig.() -> Unit): AppleSignInResult {
    val config = AppleSignInConfig("--").apply(config)
    signInWithOAuth(OAuthProviders.APPLE, config)
    return AppleSignInResult.OAuthInitiated
}