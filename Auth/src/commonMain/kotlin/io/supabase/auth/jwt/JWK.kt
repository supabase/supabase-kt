@file:Suppress("UndocumentedPublicClass", "UndocumentedPublicFunction", "UndocumentedPublicProperty")
package io.supabase.auth.jwt

import io.supabase.auth.decodeValue
import io.supabase.auth.getValue
import io.supabase.auth.optional
import io.supabase.auth.withKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

class JWK(
    val jwk: JsonObject
) {

    val kty: KeyType by jwk
    val keyOps: List<String> by jwk.withKey("key_ops")
    val alg: String? by jwk.optional
    val kid: String? by jwk.optional

    inline fun <reified T> getParamOrNull(key: String): T? = jwk.decodeValue(key)

    inline fun <reified T> getParam(key: String) = getParamOrNull<T>(key) ?: error("Param not found")

    /**
     * The `kty` of a JWK. A value this SDK doesn't know is decoded as [UNKNOWN].
     */
    @Serializable(with = KeyTypeSerializer::class)
    enum class KeyType(val value: String) {
        RSA("RSA"), EC("EC"), OKP("OKP"), OCT("oct"), UNKNOWN("unknown");
    }

}

internal object KeyTypeSerializer : FallbackEnumSerializer<JWK.KeyType>(
    "io.supabase.auth.jwt.JWK.KeyType",
    JWK.KeyType.entries,
    JWK.KeyType.UNKNOWN,
    JWK.KeyType::value
)
