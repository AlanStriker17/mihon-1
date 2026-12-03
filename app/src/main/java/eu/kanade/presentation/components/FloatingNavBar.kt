package eu.kanade.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.home.TabOptions
import eu.kanade.tachiyomi.ui.home.TopLevelRoute
import mihon.icons.materialsymbols.MaterialSymbols
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun FloatingNavBar(
    tabs: List<TopLevelRoute>,
    selectedTab: androidx.navigation3.runtime.NavKey,
    onTabClick: (TopLevelRoute) -> Unit,
    visible: Boolean,
    reducedMotion: Boolean,
    badgeProvider: @Composable (TopLevelRoute) -> (@Composable () -> Unit)?,
) {
    // Density for dp-to-px conversion (only for hide distance in graphicsLayer)
    val density = LocalDensity.current

    // Fixed-height container: 56dp capsule + 16dp bottom gap = 72dp reserved space
    // This container stays in composition - no content jump
    val hideDistancePx = with(density) { 72.dp.toPx() }

    // Outer fixed container (dp-based, stays in composition)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
    ) {
        // Inner animated box (fillMaxSize, animated via graphicsLayer)
        val animatedTranslationY by animateFloatAsState(
            targetValue = if (visible) 0f else hideDistancePx,
            animationSpec = if (reducedMotion) {
                snap()
            } else {
                tween(
                    durationMillis = if (visible) 150 else 200,
                    easing = if (visible) FastOutSlowInEasing else LinearOutSlowInEasing,
                )
            },
            label = "navBarTranslationY",
        )

        val animatedAlpha by animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = if (reducedMotion) {
                snap()
            } else {
                tween(
                    durationMillis = if (visible) 150 else 200,
                    easing = if (visible) FastOutSlowInEasing else LinearOutSlowInEasing,
                )
            },
            label = "navBarAlpha",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .graphicsLayer {
                    translationY = animatedTranslationY
                    alpha = animatedAlpha
                },
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .align(Alignment.BottomCenter),
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                        )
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
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Active pill indicator (behind icon + label)
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .padding(horizontal = 8.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        // Empty - just the colored pill background
                    }
                }
            }

            // Icon with badge
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .wrapContentSize(Alignment.Center),
            ) {
                Icon(
                    painter = options.icon,
                    contentDescription = options.title,
                    tint = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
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

            // Label
            Text(
                text = options.title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
