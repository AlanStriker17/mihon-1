package tachiyomi.domain.source.interactor

import tachiyomi.domain.source.model.SourceMirrorKey
import tachiyomi.domain.source.repository.SourceMirrorRepository

class SetSourceMirror(
    private val sourceMirrorRepository: SourceMirrorRepository,
) {

    suspend fun execute(key: SourceMirrorKey, mirrorUrl: String?) {
        sourceMirrorRepository.set(key, mirrorUrl)
    }
}
