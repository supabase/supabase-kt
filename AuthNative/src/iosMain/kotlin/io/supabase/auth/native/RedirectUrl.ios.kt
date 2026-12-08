package io.supabase.auth.native

import io.supabase.auth.Auth

internal actual fun Auth.defaultPlatformRedirectUrl(): String? {
    return config.platformConfigOrNull()?.let { config ->
        config.appHost?.let { "$it://${config.appHost ?: ""}" }
    }
}