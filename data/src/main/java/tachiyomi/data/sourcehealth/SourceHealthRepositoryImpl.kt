package tachiyomi.data.sourcehealth

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import tachiyomi.data.Database
import tachiyomi.data.SourceHealth as DataSourceHealth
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
        )
    }

    override suspend fun delete(sourceId: Long) {
        database.source_healthQueries.deleteBySourceId(sourceId)
    }
}
