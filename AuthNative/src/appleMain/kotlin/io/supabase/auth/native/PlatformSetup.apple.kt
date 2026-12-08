package io.supabase.auth.native

import io.supabase.auth.Auth
import io.supabase.auth.initDone
import io.supabase.auth.native.deeplinks.handleDeeplinks
import kotlinx.coroutines.launch

internal actual suspend fun Auth.setupNativePlatform() {
    listenForDeeplinks()
    initDone()
}

private fun Auth.listenForDeeplinks() {
    authScope.launch {
        AuthFlowManager.deeplinks.collect {
            handleDeeplinks(it)
        }
    }
}