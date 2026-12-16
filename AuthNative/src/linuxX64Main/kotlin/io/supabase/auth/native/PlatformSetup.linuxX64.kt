package io.supabase.auth.native

import io.supabase.auth.Auth
import io.supabase.auth.initDone

internal actual suspend fun Auth.setupNativePlatform() {
    initDone()
}