package eu.kanade.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.tachiyomi.ui.home.TopLevelRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Book
import mihon.icons.materialsymbols.rounded.HourglassEmpty
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Search
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import mihon.presentation.core.util.isTabletUi

@Composable
fun FloatingNavigationDock(
    modifier: Modifier = Modifier,
    currentRoute: TopLevelRoute,
    onDestinationClick: (TopLevelRoute) -> Unit,
    autoHide: Boolean = true,
    nestedScrollConnection: NestedScrollConnection? = null,
    showLabels: Boolean = false,
    updateBadgeCount: Int = 0,
    historyBadgeCount: Int = 0,
) {
    val tabletUi = isTabletUi()

    if (tabletUi) {
        NavigationRailDock(
            modifier = modifier,
            currentRoute = currentRoute,
            onDestinationClick = onDestinationClick,
            showLabels = showLabels,
            updateBadgeCount = updateBadgeCount,
            historyBadgeCount = historyBadgeCount,
        )
    } else {
        BottomNavigationDock(
            modifier = modifier,
            currentRoute = currentRoute,
            onDestinationClick = onDestinationClick,
            autoHide = autoHide,
            nestedScrollConnection = nestedScrollConnection,
            showLabels = showLabels,
            updateBadgeCount = updateBadgeCount,
            historyBadgeCount = historyBadgeCount,
        )
    }
}

@Composable
private fun BottomNavigationDock(
    modifier: Modifier = Modifier,
    currentRoute: TopLevelRoute,
    onDestinationClick: (TopLevelRoute) -> Unit,
    autoHide: Boolean,
    nestedScrollConnection: NestedScrollConnection?,
    showLabels: Boolean,
    updateBadgeCount: Int,
    historyBadgeCount: Int,
) {
    val libraryLabel = stringResource(MR.strings.label_library)
    val updatesLabel = stringResource(MR.strings.label_recent_updates)
    val historyLabel = stringResource(MR.strings.label_recent_manga)
    val browseLabel = stringResource(MR.strings.browse)
    val moreLabel = stringResource(MR.strings.label_more)

    val destinations = remember {
        listOf(
            FloatingNavDockDestination(
                route = TopLevelRoute.Library,
                icon = MaterialSymbols.Rounded.Book,
                label = libraryLabel,
                badgeCount = 0,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.Updates,
                icon = MaterialSymbols.Rounded.Refresh,
                label = updatesLabel,
                badgeCount = updateBadgeCount,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.History,
                icon = MaterialSymbols.Rounded.HourglassEmpty,
                label = historyLabel,
                badgeCount = historyBadgeCount,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.Browse,
                icon = MaterialSymbols.Rounded.Search,
                label = browseLabel,
                badgeCount = 0,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.More,
                icon = MaterialSymbols.Rounded.MoreVert,
                label = moreLabel,
                badgeCount = 0,
            ),
        )
    }

    var isVisible by remember { mutableStateOf(true) }

    val scrollConnection = remember(autoHide) {
        nestedScrollConnection ?: object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!autoHide) return Offset.Zero
                if (available.y < -15f && isVisible) {
                    isVisible = false
                } else if (available.y > 15f && !isVisible) {
                    isVisible = true
                }
                return Offset.Zero
            }
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier
            .padding(bottom = 16.dp),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(28.dp))
                .shadow(4.dp, RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .padding(vertical = 8.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEach { destination ->
                    FloatingNavDockItem(
                        destination = destination,
                        selected = currentRoute == destination.route,
                        showLabels = showLabels,
                        onClick = { onDestinationClick(destination.route) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NavigationRailDock(
    modifier: Modifier = Modifier,
    currentRoute: TopLevelRoute,
    onDestinationClick: (TopLevelRoute) -> Unit,
    showLabels: Boolean,
    updateBadgeCount: Int,
    historyBadgeCount: Int,
) {
    val libraryLabel = stringResource(MR.strings.label_library)
    val updatesLabel = stringResource(MR.strings.label_recent_updates)
    val historyLabel = stringResource(MR.strings.label_recent_manga)
    val browseLabel = stringResource(MR.strings.browse)
    val moreLabel = stringResource(MR.strings.label_more)

    val destinations = remember {
        listOf(
            FloatingNavDockDestination(
                route = TopLevelRoute.Library,
                icon = MaterialSymbols.Rounded.Book,
                label = libraryLabel,
                badgeCount = 0,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.Updates,
                icon = MaterialSymbols.Rounded.Refresh,
                label = updatesLabel,
                badgeCount = updateBadgeCount,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.History,
                icon = MaterialSymbols.Rounded.HourglassEmpty,
                label = historyLabel,
                badgeCount = historyBadgeCount,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.Browse,
                icon = MaterialSymbols.Rounded.Search,
                label = browseLabel,
                badgeCount = 0,
            ),
            FloatingNavDockDestination(
                route = TopLevelRoute.More,
                icon = MaterialSymbols.Rounded.MoreVert,
                label = moreLabel,
                badgeCount = 0,
            ),
        )
    }

    NavigationRail(
        modifier = modifier
            .fillMaxHeight()
            .width(80.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            destinations.forEach { destination ->
                NavigationRailItem(
                    selected = currentRoute == destination.route,
                    onClick = { onDestinationClick(destination.route) },
                    icon = {
                        NavigationRailIcon(destination = destination)
                    },
                    label = {
                        if (showLabels) {
                            Text(
                                text = destination.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun NavigationRailIcon(destination: FloatingNavDockDestination) {
    Box(
        modifier = Modifier.padding(bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = destination.label,
            modifier = Modifier.size(28.dp),
        )
        if (destination.badgeCount > 0) {
            BadgeWithCount(count = destination.badgeCount)
        }
    }
}

@Composable
private fun BadgeWithCount(count: Int) {
    val text = if (count > 99) "99+" else count.toString()
    androidx.compose.material3.Text(
        text = text,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape)
            .padding(horizontal = 4.dp, vertical = 1.dp),
        color = MaterialTheme.colorScheme.onPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
    )
}

@Composable
private fun FloatingNavDockItem(
    destination: FloatingNavDockDestination,
    selected: Boolean,
    showLabels: Boolean,
    onClick: () -> Unit,
) {
    val itemColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    val iconScale by animateFloatAsState(if (selected) 1.1f else 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            )
            .padding(horizontal = 4.dp)
            .semantics {
                contentDescription = destination.label
            }
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                    .padding(bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = destination.icon,
                    contentDescription = destination.label,
                    modifier = Modifier.size(28.dp),
                    tint = itemColor,
                )
                if (destination.badgeCount > 0) {
                    BadgeWithCount(count = destination.badgeCount)
                }
            }
            if (showLabels || selected) {
                Text(
                    text = destination.label,
                    color = itemColor,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
        }
    }
}

data class FloatingNavDockDestination(
    val route: TopLevelRoute,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val badgeCount: Int = 0,
)