@file:Suppress("UndocumentedPublicClass", "UndocumentedPublicFunction", "UndocumentedPublicProperty")
package io.supabase.auth.jwt

import io.supabase.auth.decodeValue
import io.supabase.auth.getValue
import io.supabase.auth.optional
import io.supabase.auth.withKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlin.jvm.JvmInline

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
     * The `kty` of a JWK. Any value is accepted, including key types this SDK cannot use.
     */
    @Serializable
    @JvmInline
    value class KeyType(val value: String) {

        override fun toString(): String = value

        companion object {
            val RSA = KeyType("RSA")
            val EC = KeyType("EC")
            val OKP = KeyType("OKP")
            val OCT = KeyType("oct")
        }

    }

}