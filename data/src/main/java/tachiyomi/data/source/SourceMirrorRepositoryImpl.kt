package tachiyomi.data.source

import app.cash.sqldelight.db.QueryResult
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tachiyomi.data.Database
import tachiyomi.data.SourceMirror as DataSourceMirror
import tachiyomi.domain.source.model.SourceMirrorKey
import tachiyomi.domain.source.repository.SourceMirrorRepository

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class SourceMirrorRepositoryImpl(
    private val database: Database,
) : SourceMirrorRepository {

    override suspend fun get(key: SourceMirrorKey): String? {
        val result = database.source_mirrorQueries.getByKey(
            pkgName = key.pkgName,
            sourceName = key.sourceName,
            sourceLang = key.sourceLang,
        ).executeAsOneOrNullQueryResult()
        return when (result) {
            is QueryResult.Value<*> -> (result.value as? DataSourceMirror)?.mirror_url
            is QueryResult.AsyncValue<*> -> result.deferred.await()?.let { (it as? DataSourceMirror)?.mirror_url }
            QueryResult.Empty -> null
        }
    }

    override suspend fun set(key: SourceMirrorKey, mirrorUrl: String?) {
        if (mirrorUrl == null) {
            database.source_mirrorQueries.deleteByKey(
                pkgName = key.pkgName,
                sourceName = key.sourceName,
                sourceLang = key.sourceLang,
            )
        } else {
            database.source_mirrorQueries.upsert(
                pkgName = key.pkgName,
                sourceName = key.sourceName,
                sourceLang = key.sourceLang,
                mirrorUrl = mirrorUrl,
            )
        }
    }

    override fun watch(key: SourceMirrorKey): Flow<String?> = flow {
        emit(
            database.source_mirrorQueries.getByKey(
                pkgName = key.pkgName,
                sourceName = key.sourceName,
                sourceLang = key.sourceLang,
            ).executeAsOneOrNull()?.mirror_url,
        )
    }
}