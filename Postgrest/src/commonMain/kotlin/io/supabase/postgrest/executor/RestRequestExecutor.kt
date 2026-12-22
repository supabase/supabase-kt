package io.supabase.postgrest.executor

import io.supabase.exceptions.HttpRequestException
import io.supabase.postgrest.Postgrest
import io.supabase.postgrest.PostgrestImpl
import io.supabase.postgrest.exception.PostgrestRestException
import io.supabase.postgrest.query.AcceptHeader
import io.supabase.postgrest.query.PostgrestRequestBuilder
import io.supabase.postgrest.result.PostgrestResult
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import kotlinx.coroutines.delay
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.Instant

@PublishedApi
internal data object RestRequestExecutor : RequestExecutor {

    private val RETRYABLE_METHODS = setOf(HttpMethod.Get, HttpMethod.Head)
    private const val HTTP_SERVICE_UNAVAILABLE = 503
    private const val HTTP_UNKNOWN_ERROR = 520
    private val RETRYABLE_STATUS_CODES = setOf(HTTP_SERVICE_UNAVAILABLE, HTTP_UNKNOWN_ERROR)
    private const val MAX_RETRY_DELAY_MS = 30_000L
    private const val MAX_RETRY_AFTER_SECONDS = 30L
    private const val BASE_DELAY_MS = 1000L
    private const val BACKOFF_MULTIPLIER = 2.0
    // 2^16 s is far past the 30 s cap; capping the exponent keeps the product from overflowing Long.
    private const val MAX_BACKOFF_EXPONENT = 16
    private const val RETRY_COUNT_HEADER = "x-retry-count"
    // PostgREST wording varies by version ("The result contains 0 rows", "Results contain 2 rows, ..."),
    // but the matched row count always comes right before "row"/"rows".
    private val ROW_COUNT_REGEX = Regex("""(\d+) rows?\b""")

    override suspend fun execute(
        postgrest: Postgrest,
        path: String,
        request: PostgrestRequestBuilder
    ): PostgrestResult {
        val maxRetries = postgrest.config.maxRetries
        val shouldRetry = request.retry && request.httpMethod in RETRYABLE_METHODS
        val retryCount = if (shouldRetry) maxRetries else 0

        val authenticatedSupabaseApi = (postgrest as PostgrestImpl).api
        val random = postgrest.config.random

        var lastException: Exception? = null
        for (attempt in 0..retryCount) {
            try {
                val response = authenticatedSupabaseApi.request(path) {
                    with(request) { apply() }
                    if (attempt > 0) {
                        headers.append(RETRY_COUNT_HEADER, attempt.toString())
                    }
                }
                return response.asPostgrestResult(postgrest)
            } catch (e: PostgrestRestException) {
                lastException = e
                if (attempt < retryCount && e.statusCode in RETRYABLE_STATUS_CODES) {
                    // A Retry-After over 30 s ends the retries, and this response is the outcome.
                    val retryDelay = getRetryDelay(
                        attempt,
                        e.response.headers[HttpHeaders.RetryAfter],
                        random,
                        Clock.System.now(),
                    ) ?: throw e
                    delay(retryDelay)
                } else if(e.isNoRowsForMaybeSingle(request)) {
                    return PostgrestResult("", e.response.headers, postgrest)
                } else {
                    throw e
                }
            } catch (e: HttpRequestException) {
                lastException = e
                if (attempt < retryCount) {
                    delay(getJitteredRetryDelay(attempt, random))
                } else {
                    throw e
                }
            }
        }
        throw lastException!!
    }

    /**
     * PostgREST uses `PGRST116` both when zero rows and when more than one row match a single-object request.
     * Only the zero-row case should become `null` for `maybeSingle()`; unknown `details` are treated as not zero.
     */
    private fun PostgrestRestException.isNoRowsForMaybeSingle(request: PostgrestRequestBuilder): Boolean {
        if (code != "PGRST116" || (request.acceptHeader as? AcceptHeader.Single)?.maybe != true) return false
        val text = (details as? JsonPrimitive)?.contentOrNull ?: return false
        return ROW_COUNT_REGEX.find(text)?.groupValues?.get(1)?.toIntOrNull() == 0
    }

    /**
     * The wait before the next attempt after a retryable response, or null when the response ends the retries.
     * A Retry-After from 1 to 30 seconds is used as given, and over 30 seconds ends the retries. A missing,
     * zero, past or unparseable value falls back to the jittered backoff.
     */
    internal fun getRetryDelay(attempt: Int, retryAfter: String?, random: Random, now: Instant): Duration? {
        val seconds = retryAfter?.let { parseRetryAfterSeconds(it, now) }
        return when {
            seconds == null || seconds == 0L -> getJitteredRetryDelay(attempt, random)
            seconds <= MAX_RETRY_AFTER_SECONDS -> seconds.seconds
            else -> null
        }
    }

    /** A uniformly random delay in [0, min(30 s, 1 s * 2^attempt)], so clients that failed together spread out. */
    internal fun getJitteredRetryDelay(attempt: Int, random: Random): Duration {
        val upperBoundMs = minOf(
            BASE_DELAY_MS * BACKOFF_MULTIPLIER.pow(minOf(attempt, MAX_BACKOFF_EXPONENT)).toLong(),
            MAX_RETRY_DELAY_MS,
        )
        return random.nextLong(upperBoundMs + 1).milliseconds
    }

    /**
     * Reads a Retry-After value as delta-seconds or as an HTTP-date, in whole seconds. An HTTP-date is rounded up,
     * so the retry never lands before the server's date. A date that has passed is 0.
     * Returns null when the value is neither, so the caller falls back to the jittered delay.
     */
    internal fun parseRetryAfterSeconds(value: String, now: Instant): Long? {
        val trimmed = value.trim()
        if (trimmed.isNotEmpty() && trimmed.all { it in '0'..'9' }) {
            // A number too large for Long is far over 30 s, so it still ends the retries.
            return trimmed.toLongOrNull() ?: Long.MAX_VALUE
        }
        val date = runCatching {
            DateTimeComponents.Formats.RFC_1123.parse(trimmed).toInstantUsingOffset()
        }.getOrNull() ?: return null
        return maxOf(ceil((date - now).toDouble(DurationUnit.SECONDS)).toLong(), 0L)
    }

}
