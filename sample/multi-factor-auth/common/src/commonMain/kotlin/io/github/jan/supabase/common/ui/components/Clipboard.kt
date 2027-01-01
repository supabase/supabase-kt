package io.github.jan.supabase.common.ui.components

import androidx.compose.ui.platform.ClipEntry

/**
 * Creates a [ClipEntry] holding [text] as plain text. Compose has no common way to build one.
 */
expect fun plainTextClipEntry(text: String): ClipEntry
