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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import tachiyomi.domain.sourcehealth.model.SourceHealth
import tachiyomi.domain.sourcehealth.repository.SourceHealthRepository

@AssistedInject
class SourceHealthViewModel(
    @Assisted private val sourceId: Long,
    private val sourceHealthRepository: SourceHealthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<State>(State.Loading)
    val state: StateFlow<State> = _state

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val health = sourceHealthRepository.get(sourceId)
                _state.value = State.Success(health)
            } catch (_: Exception) {
                _state.value = State.Error
            }
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(sourceId: Long): SourceHealthViewModel
    }

    sealed interface State {
        object Loading : State
        data class Success(val health: SourceHealth?) : State
        object Error : State
    }
}
