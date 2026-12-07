package eu.kanade.tachiyomi.network.interceptor

import eu.kanade.tachiyomi.network.RetryAfterHolder
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Observes responses to capture [Retry-After] from HTTP 429 and 503 responses into
 * [RetryAfterHolder]. Does not consume, close, or modify the response body.
 */
class RetryAfterInterceptor(private val retryAfterHolder: RetryAfterHolder) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        retryAfterHolder.capture(response.request.url.host, response)
        return response
    }
}
