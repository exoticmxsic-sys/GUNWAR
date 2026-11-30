package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/**
 * Advanced Procedural Cyber Grid Background Engine.
 *
 * Implements user requirements:
 * 1. Dual-layer grid (Small subtle grids + Big prominent grids with glowing node crosshairs).
 * 2. Continuous multi-stop smooth color transition:
 *    Sky Blue (आसमानी सा: 0xFF0099CC) -> Emerald Green (हरा: 0xFF00C853) ->
 *    Warm Orange (नारंगी: 0xFFFF8F00) -> Crimson Danger Red (लाल: 0xFFD50000).
 * 3. Deep corner dark vignette with centered ambient radial illumination.
 * 4. Subtle animated cyber wave / breathing glow shimmer that brings the arena alive.
 */
@Composable
fun ProceduralGridBackground(
    targetColor: Color = Color(0xFF0099CC),
    heatLevel: Float = 0f, // 0.0f (Cool Sky Blue) to 1.0f (Full Danger Red)
    gridStyleVariant: Int = 0, // 0..3: random style each game session
    gridSizeDp: Float = 44f,
    subdivisions: Int = 3,
    gridOpacity: Float = 0.35f,
    modifier: Modifier = Modifier
) {
    // Continuous 4-stage color spectrum (matching exact deep teal of 1793373942494.png)
    val skyBlue = Color(0xFF0B6A78)
    val emeraldGreen = Color(0xFF00B050)
    val amberOrange = Color(0xFFFF8500)
    val crimsonRed = Color(0xFFD50000)

    val clampedHeat = heatLevel.coerceIn(0f, 1f)

    val continuousColor = when {
        clampedHeat <= 0.33f -> {
            val fraction = (clampedHeat / 0.33f).coerceIn(0f, 1f)
            lerp(skyBlue, emeraldGreen, fraction)
        }
        clampedHeat <= 0.66f -> {
            val fraction = ((clampedHeat - 0.33f) / 0.33f).coerceIn(0f, 1f)
            lerp(emeraldGreen, amberOrange, fraction)
        }
        else -> {
            val fraction = ((clampedHeat - 0.66f) / 0.34f).coerceIn(0f, 1f)
            lerp(amberOrange, crimsonRed, fraction)
        }
    }

    // If situational targetColor is provided (e.g. Danger Red on low HP, Victory Green, or Heated Amber), use targetColor; otherwise follow continuousColor spectrum
    val effectiveColor = if (targetColor != Color(0xFF0099CC) && targetColor != skyBlue) {
        targetColor
    } else {
        continuousColor
    }

    val animatedBaseColor by animateColorAsState(
        targetValue = effectiveColor,
        animationSpec = tween(durationMillis = 400),
        label = "grid_bg_continuous_color"
    )

    // Gentle ambient breathing animation for subtle live cyber arena feel
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_grid_anim")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_pulse_glow"
    )
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_wave"
    )
    val dataPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "data_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val cx = width / 2f
        val cy = height / 2f
        val radius = Math.max(width, height) * 0.72f * pulseGlow

        // 1. Center Radiant Aura vs Dark Corner Vignette
        val centerAura = Color(
            red = (animatedBaseColor.red + 0.16f).coerceIn(0f, 1f),
            green = (animatedBaseColor.green + 0.16f).coerceIn(0f, 1f),
            blue = (animatedBaseColor.blue + 0.16f).coerceIn(0f, 1f),
            alpha = 1f
        )
        val deepCorner = Color(
            red = (animatedBaseColor.red * 0.38f).coerceIn(0f, 1f),
            green = (animatedBaseColor.green * 0.38f).coerceIn(0f, 1f),
            blue = (animatedBaseColor.blue * 0.38f).coerceIn(0f, 1f),
            alpha = 1f
        )

        val radialGradient = Brush.radialGradient(
            colors = listOf(centerAura, animatedBaseColor, deepCorner),
            center = Offset(cx, cy),
            radius = radius
        )
        drawRect(brush = radialGradient, size = size)

        // 2. Dual-Layer Grid Geometry (Soft and Non-Sharp)
        val majorSize = maxOf(1f, gridSizeDp.dp.toPx())
        val minorSize = maxOf(1f, majorSize / subdivisions.coerceAtLeast(1))

        if (majorSize <= 0f || minorSize <= 0f) return@Canvas

        val minorColor = Color.White.copy(alpha = (gridOpacity * 0.16f).coerceIn(0f, 1f))
        val majorColor = Color.White.copy(alpha = (gridOpacity * 0.55f).coerceIn(0f, 1f))
        val nodeGlowColor = Color.White.copy(alpha = (gridOpacity * 0.60f).coerceIn(0f, 1f))

        // A. Subtle Minor Lines (Soft background structure)
        var mx = 0f
        while (mx <= width) {
            drawLine(
                color = minorColor,
                start = Offset(mx, 0f),
                end = Offset(mx, height),
                strokeWidth = 1f
            )
            mx += minorSize
        }
        var my = 0f
        while (my <= height) {
            drawLine(
                color = minorColor,
                start = Offset(0f, my),
                end = Offset(width, my),
                strokeWidth = 1f
            )
            my += minorSize
        }

        // B. Major Grid Lines
        var bx = 0f
        while (bx <= width) {
            drawLine(
                color = majorColor,
                start = Offset(bx, 0f),
                end = Offset(bx, height),
                strokeWidth = 1.4f
            )
            bx += majorSize
        }
        var by = 0f
        while (by <= height) {
            drawLine(
                color = majorColor,
                start = Offset(0f, by),
                end = Offset(width, by),
                strokeWidth = 1.4f
            )
            by += majorSize
        }

        // C. Procedural Style Variants (New style on each game session without being overly sharp)
        val variant = (gridStyleVariant % 4).let { if (it < 0) it + 4 else it }
        when (variant) {
            0 -> {
                // Style 0: Glowing Node Crosshairs at Major Grid Intersections
                bx = 0f
                while (bx <= width) {
                    by = 0f
                    while (by <= height) {
                        drawLine(
                            color = nodeGlowColor,
                            start = Offset(bx - 3.5f, by),
                            end = Offset(bx + 3.5f, by),
                            strokeWidth = 1.6f
                        )
                        drawLine(
                            color = nodeGlowColor,
                            start = Offset(bx, by - 3.5f),
                            end = Offset(bx, by + 3.5f),
                            strokeWidth = 1.6f
                        )
                        by += majorSize
                    }
                    bx += majorSize
                }
            }
            1 -> {
                // Style 1: Cyber Dots at Intersections + Micro Node Circles
                bx = 0f
                while (bx <= width) {
                    by = 0f
                    while (by <= height) {
                        drawCircle(
                            color = nodeGlowColor,
                            radius = 2.2f,
                            center = Offset(bx, by)
                        )
                        by += majorSize
                    }
                    bx += majorSize
                }
            }
            2 -> {
                // Style 2: Circuitry Traveling Data Pulses along major lines
                val pulseX = (dataPulse * (width + majorSize)) % (width + majorSize)
                val pulseY = (dataPulse * (height + majorSize)) % (height + majorSize)

                // Draw moving glowing nodes along horizontal lines
                var lineY = majorSize
                while (lineY < height) {
                    drawCircle(
                        color = Color(0x9900E5FF),
                        radius = 3.5f,
                        center = Offset(pulseX, lineY)
                    )
                    lineY += majorSize * 2
                }
                var lineX = majorSize
                while (lineX < width) {
                    drawCircle(
                        color = Color(0x9900E5FF),
                        radius = 3.5f,
                        center = Offset(lineX, pulseY)
                    )
                    lineX += majorSize * 2
                }
            }
            3 -> {
                // Style 3: Diagonal Tech Accents on alternating cells
                var dx = 0f
                var step = 0
                while (dx <= width) {
                    var dy = 0f
                    while (dy <= height) {
                        if ((step % 2) == 0) {
                            drawLine(
                                color = minorColor.copy(alpha = 0.12f),
                                start = Offset(dx, dy),
                                end = Offset(dx + majorSize, dy + majorSize),
                                strokeWidth = 1f
                            )
                        }
                        dy += majorSize
                        step++
                    }
                    dx += majorSize
                }
            }
        }

        // D. Gentle Ambient Cyber Shimmer Sweep (Soft, soothing beam)
        val shimmerX = (waveOffset * (width + height * 1.5f))
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = 0.05f), Color.Transparent),
                startX = shimmerX - 120f,
                endX = shimmerX + 120f
            ),
            start = Offset(shimmerX - height, 0f),
            end = Offset(shimmerX, height),
            strokeWidth = 140f
        )
    }
}
