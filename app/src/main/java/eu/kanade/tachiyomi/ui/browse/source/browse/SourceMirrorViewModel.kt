package eu.kanade.tachiyomi.ui.browse.source.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import eu.kanade.tachiyomi.extension.ExtensionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import tachiyomi.domain.source.interactor.GetSourceMirrors
import tachiyomi.domain.source.interactor.SetSourceMirror
import tachiyomi.domain.source.model.MirrorState
import tachiyomi.domain.source.model.SourceMirrorKey
import tachiyomi.domain.source.repository.SourceMirrorRepository

@AssistedInject
class SourceMirrorViewModel(
    @Assisted private val sourceId: Long,
    private val extensionManager: ExtensionManager,
    private val getSourceMirrors: GetSourceMirrors,
    private val setSourceMirror: SetSourceMirror,
    private val sourceMirrorRepository: SourceMirrorRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<MirrorState?>(null)
    val state: StateFlow<MirrorState?> = _state

    private var extensionData: GetSourceMirrors.ExtensionMirrorData? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            extensionManager.loadedExtensionsFlow
                .map { extensionManager.getSourceMirrorInfo(sourceId) }
                .filterNotNull()
                .distinctUntilChanged()
                .collectLatest { data ->
                    extensionData = data
                    val mirrorState = getSourceMirrors.execute(sourceId, data)
                    _state.value = mirrorState
                }
        }
    }

    fun select(url: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val data = extensionData ?: return@launch
            val key = SourceMirrorKey(data.pkgName, data.sourceName, data.sourceLang)
            setSourceMirror.execute(key, url)
            val updated = extensionManager.getSourceMirrorInfo(sourceId)
            if (updated != null) {
                extensionData = updated
                _state.value = getSourceMirrors.execute(sourceId, updated)
            }
        }
    }

    fun acknowledgeStale() {
        val current = _state.value ?: return
        _state.value = current.copy(staleUrl = null)
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(sourceId: Long): SourceMirrorViewModel
    }
}
