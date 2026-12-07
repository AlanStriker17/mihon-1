package tachiyomi.domain.source.interactor

import dev.zacsweers.metro.Inject
import tachiyomi.domain.source.model.MirrorOption
import tachiyomi.domain.source.model.MirrorState
import tachiyomi.domain.source.model.SourceMirrorKey
import tachiyomi.domain.source.repository.SourceMirrorRepository

@Inject
class GetSourceMirrors(
    private val sourceMirrorRepository: SourceMirrorRepository,
) {

    data class ExtensionMirrorData(
        val pkgName: String,
        val sourceName: String,
        val sourceLang: String,
        val mirrorUrls: List<String>,
    )

    suspend fun execute(
        sourceId: Long,
        extensionData: ExtensionMirrorData,
    ): MirrorState {
        val key = SourceMirrorKey(
            extensionData.pkgName,
            extensionData.sourceName,
            extensionData.sourceLang,
        )
        val persistedUrl = sourceMirrorRepository.get(key)

        val mirrors = mutableListOf<MirrorOption>()
        mirrors.add(
            MirrorOption(
                url = null,
                label = "Primary (default)",
                isStale = false,
            ),
        )
        for (url in extensionData.mirrorUrls) {
            mirrors.add(
                MirrorOption(
                    url = url,
                    label = url,
                    isStale = false,
                ),
            )
        }

        val staleUrl = if (persistedUrl != null && persistedUrl !in extensionData.mirrorUrls) {
            persistedUrl
        } else {
            null
        }

        return MirrorState(
            mirrors = mirrors,
            selectedUrl = persistedUrl,
            staleUrl = staleUrl,
        )
    }
}
