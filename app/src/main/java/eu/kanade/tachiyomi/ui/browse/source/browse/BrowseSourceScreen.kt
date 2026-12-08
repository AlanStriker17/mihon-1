package eu.kanade.tachiyomi.ui.browse.source.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation3.runtime.result.ResultEffect
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.browse.BrowseSourceContent
import eu.kanade.presentation.browse.MissingSourceScreen
import eu.kanade.presentation.browse.components.BrowseSourceToolbar
import eu.kanade.presentation.browse.components.RemoveMangaDialog
import eu.kanade.presentation.browse.components.SourceMirrorDialog
import eu.kanade.presentation.category.components.ChangeCategoryDialog
import eu.kanade.presentation.manga.DuplicateMangaDialog
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.ui.browse.source.browse.BrowseSourceViewModel.Listing
import eu.kanade.tachiyomi.ui.browse.source.browse.SourceMirrorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import mihon.core.navigation.CategoryRoute
import mihon.core.navigation.LocalAssistUrl
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.SourceHealthRoute
import mihon.core.navigation.SourcePreferencesRoute
import mihon.core.navigation.WebViewRoute
import mihon.feature.migration.dialog.MigrateMangaDialog
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.rounded.Verified
import mihon.icons.materialsymbols.roundedfilled.Favorite
import mihon.presentation.core.util.collectAsLazyPagingItems
import okhttp3.HttpUrl.Companion.toHttpUrl
import tachiyomi.core.common.Constants
import tachiyomi.domain.source.model.StubSource
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.components.material.performHapticFeedbackIfEnabled
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.source.local.LocalSource

