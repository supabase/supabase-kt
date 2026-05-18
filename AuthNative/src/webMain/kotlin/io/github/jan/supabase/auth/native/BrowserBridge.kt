<<<<<<<< HEAD:Auth/src/webMain/kotlin/io/supabase/auth/BrowserBridge.kt
package io.supabase.auth
========
package io.github.jan.supabase.auth.native.native
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/webMain/kotlin/io/github/jan/supabase/auth/native/BrowserBridge.kt

import io.supabase.annotations.SupabaseInternal
import org.w3c.dom.Window
import kotlin.js.ExperimentalWasmJsInterop

@SupabaseInternal
interface BrowserBridge {

    val hash: String
    val href: String

    fun replaceCurrentUrl(newUrl: String)

}

internal class BrowserBridgeImpl(
    private val window: Window = kotlinx.browser.window
): BrowserBridge {

    override val hash: String
        get() = window.location.hash

    override val href: String
        get() = window.location.href

    @OptIn(ExperimentalWasmJsInterop::class)
    override fun replaceCurrentUrl(newUrl: String) {
        window.history.replaceState(null, window.document.title, newUrl)
    }

}