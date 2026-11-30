package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

/**
 * 360-Degree Touch Virtual Joystick Controller
 * EXACT MATCH FOR USER IMAGE (1793373942494.png):
 * - Outer thin cyan ring with 4 directional triangle arrow points at North, South, East, West.
 * - Inner 3D spherical translucent cyan glass orb with shiny top-left specular highlight.
 */
@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onJoystickMove: (angleDegree: Float, intensity: Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 90f

    Box(
        modifier = modifier
            .size(136.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { startPos ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = startPos - center
                        val distance = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val clamped = if (distance > maxRadiusPx && distance > 0.001f) {
                            Offset((delta.x / distance) * maxRadiusPx, (delta.y / distance) * maxRadiusPx)
                        } else {
                            delta
                        }
                        knobOffset = clamped
                        if (distance > 8f) {
                            val angle = Math.toDegrees(atan2(clamped.y.toDouble(), clamped.x.toDouble())).toFloat()
                            val intensity = (distance / maxRadiusPx).coerceIn(0f, 1f)
                            onJoystickMove(angle, intensity)
                        }
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onJoystickMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onJoystickMove(0f, 0f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = change.position - center
                        val distance = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val clampedOffset = if (distance > maxRadiusPx && distance > 0.001f) {
                            Offset(
                                (delta.x / distance) * maxRadiusPx,
                                (delta.y / distance) * maxRadiusPx
                            )
                        } else {
                            delta
                        }
                        knobOffset = clampedOffset

                        if (distance > 8f) {
                            val angle = Math.toDegrees(atan2(clampedOffset.y.toDouble(), clampedOffset.x.toDouble())).toFloat()
                            val intensity = (distance / maxRadiusPx).coerceIn(0f, 1f)
                            onJoystickMove(angle, intensity)
                        } else {
                            onJoystickMove(0f, 0f)
                        }
                    }
                )
            }
            .testTag("virtual_joystick"),
        contentAlignment = Alignment.Center
    ) {
        // Outer Directional Ring Canvas with 4 Directional Triangular Arrows
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.width / 2f - 14f

            // Outer cyan glowing circular track
            drawCircle(
                color = Color(0x3300E5FF),
                radius = outerRadius,
                center = center
            )
            drawCircle(
                color = Color(0xAA00E5FF),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 2.5f)
            )

            // Inner secondary guide ring
            drawCircle(
                color = Color(0x4400E5FF),
                radius = outerRadius * 0.58f,
                center = center,
                style = Stroke(width = 1.5f)
            )

            // 4 Directional Triangular Arrowheads (North, South, East, West)
            val arrowSize = 10f
            // North
            val northPath = Path().apply {
                moveTo(center.x, center.y - outerRadius - arrowSize - 1f)
                lineTo(center.x - arrowSize * 0.8f, center.y - outerRadius + 2f)
                lineTo(center.x + arrowSize * 0.8f, center.y - outerRadius + 2f)
                close()
            }
            drawPath(northPath, color = Color(0xCC00E5FF))

            // South
            val southPath = Path().apply {
                moveTo(center.x, center.y + outerRadius + arrowSize + 1f)
                lineTo(center.x - arrowSize * 0.8f, center.y + outerRadius - 2f)
                lineTo(center.x + arrowSize * 0.8f, center.y + outerRadius - 2f)
                close()
            }
            drawPath(southPath, color = Color(0xCC00E5FF))

            // West (Left)
            val westPath = Path().apply {
                moveTo(center.x - outerRadius - arrowSize - 1f, center.y)
                lineTo(center.x - outerRadius + 2f, center.y - arrowSize * 0.8f)
                lineTo(center.x - outerRadius + 2f, center.y + arrowSize * 0.8f)
                close()
            }
            drawPath(westPath, color = Color(0xCC00E5FF))

            // East (Right)
            val eastPath = Path().apply {
                moveTo(center.x + outerRadius + arrowSize + 1f, center.y)
                lineTo(center.x + outerRadius - 2f, center.y - arrowSize * 0.8f)
                lineTo(center.x + outerRadius - 2f, center.y + arrowSize * 0.8f)
                close()
            }
            drawPath(eastPath, color = Color(0xCC00E5FF))
        }

        // Inner Touch Knob: 3D Spherical Translucent Cyan Glass Orb with Specular Highlight
        Box(
            modifier = Modifier
                .offset(
                    x = (knobOffset.x / 2.7f).dp,
                    y = (knobOffset.y / 2.7f).dp
                )
                .size(62.dp)
                .shadow(10.dp, CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF80DEEA), // Highlight center
                            Color(0xFF00BCD4),
                            Color(0xFF00838F),
                            Color(0xFF004D40)  // Deep shadow rim
                        )
                    ),
                    shape = CircleShape
                )
                .border(2.dp, Color(0xDD00E5FF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Crescent Specular Highlight at top-left
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = 9f,
                    center = Offset(size.width * 0.34f, size.height * 0.32f)
                )
            }
        }
    }
}

