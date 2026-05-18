<<<<<<<< HEAD:Auth/src/macosMain/kotlin/io/supabase/auth/providers/openUrl.kt
package io.supabase.auth.providers

import io.supabase.auth.Auth
import io.supabase.logging.d
import io.supabase.logging.e
========
package io.github.jan.supabase.auth.native.oauth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.logging.d
import io.github.jan.supabase.logging.e
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/macosMain/kotlin/io/github/jan/supabase/auth/native/oauth/OAuthHandler.macos.kt
import platform.AppKit.NSWorkspace
import platform.AppKit.NSWorkspaceOpenConfiguration
import platform.Foundation.NSURL

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    NSWorkspace.sharedWorkspace().openURL(NSURL(string = url), NSWorkspaceOpenConfiguration()) { _, error ->
        if(error != null) logger.d { "Successfully opened provider url in safari" } else logger.e { "Failed to open provider url in safari" }
    }
}