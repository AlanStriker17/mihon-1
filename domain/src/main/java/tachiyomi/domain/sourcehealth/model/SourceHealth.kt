package tachiyomi.domain.sourcehealth.model

import kotlin.time.Instant

data class SourceHealth(
    val sourceId: Long,
    val lastSuccessAt: Instant? = null,
    val lastFailureAt: Instant? = null,
    val lastErrorMessage: String? = null,
    val consecutiveFailures: Long = 0,
    val lastCheckedAt: Instant? = null,
    val failureReason: SourceFailureReason? = null,
)
