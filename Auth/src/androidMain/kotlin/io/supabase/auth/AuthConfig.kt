package io.supabase.auth

import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import io.supabase.auth.providers.ExternalAuthConfig

/**
 * The configuration for [Auth]
 */
actual class AuthConfig : AuthConfigDefaults() {

    /**
     * The action to use for the OAuth flow. Can be overriden per-request in the [ExternalAuthConfig]
     */
    var defaultExternalAuthAction: ExternalAuthAction = ExternalAuthAction.DEFAULT

    /**
     * App scheme used for OAuth and magic link handling.
      */
    @Suppress("DEPRECATION")
    var appScheme: String?
        get() = scheme
        set(value) {
            scheme = value
        }

}