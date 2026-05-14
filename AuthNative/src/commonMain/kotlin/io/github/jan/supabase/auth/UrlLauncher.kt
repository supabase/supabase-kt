package io.supabase.auth

<<<<<<<< HEAD:Auth/src/commonMain/kotlin/io/supabase/auth/UrlLauncher.kt
import io.supabase.SupabaseClient
import io.supabase.annotations.SupabaseExperimental
========
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.auth.oauth.openOAuthUrl
>>>>>>>> b7c6d76 (more work):AuthNative/src/commonMain/kotlin/io/github/jan/supabase/auth/UrlLauncher.kt

/**
 * A [UrlLauncher] is used to open a URL in the system browser.
 */
@SupabaseExperimental
fun interface UrlLauncher {

    /**
     * Open the given URL in the system browser.
     * @param url The URL to open.
     */
    suspend fun openUrl(supabase: SupabaseClient, url: String)

    companion object {

        /**
         * Default implementation of [UrlLauncher] that opens the URL in the system browser.
         */
        val DEFAULT = UrlLauncher { supabase, url ->
            supabase.openOAuthUrl(url)
        }

    }

}