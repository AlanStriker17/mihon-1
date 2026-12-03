package eu.kanade.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.tachiyomi.ui.home.TabOptions
import eu.kanade.tachiyomi.ui.home.TopLevelRoute

@Composable
fun FloatingNavBar(
    tabs: List<TopLevelRoute>,
    selectedTab: androidx.navigation3.runtime.NavKey,
    onTabClick: (TopLevelRoute) -> Unit,
    visible: Boolean,
    reducedMotion: Boolean,
    badgeProvider: @Composable (TopLevelRoute) -> (@Composable () -> Unit)?,
    capsuleHeightDp: Int = 85,
    capsuleMaxWidthDp: Int = 640,
) {
    val density = LocalDensity.current

    // Capsule height + 12dp gap above the navigation-bar inset = reserved space while shown
    val hideDistancePx = with(density) { (capsuleHeightDp + 12).dp.toPx() }

    // Fixed-height container stays in composition so Scaffold content height never changes
    // during auto-hide; only translationY/alpha animate via graphicsLayer (no per-frame
    // recomposition, no list/inset rebuild, no full-screen relayout on scroll).
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((capsuleHeightDp + 12).dp)
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .background(MaterialTheme.colorScheme.surface),
    ) {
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
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = animatedTranslationY
                        alpha = animatedAlpha
                    },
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
            // Active pill indicator (behind icon + label) - Option B: primaryContainer@24%
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                    ) {
                        // Empty - subtle translucent pill background
                    }
                }
            }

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
                style = MaterialTheme.typography.labelMedium,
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
