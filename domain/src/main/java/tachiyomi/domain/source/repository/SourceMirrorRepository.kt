package tachiyomi.domain.source.repository

import kotlinx.coroutines.flow.Flow
import tachiyomi.domain.source.model.SourceMirrorKey

interface SourceMirrorRepository {

    suspend fun get(key: SourceMirrorKey): String?

    suspend fun set(key: SourceMirrorKey, mirrorUrl: String?)

    fun watch(key: SourceMirrorKey): Flow<String?>
}
