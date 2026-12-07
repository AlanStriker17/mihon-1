package mihon.feature.activity

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.icerock.moko.resources.StringResource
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import tachiyomi.core.common.util.lang.SubscriberGate
import tachiyomi.domain.source.service.SourceManager
import tachiyomi.domain.updates.model.UpdateErrorBucket
import tachiyomi.domain.updates.model.UpdateErrorCategory
import tachiyomi.domain.updates.model.UpdateErrorWithManga
import tachiyomi.domain.updates.model.toLegacyBucket
import tachiyomi.domain.updates.repository.UpdateErrorsRepository
import tachiyomi.i18n.MR
import kotlin.time.Duration.Companion.seconds

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class UpdateErrorsViewModel(
    private val repository: UpdateErrorsRepository,
    private val sourceManager: SourceManager,
) : ViewModel() {

    private val subscriberGate = SubscriberGate()

    private val filter = MutableStateFlow(ErrorFilter.ALL)

    val showClearAllDialog: MutableStateFlow<Boolean> = MutableStateFlow(false)

    private val rows = filter
        .flatMapLatest { repository.subscribeAll(LIMIT) }
        .map { list -> list.map { it.toRow() } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope + subscriberGate, SharingStarted.Eagerly, null)

    private val count = repository
        .subscribeCount()
        .stateIn(viewModelScope + subscriberGate, SharingStarted.Eagerly, 0L)

    val state: StateFlow<State> = combine(
        rows,
        count,
        filter,
    ) { items, total, currentFilter ->
        State(
            isLoading = items == null,
            count = total,
            filter = currentFilter,
            rows = items.orEmpty().filter { currentFilter.matches(it.error.errorBucket ?: it.error.category.toLegacyBucket()) },
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope + subscriberGate, subscriberGate.whileSubscribed(5.seconds), State())

    fun setFilter(value: ErrorFilter) {
        filter.update { value }
    }

    fun showClearAllDialog() {
        showClearAllDialog.value = true
    }

    fun dismissClearAllDialog() {
        showClearAllDialog.value = false
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clear()
            showClearAllDialog.value = false
        }
    }

    fun clearMangaErrors(mangaId: Long) {
        viewModelScope.launch {
            repository.deleteByMangaId(mangaId)
        }
    }

    private suspend fun UpdateErrorWithManga.toRow(): Row {
        return Row(
            error = this,
            sourceName = sourceManager.getOrStub(sourceId).name,
        )
    }

    @Immutable
    data class Row(
        val error: UpdateErrorWithManga,
        val sourceName: String,
    )

    @Immutable
    data class State(
        val isLoading: Boolean = true,
        val count: Long = 0,
        val filter: ErrorFilter = ErrorFilter.ALL,
        val rows: List<Row> = listOf(),
    )

    enum class ErrorFilter(val titleRes: StringResource) {
        ALL(MR.strings.update_errors_filter_all),
        CLOUDFLARE(MR.strings.update_errors_filter_cloudflare),
        SOURCE(MR.strings.update_errors_filter_source),
        NETWORK(MR.strings.update_errors_filter_network),
        OTHER(MR.strings.update_errors_filter_other),
        ;

        fun matches(bucket: UpdateErrorBucket): Boolean = when (this) {
            ALL -> true
            CLOUDFLARE -> bucket == UpdateErrorBucket.CLOUDFLARE_VERIFICATION_REQUIRED || bucket == UpdateErrorBucket.CLOUDFLARE_VERIFICATION_FAILED
            SOURCE -> bucket == UpdateErrorBucket.SOURCE_UNAVAILABLE || bucket == UpdateErrorBucket.HTTP_CLIENT_ERROR || bucket == UpdateErrorBucket.HTTP_SERVER_ERROR || bucket == UpdateErrorBucket.RATE_LIMITED || bucket == UpdateErrorBucket.PARSE_ERROR
            NETWORK -> bucket == UpdateErrorBucket.NETWORK_ERROR
            OTHER -> bucket == UpdateErrorBucket.EMPTY_RESULT || bucket == UpdateErrorBucket.UNKNOWN
        }
    }

    private companion object {
        const val LIMIT = 200L
    }
}
