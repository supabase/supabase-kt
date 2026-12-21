@file:Suppress("MagicNumber")
package io.supabase.auth.jwt

import dev.whyoleg.cryptography.CryptographyAlgorithmId
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.Digest
import dev.whyoleg.cryptography.algorithms.EC
import dev.whyoleg.cryptography.algorithms.ECDSA
import dev.whyoleg.cryptography.algorithms.RSA
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.algorithms.SHA384
import dev.whyoleg.cryptography.algorithms.SHA512
import dev.whyoleg.cryptography.operations.SignatureVerifier
import kotlinx.io.bytestring.ByteString
import kotlinx.serialization.json.JsonPrimitive
import kotlin.coroutines.cancellation.CancellationException

internal enum class LocalAlgorithm(
    val algorithm: JwtHeader.Algorithm,
    val kty: JWK.KeyType,
    val crv: String?,
    val signatureSize: Int?,
) {
    RS256(JwtHeader.Algorithm.RS256, JWK.KeyType.RSA, null, null),
    ES256(JwtHeader.Algorithm.ES256, JWK.KeyType.EC, "P-256", 64),
    ES384(JwtHeader.Algorithm.ES384, JWK.KeyType.EC, "P-384", 96),
    ES512(JwtHeader.Algorithm.ES512, JWK.KeyType.EC, "P-521", 132);

    companion object {

        fun fromHeader(algorithm: JwtHeader.Algorithm): LocalAlgorithm? = entries.find { it.algorithm == algorithm }

        /**
         * Binds the verification algorithm from the [jwk], never from the token header.
         * Returns null if the key cannot be bound to an algorithm this SDK verifies locally.
         */
        fun boundFrom(jwk: JWK): LocalAlgorithm? {
            if (BINDING_MEMBERS.any { jwk.jwk[it] != null && jwk.stringMember(it) == null }) return null
            val kty = jwk.stringMember("kty")
            val crv = jwk.stringMember("crv")
            val alg = jwk.stringMember("alg")
            val inferred = entries.find { it.kty.value == kty && (it.crv == null || it.crv == crv) } ?: return null
            return inferred.takeIf { alg == null || alg == it.algorithm.name }
        }

        private val BINDING_MEMBERS = listOf("kty", "crv", "alg")

        private fun JWK.stringMember(key: String): String? =
            (jwk[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    }

}

/**
 * Checks [signature] over [data] with this key, or returns null if the runtime cannot import the key.
 */
internal suspend fun JWK.verifySignature(algorithm: LocalAlgorithm, data: ByteArray, signature: ByteArray): Boolean? {
    val verifier = try {
        signatureVerifier(algorithm)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
        return null
    }
    if (algorithm.signatureSize != null && signature.size != algorithm.signatureSize) return false
    return verifier.tryVerifySignature(data, signature)
}

private suspend fun JWK.signatureVerifier(algorithm: LocalAlgorithm): SignatureVerifier = when (algorithm) {
    LocalAlgorithm.RS256 -> CryptographyProvider.Default
        .get(RSA.PKCS1)
        .publicKeyDecoder(SHA256)
        .decodeFromByteString(RSA.PublicKey.Format.DER, ByteString(rsaJwkToDer(this)))
        .signatureVerifier()
    LocalAlgorithm.ES256 -> ecdsaVerifier(EC.Curve.P256, P256_OID, SHA256)
    LocalAlgorithm.ES384 -> ecdsaVerifier(EC.Curve.P384, P384_OID, SHA384)
    LocalAlgorithm.ES512 -> ecdsaVerifier(EC.Curve.P521, P521_OID, SHA512)
}

private suspend fun JWK.ecdsaVerifier(
    curve: EC.Curve,
    curveOid: ByteArray,
    digest: CryptographyAlgorithmId<Digest>
): SignatureVerifier = CryptographyProvider.Default
    .get(ECDSA)
    .publicKeyDecoder(curve)
    .decodeFromByteString(EC.PublicKey.Format.DER, ByteString(ecJwkToDer(this, curveOid)))
    .signatureVerifier(digest, ECDSA.SignatureFormat.RAW)
