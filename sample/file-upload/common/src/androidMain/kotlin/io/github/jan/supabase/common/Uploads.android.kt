package io.github.jan.supabase.common

import io.github.vinceglb.filekit.core.PlatformFile
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.discard
import io.ktor.utils.io.jvm.javaio.toByteReadChannel

actual val PlatformFile.dataProducer: suspend (offset: Long) -> ByteReadChannel
    get() = { offset ->
        val inputStream = applicationContext().contentResolver.openInputStream(uri) ?: error("Could not open input stream")
        inputStream.toByteReadChannel().apply { discard(offset) }
    }
