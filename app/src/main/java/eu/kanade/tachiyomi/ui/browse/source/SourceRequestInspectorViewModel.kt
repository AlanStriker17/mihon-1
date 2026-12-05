package eu.kanade.tachiyomi.ui.browse.source

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.tachiyomi.network.RequestLogEntry
import eu.kanade.tachiyomi.network.SourceRequestInspector
import kotlinx.coroutines.flow.StateFlow

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class SourceRequestInspectorViewModel(
    private val inspector: SourceRequestInspector,
) : ViewModel() {

    val entries: StateFlow<List<RequestLogEntry>> = inspector.entries

    fun clear() {
        inspector.clear()
    }
}