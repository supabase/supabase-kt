import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.supabase.SupabaseClient
import io.supabase.auth.Auth
import io.supabase.auth.auth
import io.supabase.auth.exception.InvalidJwtException
import io.supabase.auth.jwt.JWTUtils
import io.supabase.auth.jwt.JwkCache
import io.supabase.auth.jwt.JwkCacheEntry
import io.supabase.auth.jwt.JwtHeader
import io.supabase.auth.jwt.SharedJwkCache
import io.supabase.auth.minimalConfig
import io.supabase.testing.createMockedSupabaseClient
import io.supabase.testing.pathAfterVersion
import io.supabase.testing.respondJson
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.random.Random
import kotlin.time.Instant

class GetClaimsTest {

    private var userRequested = false

    private fun mockedClient(jwks: String = JWKS): SupabaseClient = createMockedSupabaseClient(
        configuration = {
            install(Auth) {
                minimalConfig()
                jwkCache = object : JwkCache {
                    private var entry: JwkCacheEntry? = null
                    override suspend fun get() = entry
                    override suspend fun set(entry: JwkCacheEntry) {
                        this.entry = entry
                    }
                }
            }
        }
    ) {
        when (it.url.pathAfterVersion()) {
            "/.well-known/jwks.json" -> respondJson(jwks)
            "/user" -> {
                userRequested = true
                respondJson("""{"id": "id", "aud": "aud"}""")
            }
            else -> respond("", HttpStatusCode.NotFound)
        }
    }

    private suspend fun getClaims(jwt: String, jwks: String = JWKS) = mockedClient(jwks).auth.getClaims(jwt) {
        allowExpired = true
    }

    @Test
    fun testES384VerifiesLocally() = runTest {
        val claims = getClaims(ES384_JWT)
        assertEquals("1234567890", claims.claims.sub)
        assertEquals(JwtHeader.Algorithm.ES384, claims.header.alg)
        assertFalse(userRequested)
    }

    @Test
    fun testES512VerifiesLocally() = runTest {
        val claims = getClaims(ES512_JWT)
        assertEquals("1234567890", claims.claims.sub)
        assertEquals(JwtHeader.Algorithm.ES512, claims.header.alg)
        assertFalse(userRequested)
    }

    @Test
    fun testES384WrongSignatureIsRejected() = runTest {
        assertFailsWith<InvalidJwtException> { getClaims(ES384_JWT.withSignatureOf(ES384_OTHER_SIGNATURE)) }
        assertFalse(userRequested)
    }

    @Test
    fun testES512TruncatedSignatureIsRejected() = runTest {
        assertFailsWith<InvalidJwtException> { getClaims(ES512_JWT.withSignatureOf(ES384_OTHER_SIGNATURE)) }
        assertFalse(userRequested)
    }

    @Test
    fun testHeaderAlgNotMatchingKeyCurveIsRejected() = runTest {
        val jwt = token("""{"alg":"ES384","kid":"es512-key"}""")
        assertFailsWith<InvalidJwtException> { getClaims(jwt) }
        assertFalse(userRequested)
    }

    @Test
    fun testKeyAlgNotMatchingKeyCurveTakesTheFallback() = runTest {
        val jwks = """{"keys": [${ecKey("es384-key", "P-521", ES512_X, ES512_Y, alg = "ES384")}]}"""
        getClaims(ES384_JWT, jwks)
        assertTrue(userRequested)
    }

    @Test
    fun testUnknownKeyTypeTakesTheFallback() = runTest {
        val jwks = """{"keys": [{"kty": "OKP", "crv": "Ed25519", "kid": "es384-key", "x": "11qYAYKxCrfVS_7TyWQHOg7hcvPapiMlrwIaaPcHURo"}]}"""
        getClaims(ES384_JWT, jwks)
        assertTrue(userRequested)
    }

    @Test
    fun testKeyWithNonStringMembersTakesTheFallback() = runTest {
        listOf(
            """{"kty": 2, "kid": "es384-key", "crv": "P-384", "x": "$ES384_X", "y": "$ES384_Y"}""",
            """{"kty": "EC", "kid": "es384-key", "crv": {"name": "P-384"}, "x": "$ES384_X", "y": "$ES384_Y"}""",
            """{"kty": "EC", "kid": "es384-key", "crv": "P-384", "alg": ["ES384"], "x": "$ES384_X", "y": "$ES384_Y"}""",
        ).forEach { key ->
            userRequested = false
            getClaims(ES384_JWT, """{"keys": [$key]}""")
            assertTrue(userRequested, "$key should take the fallback")
        }
    }

    @Test
    fun testRsaKeyWithNonStringCurveTakesTheFallback() = runTest {
        val jwks = """{"keys": [{"kty": "RSA", "kid": "rsa-key", "crv": 2048, "n": "AQAB", "e": "AQAB"}]}"""
        getClaims(token("""{"alg":"RS256","kid":"rsa-key"}"""), jwks)
        assertTrue(userRequested)
    }

    @Test
    fun testHeaderAlgsTheSdkCannotVerifyTakeTheFallback() = runTest {
        listOf("EdDSA", "Ed25519", "PS256", "RS512", "none", "made-up").forEach { alg ->
            userRequested = false
            val claims = getClaims(token("""{"alg":"$alg","kid":"es384-key"}"""))
            assertEquals(JwtHeader.Algorithm.UNKNOWN, claims.header.alg)
            assertTrue(userRequested, "$alg should take the fallback")
        }
    }

