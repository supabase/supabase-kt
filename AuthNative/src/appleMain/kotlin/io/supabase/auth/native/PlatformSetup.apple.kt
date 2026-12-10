package io.supabase.auth.native

import io.supabase.auth.Auth
import io.supabase.auth.native.native.deeplinks.handleDeeplinks
import kotlinx.coroutines.launch

internal actual suspend fun Auth.setupNativePlatform() {
    listenForDeeplinks()
    setupApplePlatform()
}

private fun Auth.listenForDeeplinks() {
    authScope.launch {
        AuthFlowManager.deeplinks.collect {
            handleDeeplinks(it)
        }
    }
}

/**
 * Apple targets differ in how (and whether) the OS suspends the process, so
 * the lifecycle handling is per-family: UIKit targets (iOS, tvOS) register
 * foreground/background observers, the others complete initialization only.
 */
internal expect suspend fun Auth.setupApplePlatform()