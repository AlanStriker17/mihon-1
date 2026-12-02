package eu.kanade.presentation.updatedchapters

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.manga.components.DotSeparatorText
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.util.relativeTimeSpanString
import mihon.core.navigation.LocalNavigator
import mihon.feature.updatedchapters.UpdatedChaptersViewModel
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.roundedfilled.Circle
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.theme.active
import tachiyomi.presentation.core.util.secondaryItemAlpha

@Composable
fun UpdatedChaptersScreenContent(
    state: UpdatedChaptersViewModel.State,
    onClickCover: (UpdatedChaptersViewModel.Row) -> Unit,
    onOpenChapter: (UpdatedChaptersViewModel.Row) -> Unit,
    onToggleUnread: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { scrollBehavior ->
            UpdatedChaptersToolbar(
                unreadOnly = state.unreadOnly,
                onToggleUnread = onToggleUnread,
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = modifier,
    ) { contentPadding ->
        UpdatedChaptersContent(
            state = state,
            contentPadding = contentPadding,
            onClickCover = onClickCover,
            onOpenChapter = onOpenChapter,
        )
    }
}

@Composable
fun UpdatedChaptersContent(
    state: UpdatedChaptersViewModel.State,
    contentPadding: PaddingValues,
    onClickCover: (UpdatedChaptersViewModel.Row) -> Unit,
    onOpenChapter: (UpdatedChaptersViewModel.Row) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading -> LoadingScreen(Modifier.padding(contentPadding))

        state.rows.isEmpty() -> EmptyScreen(
            stringRes = if (state.unreadOnly) {
                MR.strings.error_no_match
            } else {
                MR.strings.information_no_recent
            },
            modifier = Modifier.padding(contentPadding),
        )

        else -> FastScrollLazyColumn(
            modifier = modifier,
            contentPadding = contentPadding,
        ) {
            items(
                items = state.rows,
                key = { "updated-${it.update.mangaId}-${it.update.chapterId}" },
            ) { row ->
                UpdatedChapterRow(
                    row = row,
                    modifier = Modifier.animateItem(),
                    onClick = { onClickCover(row) },
                    onClickChapter = { onOpenChapter(row) },
                )
            }
        }
    }
}

@Composable
private fun UpdatedChaptersToolbar(
    unreadOnly: Boolean,
    onToggleUnread: (Boolean) -> Unit,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior,
) {
    val navigator = LocalNavigator.current
    AppBar(
        title = stringResource(MR.strings.label_updated_chapters),
        navigateUp = navigator::pop,
        actions = {
            AppBarActions(
                listOf(
                    AppBar.Action(
                        title = stringResource(MR.strings.action_filter_unread),
                        icon = MaterialSymbols.Rounded.FilterList,
                        iconTint = if (unreadOnly) MaterialTheme.colorScheme.active else LocalContentColor.current,
                        onClick = { onToggleUnread(!unreadOnly) },
                    ),
                ),
            )
        },
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun UpdatedChapterRow(
    row: UpdatedChaptersViewModel.Row,
    onClick: () -> Unit,
    onClickChapter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val update = row.update
    val textAlpha = if (update.read) DISABLED_ALPHA else 1f

    Row(
        modifier = modifier
            .clickable(onClick = onClickChapter)
            .height(56.dp)
            .padding(horizontal = MaterialTheme.padding.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MangaCover.Square(
            modifier = Modifier
                .padding(vertical = 6.dp)
                .fillMaxHeight(),
            data = update.coverData,
            onClick = onClick,
        )

        Column(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.padding.medium)
                .weight(1f),
        ) {
            Text(
                text = update.mangaTitle,
                maxLines = 1,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalContentColor.current.copy(alpha = textAlpha),
                overflow = TextOverflow.Ellipsis,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!update.read) {
                    Icon(
                        imageVector = MaterialSymbols.RoundedFilled.Circle,
                        contentDescription = stringResource(MR.strings.unread),
                        modifier = Modifier
                            .height(8.dp)
                            .padding(end = 4.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = update.chapterName,
                    maxLines = 1,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalContentColor.current.copy(alpha = textAlpha),
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(weight = 1f, fill = false),
                )
            }

            Row(
                modifier = Modifier.secondaryItemAlpha(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = row.sourceName,
                    maxLines = 1,
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(weight = 1f, fill = false),
                )
                DotSeparatorText()
                Text(
                    text = relativeTimeSpanString(update.dateFetch.toEpochMilliseconds()),
                    maxLines = 1,
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}