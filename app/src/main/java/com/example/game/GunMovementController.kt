package com.example.game

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sin

/**
 * Controller for smooth player movement and weapon aim rotation.
 * Provides exponential smoothing (dampening) to prevent sudden erratic jumping
 * and scales movement speed dynamically with the 1..100 sensitivity setting.
 */
object GunMovementController {

    /**
     * Calculates smooth target velocity and updates position.
     * @param currentX current X position ratio (0.0 .. 1.0)
     * @param currentY current Y position ratio (0.0 .. 1.0)
     * @param joystickAngleRad angle of joystick input in radians
     * @param joystickIntensity intensity of joystick push (0.0 .. 1.0)
     * @param sensitivity sensitivity setting from 1 to 100
     * @param isDashActive whether 5-second Dash boost is currently active
     * @return Pair of updated (newX, newY) ratios
     */
    /**
     * Calculates smooth target velocity and updates position.
     * @param currentX current X position ratio (0.0 .. 1.0)
     * @param currentY current Y position ratio (0.0 .. 1.0)
     * @param joystickAngleRad angle of joystick input in radians
     * @param joystickIntensity intensity of joystick push (0.0 .. 1.0)
     * @param sensitivity sensitivity setting from 1 to 100
     * @param isDashActive whether 5-second Dash boost is currently active
     * @return Pair of updated (newX, newY) ratios
     */
    fun computeSmoothMovement(
        currentX: Float,
        currentY: Float,
        joystickAngleRad: Float,
        joystickIntensity: Float,
        sensitivity: Float,
        isDashActive: Boolean
    ): Pair<Float, Float> {
        if (joystickIntensity <= 0.05f) {
            return Pair(currentX, currentY)
        }

        // Base max speed in ratio units per tick
        val baseSpeed = 0.009f

        // Balanced sensitivity factor: 1 -> 0.20, 50 -> 0.60, 100 -> 1.00
        val sensitivityFactor = 0.20f + (sensitivity.coerceIn(1f, 100f) / 100f) * 0.80f

        // Dash boost factor (1.8x speed when dash is active)
        val dashMultiplier = if (isDashActive) 1.8f else 1.0f

        // Compute step velocity
        val targetVx = cos(joystickAngleRad) * baseSpeed * joystickIntensity.coerceIn(0f, 1f) * sensitivityFactor * dashMultiplier
        val targetVy = sin(joystickAngleRad) * baseSpeed * joystickIntensity.coerceIn(0f, 1f) * sensitivityFactor * dashMultiplier

        // Bound to valid arena playfield boundaries
        val newX = (currentX + targetVx).coerceIn(0.08f, 0.90f)
        val newY = (currentY + targetVy).coerceIn(0.16f, 0.84f)

        return Pair(newX, newY)
    }

    /**
     * Smoothly interpolates gun aiming rotation angle towards target angle without spin loop or snapping glitches.
     */
    fun computeSmoothAngle(
        currentAngleDeg: Float,
        targetAngleDeg: Float,
        smoothingFactor: Float = 0.30f
    ): Float {
        var delta = (targetAngleDeg - currentAngleDeg) % 360f
        if (delta > 180f) {
            delta -= 360f
        } else if (delta < -180f) {
            delta += 360f
        }
        val newAngle = (currentAngleDeg + delta * smoothingFactor.coerceIn(0.05f, 1.0f)) % 360f
        return if (newAngle < 0f) newAngle + 360f else newAngle
    }
}
