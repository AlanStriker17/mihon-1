package tachiyomi.domain.source.interactor

import dev.zacsweers.metro.Inject
import tachiyomi.domain.source.model.SourceMirrorKey
import tachiyomi.domain.source.repository.SourceMirrorRepository

@Inject
class SetSourceMirror(
    private val sourceMirrorRepository: SourceMirrorRepository,
) {

    suspend fun execute(key: SourceMirrorKey, mirrorUrl: String?) {
        sourceMirrorRepository.set(key, mirrorUrl)
    }
}