/**
 * Minimalist Dual Vertical Cyan Glowing Bars for Pause Button
 * EXACT MATCH FOR USER IMAGE (1793373942494.png, bottom-left under joystick)
 */
@Composable
fun HUDPauseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clickable { onClick() }
            .padding(8.dp)
            .testTag("pause_button"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(2) {
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .height(26.dp)
                    .shadow(8.dp, RoundedCornerShape(3.5.dp), ambientColor = Color(0xFF00E5FF), spotColor = Color(0xFF00E5FF))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF00E5FF), Color(0xFF0091EA))
                        ),
                        shape = RoundedCornerShape(3.5.dp)
                    )
                    .border(0.8.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(3.5.dp))
            )
        }
    }
}

/**
 * Action Controls cluster (FIRE, DASH, RELOAD)
 * EXACT MATCH FOR USER IMAGE (1793373942494.png):
 * - Large neon glowing cyan circular Fire button with gun silhouette + "FIRE" + 4-pointed white star gleam.
 * - Angled pill/capsule Dash button with triple speed chevrons ">>>" + "DASH".
 * - Circular cyan Reload button with circular arrows "↻" + "RELOAD".
 */
@Composable
fun GameplayActionButtons(
    isFiring: Boolean,
    isDashActive: Boolean = false,
    dashActiveSecondsRemaining: Float = 0f,
    dashCooldownSecondsRemaining: Int = 0,
    isReloading: Boolean = false,
    reloadProgress: Float = 0f,
    isFullSupplyReloading: Boolean = false,
    supplyReloadSecondsRemaining: Float = 0f,
    onFirePress: () -> Unit,
    onDashPress: () -> Unit,
    onReloadPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fireScale by animateFloatAsState(
        targetValue = if (isFiring) 1.10f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "fire_scale"
    )

    Box(
        modifier = modifier.wrapContentSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        // Upper-Left: DASH Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-88).dp, y = (-74).dp)
        ) {
            HUDDashButton(
                isActive = isDashActive,
                activeSecRemaining = dashActiveSecondsRemaining,
                cooldownSecRemaining = dashCooldownSecondsRemaining,
                onClick = onDashPress
            )
        }

        // Lower-Left: RELOAD Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-88).dp, y = (4).dp)
        ) {
            HUDReloadButton(
                isReloading = isReloading,
                reloadProgress = reloadProgress,
                isFullSupplyReloading = isFullSupplyReloading,
                supplyReloadSecondsRemaining = supplyReloadSecondsRemaining,
                onClick = onReloadPress
            )
        }

        // Main Bottom-Right: HUGE GLOWING NEON FIRE BUTTON
        HUDFireButton(
            scale = fireScale,
            onClick = onFirePress
        )
    }
}

/**
 * Large Glowing Neon Cyan FIRE Button
 * EXACT MATCH FOR USER IMAGE (1793373942494.png):
 * - Outer neon cyan glowing ring.
 * - Center handgun silhouette with muzzle spark rays.
 * - "FIRE" italic bold typography.
 * - 4-pointed white sparkle star in bottom-right corner.
 */
