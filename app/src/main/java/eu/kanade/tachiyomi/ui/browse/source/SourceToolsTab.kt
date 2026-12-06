package eu.kanade.tachiyomi.ui.browse.source

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.BrowseSourceRoute
import eu.kanade.tachiyomi.ui.browse.source.browse.BrowseSourceViewModel

@Composable
fun sourceToolsScreen() {
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<SourceToolsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    SourceToolsScreen(
        state = state,
        onOpenSource = { source ->
            navigator.push(BrowseSourceRoute(source.id, BrowseSourceViewModel.Listing.Popular.query))
        },
        onToggleSource = viewModel::toggleSource,
    )
}
