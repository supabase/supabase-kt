package io.supabase.auth.native

import io.supabase.SupabaseClient
import io.supabase.auth.Auth
import io.supabase.auth.AuthConfig
import io.supabase.plugins.SupabasePluginProvider

data object AuthPluginHook : SupabasePluginProvider<AuthConfig, Auth> {
    override val key: String = "auth"

    override fun createConfig(init: AuthConfig.() -> Unit) = AuthConfig().apply {
        initializeNativeAuth()
        init()
    }

    override fun create(supabaseClient: SupabaseClient, config: AuthConfig): Auth = Auth.create(supabaseClient, config)

}

fun Auth.Companion.withNative() = AuthPluginHook