@Composable
fun HUDFireButton(
    scale: Float,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(102.dp)
            .scale(scale)
            .clickable { onClick() }
            .testTag("fire_button"),
        contentAlignment = Alignment.Center
    ) {
        // Outer Neon Glow Ring Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val ringRadius = size.width / 2f - 6f

            // Cyan ambient outer glow
            drawCircle(
                color = Color(0x5500E5FF),
                radius = ringRadius + 4f,
                center = center
            )

            // Bright Neon Cyan Border Ring
            drawCircle(
                color = Color(0xFF00E5FF),
                radius = ringRadius,
                center = center,
                style = Stroke(width = 3.5.dp.toPx())
            )

            // 4-Pointed Sparkle Star at Bottom-Right (x: 88%, y: 88%)
            val starCenter = Offset(size.width * 0.88f, size.height * 0.88f)
            val starRadius = 9f
            val starPath = Path().apply {
                moveTo(starCenter.x, starCenter.y - starRadius)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x + starRadius, starCenter.y)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x, starCenter.y + starRadius)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x - starRadius, starCenter.y)
                quadraticBezierTo(starCenter.x, starCenter.y, starCenter.x, starCenter.y - starRadius)
                close()
            }
            drawPath(starPath, color = Color.White)
        }

        // Inner Glass Circle Container
        Box(
            modifier = Modifier
                .size(86.dp)
                .shadow(12.dp, CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00B4D8),
                            Color(0xFF0077B6),
                            Color(0xFF023E8A),
                            Color(0xFF001F2B)
                        )
                    ),
                    shape = CircleShape
                )
                .border(1.5.dp, Color(0x88FFFFFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Handgun Silhouette Icon Canvas with Muzzle Sparks
                Canvas(
                    modifier = Modifier
                        .size(width = 46.dp, height = 28.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    // Gun Body Path (Pistol Silhouette)
                    val gunPath = Path().apply {
                        // Slide & Barrel
                        moveTo(w * 0.16f, h * 0.18f)
                        lineTo(w * 0.72f, h * 0.18f)
                        lineTo(w * 0.72f, h * 0.44f)
                        lineTo(w * 0.50f, h * 0.44f)
                        // Trigger guard & grip
                        lineTo(w * 0.42f, h * 0.60f)
                        lineTo(w * 0.38f, h * 0.92f)
                        lineTo(w * 0.18f, h * 0.88f)
                        lineTo(w * 0.24f, h * 0.46f)
                        lineTo(w * 0.16f, h * 0.42f)
                        close()
                    }
                    drawPath(gunPath, color = Color(0xFFE0F7FA))

                    // Front Barrel Tip
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.70f, h * 0.22f),
                        size = Size(w * 0.08f, h * 0.18f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )

                    // 3 Muzzle Blast Spark Rays
                    val tipX = w * 0.82f
                    val tipY = h * 0.28f
                    drawLine(Color.White, Offset(tipX, tipY), Offset(tipX + 8f, tipY - 8f), strokeWidth = 2.5f)
                    drawLine(Color(0xFF80DEEA), Offset(tipX, tipY), Offset(tipX + 11f, tipY), strokeWidth = 2.5f)
                    drawLine(Color.White, Offset(tipX, tipY), Offset(tipX + 8f, tipY + 8f), strokeWidth = 2.5f)
                }

                Spacer(modifier = Modifier.height(2.dp))

                // "FIRE" Stencil / Italic Typography
                Text(
                    text = "FIRE",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

/**
 * DASH Button with Speed Chevrons ">>>" + "DASH"
 * EXACT MATCH FOR USER IMAGE (1793373942494.png)
 */
@Composable
fun HUDDashButton(
    isActive: Boolean,
    dashEnergy: Float = 100f,
    activeSecRemaining: Float = 0f,
    cooldownSecRemaining: Int = 0,
    onClick: () -> Unit
) {
    val lowEnergy = dashEnergy < 10f
    val bgBrush = when {
        isActive -> Brush.radialGradient(listOf(Color(0xFF00E5FF), Color(0xFF0091EA)))
        lowEnergy -> Brush.verticalGradient(listOf(Color(0xFF261010), Color(0xFF140808)))
        else -> Brush.verticalGradient(listOf(Color(0xFF0C4D5D), Color(0xFF062A33)))
    }
    val borderBrush = when {
        isActive -> Brush.sweepGradient(listOf(Color(0xFF00E5FF), Color.White, Color(0xFF00E5FF)))
        lowEnergy -> Brush.verticalGradient(listOf(Color(0xFF883333), Color(0xFF552222)))
        else -> Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF0097A7)))
    }

    Box(
        modifier = Modifier
            .size(56.dp)
            .shadow(if (isActive) 12.dp else 6.dp, CircleShape)
            .background(bgBrush, CircleShape)
            .border(if (isActive) 2.5.dp else 1.8.dp, borderBrush, CircleShape)
            .clickable(enabled = !lowEnergy && !isActive) { onClick() }
            .testTag("dash_button"),
        contentAlignment = Alignment.Center
    ) {
        // Circular Stamina Arc Meter (0..100%)
        Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
            drawArc(
                color = if (isActive) Color(0xFF00E5FF) else if (lowEnergy) Color(0xFFFF1744) else Color(0xFF00E5FF),
                startAngle = -90f,
                sweepAngle = 360f * (dashEnergy / 100f).coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = 3.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isActive) {
                Text(
                    text = "${dashEnergy.roundToInt()}%",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "RUN",
                    color = Color(0xFFE0F7FA),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic
                )
            } else if (lowEnergy) {
                Text(
                    text = "${dashEnergy.roundToInt()}%",
                    color = Color(0xFFFF5252),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "WAIT",
                    color = Color.LightGray,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                // Triple Fast-Forward Chevrons ">>>" Canvas
                Canvas(modifier = Modifier.size(width = 24.dp, height = 14.dp)) {
                    val w = size.width
                    val h = size.height
                    val stroke = Stroke(width = 2.5f)

                    for (i in 0..2) {
                        val cx = w * 0.22f + (i * (w * 0.28f))
                        val p = Path().apply {
                            moveTo(cx - 4f, 2f)
                            lineTo(cx + 4f, h / 2f)
                            lineTo(cx - 4f, h - 2f)
                        }
                        drawPath(p, color = Color(0xFFE0F7FA), style = stroke)
                    }
                }

                Spacer(modifier = Modifier.height(1.dp))

                Text(
                    text = "${dashEnergy.roundToInt()}% DASH",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

/**
 * RELOAD Button with Circular Arrows "↻" + "RELOAD"
 * EXACT MATCH FOR USER IMAGE (1793373942494.png)
 */
@Composable
fun HUDReloadButton(
    isReloading: Boolean = false,
    reloadProgress: Float = 0f,
    isFullSupplyReloading: Boolean = false,
    supplyReloadSecondsRemaining: Float = 0f,
    onClick: () -> Unit
) {
    val isBusy = isReloading || isFullSupplyReloading
    val bgBrush = if (isBusy) {
        Brush.radialGradient(listOf(Color(0xFF00BCD4), Color(0xFF006064)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0C4D5D), Color(0xFF062A33)))
    }

    Box(
        modifier = Modifier
            .size(56.dp)
            .shadow(6.dp, CircleShape)
            .background(bgBrush, CircleShape)
            .border(1.8.dp, Color(0xFF00E5FF), CircleShape)
            .clickable(enabled = !isBusy) { onClick() }
            .testTag("reload_button"),
        contentAlignment = Alignment.Center
    ) {
        if (isFullSupplyReloading) {
            // 7-second Full Supply Reloading Indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${String.format(java.util.Locale.US, "%.1f", supplyReloadSecondsRemaining)}s",
                    color = Color(0xFFFFD600),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "AMMO",
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic
                )
            }
        } else if (isReloading) {
            // Normal Reload Sweep Animation
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawArc(
                    color = Color(0xFF00E5FF),
                    startAngle = -90f,
                    sweepAngle = 360f * reloadProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            Text(
                text = "...",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Circular Reload Dual Curved Arrows Canvas
                Canvas(modifier = Modifier.size(20.dp)) {
                    val radius = size.width / 2f - 2f
                    val stroke = Stroke(width = 2.5f)

                    // Top Arc
                    drawArc(
                        color = Color(0xFFE0F7FA),
                        startAngle = 30f,
                        sweepAngle = 130f,
                        useCenter = false,
                        style = stroke
                    )
                    // Bottom Arc
                    drawArc(
                        color = Color(0xFFE0F7FA),
                        startAngle = 210f,
                        sweepAngle = 130f,
                        useCenter = false,
                        style = stroke
                    )
                    // Arrowhead 1
                    val a1 = Path().apply {
                        moveTo(size.width - 2f, size.height * 0.42f)
                        lineTo(size.width + 4f, size.height * 0.60f)
                        lineTo(size.width - 6f, size.height * 0.60f)
                        close()
                    }
                    drawPath(a1, color = Color(0xFFE0F7FA))
                    // Arrowhead 2
                    val a2 = Path().apply {
                        moveTo(2f, size.height * 0.58f)
                        lineTo(-4f, size.height * 0.40f)
                        lineTo(6f, size.height * 0.40f)
                        close()
                    }
                    drawPath(a2, color = Color(0xFFE0F7FA))
                }

                Spacer(modifier = Modifier.height(1.dp))

                Text(
                    text = "RELOAD",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

/**
 * Stylized Menacing Red Skull Icon
 * EXACT MATCH FOR USER IMAGE (IMG_20261031_105201.png):
 * - Circular cyan container ring.
 * - Deep crimson skull with menacing almond eye sockets, inverted triangular nasal cavity,
 *   and 3 rounded teeth lobes at the jaw.
 */
@Composable
fun StylizedMenacingSkullIcon(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .shadow(6.dp, CircleShape)
            .background(Color(0xFF00222B), CircleShape)
            .border(2.dp, Color(0xFF00E5FF), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val w = size.width
            val h = size.height

            // 1. Skull Silhouette Base (Deep Crimson #D50000 / #C62828)
            val skullPath = Path().apply {
                // Cranium dome
                moveTo(w * 0.22f, h * 0.55f)
                // Left Temple notch
                lineTo(w * 0.16f, h * 0.46f)
                // Cranium Arch
                cubicTo(w * 0.16f, h * 0.10f, w * 0.84f, h * 0.10f, w * 0.84f, h * 0.46f)
                // Right Temple
                lineTo(w * 0.78f, h * 0.55f)
                // Right Cheekbone
                lineTo(w * 0.84f, h * 0.68f)
                // Right Jaw corner
                lineTo(w * 0.72f, h * 0.74f)
                // 3 Teeth Lobes at Jaw
                // Tooth 3 (Right)
                lineTo(w * 0.68f, h * 0.90f)
                lineTo(w * 0.58f, h * 0.76f)
                // Tooth 2 (Center)
                lineTo(w * 0.50f, h * 0.92f)
                lineTo(w * 0.42f, h * 0.76f)
                // Tooth 1 (Left)
                lineTo(w * 0.32f, h * 0.90f)
                lineTo(w * 0.28f, h * 0.74f)
                // Left Cheekbone
                lineTo(w * 0.16f, h * 0.68f)
                close()
            }

            // Dark drop shadow
            drawPath(
                path = skullPath,
                color = Color(0xFF4A0404)
            )

            // Red Skull Main Face
            drawPath(
                path = skullPath,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFE53935), Color(0xFFC62828), Color(0xFFB71C1C))
                )
            )

            // 2. Cranium Temple Crack / Fissure at Left
            val crackPath = Path().apply {
                moveTo(w * 0.16f, h * 0.46f)
                lineTo(w * 0.22f, h * 0.48f)
                lineTo(w * 0.20f, h * 0.52f)
            }
            drawPath(crackPath, color = Color(0xFF4A0404), style = Stroke(width = 1.5f))

            // 3. Menacing Angled Almond Eye Cavities (Dark Black-Crimson)
            val leftEye = Path().apply {
                moveTo(w * 0.26f, h * 0.46f)
                lineTo(w * 0.44f, h * 0.42f)
                lineTo(w * 0.42f, h * 0.58f)
                lineTo(w * 0.28f, h * 0.56f)
                close()
            }
            drawPath(leftEye, color = Color(0xFF1E0202))

            val rightEye = Path().apply {
                moveTo(w * 0.74f, h * 0.46f)
                lineTo(w * 0.56f, h * 0.42f)
                lineTo(w * 0.58f, h * 0.58f)
                lineTo(w * 0.72f, h * 0.56f)
                close()
            }
            drawPath(rightEye, color = Color(0xFF1E0202))

            // 4. Inverted Triangular Nasal Cavity
            val nose = Path().apply {
                moveTo(w * 0.50f, h * 0.52f)
                lineTo(w * 0.44f, h * 0.65f)
                lineTo(w * 0.50f, h * 0.61f)
                lineTo(w * 0.56f, h * 0.65f)
                close()
            }
            drawPath(nose, color = Color(0xFF1E0202))
        }
    }
}

/**
 * Animated Cobweb & Dangling Spider
 * EXACT MATCH FOR USER IMAGE (1793373942494.png, top-left corner):
 * - Intricate icy-white web branching from corner.
 * - Dangling spider gently swaying on its silk strand.
 */
@Composable
fun AnimatedCobwebAndSpider(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "spider_sway")
    val swayAngle by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway_angle"
    )
    val crawlOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crawl_offset"
    )

    Box(modifier = modifier.size(130.dp)) {
        // 1. Static Cobweb in Corner
        Canvas(modifier = Modifier.fillMaxSize()) {
            val webColor = Color(0x77B2EBF2)
            val stroke = Stroke(width = 1.2f)

            // Radial Silk Threads from top-left (0,0)
            val radials = listOf(
                Offset(115f, 0f),
                Offset(110f, 40f),
                Offset(95f, 80f),
                Offset(75f, 110f),
                Offset(40f, 125f),
                Offset(0f, 130f)
            )
            radials.forEach { pt ->
                drawLine(webColor, Offset.Zero, pt, strokeWidth = 1.2f)
            }

            // Concentric Sagging Web Curves connecting radials
            val steps = 5
            for (step in 1..steps) {
                val fraction = step / steps.toFloat()
                val path = Path().apply {
                    moveTo(radials[0].x * fraction, radials[0].y * fraction)
                    for (i in 1 until radials.size) {
                        val prev = radials[i - 1]
                        val curr = radials[i]
                        val midX = ((prev.x + curr.x) / 2f) * fraction * 0.88f
                        val midY = ((prev.y + curr.y) / 2f) * fraction * 0.88f
                        quadraticBezierTo(midX, midY, curr.x * fraction, curr.y * fraction)
                    }
                }
                drawPath(path, color = webColor, style = stroke)
            }
        }

        // 2. Dangling Spider hanging on silk thread (sways like pendulum)
        Box(
            modifier = Modifier
                .offset(x = 65.dp, y = (42 + crawlOffset).dp)
                .rotate(swayAngle)
        ) {
            Canvas(modifier = Modifier.size(width = 32.dp, height = 75.dp)) {
                val w = size.width
                val h = size.height

                // Silk Thread
                drawLine(
                    color = Color(0x99B2EBF2),
                    start = Offset(w / 2f, 0f),
                    end = Offset(w / 2f, h * 0.50f),
                    strokeWidth = 1.2f
                )

                val spiderCenter = Offset(w / 2f, h * 0.68f)
                val spiderColor = Color(0xFF162A32)

                // 8 Angled Bent Jointed Legs
                val legStroke = Stroke(width = 1.8f)
                val legAngles = listOf(-60f, -25f, 15f, 50f)

                // Left Legs
                legAngles.forEach { deg ->
                    val rad = Math.toRadians((180f + deg).toDouble())
                    val kneeX = spiderCenter.x + (cos(rad) * 11f).toFloat()
                    val kneeY = spiderCenter.y + (sin(rad) * 9f).toFloat()
                    val tipX = kneeX - 7f
                    val tipY = kneeY + 7f
                    val p = Path().apply {
                        moveTo(spiderCenter.x, spiderCenter.y)
                        lineTo(kneeX, kneeY)
                        lineTo(tipX, tipY)
                    }
                    drawPath(p, color = spiderColor, style = legStroke)
                }

                // Right Legs
                legAngles.forEach { deg ->
                    val rad = Math.toRadians((-deg).toDouble())
                    val kneeX = spiderCenter.x + (cos(rad) * 11f).toFloat()
                    val kneeY = spiderCenter.y + (sin(rad) * 9f).toFloat()
                    val tipX = kneeX + 7f
                    val tipY = kneeY + 7f
                    val p = Path().apply {
                        moveTo(spiderCenter.x, spiderCenter.y)
                        lineTo(kneeX, kneeY)
                        lineTo(tipX, tipY)
                    }
                    drawPath(p, color = spiderColor, style = legStroke)
                }

                // Abdomen (Large oval)
                drawOval(
                    color = spiderColor,
                    topLeft = Offset(spiderCenter.x - 6f, spiderCenter.y - 4f),
                    size = Size(12f, 15f)
                )

                // Cephalothorax (Head)
                drawCircle(
                    color = spiderColor,
                    radius = 4.5f,
                    center = Offset(spiderCenter.x, spiderCenter.y - 7f)
                )

                // Tiny glowing red eyes
                drawCircle(Color(0xFFFF1744), radius = 1.2f, center = Offset(spiderCenter.x - 2f, spiderCenter.y - 8f))
                drawCircle(Color(0xFFFF1744), radius = 1.2f, center = Offset(spiderCenter.x + 2f, spiderCenter.y - 8f))
            }
        }
    }
}
