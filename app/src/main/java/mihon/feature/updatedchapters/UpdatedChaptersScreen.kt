package mihon.feature.updatedchapters

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.updatedchapters.UpdatedChaptersScreenContent
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute

@Composable
fun UpdatedChaptersScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<UpdatedChaptersViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    UpdatedChaptersScreenContent(
        state = state,
        onClickCover = { navigator.push(MangaRoute(it.update.mangaId)) },
        onOpenChapter = {
            val intent = ReaderActivity.newIntent(context, it.update.mangaId, it.update.chapterId)
            context.startActivity(intent)
        },
        onToggleUnread = viewModel::setUnreadOnly,
    )
}