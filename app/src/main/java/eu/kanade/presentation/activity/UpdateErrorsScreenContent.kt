package eu.kanade.presentation.activity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.manga.components.DotSeparatorText
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.util.relativeTimeSpanString
import mihon.feature.activity.UpdateErrorsViewModel
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.KeyboardArrowDown
import mihon.icons.materialsymbols.rounded.KeyboardArrowUp
import tachiyomi.domain.updates.model.UpdateErrorBucket
import tachiyomi.domain.updates.model.UpdateErrorCategory
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.secondaryItemAlpha
import tachiyomi.domain.manga.model.MangaCover as MangaCoverModel

@Composable
fun UpdateErrorsScreenContent(
    state: UpdateErrorsViewModel.State,
    contentPadding: PaddingValues,
    onFilter: (UpdateErrorsViewModel.ErrorFilter) -> Unit,
    onClickManga: (Long) -> Unit,
    onMigrate: (Long) -> Unit,
    onClearManga: (Long) -> Unit = {},
    showClearAllDialog: Boolean = false,
    onClearAll: () -> Unit = {},
    onDismissClearAll: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = onDismissClearAll,
            title = { Text(stringResource(MR.strings.update_errors_clear_all_title)) },
            text = { Text(stringResource(MR.strings.update_errors_clear_all_message)) },
            confirmButton = {
                TextButton(onClick = onClearAll) {
                    Text(stringResource(MR.strings.update_errors_clear_all_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissClearAll) {
                    Text(stringResource(MR.strings.update_errors_clear_all_cancel))
                }
            },
        )
    }

    Column(modifier = modifier) {
        ErrorFilterRow(
            selected = state.filter,
            onFilter = onFilter,
        )

        when {
            state.isLoading -> LoadingScreen(Modifier.fillMaxSize())

            state.rows.isEmpty() -> EmptyScreen(
                stringRes = MR.strings.update_errors_empty,
                modifier = Modifier.fillMaxSize(),
            )

            else -> FastScrollLazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
            ) {
                items(
                    items = state.rows,
                    key = { "error-${it.error.id}" },
                ) { row ->
                    ErrorRow(
                        row = row,
                        modifier = Modifier.animateItem(),
                        onClickManga = onClickManga,
                        onMigrate = onMigrate,
                        onClearManga = onClearManga,
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorFilterRow(
    selected: UpdateErrorsViewModel.ErrorFilter,
    onFilter: (UpdateErrorsViewModel.ErrorFilter) -> Unit,
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.padding.medium, vertical = 8.dp),
    ) {
        items(UpdateErrorsViewModel.ErrorFilter.entries.toList()) { filter ->
            FilterChip(
                selected = selected == filter,
                onClick = { onFilter(filter) },
                label = { Text(stringResource(filter.titleRes)) },
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun ErrorRow(
    row: UpdateErrorsViewModel.Row,
    onClickManga: (Long) -> Unit,
    onMigrate: (Long) -> Unit,
    onClearManga: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = row.error
    var expanded by remember(error.id) { mutableStateOf(false) }

    Row(
        modifier = modifier
            .heightIn(min = 72.dp)
            .padding(horizontal = MaterialTheme.padding.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MangaCover.Square(
            modifier = Modifier
                .padding(vertical = 6.dp)
                .size(48.dp),
            data = MangaCoverModel(
                mangaId = error.mangaId,
                sourceId = error.sourceId,
                isMangaFavorite = true,
                url = error.coverUrl,
                lastModified = error.coverLastModified,
            ),
            onClick = { onClickManga(error.mangaId) },
        )

        Column(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.padding.medium)
                .weight(1f),
        ) {
            Text(
                text = error.title,
                maxLines = 1,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { onClickManga(error.mangaId) },
            )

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
                    text = relativeTimeSpanString(error.failedAt.toEpochMilliseconds()),
                    maxLines = 1,
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = stringResource(error.category.titleRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )

            if (expanded) {
                Text(
                    text = error.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalContentColor.current,
                )
            }

            TextButton(
                onClick = { onMigrate(error.mangaId) },
            ) {
                Text(text = stringResource(MR.strings.update_errors_migrate))
            }

            TextButton(
                onClick = { onClearManga(error.mangaId) },
            ) {
                Text(text = stringResource(MR.strings.update_errors_clear_manga))
            }
        }

        IconButton(
            onClick = { expanded = !expanded },
        ) {
            Icon(
                imageVector = if (expanded) {
                    MaterialSymbols.Rounded.KeyboardArrowUp
                } else {
                    MaterialSymbols.Rounded.KeyboardArrowDown
                },
                contentDescription = null,
            )
        }
    }
}

private val UpdateErrorBucket.titleRes: StringResource
    get() = when (this) {
        UpdateErrorBucket.NONE -> MR.strings.update_error_bucket_unknown
        UpdateErrorBucket.CLOUDFLARE_VERIFICATION_REQUIRED -> MR.strings.update_error_bucket_verification_required
        UpdateErrorBucket.CLOUDFLARE_VERIFICATION_FAILED -> MR.strings.update_error_bucket_verification_failed
        UpdateErrorBucket.HTTP_CLIENT_ERROR -> MR.strings.update_error_bucket_http_client_error
        UpdateErrorBucket.HTTP_SERVER_ERROR -> MR.strings.update_error_bucket_http_server_error
        UpdateErrorBucket.RATE_LIMITED -> MR.strings.update_error_bucket_rate_limited
        UpdateErrorBucket.NETWORK_ERROR -> MR.strings.update_error_bucket_network_error
        UpdateErrorBucket.PARSE_ERROR -> MR.strings.update_error_bucket_parse_error
        UpdateErrorBucket.EMPTY_RESULT -> MR.strings.update_error_bucket_empty_result
        UpdateErrorBucket.SOURCE_UNAVAILABLE -> MR.strings.update_error_bucket_source_unavailable
        UpdateErrorBucket.UNKNOWN -> MR.strings.update_error_bucket_unknown
    }

private val UpdateErrorCategory.titleRes: StringResource
    get() = when (this) {
        UpdateErrorCategory.CLOUDFLARE -> MR.strings.update_error_category_cloudflare
        UpdateErrorCategory.SOURCE_UNAVAILABLE -> MR.strings.update_error_category_source_unavailable
        UpdateErrorCategory.SOURCE_ERROR -> MR.strings.update_error_category_source_error
        UpdateErrorCategory.NETWORK -> MR.strings.update_error_category_network
        UpdateErrorCategory.RATE_LIMIT -> MR.strings.update_error_category_rate_limit
        UpdateErrorCategory.APP_STORAGE -> MR.strings.update_error_category_app_storage
        UpdateErrorCategory.OTHER -> MR.strings.update_error_category_other
    }
