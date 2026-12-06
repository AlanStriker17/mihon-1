package eu.kanade.tachiyomi.ui.browse.source

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.domain.source.model.Source
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun SourceToolsScreen(
    state: SourceToolsViewModel.State,
    onOpenSource: (Source) -> Unit,
    onToggleSource: (Source) -> Unit,
) {
    ScrollbarLazyColumn(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(state.items, key = { it.source.id }) { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.source.name)
                    Text(text = item.source.lang)
                    Text(text = if (item.source.isStub) "Unavailable" else "Ready")
                    Text(text = if (item.enabled) "Enabled" else "Disabled")
                }
                TextButton(onClick = { onOpenSource(item.source) }) {
                    Text(text = "Open")
                }
                Switch(
                    checked = item.enabled,
                    onCheckedChange = { onToggleSource(item.source) },
                )
            }
        }
    }
}
