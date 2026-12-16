package io.supabase.auth.native

import android.content.pm.PackageManager
import io.supabase.annotations.SupabaseInternal
import io.supabase.auth.Auth

@SupabaseInternal
internal actual fun Auth.defaultPlatformRedirectUrl(): String? {
    val context = applicationContext()
    val appInfo = context.packageManager.getApplicationInfo(
        context.packageName,
        PackageManager.GET_META_DATA
    )
    val scheme = appInfo.metaData.getString("supabase.auth.scheme") ?: return null
    val host = appInfo.metaData.getString("supabase.auth.host")
    return "$scheme://${host ?: ""}"
}