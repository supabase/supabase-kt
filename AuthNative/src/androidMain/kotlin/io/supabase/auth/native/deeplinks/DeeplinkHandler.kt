package io.supabase.auth.native.native.deeplinks

import android.net.Uri
import io.supabase.auth.Auth
import io.supabase.auth.FlowType
import io.supabase.auth.native.url.handledUrlParameterError
import io.supabase.auth.native.url.parseFragmentAndImportSession
import io.supabase.auth.user.UserSession
import kotlinx.coroutines.launch

internal fun Auth.listenForDeeplinks() {
    authScope.launch {
        AuthFlowManager.deeplinks.collect {
            handleDeeplinks(it)
        }
    }
}

internal fun Auth.handleDeeplinks(
    data: Uri,
    onSessionSuccess: (UserSession) -> Unit = {},
    onError: (Throwable) -> Unit = {}
) {
    when(config.flowType) {
        FlowType.IMPLICIT -> {
            if(auth.handledUrlParameterError { data.getQueryParameter(it) }) {
                return
            }
            val fragment = data.encodedFragment ?: return
            auth.parseFragmentAndImportSession(fragment) {
                it?.let(onSessionSuccess)
            }
        }
        FlowType.PKCE -> {
            if(handledUrlParameterError { data.getQueryParameter(it) }) {
                return
            }
            val code = data.getQueryParameter("code") ?: return
            authScope.launch {
                try {
                    exchangeCodeForSession(code)
                    onSessionSuccess(currentSessionOrNull() ?: error("No session available"))
                } catch (e: Throwable) {
                    onError(e)
                }
            }
        }
    }
}