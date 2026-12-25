package com.v2ray.ang.ui.main

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.enums.QuickRoutingMode

private val CockpitBackground = Color(0xFF07131F)
private val CockpitSurface = Color(0xFF102233)
private val CockpitCyan = Color(0xFF62E7F5)
private val CockpitMint = Color(0xFF71F5BB)
private val CockpitMuted = Color(0xFF9BB3C1)

@Composable
fun HomeCockpitPanel(
    isRunning: Boolean,
    isTesting: Boolean,
    selectedServerName: String?,
    selectedDelayMillis: Long?,
    nodeCount: Int,
    routingMode: QuickRoutingMode,
    showFastestFive: Boolean,
    onRoutingModeSelected: (QuickRoutingMode) -> Unit,
    onTestAll: () -> Unit,
    onFastestFive: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "cockpit-sweep")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cockpit-sweep-position",
    )
    val status = stringResource(if (isRunning) R.string.home_cockpit_connected else R.string.home_cockpit_disconnected)
    val latencyText = when {
        selectedDelayMillis == null || selectedDelayMillis == 0L -> stringResource(R.string.home_latency_unknown)
        selectedDelayMillis < 0L -> stringResource(R.string.home_latency_timeout)
        else -> stringResource(R.string.home_latency_value, selectedDelayMillis)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CockpitBackground)
            .border(1.dp, CockpitCyan.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
    ) {
        Canvas(Modifier.matchParentSize()) {
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(Color(0xFF163245).copy(alpha = 0.38f), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(Color(0xFF163245).copy(alpha = 0.38f), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
            val cx = size.width * 0.86f
            val cy = size.height * 0.22f
            listOf(34f, 57f, 80f).forEach { radius ->
                drawCircle(
                    color = CockpitCyan.copy(alpha = 0.20f),
                    radius = radius.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()))),
                )
            }
            val scanX = size.width * sweep
            drawLine(
                color = CockpitCyan.copy(alpha = 0.18f),
                start = Offset(scanX, 0f),
                end = Offset(scanX - size.height * 0.38f, size.height),
                strokeWidth = 1.5.dp.toPx(),
            )
            drawLine(
                color = CockpitCyan.copy(alpha = 0.32f),
                start = Offset(size.width * 0.68f, size.height * 0.43f),
                end = Offset(size.width, size.height * 0.43f),
                strokeWidth = 1.dp.toPx(),
            )
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(if (isRunning) CockpitMint else CockpitCyan))
                Spacer(Modifier.width(7.dp))
                Text(
                    text = stringResource(R.string.home_cockpit_title),
                    color = CockpitCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                )
                Spacer(Modifier.weight(1f))
                Text(status, color = if (isRunning) CockpitMint else CockpitMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                stringResource(R.string.home_cockpit_heading),
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
            )
            Text(
                text = selectedServerName ?: stringResource(R.string.home_cockpit_no_node),
                color = CockpitMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                RoutingModeChip(QuickRoutingMode.DIRECT, routingMode, Modifier.weight(1f), onRoutingModeSelected)
                RoutingModeChip(QuickRoutingMode.GLOBAL, routingMode, Modifier.weight(1f), onRoutingModeSelected)
                RoutingModeChip(QuickRoutingMode.RULES, routingMode, Modifier.weight(1f), onRoutingModeSelected)
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TelemetryBlock(
                    label = stringResource(R.string.home_cockpit_nodes),
                    value = nodeCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                TelemetryBlock(
                    label = stringResource(R.string.home_cockpit_latency),
                    value = latencyText,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onTestAll,
                    enabled = !isTesting,
                    modifier = Modifier.height(36.dp),
                    contentPadding = ButtonDefaults.ContentPadding,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF123A4D),
                        contentColor = CockpitCyan,
                        disabledContainerColor = Color(0xFF102233),
                        disabledContentColor = CockpitMuted,
                    ),
                ) {
                    Text(stringResource(if (isTesting) R.string.home_cockpit_testing else R.string.home_cockpit_test), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))
            Surface(
                onClick = onFastestFive,
                shape = RoundedCornerShape(12.dp),
                color = if (showFastestFive) Color(0xFF124137) else CockpitSurface,
                border = BorderStroke(1.dp, if (showFastestFive) CockpitMint.copy(alpha = 0.85f) else CockpitCyan.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth().height(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(if (showFastestFive) R.string.home_cockpit_show_all else R.string.home_cockpit_fastest_five),
                        color = if (showFastestFive) CockpitMint else Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutingModeChip(
    mode: QuickRoutingMode,
    selectedMode: QuickRoutingMode,
    modifier: Modifier,
    onSelect: (QuickRoutingMode) -> Unit,
) {
    val isSelected = mode == selectedMode
    val labelRes = when (mode) {
        QuickRoutingMode.DIRECT -> R.string.home_mode_direct
        QuickRoutingMode.GLOBAL -> R.string.home_mode_global
        QuickRoutingMode.RULES -> R.string.home_mode_rules
    }
    Surface(
        onClick = { onSelect(mode) },
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) Color(0xFF155266) else CockpitSurface,
        border = BorderStroke(1.dp, if (isSelected) CockpitCyan else CockpitCyan.copy(alpha = 0.18f)),
        modifier = modifier
            .height(35.dp)
            .semantics(mergeDescendants = true) { selected = isSelected },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                stringResource(labelRes),
                color = if (isSelected) Color.White else CockpitMuted,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun TelemetryBlock(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, color = CockpitMuted, fontSize = 10.sp, letterSpacing = 0.5.sp)
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
