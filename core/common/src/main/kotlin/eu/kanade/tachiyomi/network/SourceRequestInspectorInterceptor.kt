package eu.kanade.tachiyomi.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Records a single line per request when the inspector is enabled.
 * Only metadata is captured: method, URL, status, duration and size.
 */
class SourceRequestInspectorInterceptor(
    private val inspector: SourceRequestInspector,
    private val preferences: NetworkPreferences,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!preferences.sourceRequestInspector.get()) {
            return chain.proceed(chain.request())
        }

        val request = chain.request()
        val start = System.currentTimeMillis()
        return try {
            val response = chain.proceed(request)
            inspector.add(
                RequestLogEntry(
                    time = start,
                    source = request.url.host,
                    method = request.method,
                    url = request.url.toString(),
                    status = response.code,
                    durationMs = System.currentTimeMillis() - start,
                    responseSize = response.body?.contentLength()?.takeIf { it >= 0 },
                    error = null,
                ),
            )
            response
        } catch (e: Exception) {
            inspector.add(
                RequestLogEntry(
                    time = start,
                    source = request.url.host,
                    method = request.method,
                    url = request.url.toString(),
                    status = null,
                    durationMs = System.currentTimeMillis() - start,
                    responseSize = null,
                    error = e.message,
                ),
            )
            throw e
        }
    }
}