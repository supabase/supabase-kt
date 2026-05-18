<<<<<<<< HEAD:Auth/src/mingwMain/kotlin/io/supabase/auth/Utils.mingw.kt
package io.supabase.auth

import io.supabase.SupabaseClient
import kotlinx.cinterop.ExperimentalForeignApi
========
package io.github.jan.supabase.auth.native.oauth

import io.github.jan.supabase.SupabaseClient
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/mingwMain/kotlin/io/github/jan/supabase/auth/native/oauth/OAuthHandler.mingw.kt
import platform.windows.SW_SHOWNORMAL
import platform.windows.ShellExecuteW

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    ShellExecuteW(null, "open", url, null, null, SW_SHOWNORMAL);
}