package com.example.software_engineering.ui.timer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.software_engineering.model.TimerMode
import com.example.software_engineering.model.TimerUiState
import com.example.software_engineering.ui.theme.UpwisePrimary
import com.example.software_engineering.ui.theme.UpwiseTeal
import com.example.software_engineering.viewmodel.TimerViewModel

private val modes = listOf(TimerMode.FOCUS, TimerMode.SHORT_BREAK, TimerMode.LONG_BREAK)

@Composable
fun TimerScreen(vm: TimerViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    val ringColor by animateColorAsState(
        targetValue = when (state.mode) {
            TimerMode.FOCUS -> UpwisePrimary
            TimerMode.SHORT_BREAK -> UpwiseTeal
            TimerMode.LONG_BREAK -> Color(0xFF8B5CF6)
        },
        animationSpec = tween(400),
        label = "ringColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        Text(
            text = "Focus Timer",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(28.dp))

        // Mode chips
        ModeChips(
            currentMode = state.mode,
            onModeSelected = vm::setMode,
            activeColor = ringColor
        )

        Spacer(Modifier.height(40.dp))

        // Circular progress ring
        TimerRing(state = state, ringColor = ringColor)

        Spacer(Modifier.height(32.dp))

        // Session dots
        SessionDots(completed = state.sessionsCompleted, total = 4)

        Spacer(Modifier.height(40.dp))

        // Controls
        TimerControls(
            isRunning = state.isRunning,
            ringColor = ringColor,
            onPlayPause = { if (state.isRunning) vm.pause() else vm.start() },
            onReset = vm::reset
        )

        Spacer(Modifier.height(32.dp))

        // Info text
        val infoText = when (state.mode) {
            TimerMode.FOCUS -> "Stay focused. You've got this!"
            TimerMode.SHORT_BREAK -> "Take a quick breather."
            TimerMode.LONG_BREAK -> "Great work — enjoy a longer break."
        }
        Text(
            text = infoText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ── Mode chips ─────────────────────────────────────────────────────────────────

@Composable
private fun ModeChips(
    currentMode: TimerMode,
    onModeSelected: (TimerMode) -> Unit,
    activeColor: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(4.dp)
    ) {
        modes.forEach { mode ->
            val isSelected = mode == currentMode
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (isSelected) activeColor else Color.Transparent)
                    .clickable { onModeSelected(mode) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── Timer ring ─────────────────────────────────────────────────────────────────

@Composable
private fun TimerRing(state: TimerUiState, ringColor: Color) {
    val progress by animateFloatAsState(
        targetValue = state.secondsRemaining.toFloat() / state.mode.totalSeconds.toFloat(),
        animationSpec = tween(200),
        label = "progress"
    )

    val minutes = state.secondsRemaining / 60
    val seconds = state.secondsRemaining % 60

    val ringBg = MaterialTheme.colorScheme.surface
    val progressBrush = Brush.sweepGradient(
        listOf(ringColor.copy(alpha = 0.4f), ringColor)
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(240.dp)
            .drawBehind {
                val strokeWidth = 18.dp.toPx()
                val arcInset = strokeWidth / 2
                val arcRect = Rect(
                    offset = Offset(arcInset, arcInset),
                    size = Size(size.width - strokeWidth, size.height - strokeWidth)
                )

                // Background track
                drawArc(
                    color = ringBg,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = arcRect.topLeft,
                    size = arcRect.size,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Progress arc
                drawArc(
                    brush = progressBrush,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = arcRect.topLeft,
                    size = arcRect.size,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "%02d:%02d".format(minutes, seconds),
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = 2.sp
            )
            Text(
                text = state.mode.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ── Session dots ───────────────────────────────────────────────────────────────

@Composable
private fun SessionDots(completed: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(total) { i ->
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (i < completed % (total + 1)) UpwiseTeal
                        else MaterialTheme.colorScheme.surface
                    )
                    .border(1.dp, UpwiseTeal.copy(alpha = 0.5f), CircleShape)
            )
        }
    }
    Spacer(Modifier.height(6.dp))
    Text(
        text = "${completed} session${if (completed != 1) "s" else ""} completed",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// ── Controls ───────────────────────────────────────────────────────────────────

@Composable
private fun TimerControls(
    isRunning: Boolean,
    ringColor: Color,
    onPlayPause: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Reset button
        IconButton(
            onClick = onReset,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Reset",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(24.dp))

        // Play/Pause button — primary action
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ringColor)
                .clickable(onClick = onPlayPause)
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isRunning) "Pause" else "Start",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(Modifier.width(24.dp))

        // Spacer to balance the row
        Spacer(Modifier.size(52.dp))
    }
}
