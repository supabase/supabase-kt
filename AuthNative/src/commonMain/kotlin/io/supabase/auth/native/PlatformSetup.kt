package io.supabase.auth.native

import io.supabase.auth.Auth

internal expect suspend fun Auth.setupNativePlatform()