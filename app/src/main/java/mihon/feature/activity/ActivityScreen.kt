package mihon.feature.activity

import androidx.compose.foundation.layout.PaddingValues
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
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.MigrationSourcePickerRoute
import mihon.core.navigation.MigrateSearchRoute
import mihon.feature.activity.DeadSourceViewModel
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

    val errorsViewModel = metroViewModel<UpdateErrorsViewModel>()
    val errorsState by errorsViewModel.state.collectAsStateWithLifecycle()

    val deadSourceViewModel = metroViewModel<DeadSourceViewModel>()
    val deadSourceState by deadSourceViewModel.state.collectAsStateWithLifecycle()

    val migrationTab = TabContent(
        titleRes = MR.strings.label_migration,
    ) { contentPadding: PaddingValues, _ ->
        MigrationEntryScreen(
            onNavigateToSourcePicker = {
                navigator.push(MigrationSourcePickerRoute)
            },
        )
    }

    val deadSourcesTab = TabContent(
        titleRes = MR.strings.label_dead_sources,
        title = stringResource(MR.strings.label_dead_sources_with_count, deadSourceState.rows.size),
    ) { contentPadding: PaddingValues, _ ->
        DeadSourceScreen(
            state = deadSourceState,
            contentPadding = contentPadding,
            onClickManga = { navigator.push(MangaRoute(it)) },
            onMigrate = { navigator.push(MigrateSearchRoute(it)) },
        )
    }

    val tabs = buildList {
        add(migrationTab)
        if (deadSourceState.rows.isNotEmpty()) {
            add(deadSourcesTab)
        }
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
