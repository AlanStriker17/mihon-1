package eu.kanade.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.tachiyomi.ui.home.TabOptions
import eu.kanade.tachiyomi.ui.home.TopLevelRoute

@Composable
fun FloatingNavBar(
    tabs: List<TopLevelRoute>,
    selectedTab: androidx.navigation3.runtime.NavKey,
    onTabClick: (TopLevelRoute) -> Unit,
    badgeProvider: @Composable (TopLevelRoute) -> (@Composable () -> Unit)?,
    capsuleHeightDp: Int = 60,
    capsuleMaxWidthDp: Int = 640,
    position: UiPreferences.FloatingNavBarPosition = UiPreferences.FloatingNavBarPosition.ABOVE,
    bottomGapDp: Int = 12,
    showLabels: Boolean = false,
) {
    val density = LocalDensity.current

    // Reserved bottom space:
    // - ABOVE: capsule height + 12dp fixed gap above the navigation-bar inset
    // - BOTTOM: capsule height + configurable bottom gap (gap sits below capsule, above screen edge)
    val reservedSpaceDp = when (position) {
        UiPreferences.FloatingNavBarPosition.ABOVE -> capsuleHeightDp + 12
        UiPreferences.FloatingNavBarPosition.BOTTOM -> capsuleHeightDp + bottomGapDp
    }

    // Container reserves space at bottom; content scrolls behind it (no background)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(reservedSpaceDp.dp)
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
    ) {
        // BoxWithConstraints provides constraints.maxWidth in pixels; convert to Dp
        BoxWithConstraints {
            val availableWidthPx = constraints.maxWidth
            val availableWidth = with(density) { availableWidthPx.toDp() }
            val minCapsuleWidth = 280.dp
            val effectiveMaxWidth = minOf(
                capsuleMaxWidthDp.dp,
                (availableWidth - 48.dp).coerceAtLeast(minCapsuleWidth),
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(min = minCapsuleWidth, max = effectiveMaxWidth)
                        .padding(horizontal = 24.dp)
                        .height(capsuleHeightDp.dp),
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    tonalElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = tab == selectedTab
                            val options = tab.options(isSelected)
                            val badge = badgeProvider(tab)

                            NavBarItem(
                                modifier = Modifier.weight(1f),
                                tab = tab,
                                isSelected = isSelected,
                                options = options,
                                badge = badge,
                                onClick = { onTabClick(tab) },
                                showLabels = showLabels,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavBarItem(
    modifier: Modifier = Modifier,
    tab: TopLevelRoute,
    isSelected: Boolean,
    options: TabOptions,
    badge: (@Composable () -> Unit)?,
    onClick: () -> Unit,
    showLabels: Boolean = false,
) {
    Box(
        modifier = modifier
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = options.title
                selected = isSelected
            },
    ) {
        // Pill and content share a Box so the active pill sits behind the icon/label
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            // Active pill indicator - solid primary fill
            if (isSelected) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    // Empty - solid accent pill background
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Icon with badge
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .wrapContentSize(Alignment.Center),
                ) {
                    Icon(
                        painter = options.icon,
                        contentDescription = options.title,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )

                    badge?.let {
                        Badge(
                            modifier = Modifier.align(Alignment.TopEnd),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            it()
                        }
                    }
                }

                // Label (conditionally shown)
                if (showLabels) {
                    Text(
                        text = options.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
