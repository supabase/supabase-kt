package io.github.jan.supabase.common.ui.components

import androidx.compose.ui.platform.ClipEntry

actual fun plainTextClipEntry(text: String): ClipEntry = ClipEntry.withPlainText(text)
