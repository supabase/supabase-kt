<<<<<<<< HEAD:Auth/src/webMain/kotlin/io/supabase/auth/Utils.wasmJs.kt
package io.supabase.auth
========
package io.github.jan.supabase.auth.native.native.oauth
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/webMain/kotlin/io/github/jan/supabase/auth/native/oauth/OAuthHandler.web.kt

import io.supabase.SupabaseClient
import io.ktor.util.PlatformUtils.IS_BROWSER
import kotlinx.browser.window

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    if(IS_BROWSER) {
        window.location.href = url
    } else {
        //TODO: Unsupported for now
    }
}