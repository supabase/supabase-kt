package io.supabase.auth.native

import io.supabase.auth.Auth
import io.supabase.auth.native.deeplinks.listenForDeeplinks

internal actual suspend fun Auth.setupNativePlatform() {
    listenForDeeplinks()
    addLifecycleCallbacks(this)
}