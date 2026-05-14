package io.supabase.auth

<<<<<<<< HEAD:Auth/src/androidMain/kotlin/io/supabase/auth/RedirectUrl.android.kt
import io.supabase.annotations.SupabaseInternal
========
import android.content.pm.PackageManager
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.oauth.applicationContext
>>>>>>>> b7c6d76 (more work):AuthNative/src/androidMain/kotlin/io/github/jan/supabase/auth/RedirectUrl.android.kt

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