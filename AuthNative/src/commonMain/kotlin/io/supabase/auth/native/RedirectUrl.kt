package io.supabase.auth.native

import io.supabase.auth.Auth

internal expect fun Auth.defaultPlatformRedirectUrl(): String?