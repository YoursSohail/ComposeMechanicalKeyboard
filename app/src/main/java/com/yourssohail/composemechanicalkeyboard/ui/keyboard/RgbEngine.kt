package com.yourssohail.composemechanicalkeyboard.ui.keyboard

import androidx.compose.ui.graphics.Color
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

internal data class KeyLight(
    val color: Color,
    val intensity: Float,
)

internal data class KeyInteraction(
    val pressed: Boolean,
    val lastPressMs: Long,
    val lastReleaseMs: Long,
)

internal data class Ripple(
    val x: Float,
    val y: Float,
    val startedAtMs: Long,
    val hue: Float,
)

internal object RgbEngine {
    private const val REACTIVE_FADE_MS = 700L
    private const val RIPPLE_LIFETIME_MS = 1400L

    fun lightFor(
        key: KeySpec,
        settings: RgbSettings,
        nowMs: Long,
        interaction: KeyInteraction?,
        ripples: List<Ripple>,
        keyCenterX: Float,
        keyCenterY: Float,
        unit: Float,
        keyboardWidth: Float,
    ): KeyLight {
        if (settings.mode == RgbMode.OFF) return KeyLight(Color.Transparent, 0f)

        val pressed = interaction?.pressed == true
        val boost = if (pressed) 1.35f else 1f
        var hue = settings.hue
        var intensity = settings.brightness
        var value = settings.brightness

        when (settings.mode) {
            RgbMode.STATIC -> Unit

            RgbMode.WAVE -> {
                val position = keyCenterX / keyboardWidth.coerceAtLeast(1f)
                val phase = position * 2.6f - nowMs * 0.00035f * settings.speed
                hue = wrapHue(settings.hue + phase * 360f)
            }

            RgbMode.BREATHING -> {
                val pulse = 0.5f + 0.5f * sin(nowMs * 0.0022f * settings.speed)
                val level = 0.12f + 0.88f * pulse
                intensity = settings.brightness * level
                value = intensity
            }

            RgbMode.REACTIVE -> {
                val lastReleaseMs = interaction?.lastReleaseMs
                intensity = when {
                    pressed -> 1f
                    lastReleaseMs == null -> 0f
                    else -> (1f - (nowMs - lastReleaseMs).toFloat() / REACTIVE_FADE_MS)
                        .coerceIn(0f, 1f)
                }
                value = settings.brightness * intensity
            }

            RgbMode.RIPPLE -> {
                var waveIntensity = 0f
                var hueShift = 0f

                for (ripple in ripples) {
                    val age = nowMs - ripple.startedAtMs
                    if (age < 0L || age > RIPPLE_LIFETIME_MS) continue

                    val radius = age * 0.46f * settings.speed
                    val distance = hypot(keyCenterX - ripple.x, keyCenterY - ripple.y)
                    val sigma = unit * 0.85f + radius * 0.04f
                    val delta = (distance - radius) / sigma
                    val wave = exp(-0.5f * delta * delta)
                    val decay = 1f - age.toFloat() / RIPPLE_LIFETIME_MS

                    waveIntensity = maxOf(waveIntensity, wave * decay)
                    hueShift = maxOf(hueShift, distance * 0.22f)
                }

                intensity = settings.brightness * (0.03f + 0.97f * waveIntensity)
                value = intensity
                val latestRipple = ripples.lastOrNull { nowMs - it.startedAtMs <= RIPPLE_LIFETIME_MS }
                hue = (latestRipple?.hue ?: settings.hue) + hueShift
            }

            RgbMode.OFF -> return KeyLight(Color.Transparent, 0f)
        }

        value = (value * boost).coerceIn(0f, 1f)
        intensity = (intensity * boost).coerceIn(0f, 1f)
        return KeyLight(Color.hsv(wrapHue(hue), 0.9f, value), intensity)
    }

    private fun wrapHue(hue: Float): Float {
        val wrapped = hue % 360f
        return if (wrapped < 0f) wrapped + 360f else wrapped
    }
}
