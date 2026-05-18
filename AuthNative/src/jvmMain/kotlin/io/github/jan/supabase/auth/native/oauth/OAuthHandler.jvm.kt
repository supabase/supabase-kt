<<<<<<<< HEAD:Auth/src/jvmMain/kotlin/io/supabase/auth/Utils.jvm.kt
package io.supabase.auth
========
package io.github.jan.supabase.auth.native.native.oauth
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/jvmMain/kotlin/io/github/jan/supabase/auth/native/oauth/OAuthHandler.jvm.kt

import io.supabase.SupabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.net.URI

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    withContext(Dispatchers.IO) {
        Desktop.getDesktop()
            .browse(URI(url))
    }
}