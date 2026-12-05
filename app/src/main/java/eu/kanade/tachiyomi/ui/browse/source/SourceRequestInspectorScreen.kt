package eu.kanade.tachiyomi.ui.browse.source

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.tachiyomi.network.RequestLogEntry
import eu.kanade.tachiyomi.util.system.copyToClipboard
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ContentCopy
import mihon.icons.materialsymbols.rounded.DeleteSweep
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SourceRequestInspectorScreen() {
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<SourceRequestInspectorViewModel>()
    val entries by viewModel.entries.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val copyLabel = stringResource(MR.strings.source_request_inspector_copy)

    var query by rememberSaveable { mutableStateOf("") }
    var selectedHost by rememberSaveable { mutableStateOf<String?>(null) }
    var statusFilter by remember { mutableStateOf(StatusFilter.ALL) }
    var showClearDialog by remember { mutableStateOf(false) }

    val hosts = remember(entries) { entries.map { it.source }.distinct().sorted() }
    val filteredEntries = remember(entries, query, selectedHost, statusFilter) {
        entries.filter { entry ->
            val status = entry.status
            val matchesHost = selectedHost == null || entry.source == selectedHost
            val matchesStatus = when (statusFilter) {
                StatusFilter.ALL -> true
                StatusFilter.SUCCESS -> status != null && status < 400
                StatusFilter.ERROR -> status == null || status >= 400
            }
            val matchesQuery = query.isBlank() || entry.url.contains(query, ignoreCase = true)
            matchesHost && matchesStatus && matchesQuery
        }
    }

    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(MR.strings.source_request_inspector_title),
                navigateUp = navigator::pop,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.source_request_inspector_clear),
                                icon = MaterialSymbols.Rounded.DeleteSweep,
                                onClick = { showClearDialog = true },
                                enabled = entries.isNotEmpty(),
                            ),
                        ),
                    )
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(MR.strings.source_request_inspector_search)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.padding.medium,
                        vertical = MaterialTheme.padding.small,
                    ),
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(
                        horizontal = MaterialTheme.padding.medium,
                        vertical = MaterialTheme.padding.extraSmall,
                    ),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
            ) {
                FilterChip(
                    selected = selectedHost == null,
                    onClick = { selectedHost = null },
                    label = { Text(stringResource(MR.strings.source_request_inspector_source_all)) },
                )
                hosts.forEach { host ->
                    FilterChip(
                        selected = selectedHost == host,
                        onClick = { selectedHost = host },
                        label = { Text(host) },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(
                        horizontal = MaterialTheme.padding.medium,
                        vertical = MaterialTheme.padding.extraSmall,
                    ),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
            ) {
                StatusFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = statusFilter == filter,
                        onClick = { statusFilter = filter },
                        label = {
                            Text(
                                stringResource(
                                    when (filter) {
                                        StatusFilter.ALL -> MR.strings.source_request_inspector_status_all
                                        StatusFilter.SUCCESS -> MR.strings.source_request_inspector_status_success
                                        StatusFilter.ERROR -> MR.strings.source_request_inspector_status_error
                                    },
                                ),
                            )
                        },
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    entries.isEmpty() -> EmptyScreen(
                        stringRes = MR.strings.source_request_inspector_empty,
                        modifier = Modifier.fillMaxSize(),
                    )
                    filteredEntries.isEmpty() -> EmptyScreen(
                        stringRes = MR.strings.source_request_inspector_no_matches,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> ScrollbarLazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = MaterialTheme.padding.medium,
                            end = MaterialTheme.padding.medium,
                            top = MaterialTheme.padding.small,
                            bottom = MaterialTheme.padding.small,
                        ),
                    ) {
                        items(filteredEntries) { entry ->
                            RequestEntryCard(
                                entry = entry,
                                onCopy = {
                                    context.copyToClipboard(copyLabel, entry.toDetails())
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(MR.strings.source_request_inspector_clear_title)) },
            text = { Text(stringResource(MR.strings.source_request_inspector_clear_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clear()
                        showClearDialog = false
                    },
                ) {
                    Text(stringResource(MR.strings.source_request_inspector_clear_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun RequestEntryCard(
    entry: RequestLogEntry,
    onCopy: () -> Unit,
) {
    val status = entry.status
    val statusColor = when {
        status == null || status >= 400 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.padding.extraSmall),
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.padding.medium),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.method,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.size(MaterialTheme.padding.small))
                Text(
                    text = status?.toString() ?: "-",
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${entry.durationMs} ms",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.padding.extraSmall))

            Text(
                text = entry.source,
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = entry.url,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatTime(entry.time),
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.size(MaterialTheme.padding.small))
                Text(
                    text = formatBytes(entry.responseSize),
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.ContentCopy,
                        contentDescription = stringResource(MR.strings.source_request_inspector_copy),
                    )
                }
            }

            entry.error?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private enum class StatusFilter {
    ALL,
    SUCCESS,
    ERROR,
}

private val requestTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

private fun formatTime(time: Long): String {
    return Instant.ofEpochMilli(time)
        .atZone(ZoneId.systemDefault())
        .format(requestTimeFormatter)
}

private fun formatBytes(bytes: Long?): String {
    if (bytes == null || bytes < 0) return "-"
    if (bytes < 1024) return "$bytes B"

    val kilobytes = bytes / 1024.0
    if (kilobytes < 1024) {
        return String.format(Locale.getDefault(), "%.1f KB", kilobytes)
    }

    return String.format(Locale.getDefault(), "%.1f MB", kilobytes / 1024.0)
}

private fun RequestLogEntry.toDetails(): String {
    return buildString {
        appendLine("Time: ${formatTime(time)}")
        appendLine("Source: $source")
        appendLine("Method: $method")
        appendLine("URL: $url")
        appendLine("Status: ${status ?: "-"}")
        appendLine("Duration: ${durationMs} ms")
        appendLine("Response size: ${formatBytes(responseSize)}")
        error?.let { appendLine("Error: $it") }
    }
}