package mihon.feature.activity

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.activity.UpdateErrorsScreenContent
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.TabContent
import eu.kanade.presentation.components.TabbedScreen
import eu.kanade.presentation.updatedchapters.UpdatedChaptersContent
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.MigrationSourcePickerRoute
import mihon.core.navigation.MigrateSearchRoute
import mihon.feature.updatedchapters.UpdatedChaptersViewModel
import mihon.feature.activity.UpdateErrorsViewModel
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.FilterList
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.active

@Composable
fun ActivityScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    val updatedChaptersViewModel = metroViewModel<UpdatedChaptersViewModel>()
    val updatedChaptersState by updatedChaptersViewModel.state.collectAsStateWithLifecycle()

    val errorsViewModel = metroViewModel<UpdateErrorsViewModel>()
    val errorsState by errorsViewModel.state.collectAsStateWithLifecycle()

    val onClickCover: (UpdatedChaptersViewModel.Row) -> Unit = {
        navigator.push(MangaRoute(it.update.mangaId))
    }
    val onOpenChapter: (UpdatedChaptersViewModel.Row) -> Unit = {
        context.startActivity(ReaderActivity.newIntent(context, it.update.mangaId, it.update.chapterId))
    }

    val updatedChaptersTab = TabContent(
        titleRes = MR.strings.label_updated_chapters,
        actions = listOf(
            AppBar.Action(
                title = stringResource(MR.strings.action_filter_unread),
                icon = MaterialSymbols.Rounded.FilterList,
                iconTint = if (updatedChaptersState.unreadOnly) {
                    MaterialTheme.colorScheme.active
                } else {
                    LocalContentColor.current
                },
                onClick = { updatedChaptersViewModel.setUnreadOnly(!updatedChaptersState.unreadOnly) },
            ),
        ),
    ) { contentPadding: PaddingValues, _ ->
        UpdatedChaptersContent(
            state = updatedChaptersState,
            contentPadding = contentPadding,
            onClickCover = onClickCover,
            onOpenChapter = onOpenChapter,
        )
    }

    val migrationTab = TabContent(
        titleRes = MR.strings.label_migration,
    ) { contentPadding: PaddingValues, _ ->
        MigrationEntryScreen(
            onNavigateToSourcePicker = {
                navigator.push(MigrationSourcePickerRoute)
            },
        )
    }

    val tabs = buildList {
        add(updatedChaptersTab)
        add(migrationTab)
        if (errorsState.count > 0) {
            add(
                TabContent(
                    titleRes = MR.strings.label_update_errors,
                    title = stringResource(MR.strings.label_update_errors_with_count, errorsState.count),
                ) { contentPadding: PaddingValues, _ ->
                    UpdateErrorsScreenContent(
                        state = errorsState,
                        contentPadding = contentPadding,
                        onFilter = errorsViewModel::setFilter,
                        onClickManga = { navigator.push(MangaRoute(it)) },
                        onMigrate = { navigator.push(MigrateSearchRoute(it)) },
                    )
                },
            )
        }
    }

    TabbedScreen(
        titleRes = MR.strings.label_activity,
        tabs = tabs,
    )
}
