<<<<<<<< HEAD:Auth/src/commonMain/kotlin/io/supabase/auth/url/UrlValidationResult.kt
package io.supabase.auth.url
========
package io.github.jan.supabase.auth.native.native.url
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/commonMain/kotlin/io/github/jan/supabase/auth/native/url/UrlValidationResult.kt

import io.supabase.auth.user.UserSession

internal sealed interface UrlValidationResult {

    data object ErrorFound: UrlValidationResult

    data class SessionFound(val session: UserSession): UrlValidationResult

    data object Skipped: UrlValidationResult

}