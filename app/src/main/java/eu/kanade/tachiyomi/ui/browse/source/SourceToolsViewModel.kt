package eu.kanade.tachiyomi.ui.browse.source

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.domain.source.interactor.ToggleSource
import eu.kanade.domain.source.service.SourcePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tachiyomi.domain.source.model.Source
import tachiyomi.domain.source.repository.SourceRepository

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class SourceToolsViewModel(
    private val sourceRepository: SourceRepository,
    private val sourcePreferences: SourcePreferences,
    private val toggleSource: ToggleSource,
) : ViewModel() {

    private val disabledSources = sourcePreferences.disabledSources

    val state: StateFlow<State> = combine(
        sourceRepository.getSources(),
        disabledSources.changes(),
    ) { sources, disabled ->
        State(
            isLoading = false,
            items = sources
                .sortedBy { it.name }
                .map { source ->
                    SourceToolItem(
                        source = source,
                        enabled = source.id.toString() !in disabled,
                    )
                },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), State())

    fun toggleSource(source: Source) {
        viewModelScope.launch {
            toggleSource.await(source)
        }
    }

    @Immutable
    data class State(
        val isLoading: Boolean = true,
        val items: List<SourceToolItem> = emptyList(),
    )

    @Immutable
    data class SourceToolItem(
        val source: Source,
        val enabled: Boolean,
    )
}
