<<<<<<<< HEAD:Auth/src/commonMain/kotlin/io/supabase/auth/url/ParamHandling.kt
package io.supabase.auth.url
========
package io.github.jan.supabase.auth.native.native.url
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/commonMain/kotlin/io/github/jan/supabase/auth/native/url/ParamHandling.kt

import io.supabase.buildUrl

internal fun consumeUrlParameter(parameters: List<String>, url: String): String {
    return buildUrl(url) {
        parameters.forEach { parameter ->
            this.parameters.remove(parameter)
        }
    }
}