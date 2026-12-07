package eu.kanade.presentation.browse.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.domain.source.model.MirrorOption
import eu.kanade.tachiyomi.domain.source.model.MirrorState
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun SourceMirrorDialog(
    state: MirrorState,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
    onAcknowledgeStale: () -> Unit,
) {
    var selectedUrl by remember { mutableStateOf(state.selectedUrl) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        if (state.staleUrl != null) {
            DropdownMenuItem(
                onClick = { onAcknowledgeStale() },
                contentDescription = null,
            ) {
                Text(
                    text = stringResource(
                        MR.strings.source_mirror_stale,
                    ),
                    style = androidx.compose.material3.MaterialTheme.typography.body2,
                )
            }
        }

        DropdownMenuItem(
            onClick = {
                selectedUrl = null
                onSelect(null)
            },
            contentDescription = null,
        ) {
            Text(
                text = stringResource(
                    MR.strings.source_mirror_primary,
                    "Default",
                ),
                style = if (selectedUrl == null) {
                    androidx.compose.material3.MaterialTheme.typography.labelLarge
                } else {
                    androidx.compose.material3.MaterialTheme.typography.bodyMedium
                },
            )
        }

        for (option in state.mirrors.filter { it.url != null }) {
            DropdownMenuItem(
                onClick = {
                    selectedUrl = option.url
                    onSelect(option.url)
                },
                contentDescription = null,
            ) {
                Text(
                    text = option.label,
                    style = if (selectedUrl == option.url) {
                        androidx.compose.material3.MaterialTheme.typography.labelLarge
                    } else {
                        androidx.compose.material3.MaterialTheme.typography.bodyMedium
                    },
                )
            }
        }
    }
}
