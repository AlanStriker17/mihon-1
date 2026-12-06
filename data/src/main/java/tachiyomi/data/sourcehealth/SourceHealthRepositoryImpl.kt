package tachiyomi.data.sourcehealth

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Instant
import tachiyomi.data.Database
import tachiyomi.data.SourceHealth as DataSourceHealth
import tachiyomi.domain.sourcehealth.model.SourceFailureReason
import tachiyomi.domain.sourcehealth.model.SourceHealth as DomainSourceHealth
import tachiyomi.domain.sourcehealth.repository.SourceHealthRepository

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class SourceHealthRepositoryImpl(
    private val database: Database,
) : SourceHealthRepository {

    override suspend fun get(sourceId: Long): DomainSourceHealth? {
        return database.source_healthQueries.getBySourceId(sourceId).executeAsOneOrNull()?.let { record ->
            DomainSourceHealth(
                sourceId = record.source_id,
                lastSuccessAt = record.last_success_at,
                lastFailureAt = record.last_failure_at,
                lastErrorMessage = record.last_error_message,
                consecutiveFailures = record.consecutive_failures,
                lastCheckedAt = record.last_checked_at,
                failureReason = record.failure_reason?.let(SourceFailureReason::fromCode),
            )
        }
    }

    override suspend fun upsert(record: DomainSourceHealth) {
        database.source_healthQueries.upsert(
            sourceId = record.sourceId,
            lastSuccessAt = record.lastSuccessAt,
            lastFailureAt = record.lastFailureAt,
            lastErrorMessage = record.lastErrorMessage,
            consecutiveFailures = record.consecutiveFailures,
            lastCheckedAt = record.lastCheckedAt,
            failureReason = record.failureReason?.code,
        )
    }

    override suspend fun delete(sourceId: Long) {
        database.source_healthQueries.deleteBySourceId(sourceId)
    }

    override suspend fun recordSuccess(sourceId: Long, checkedAt: Instant) {
        database.transaction {
            val existing = database.source_healthQueries.getBySourceId(sourceId).executeAsOneOrNull()
            database.source_healthQueries.upsert(
                sourceId = sourceId,
                lastSuccessAt = checkedAt,
                lastFailureAt = existing?.last_failure_at,
                lastErrorMessage = null,
                failureReason = null,
                consecutiveFailures = 0,
                lastCheckedAt = checkedAt,
            )
        }
    }

    override suspend fun recordFailure(sourceId: Long, checkedAt: Instant, errorMessage: String?, failureReason: SourceFailureReason?) {
        database.transaction {
            val existing = database.source_healthQueries.getBySourceId(sourceId).executeAsOneOrNull()
            database.source_healthQueries.upsert(
                sourceId = sourceId,
                lastSuccessAt = existing?.last_success_at,
                lastFailureAt = checkedAt,
                lastErrorMessage = errorMessage,
                failureReason = failureReason?.code,
                consecutiveFailures = (existing?.consecutive_failures ?: 0) + 1,
                lastCheckedAt = checkedAt,
            )
        }
    }
}
