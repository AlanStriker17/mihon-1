package tachiyomi.domain.sourcehealth.repository

import kotlin.time.Instant
import tachiyomi.domain.sourcehealth.model.SourceFailureReason
import tachiyomi.domain.sourcehealth.model.SourceHealth

interface SourceHealthRepository {

    suspend fun get(sourceId: Long): SourceHealth?

    suspend fun upsert(record: SourceHealth)

    suspend fun delete(sourceId: Long)

    suspend fun recordSuccess(sourceId: Long, checkedAt: Instant)

    suspend fun recordFailure(sourceId: Long, checkedAt: Instant, errorMessage: String?, failureReason: SourceFailureReason?)
}
