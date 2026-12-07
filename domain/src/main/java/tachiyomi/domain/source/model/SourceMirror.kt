package tachiyomi.domain.source.model

data class MirrorOption(
    val url: String?,
    val label: String,
    val isStale: Boolean,
)

data class MirrorState(
    val mirrors: List<MirrorOption>,
    val selectedUrl: String?,
    val staleUrl: String?,
)

sealed interface ValidationResult {
    object Valid : ValidationResult
    data class Stale(val requestedUrl: String) : ValidationResult
}
