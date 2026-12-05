package eu.kanade.presentation.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.manga.components.MangaCover
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Keep
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.BadgeGroup
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.selectedBackground
import tachiyomi.domain.manga.model.MangaCover as MangaCoverModel

object RefinedMangaCardDefaults {
    val GridHorizontalSpacer = 12.dp
    val GridVerticalSpacer = 12.dp
    val ListItemHeight = 72.dp
    val CoverAspectRatio = 0.71f
    val CoverRadius = 8.dp
    val CardElevation = 2.dp
    val CardHoverElevation = 8.dp
}

@Composable
fun RefinedMangaCompactGridItem(
    coverData: MangaCoverModel,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    isSelected: Boolean = false,
    coverAlpha: Float = 1f,
    coverBadgeStart: @Composable (RowScope.() -> Unit)? = null,
    coverBadgeEnd: @Composable (RowScope.() -> Unit)? = null,
    onClickContinueReading: (() -> Unit)? = null,
    showContinueReading: Boolean = false,
) {
    val selectedAlpha = if (isSelected) 0.6f else coverAlpha

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(RefinedMangaCardDefaults.CoverAspectRatio)
            .clip(RoundedCornerShape(RefinedMangaCardDefaults.CoverRadius))
            .shadow(RefinedMangaCardDefaults.CardElevation, RoundedCornerShape(RefinedMangaCardDefaults.CoverRadius))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .selectedOutline(isSelected = isSelected, color = MaterialTheme.colorScheme.primary)
            .alpha(selectedAlpha),
    ) {
        val contentColor = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            LocalContentColor.current
        }
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            MangaGridCover(
                cover = {
                    MangaCover.Book(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxSize()
                            .clip(RoundedCornerShape(RefinedMangaCardDefaults.CoverRadius)),
                        data = coverData,
                    )
                },
                badgesStart = coverBadgeStart,
                badgesEnd = coverBadgeEnd,
                content = {
                    if (showContinueReading && onClickContinueReading != null) {
                        ContinueReadingButton(
                            onClick = onClickContinueReading,
                            modifier = Modifier
                                .padding(8.dp)
                                .align(Alignment.BottomEnd),
                        )
                    }
                },
            )

            if (title.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.6f to Color(0xCC000000),
                                1f to Color(0xFF000000),
                            ),
                        )
                        .clip(RoundedCornerShape(bottomStart = RefinedMangaCardDefaults.CoverRadius, bottomEnd = RefinedMangaCardDefaults.CoverRadius)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text(
                            text = title,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                shadow = Shadow(
                                    color = Color.Black,
                                    blurRadius = 4f,
                                ),
                            ),
                        )
                        subtitle?.let {
                            Text(
                                text = it,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.8f),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RefinedMangaComfortableGridItem(
    coverData: MangaCoverModel,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    isSelected: Boolean = false,
    coverAlpha: Float = 1f,
    coverBadgeStart: @Composable (RowScope.() -> Unit)? = null,
    coverBadgeEnd: @Composable (RowScope.() -> Unit)? = null,
    onClickContinueReading: (() -> Unit)? = null,
    showContinueReading: Boolean = false,
) {
    val selectedAlpha = if (isSelected) 0.6f else coverAlpha

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .shadow(RefinedMangaCardDefaults.CardElevation, RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .selectedOutline(isSelected = isSelected, color = MaterialTheme.colorScheme.primary)
            .alpha(selectedAlpha),
    ) {
        val contentColor = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            LocalContentColor.current
        }
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(RefinedMangaCardDefaults.CoverAspectRatio)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
            ) {
                MangaGridCover(
                    cover = {
                        MangaCover.Book(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(RefinedMangaCardDefaults.CoverAspectRatio)
                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                            data = coverData,
                        )
                    },
                    badgesStart = coverBadgeStart,
                    badgesEnd = coverBadgeEnd,
                    content = {
                        if (showContinueReading && onClickContinueReading != null) {
                            ContinueReadingButton(
                                onClick = onClickContinueReading,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .align(Alignment.BottomEnd),
                            )
                        }
                    },
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
            ) {
                Text(
                    text = title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    ),
                )
                subtitle?.let {
                    Text(
                        text = it,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun RefinedMangaListItem(
    coverData: MangaCoverModel,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    isSelected: Boolean = false,
    coverAlpha: Float = 1f,
    badge: @Composable (RowScope.() -> Unit)? = null,
    onClickContinueReading: (() -> Unit)? = null,
    onArchiveClick: (() -> Unit)? = null,
) {
    val selectedAlpha = if (isSelected) 0.6f else coverAlpha

    Row(
        modifier = Modifier
            .height(RefinedMangaCardDefaults.ListItemHeight)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .shadow(1.dp, RoundedCornerShape(12.dp))
            .selectedBackground(isSelected)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .alpha(selectedAlpha),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val contentColor = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            LocalContentColor.current
        }
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            MangaCover.Square(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)),
                data = coverData,
            )

            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    ),
                )
                subtitle?.let {
                    Text(
                        text = it,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }

            badge?.let {
                BadgeGroup(content = it)
            }

            if (onClickContinueReading != null) {
                ContinueReadingButton(
                    onClick = onClickContinueReading,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            onArchiveClick?.let {
                IconButton(
                    onClick = it,
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Keep,
                        contentDescription = stringResource(MR.strings.action_archive),
                    )
                }
            }
        }
    }
}

@Composable
private fun MangaGridCover(
    modifier: Modifier = Modifier,
    cover: @Composable BoxScope.() -> Unit = {},
    badgesStart: (@Composable RowScope.() -> Unit)? = null,
    badgesEnd: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable (BoxScope.() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(RefinedMangaCardDefaults.CoverAspectRatio),
    ) {
        cover()
        content?.invoke(this)
        if (badgesStart != null) {
            BadgeGroup(
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.TopStart),
                content = badgesStart,
            )
        }

        if (badgesEnd != null) {
            BadgeGroup(
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.TopEnd),
                content = badgesEnd,
            )
        }
    }
}

@Composable
private fun ContinueReadingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledIconButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
            contentColor = contentColorFor(MaterialTheme.colorScheme.primaryContainer),
        ),
        modifier = modifier.size(36.dp),
    ) {
        Icon(
            imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
            contentDescription = stringResource(MR.strings.action_resume),
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun Modifier.selectedOutline(
    isSelected: Boolean,
    color: Color,
) = drawBehind { if (isSelected) drawRect(color = color, style = Stroke(width = 2f * density)) }