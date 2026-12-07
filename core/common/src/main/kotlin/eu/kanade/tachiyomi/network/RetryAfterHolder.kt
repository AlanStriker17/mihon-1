package eu.kanade.tachiyomi.network

import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.time.toKotlinDuration
import okhttp3.Response

/**
 * In-memory, per-host [Retry-After] advisory store. Captured only from HTTP 429 and 503
 * responses. Not persisted across app restarts. No background timers, no app wake.
 */
class RetryAfterHolder {

    private val retryTimes = ConcurrentHashMap<String, Instant>()

    /**
     * Captures the retry-after value from [response] if it is a 429 or 503 with a safely
     * parseable future [Retry-After] header. Stores the earliest applicable retry time per host.
     */
    fun capture(host: String, response: Response) {
        val code = response.code
        if (code != 429 && code != 503) return

        val header = response.header("Retry-After") ?: return
        if (header.isBlank()) return

        val retryInstant = parseSeconds(header) ?: parseHttpDate(header) ?: return
        if (!(retryInstant > Clock.System.now())) return

        retryTimes.merge(host, retryInstant) { existing, new ->
            if (new < existing) new else existing
        }
    }

    /**
     * Returns the stored future retry instant for [host], or null if none is active.
     */
    fun retryAfter(host: String): Instant? =
        retryTimes[host]?.takeIf { it > Clock.System.now() }

    private fun parseSeconds(value: String): Instant? =
        value.toIntOrNull()?.let { Clock.System.now() + it.seconds }

    private fun parseHttpDate(value: String): Instant? {
        return runCatching {
            val now = java.time.Instant.now()
            val future = java.time.Instant.from(
                java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                    .withLocale(Locale.ENGLISH)
                    .parse(value),
            )

            if (future.isAfter(now)) {
                Clock.System.now() + java.time.Duration.between(now, future).toKotlinDuration()
            } else {
                null
            }
        }.getOrNull()
    }
}