import io.supabase.auth.jwt.JWK
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class JWKTest {

    @Test
    fun testJwkAcceptsAnyKeyType() {
        listOf(
            "RSA" to JWK.KeyType.RSA,
            "EC" to JWK.KeyType.EC,
            "OKP" to JWK.KeyType.OKP,
            "oct" to JWK.KeyType.OCT,
            "made-up" to JWK.KeyType("made-up"),
        ).forEach { (kty, expected) ->
            val jwk = JWK(Json.decodeFromString<JsonObject>("""{"kty": "$kty", "kid": "key"}"""))
            assertEquals(expected, jwk.kty)
        }
    }

}
