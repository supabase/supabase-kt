package io.supabase.auth

import io.supabase.SupabaseClient
import io.supabase.logging.e
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArrayOf
import kotlinx.cinterop.cstr
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.linux.posix_spawnp
import platform.posix.__environ
import platform.posix.pid_tVar
import platform.posix.waitpid

/**
 * Opens [url] with `xdg-open`. The URL is passed as its own argument, not through a shell,
 * so characters like `&` in OAuth query parameters reach the browser intact.
 *
 * `posix_spawnp` rather than `fork` and `exec`: a forked child would return into the
 * Kotlin/Native runtime before exec, where it can wait forever on a garbage collector
 * that only exists in the parent.
 */
@OptIn(ExperimentalForeignApi::class)
internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    withContext(Dispatchers.IO) {
        memScoped {
            val pid = alloc<pid_tVar>()
            val argv = allocArrayOf(XDG_OPEN.cstr.ptr, url.cstr.ptr, null)
            val error = posix_spawnp(pid.ptr, XDG_OPEN, null, null, argv, __environ)
            if (error == 0) {
                waitpid(pid.value, null, 0)
            } else {
                auth.logger.e { "Couldn't start $XDG_OPEN to open the url (error $error)" }
            }
        }
    }
}

private const val XDG_OPEN = "xdg-open"
