<<<<<<<< HEAD:Auth/src/linuxMain/kotlin/io/supabase/auth/Utils.linux.kt
package io.supabase.auth
========
package io.github.jan.supabase.auth.native.oauth
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/linuxX64Main/kotlin/io/github/jan/supabase/auth/native/oauth/OAuthHandler.linuxX64.kt

import io.supabase.SupabaseClient
import platform.posix.system

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    system("xdg-open $url")
}