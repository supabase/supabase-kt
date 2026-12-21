package io.supabase.auth.jwt

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlin.enums.EnumEntries

/**
 * Decodes an enum from its string value, and decodes a value it doesn't know as [fallback] instead of failing.
 */
internal abstract class FallbackEnumSerializer<T : Enum<T>>(
    serialName: String,
    private val entries: EnumEntries<T>,
    private val fallback: T,
    private val serialValue: (T) -> String = { it.name },
) : KSerializer<T> {

    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(serialName, PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: T) = encoder.encodeString(serialValue(value))

    override fun deserialize(decoder: Decoder): T {
        val value = decoder.decodeString()
        return entries.find { serialValue(it) == value } ?: fallback
    }

}