    @Test
    fun testExtraHeaderMemberIsIgnored() = runTest {
        val claims = getClaims(token("""{"alg":"EdDSA","kid":"es384-key","x5t":"thumbprint","typ":"JWT"}"""))
        assertEquals("JWT", claims.header.typ)
        assertTrue(userRequested)
    }

    @Test
    fun testSharedJwkCacheIsNotSharedAcrossProjects() = runTest {
        val projectA = "https://${Random.nextLong().toULong()}.supabase.co"
        val projectB = "https://${Random.nextLong().toULong()}.supabase.co"
        val jwksRequests = mutableListOf<String>()
        fun client(url: String, jwks: String) = createMockedSupabaseClient(
            supabaseUrl = url,
            configuration = { install(Auth) { minimalConfig() } }
        ) {
            when (it.url.pathAfterVersion()) {
                "/.well-known/jwks.json" -> {
                    jwksRequests += it.url.host
                    respondJson(jwks)
                }
                "/user" -> {
                    userRequested = true
                    respondJson("""{"id": "id", "aud": "aud"}""")
                }
                else -> respond("", HttpStatusCode.NotFound)
            }
        }

        client(projectA, JWKS).auth.getClaims(ES384_JWT) { allowExpired = true }
        assertFalse(userRequested)

        client(projectB, """{"keys": []}""").auth.getClaims(ES384_JWT) { allowExpired = true }
        assertTrue(userRequested, "A token must not verify against the keys of another project")
        assertEquals(listOf(projectA, projectB).map { it.removePrefix("https://") }, jwksRequests)
    }

    @Test
    fun testSharedJwkCacheKeepsEntriesPerUrl() = runTest {
        val entryA = JwkCacheEntry(emptyList(), Instant.fromEpochSeconds(1))
        val entryB = JwkCacheEntry(emptyList(), Instant.fromEpochSeconds(2))
        val urlA = "https://${Random.nextLong().toULong()}.supabase.co/auth/v1/.well-known/jwks.json"
        val urlB = "https://${Random.nextLong().toULong()}.supabase.co/auth/v1/.well-known/jwks.json"
        SharedJwkCache.set(urlA, entryA)
        SharedJwkCache.set(urlB, entryB)
        assertEquals(entryA, SharedJwkCache.get(urlA))
        assertEquals(entryB, SharedJwkCache.get(urlB))
    }

    private fun token(header: String) =
        "${JWTUtils.encodeToBase64Url(header)}.${ES384_JWT.split(".")[1]}.$ES384_OTHER_SIGNATURE"

    private fun String.withSignatureOf(signature: String) = substringBeforeLast(".") + ".$signature"

    private companion object {

        const val ES384_X = "Mq7bxTtioAO98diu2CoCHhPEWBSjIsluOU9CUFWIhDA32SZeGgHkX-FRQjof2CmG"
        const val ES384_Y = "TS8oJxXNe5a92czIBIx1lSvgpB0ntoiQEoW-UT47rK07ON344HffnS3xssLPUwqO"
        const val ES384_JWT = "eyJhbGciOiJFUzM4NCIsInR5cCI6IkpXVCIsImtpZCI6ImVzMzg0LWtleSJ9." +
            "eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ." +
            "twTrSfsr0VAyARI2G8-OXeGnHgfu5bhX9aj1d13Fqeycim9Qweemtk9V_8_YNYylqj9oKAckCJuVH3xELxUN_6siGw4nEoazGVmg1eHQXMsDQhKA4eI3hw01vp34hCpm"
        const val ES384_OTHER_SIGNATURE =
            "twTrSfsr0VAyARI2G8-OXeGnHgfu5bhX9aj1d13Fqeycim9Qweemtk9V_8_YNYylqj9oKAckCJuVH3xELxUN_6siGw4nEoazGVmg1eHQXMsDQhKA4eI3hw01vp34hCpn"

        const val ES512_X = "ABUFXNkmW_b2ZfkdMkYOdEuql_gHV1HFqkHY-pBeiMRaiodWR-Pz-_6igJvBsahHbEKbxSKB_SQtNWmSYVES0IHH"
        const val ES512_Y = "AHV-u9ISOBCwaDcqZtqFOOd_QnEcfXgsqWRQbysyAmITWSOsYrh41Li8E3NxPJSw5hK_9P117s5X5OZY26ym8Tms"
        const val ES512_JWT = "eyJhbGciOiJFUzUxMiIsInR5cCI6IkpXVCIsImtpZCI6ImVzNTEyLWtleSJ9." +
            "eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ." +
            "AIGMCffaiFG8w49k1OdOEEMJu-7AxWogDNVkptmD9JTOFLJzwkpUnkfMKkSveVsbROVABEU2JTx_amcBXUhsAL01ATYLjZiZTQHc6ZeQy5oDxfPWlDWe3wJEkt1RQ6qgKiY5KuQhmfItkY9jCiBDDTaQXxw6cuvvPbm3Btg-_rTW5-Yn"

        fun ecKey(kid: String, crv: String, x: String, y: String, alg: String? = null) = """
            {"kty": "EC", "kid": "$kid", "crv": "$crv", "x": "$x", "y": "$y"${alg?.let { ", \"alg\": \"$it\"" } ?: ""}, "key_ops": ["verify"]}
        """.trimIndent()

        val JWKS = """
            {"keys": [
                ${ecKey("es384-key", "P-384", ES384_X, ES384_Y, alg = "ES384")},
                ${ecKey("es512-key", "P-521", ES512_X, ES512_Y)}
            ]}
        """.trimIndent()

    }

}
