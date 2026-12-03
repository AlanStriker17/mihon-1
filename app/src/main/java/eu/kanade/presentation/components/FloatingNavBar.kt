package eu.kanade.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
) {
    val density = LocalDensity.current

    // 64dp capsule + 12dp gap above the navigation-bar inset = 76dp reserved while shown.
    val hideDistancePx = with(density) { 76.dp.roundToPx() }
    val enterDuration = if (reducedMotion) 0 else 200
    val exitDuration = if (reducedMotion) 0 else 200

    // AnimatedVisibility fully removes the capsule from composition when hidden, so content
    // reclaims the reserved space (no empty gap) and returns correctly when shown again.
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(enterDuration, easing = FastOutSlowInEasing)) +
            slideInVertically(
                initialOffsetY = { -hideDistancePx },
                animationSpec = tween(enterDuration, easing = FastOutSlowInEasing),
            ),
        exit = fadeOut(animationSpec = tween(exitDuration, easing = LinearOutSlowInEasing)) +
            slideOutVertically(
                targetOffsetY = { hideDistancePx },
                animationSpec = tween(exitDuration, easing = LinearOutSlowInEasing),
            ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(64.dp),
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 4.dp,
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
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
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
