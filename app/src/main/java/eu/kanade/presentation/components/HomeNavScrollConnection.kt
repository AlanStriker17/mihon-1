package eu.kanade.presentation.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlin.math.abs

class HomeNavScrollConnection(
    private val onHide: () -> Unit,
    private val onShow: () -> Unit,
    private val scrollThresholdPx: Float,
) : NestedScrollConnection {

    private var accumulatedScroll = 0f
    private var lastDirection = 0 // -1 = up, 1 = down
    private var actionTriggered = false

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        // Only handle user input scroll (touch, drag)
        if (source == NestedScrollSource.UserInput) {
            val deltaY = available.y
            if (deltaY != 0f) {
                processScroll(deltaY)
            }
        }
        return Offset.Zero // Don't consume scroll
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        // Also check post-scroll for any remaining
        if (source == NestedScrollSource.UserInput) {
            val deltaY = available.y
            if (deltaY != 0f) {
                processScroll(deltaY)
            }
        }
        return Offset.Zero
    }

    private fun processScroll(deltaY: Float) {
        // deltaY > 0 = scrolling DOWN (content moving up)
        // deltaY < 0 = scrolling UP (content moving down)
        val direction = if (deltaY > 0f) 1 else -1

        // Reset accumulation if direction changed
        if (direction != lastDirection) {
            accumulatedScroll = 0f
            actionTriggered = false
        }

        accumulatedScroll += abs(deltaY)
        lastDirection = direction

        // Trigger action only after minimum scroll and not already triggered
        if (accumulatedScroll >= scrollThresholdPx && !actionTriggered) {
            if (direction == 1) {
                onHide() // Scrolling down -> hide nav
            } else {
                onShow() // Scrolling up -> show nav
            }
            actionTriggered = true
        }
    }

    override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
        // Fling handling removed for stability
        return androidx.compose.ui.unit.Velocity.Zero
    }

    override suspend fun onPostFling(
        consumed: androidx.compose.ui.unit.Velocity,
        available: androidx.compose.ui.unit.Velocity,
    ): androidx.compose.ui.unit.Velocity {
        return androidx.compose.ui.unit.Velocity.Zero
    }
}
