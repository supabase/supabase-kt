package io.supabase.auth

import io.supabase.auth.user.UserInfo
import io.supabase.auth.user.UserSession

data class AuthResponse(
    val user: UserInfo? = null,
    val session: UserSession? = null
)