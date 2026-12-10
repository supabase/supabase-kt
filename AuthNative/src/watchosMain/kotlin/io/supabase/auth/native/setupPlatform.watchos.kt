package io.supabase.auth.native

import io.supabase.auth.Auth
import io.supabase.auth.initDone

// watchOS suspends apps too, but its lifecycle notifications live in
// WatchKit (WKApplication) rather than UIKit; left without lifecycle
// handling for now, matching the previous behavior on all Apple targets.
internal actual suspend fun Auth.setupApplePlatform() = initDone()
