package io.supabase.auth.native.external.apple

import io.supabase.auth.Auth

actual class AppleCredential {

    init {
        throw UnsupportedOperationException()
    }

}

actual suspend fun Auth.signInWithApple(config: AppleSignInConfig.() -> Unit): AppleSignInResult = signInWithAppleFallback(config)