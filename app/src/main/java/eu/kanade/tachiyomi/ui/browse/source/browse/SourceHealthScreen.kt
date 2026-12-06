package eu.kanade.tachiyomi.ui.browse.source.browse

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import eu.kanade.presentation.components.UpIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import mihon.core.navigation.LocalNavigator
import androidx.compose.ui.unit.dp
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.domain.ui.UiPreferences
import mihon.app.di.appGraph
import eu.kanade.tachiyomi.util.lang.toTimestampString
import kotlin.time.Instant
import java.util.Locale
import tachiyomi.domain.sourcehealth.model.SourceFailureReason
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun SourceHealthScreen(sourceId: Long) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val uiPreferences = context.appGraph.uiPreferences
    val dateTimeFormatter = UiPreferences.dateTimeFormat(
        uiPreferences.dateFormat.get(),
        uiPreferences.timeFormat.get(),
        Locale.getDefault(),
        DateFormat.is24HourFormat(context),
    )

    val viewModel =
        assistedMetroViewModel<SourceHealthViewModel, SourceHealthViewModel.Factory> {
            create(sourceId = sourceId)
        }
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(MR.strings.source_health_title),
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navigator::pop) {
                        UpIcon()
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
        ) {
            when (val uiState = state) {
                is SourceHealthViewModel.State.Loading -> {
                    Text(
                        text = stringResource(MR.strings.loading),
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.Center),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                is SourceHealthViewModel.State.Error -> {
                    Text(
                        text = stringResource(MR.strings.source_health_error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.Center),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                is SourceHealthViewModel.State.Success -> {
                    val health = uiState.health
                    if (health == null) {
                        Text(
                            text = stringResource(MR.strings.source_health_no_data),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize(Alignment.Center),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        val neverText = stringResource(MR.strings.source_health_never)
                        val dateFormatter = { instant: Instant? ->
                            instant?.toTimestampString(dateTimeFormatter) ?: neverText
                        }

                        Text(
                            text = stringResource(
                                MR.strings.source_health_last_success,
                                dateFormatter(health.lastSuccessAt),
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(
                                MR.strings.source_health_last_failure,
                                dateFormatter(health.lastFailureAt),
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(
                                MR.strings.source_health_last_error,
                                health.lastErrorMessage ?: stringResource(MR.strings.source_health_never),
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(
                                MR.strings.source_health_consecutive_failures,
                                health.consecutiveFailures,
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(
                                MR.strings.source_health_last_checked,
                                dateFormatter(health.lastCheckedAt),
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        val failureLabel = when (health.failureReason) {
                            SourceFailureReason.NETWORK_UNAVAILABLE -> stringResource(MR.strings.source_health_failure_reason_network_unavailable)
                            SourceFailureReason.SERVER_ERROR -> stringResource(MR.strings.source_health_failure_reason_server_error)
                            SourceFailureReason.BLOCKED_OR_VERIFICATION_REQUIRED -> stringResource(MR.strings.source_health_failure_reason_blocked_or_verification_required)
                            SourceFailureReason.UNKNOWN -> stringResource(MR.strings.source_health_failure_reason_unknown)
                            null -> null
                        }
                        if (failureLabel != null) {
                            Text(
                                text = stringResource(MR.strings.source_health_failure_reason, failureLabel),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
