package mihon.feature.activity

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.icerock.moko.resources.StringResource
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.TabContent
import eu.kanade.presentation.components.TabbedScreen
import eu.kanade.presentation.updatedchapters.UpdatedChaptersContent
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.feature.updatedchapters.UpdatedChaptersViewModel
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.FilterList
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.theme.active

@Composable
fun ActivityScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<UpdatedChaptersViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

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
                iconTint = if (state.unreadOnly) MaterialTheme.colorScheme.active else LocalContentColor.current,
                onClick = { viewModel.setUnreadOnly(!state.unreadOnly) },
            ),
        ),
    ) { contentPadding: PaddingValues, _ ->
        UpdatedChaptersContent(
            state = state,
            contentPadding = contentPadding,
            onClickCover = onClickCover,
            onOpenChapter = onOpenChapter,
        )
    }

    val comingSoonTab = { titleRes: StringResource ->
        TabContent(titleRes = titleRes) { contentPadding: PaddingValues, _ ->
            EmptyScreen(
                stringRes = MR.strings.coming_soon,
                modifier = Modifier.padding(contentPadding),
            )
        }
    }

    TabbedScreen(
        titleRes = MR.strings.label_activity,
        tabs = listOf(
            updatedChaptersTab,
            comingSoonTab(MR.strings.label_update_errors),
            comingSoonTab(MR.strings.label_migration),
        ),
    )
}