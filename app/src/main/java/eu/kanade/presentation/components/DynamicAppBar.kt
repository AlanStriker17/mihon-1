package eu.kanade.presentation.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Search
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.secondaryItemAlpha
import eu.kanade.presentation.components.AppBar

@Composable
fun DynamicAppBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    backgroundColor: Color? = null,
    elevation: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val containerColor = backgroundColor ?: MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    val shadowElevation = if (elevation > 0.dp) elevation else 1.dp

    Column(modifier = modifier) {
        TopAppBar(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(1f)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 0.dp))
                .shadow(
                    shadowElevation,
                    androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 0.dp),
                ),
            navigationIcon = {
                navigateUp?.let {
                    IconButton(onClick = it) {
                        UpIcon(navigationIcon = navigationIcon)
                    }
                }
            },
            title = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 4.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        title?.let {
                            Text(
                                text = it,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.basicMarquee(repeatDelayMillis = 2_000),
                            )
                        }
                        subtitle?.let {
                            Text(
                                text = it,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.basicMarquee(repeatDelayMillis = 2_000),
                            )
                        }
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = containerColor,
            ),
            scrollBehavior = scrollBehavior,
        )
    }
}

@Composable
fun DynamicAppBarActions(
    actions: List<AppBar.AppBarAction>,
) {
    var showMenu by remember { mutableStateOf(false) }

    actions.filter { it is AppBar.Action }.forEach { action ->
        val a = action as AppBar.Action
        TooltipBox(
            positionProvider = androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider(
                TooltipAnchorPosition.Above,
            ),
            tooltip = {
                PlainTooltip {
                    Text(a.title)
                }
            },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            IconButton(
                onClick = a.onClick,
                enabled = a.enabled,
            ) {
                Icon(
                    imageVector = a.icon,
                    tint = a.iconTint ?: LocalContentColor.current,
                    contentDescription = a.title,
                )
            }
        }
    }

    val overflowActions = actions.filter { it is AppBar.OverflowAction }
    if (overflowActions.isNotEmpty()) {
        TooltipBox(
            positionProvider = androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider(
                TooltipAnchorPosition.Above,
            ),
            tooltip = {
                PlainTooltip {
                    Text(stringResource(MR.strings.action_menu_overflow_description))
                }
            },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            IconButton(
                onClick = { showMenu = !showMenu },
            ) {
                Icon(
                    MaterialSymbols.Rounded.MoreVert,
                    contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                )
            }
        }

        androidx.compose.material3.DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
        ) {
            overflowActions.forEach { action ->
                val a = action as AppBar.OverflowAction
                androidx.compose.material3.DropdownMenuItem(
                    onClick = {
                        a.onClick()
                        showMenu = false
                    },
                    text = { Text(a.title, fontWeight = FontWeight.Normal) },
                )
            }
        }
    }
}
