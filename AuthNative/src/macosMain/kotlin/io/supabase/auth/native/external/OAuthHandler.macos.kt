ackage io.supabase.auth.native.external

import io.supabase.SupabaseClient
import io.supabase.logging.d
import io.supabase.logging.e
import platform.AppKit.NSWorkspace
import platform.AppKit.NSWorkspaceOpenConfiguration
import platform.Foundation.NSURL

internal actual suspend fun SupabaseClient.openExternalUrl(url: String) {
    NSWorkspace.sharedWorkspace().openURL(NSURL(string = url), NSWorkspaceOpenConfiguration()) { _, error ->
        if(error != null) logger.d { "Successfully opened provider url in safari" } else logger.e { "Failed to open provider url in safari" }
    }
}