@Composable
fun BrowseSourceScreen(
    sourceId: Long,
    listingQuery: String?,
) {
    val viewModel =
        assistedMetroViewModel<BrowseSourceViewModel, BrowseSourceViewModel.Factory> {
            create(sourceId = sourceId, listingQuery = listingQuery)
        }
    val state by viewModel.state.collectAsState()

    val mirrorViewModel =
        assistedMetroViewModel<SourceMirrorViewModel, SourceMirrorViewModel.Factory> {
            create(sourceId = sourceId)
        }
    val mirrorState by mirrorViewModel.state.collectAsState()
    val showMirrorDialogState = remember { mutableStateOf(false) }

    val navigator = LocalNavigator.current
    val setAssistUrl = LocalAssistUrl.current
    val navigateUp: () -> Unit = {
        when {
            !state.isUserQuery && state.toolbarQuery != null -> viewModel.setToolbarQuery(null)
            else -> navigator.pop()
        }
    }

    val source = state.source
    if (source == null) {
        LoadingScreen()
        return
    }

    if (source is StubSource) {
        MissingSourceScreen(
            source = source,
            navigateUp = navigateUp,
        )
        return
    }

    val sourceId = source.id

    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalContext.current.appGraph.uiPreferences.themeHapticFeedback.get()
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }

    val customUrlState = rememberSaveable(source.id) {
        mutableStateOf(mirrorState?.selectedUrl.orEmpty())
    }

    var hasLoadedPersistedUrl by rememberSaveable(source.id) {
        mutableStateOf(false)
    }

    LaunchedEffect(mirrorState?.selectedUrl) {
        val persistedUrl = mirrorState?.selectedUrl.orEmpty()
        if (!hasLoadedPersistedUrl) {
            customUrlState.value = persistedUrl
            hasLoadedPersistedUrl = true
        }
    }

    val customUrlErrorState = remember { mutableStateOf(false) }

    fun isValidHttpUrl(value: String): Boolean {
        if (value.isBlank()) return true
        return runCatching {
            val uri = java.net.URI(value)
            val scheme = uri.scheme?.lowercase()
            scheme == "http" || scheme == "https"
        }.getOrDefault(false)
    }

    val isValidCustomUrl = isValidHttpUrl(customUrlState.value)

    fun saveCustomUrl() {
        if (!isValidHttpUrl(customUrlState.value)) {
            customUrlErrorState.value = true
            return
        }
        customUrlErrorState.value = false
        mirrorViewModel.select(customUrlState.value.takeIf { it.isNotBlank() })
    }

    val onHelpClick = { uriHandler.openUri(LocalSource.HELP_URL) }
    val onWebViewClick = f@{
        val httpSource = source as? HttpSource ?: return@f
        navigator.push(
            WebViewRoute(
                url = httpSource.getHomeUrl(),
                initialTitle = httpSource.name,
                sourceId = httpSource.id,
            ),
        )
    }

    LaunchedEffect(source) {
        setAssistUrl((source as? HttpSource)?.getHomeUrl())
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .pointerInput(Unit) {},
            ) {
                BrowseSourceToolbar(
                    searchQuery = state.toolbarQuery,
                    onSearchQueryChange = viewModel::setToolbarQuery,
                    source = source,
                    displayMode = viewModel.displayMode,
                    onDisplayModeChange = { viewModel.displayMode = it },
                    navigateUp = navigateUp,
                    onWebViewClick = onWebViewClick,
                    onHelpClick = onHelpClick,
                    onSettingsClick = { navigator.push(SourcePreferencesRoute(sourceId)) },
                    onMirrorClick = if (mirrorState?.mirrors?.isNotEmpty() == true) {
                        { showMirrorDialogState.value = true }
                    } else {
                        null
                    },
                    onSearch = viewModel::search,
                )

                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = MaterialTheme.padding.small),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
                ) {
                    FilterChip(
                        selected = state.listing == Listing.Popular,
                        onClick = {
                            viewModel.resetFilters()
                            viewModel.setListing(Listing.Popular)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = MaterialSymbols.RoundedFilled.Favorite,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(FilterChipDefaults.IconSize),
                            )
                        },
                        label = {
                            Text(text = stringResource(MR.strings.popular))
                        },
                    )
                    if (source.supportsLatest) {
                        FilterChip(
                            selected = state.listing == Listing.Latest,
                            onClick = {
                                viewModel.resetFilters()
                                viewModel.setListing(Listing.Latest)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Verified,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(FilterChipDefaults.IconSize),
                                )
                            },
                            label = {
                                Text(text = stringResource(MR.strings.latest))
                            },
                        )
                    }
                    if (state.filters.isNotEmpty()) {
                        FilterChip(
                            selected = state.listing is Listing.Search,
                            onClick = viewModel::openFilterSheet,
                            leadingIcon = {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(FilterChipDefaults.IconSize),
                                )
                            },
                            label = {
                                Text(text = stringResource(MR.strings.action_filter))
                            },
                        )
                    }
                    TextButton(
                        onClick = { navigator.push(SourceHealthRoute(sourceId)) },
                    ) {
                        Text(text = stringResource(MR.strings.label_source_health))
                    }
                }

                if (source is HttpSource) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = MaterialTheme.padding.medium,
                                vertical = MaterialTheme.padding.small,
                            ),
                    ) {
                        Text(
                            text = stringResource(MR.strings.custom_source_url),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        OutlinedTextField(
                            value = customUrlState.value,
                            onValueChange = { customUrlState.value = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            isError = customUrlErrorState.value,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (customUrlErrorState.value) {
                            Text(
                                text = stringResource(MR.strings.custom_source_url_invalid),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = MaterialTheme.padding.extraSmall / 2),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = ::saveCustomUrl,
                                enabled = isValidCustomUrl && customUrlState.value != (mirrorState?.selectedUrl ?: ""),
                            ) {
                                Text(text = stringResource(MR.strings.action_ok))
                            }
                        }
                    }
                }

                HorizontalDivider()
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        BrowseSourceContent(
            source = source,
            mangaList = viewModel.mangaPagerFlowFlow.collectAsLazyPagingItems(),
            columns = viewModel.getColumnsPreference(LocalConfiguration.current.orientation),
            displayMode = viewModel.displayMode,
            snackbarHostState = snackbarHostState,
            contentPadding = paddingValues,
            onWebViewClick = onWebViewClick,
            onHelpClick = { uriHandler.openUri(Constants.URL_HELP) },
            onLocalSourceHelpClick = onHelpClick,
            onMangaClick = { navigator.push(MangaRoute(it.id, true)) },
            onMangaLongClick = { manga ->
                scope.launch(Dispatchers.IO) {
                    val duplicates = viewModel.getDuplicateLibraryManga(manga)
                    when {
                        manga.favorite -> viewModel.setDialog(BrowseSourceViewModel.Dialog.RemoveManga(manga))
                        duplicates.isNotEmpty() -> viewModel.setDialog(
                            BrowseSourceViewModel.Dialog.AddDuplicateManga(manga, duplicates),
                        )
                        else -> viewModel.addFavorite(manga)
                    }
                    haptic.performHapticFeedbackIfEnabled(HapticFeedbackType.LongPress, hapticEnabled)
                }
            },
        )
    }

    val onDismissRequest = { viewModel.setDialog(null) }
    when (val dialog = state.dialog) {
        is BrowseSourceViewModel.Dialog.Filter -> {
            SourceFilterDialog(
                onDismissRequest = onDismissRequest,
                filters = state.filters,
                onReset = viewModel::resetFilters,
                onFilter = { viewModel.search(filters = state.filters) },
                onUpdate = viewModel::setFilters,
            )
        }
        is BrowseSourceViewModel.Dialog.AddDuplicateManga -> {
            DuplicateMangaDialog(
                duplicates = dialog.duplicates,
                onDismissRequest = onDismissRequest,
                onConfirm = { viewModel.addFavorite(dialog.manga) },
                onOpenManga = { navigator.push(MangaRoute(it.id)) },
                onMigrate = { viewModel.setDialog(BrowseSourceViewModel.Dialog.Migrate(dialog.manga, it)) },
            )
        }

        is BrowseSourceViewModel.Dialog.Migrate -> {
            MigrateMangaDialog(
                current = dialog.current,
                target = dialog.target,
                // Initiated from the context of [dialog.target] so we show [dialog.current].
                onClickTitle = { navigator.push(MangaRoute(dialog.current.id)) },
                onDismissRequest = onDismissRequest,
            )
        }
        is BrowseSourceViewModel.Dialog.RemoveManga -> {
            RemoveMangaDialog(
                onDismissRequest = onDismissRequest,
                onConfirm = {
                    viewModel.changeMangaFavorite(dialog.manga)
                },
                mangaToRemove = dialog.manga,
            )
        }
        is BrowseSourceViewModel.Dialog.ChangeMangaCategory -> {
            ChangeCategoryDialog(
                initialSelection = dialog.initialSelection,
                onDismissRequest = onDismissRequest,
                onEditCategories = { navigator.push(CategoryRoute) },
                onConfirm = { include, _ ->
                    viewModel.changeMangaFavorite(dialog.manga)
                    viewModel.moveMangaToCategories(dialog.manga, include)
                },
            )
        }
        else -> {}
    }

    val currentMirrorState = mirrorState
    if (currentMirrorState != null && showMirrorDialogState.value) {
        SourceMirrorDialog(
            state = currentMirrorState,
            onSelect = mirrorViewModel::select,
            onDismiss = { showMirrorDialogState.value = false },
            onAcknowledgeStale = mirrorViewModel::acknowledgeStale,
        )
    }

    ResultEffect<BrowseSearchEvent> {
        if (it.genre) viewModel.searchGenre(it.query) else viewModel.search(it.query)
    }
}

data class BrowseSearchEvent(val query: String, val genre: Boolean = false)
