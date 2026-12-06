package tachiyomi.domain.sourcehealth.repository

import tachiyomi.domain.sourcehealth.model.SourceHealth

interface SourceHealthRepository {

    suspend fun get(sourceId: Long): SourceHealth?

    suspend fun upsert(record: SourceHealth)

    suspend fun delete(sourceId: Long)
}
