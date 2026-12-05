package eu.kanade.tachiyomi.network

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Opt-in, local-only log of the most recent source HTTP requests.
 * Bodies, headers, cookies and credentials are never recorded.
 */
@Inject
@SingleIn(AppScope::class)
class SourceRequestInspector {

    private val _entries = MutableStateFlow<List<RequestLogEntry>>(emptyList())
    val entries: StateFlow<List<RequestLogEntry>> = _entries

    fun add(entry: RequestLogEntry) {
        _entries.update { (it + entry).takeLast(MAX_ENTRIES) }
    }

    fun clear() {
        _entries.value = emptyList()
    }

    companion object {
        const val MAX_ENTRIES = 200
    }
}

data class RequestLogEntry(
    val time: Long,
    val source: String,
    val method: String,
    val url: String,
    val status: Int?,
    val durationMs: Long,
    val responseSize: Long?,
    val error: String?,
)