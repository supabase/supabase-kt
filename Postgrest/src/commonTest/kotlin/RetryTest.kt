import io.supabase.SupabaseClientBuilder
import io.supabase.postgrest.Postgrest
import io.supabase.postgrest.executor.RestRequestExecutor
import io.supabase.postgrest.from
import io.supabase.testing.createMockedSupabaseClient
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class RetryTest {

    private var requestCount = 0

    private fun configureClient(maxRetries: Int = 3): SupabaseClientBuilder.() -> Unit = {
        install(Postgrest) {
            this.maxRetries = maxRetries
        }
    }

    @Test
    fun testRetryOnHttp503() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            if (requestCount < 3) {
                respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
            } else {
                respond("[]")
            }
        }
        val result = supabase.from("test").select()
        assertEquals(3, requestCount, "Should have retried until success")
    }

    @Test
    fun testRetryOnHttp520() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            if (requestCount < 2) {
                respond("Unknown Error", HttpStatusCode(520, "Unknown Error"))
            } else {
                respond("[]")
            }
        }
        val result = supabase.from("test").select()
        assertEquals(2, requestCount, "Should have retried once then succeeded")
    }

    @Test
    fun testNoRetryForPost() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
        }
        // POST (insert) should not retry - it will get a RestException from the error response
        assertFails {
            supabase.from("test").insert(buildJsonArray {
                add(buildJsonObject { put("id", 1) })
            })
        }
        assertEquals(1, requestCount, "POST should not retry")
    }

    @Test
    fun testNoRetryWhenDisabled() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
        }
        assertFails {
            supabase.from("test").select {
                noRetry()
            }
        }
        assertEquals(1, requestCount, "Should not retry when noRetry() is set")
    }

    @Test
    fun testMaxRetriesExhausted() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient(maxRetries = 2)
        ) {
            requestCount++
            respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
        }
        // All retries fail with 503 - the last response should be returned as a result
        // (the error parsing happens in asPostgrestResult, not in the retry logic)
        assertFails {
            supabase.from("test").select()
        }
        assertEquals(3, requestCount, "Should attempt 1 + 2 retries = 3 total requests")
    }

    @Test
    fun testRetryCountHeader() = runTest {
        requestCount = 0
        var lastRetryHeader: String? = null
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            lastRetryHeader = it.headers["x-retry-count"]
            if (requestCount < 3) {
                respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
            } else {
                respond("[]")
            }
        }
        supabase.from("test").select()
        assertEquals("2", lastRetryHeader, "x-retry-count should be the attempt number")
    }

    @Test
    fun testNoRetryHeaderOnFirstRequest() = runTest {
        requestCount = 0
        var firstRetryHeader: String? = "not-checked"
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            if (requestCount == 1) {
                firstRetryHeader = it.headers["x-retry-count"]
            }
            respond("[]")
        }
        supabase.from("test").select()
        assertEquals(null, firstRetryHeader, "First request should not have x-retry-count header")
    }

    @Test
    fun testZeroMaxRetriesDisablesRetry() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient(maxRetries = 0)
        ) {
            requestCount++
            respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
        }
        assertFails {
            supabase.from("test").select()
        }
        assertEquals(1, requestCount, "Should not retry when maxRetries is 0")
    }

    @Test
    fun testRetryOnNetworkError() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            if (requestCount < 2) {
                throw RuntimeException("Connection reset")
            }
            respond("[]")
        }
        val result = supabase.from("test").select()
        assertEquals(2, requestCount, "Should retry on network error")
    }

    @Test
    fun testRetryAfterSecondsIsWaitedWithoutJitter() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            if (requestCount < 2) {
                respond("Service Unavailable", HttpStatusCode.ServiceUnavailable, headersOf(HttpHeaders.RetryAfter, "5"))
            } else {
                respond("[]")
            }
        }
        val start = testScheduler.currentTime
        supabase.from("test").select()
        assertEquals(2, requestCount)
        assertEquals(5_000L, testScheduler.currentTime - start, "Retry-After: 5 should be waited exactly")
    }

    @Test
    fun testRetryAfterOverThirtySecondsStopsRetrying() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            respond("Service Unavailable", HttpStatusCode.ServiceUnavailable, headersOf(HttpHeaders.RetryAfter, "31"))
        }
        assertFails {
            supabase.from("test").select()
        }
        assertEquals(1, requestCount, "Retry-After over 30 s should end the retries")
    }

    @Test
    fun testZeroRetryAfterFallsBackToJitter() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            if (requestCount < 2) {
                respond("Service Unavailable", HttpStatusCode.ServiceUnavailable, headersOf(HttpHeaders.RetryAfter, "0"))
            } else {
                respond("[]")
            }
        }
        val start = testScheduler.currentTime
        supabase.from("test").select()
        assertEquals(2, requestCount)
        val waited = testScheduler.currentTime - start
        assertTrue(waited <= 1_000L, "A zero Retry-After should use the jittered first wait, at most 1 s, waited $waited ms")
    }

    @Test
    fun testPastRetryAfterDateFallsBackToJitter() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = configureClient()
        ) {
            requestCount++
            if (requestCount < 2) {
                respond(
                    "Service Unavailable",
                    HttpStatusCode.ServiceUnavailable,
                    headersOf(HttpHeaders.RetryAfter, "Wed, 21 Oct 2015 07:28:00 GMT")
                )
            } else {
                respond("[]")
            }
        }
        val start = testScheduler.currentTime
        supabase.from("test").select()
        assertEquals(2, requestCount)
        val waited = testScheduler.currentTime - start
        assertTrue(waited <= 1_000L, "A past Retry-After date should use the jittered first wait, at most 1 s, waited $waited ms")
    }

    @Test
    fun testBackoffIsJitteredWithinBounds() = runTest {
        requestCount = 0
        val supabase = createMockedSupabaseClient(
            configuration = {
                install(Postgrest) {
                    maxRetries = 3
                    random = Random(42)
                }
            }
        ) {
            requestCount++
            if (requestCount < 4) {
                respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
            } else {
                respond("[]")
            }
        }
        val start = testScheduler.currentTime
        supabase.from("test").select()
        assertEquals(4, requestCount)
        val waited = testScheduler.currentTime - start
        assertTrue(waited <= 7_000L, "Waits should be within 1 s, 2 s and 4 s, waited $waited ms")
    }

    private val now = Instant.parse("2015-10-21T07:27:30Z")

    @Test
    fun testParseRetryAfterDeltaSeconds() {
        assertEquals(7L, RestRequestExecutor.parseRetryAfterSeconds("7", now))
        assertEquals(0L, RestRequestExecutor.parseRetryAfterSeconds("0", now))
        assertEquals(Long.MAX_VALUE, RestRequestExecutor.parseRetryAfterSeconds("99999999999999999999", now))
    }

    @Test
    fun testParseRetryAfterHttpDate() {
        assertEquals(30L, RestRequestExecutor.parseRetryAfterSeconds("Wed, 21 Oct 2015 07:28:00 GMT", now))
        assertEquals(0L, RestRequestExecutor.parseRetryAfterSeconds("Wed, 21 Oct 2015 07:00:00 GMT", now), "A date that has passed")
    }

    @Test
    fun testParseRetryAfterUnparseable() {
        assertNull(RestRequestExecutor.parseRetryAfterSeconds("", now))
        assertNull(RestRequestExecutor.parseRetryAfterSeconds("-5", now))
        assertNull(RestRequestExecutor.parseRetryAfterSeconds("soon", now))
    }

    @Test
    fun testGetRetryDelayCases() {
        val random = Random(1)
        assertEquals(30.seconds, RestRequestExecutor.getRetryDelay(0, "30", random, now))
        assertEquals(1.seconds, RestRequestExecutor.getRetryDelay(3, "1", random, now))
        assertNull(RestRequestExecutor.getRetryDelay(0, "31", random, now))
        assertNull(RestRequestExecutor.getRetryDelay(0, "Wed, 21 Oct 2015 07:29:00 GMT", random, now), "A date 90 s away")
        val jittered = RestRequestExecutor.getRetryDelay(0, null, random, now)
        assertTrue(jittered != null && jittered <= 1.seconds, "No Retry-After should use the jittered delay")
    }

    @Test
    fun testJitteredRetryDelayStaysInBoundsAndVaries() {
        val random = Random(7)
        for (attempt in 0..5) {
            val upperMs = (1000L shl attempt).coerceAtMost(30_000L)
            val draws = List(500) { RestRequestExecutor.getJitteredRetryDelay(attempt, random).inWholeMilliseconds }
            assertTrue(draws.all { it in 0L..upperMs }, "attempt $attempt should stay within 0..$upperMs ms")
            assertTrue(draws.distinct().size > 1, "attempt $attempt should not always wait the same time")
        }
    }
}
