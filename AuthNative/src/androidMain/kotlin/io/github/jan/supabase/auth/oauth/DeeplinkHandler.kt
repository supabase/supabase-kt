<<<<<<<< HEAD:Auth/src/androidMain/kotlin/io/supabase/auth/Android.kt
package io.supabase.auth
========
package io.github.jan.supabase.auth.oauth
>>>>>>>> b7c6d76 (more work):AuthNative/src/androidMain/kotlin/io/github/jan/supabase/auth/oauth/DeeplinkHandler.kt

import android.net.Uri
<<<<<<<< HEAD:Auth/src/androidMain/kotlin/io/supabase/auth/Android.kt
import androidx.browser.customtabs.CustomTabsIntent
import io.supabase.SupabaseClient
import io.supabase.annotations.SupabaseInternal
import io.supabase.auth.url.handledUrlParameterError
import io.supabase.auth.user.UserSession
========
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.parseFragmentAndImportSession
import io.github.jan.supabase.auth.url.handledUrlParameterError
import io.github.jan.supabase.auth.user.UserSession
>>>>>>>> b7c6d76 (more work):AuthNative/src/androidMain/kotlin/io/github/jan/supabase/auth/oauth/DeeplinkHandler.kt
import kotlinx.coroutines.launch

internal fun Auth.listenForDeeplinks() {
    authScope.launch {
        AuthFlowManager.redirectFlow.collect {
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