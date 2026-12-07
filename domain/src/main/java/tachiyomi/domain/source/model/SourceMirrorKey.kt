package tachiyomi.domain.source.model

data class SourceMirrorKey(
    val pkgName: String,
    val sourceName: String,
    val sourceLang: String,
)
