package mihon.feature.updatedchapters

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.plus
import tachiyomi.core.common.util.lang.SubscriberGate
import tachiyomi.domain.source.service.SourceManager
import tachiyomi.domain.updates.interactor.GetUpdates
import tachiyomi.domain.updates.model.UpdatesWithRelations
import kotlinx.datetime.Clock
import kotlinx.datetime.Duration.Companion.seconds
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class UpdatedChaptersViewModel(
    private val getUpdates: GetUpdates,
    private val sourceManager: SourceManager,
) : ViewModel() {

    private val subscriberGate = SubscriberGate()

    private val unreadOnly = MutableStateFlow(false)

    private val rows = unreadOnly
        .distinctUntilChanged()
        .flatMapLatest { onlyUnread ->
            getUpdates.subscribe(
                instant = Clock.System.now().minus(3, DateTimeUnit.MONTH, TimeZone.currentSystemDefault()),
                unread = if (onlyUnread) true else null,
                started = null,
                bookmarked = null,
                hideExcludedScanlators = false,
                includedCategories = emptyList(),
                excludedCategories = emptyList(),
            )
        }
        .map { updates -> updates.toRows() }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope + subscriberGate, SharingStarted.Eagerly, null)

    val state: StateFlow<State> = combine(
        rows,
        unreadOnly,
    ) { items, onlyUnread ->
        State(
            isLoading = items == null,
            unreadOnly = onlyUnread,
            rows = items.orEmpty(),
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope + subscriberGate, subscriberGate.whileSubscribed(5.seconds), State())

    fun setUnreadOnly(value: Boolean) {
        unreadOnly.update { value }
    }

    private suspend fun List<UpdatesWithRelations>.toRows(): List<Row> {
        val sourceNames = HashMap<Long, String>()
        return map { update ->
            val sourceName = sourceNames.getOrPut(update.sourceId) {
                sourceManager.getOrStub(update.sourceId).name
            }
            Row(update = update, sourceName = sourceName)
        }
    }

    @Immutable
    data class Row(
        val update: UpdatesWithRelations,
        val sourceName: String,
    )

    @Immutable
    data class State(
        val isLoading: Boolean = true,
        val unreadOnly: Boolean = false,
        val rows: List<Row> = listOf(),
    )
}