package com.yourssohail.composemechanicalkeyboard.ui.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun MechanicalKeyboard(
    settings: RgbSettings,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val interactions = remember { mutableStateMapOf<Int, KeyInteraction>() }
    val ripples = remember { mutableStateListOf<Ripple>() }
    val startMs = remember { System.currentTimeMillis() }
    fun elapsedNow(): Long = System.currentTimeMillis() - startMs

    var nowMs by remember { mutableLongStateOf(elapsedNow()) }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(16L.milliseconds)
            nowMs = elapsedNow()
        }
    }

    BoxWithConstraints(modifier) {
        val sidePadding = maxWidth * 0.012f
        val unitDp = (maxWidth - sidePadding * 2f) / KeyboardSpec.COLUMNS.toFloat()
        val canvasHeight = sidePadding * 2f + unitDp * KeyboardSpec.ROWS.toFloat()
        val unitPx = with(density) { unitDp.toPx() }

        val legends = remember(textMeasurer, unitPx, density) {
            KeyboardSpec.keys.associate { key ->
                val ratio = if (key.label.length > 3) 0.20f else 0.29f
                val fontSize = (unitPx * ratio / density.density).sp
                val style = TextStyle(
                    fontSize = fontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                key.id to textMeasurer.measure(key.label, style = style)
            }
        }

        Canvas(
            Modifier
                .fillMaxWidth()
                .height(canvasHeight)
                .pointerInput(settings.hue) {
                    val activePointers = mutableMapOf<Long, Int>()

                    fun keyAt(position: Offset): KeySpec? {
                        val pad = size.width * 0.012f
                        val unit = (size.width - pad * 2f) / KeyboardSpec.COLUMNS.toFloat()
                        return KeyboardSpec.keys.firstOrNull { key ->
                            val rect = keyRect(key, pad, unit)
                            position.x >= rect.left && position.x <= rect.right &&
                                position.y >= rect.top && position.y <= rect.bottom
                        }
                    }

                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            event.changes.forEach { change ->
                                val pointerId = change.id.value
                                val heldKeyId = activePointers[pointerId]

                                when {
                                    change.pressed && !change.previousPressed -> {
                                        val key = keyAt(change.position)
                                        if (key != null) {
                                            activePointers[pointerId] = key.id
                                            val pressedAt = elapsedNow()
                                            interactions[key.id] = KeyInteraction(
                                                pressed = true,
                                                lastPressMs = pressedAt,
                                                lastReleaseMs = pressedAt,
                                            )
                                            ripples.add(
                                                Ripple(
                                                    x = change.position.x,
                                                    y = change.position.y,
                                                    startedAtMs = pressedAt,
                                                    hue = settings.hue,
                                                ),
                                            )
                                            if (ripples.size > 16) ripples.removeAt(0)
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }

                                    !change.pressed && change.previousPressed && heldKeyId != null -> {
                                        activePointers.remove(pointerId)
                                        val releasedAt = elapsedNow()
                                        val previous = interactions[heldKeyId]
                                        interactions[heldKeyId] = KeyInteraction(
                                            pressed = false,
                                            lastPressMs = previous?.lastPressMs ?: releasedAt,
                                            lastReleaseMs = releasedAt,
                                        )
                                    }
                                }
                            }
                            event.changes.forEach { it.consume() }
                        }
                    }
                },
        ) {
            val pad = size.width * 0.012f
            val unit = (size.width - pad * 2f) / KeyboardSpec.COLUMNS.toFloat()
            val caseRect = Rect(
                left = pad * 0.35f,
                top = pad * 0.35f,
                right = size.width - pad * 0.35f,
                bottom = size.height - pad * 0.35f,
            )
            val caseGlow = if (settings.mode == RgbMode.OFF) {
                Color.Transparent
            } else {
                Color.hsv(settings.hue, 0.9f, settings.brightness)
            }

            if (settings.mode != RgbMode.OFF) {
                for (layer in 4 downTo 1) {
                    val spread = layer * pad * 0.13f
                    roundRect(
                        rect = caseRect.expandedBy(spread),
                        corner = pad * 0.85f + spread,
                        brush = SolidColor(caseGlow.copy(alpha = 0.035f * (5 - layer))),
                    )
                }
            }

            roundRect(
                rect = caseRect,
                corner = pad * 0.8f,
                brush = Brush.verticalGradient(listOf(Color(0xFF34343C), Color(0xFF16161B))),
            )
            roundRect(
                rect = caseRect,
                corner = pad * 0.8f,
                brush = SolidColor(Color.White.copy(alpha = 0.09f)),
                style = Stroke(width = pad * 0.05f),
            )

            val deckRect = caseRect.expandedBy(-pad * 0.3f)
            roundRect(
                rect = deckRect,
                corner = pad * 0.55f,
                brush = Brush.verticalGradient(listOf(Color(0xFF131318), Color(0xFF08080B))),
            )

            if (settings.mode != RgbMode.OFF) {
                val strip = Rect(
                    left = caseRect.left + pad * 0.6f,
                    top = caseRect.bottom - pad * 0.32f,
                    right = caseRect.right - pad * 0.6f,
                    bottom = caseRect.bottom - pad * 0.18f,
                )
                roundRect(
                    rect = strip,
                    corner = strip.height / 2f,
                    brush = SolidColor(caseGlow.copy(alpha = 0.6f)),
                )
            }

            val screwRadius = pad * 0.12f
            listOf(
                Offset(caseRect.left + pad * 0.22f, caseRect.top + pad * 0.22f),
                Offset(caseRect.right - pad * 0.22f, caseRect.top + pad * 0.22f),
                Offset(caseRect.left + pad * 0.22f, caseRect.bottom - pad * 0.22f),
                Offset(caseRect.right - pad * 0.22f, caseRect.bottom - pad * 0.22f),
            ).forEach { center ->
                drawCircle(brush = SolidColor(Color(0xFF4A4A54)), radius = screwRadius, center = center)
                drawCircle(brush = SolidColor(Color(0xFF0B0B0F)), radius = screwRadius * 0.5f, center = center)
            }

            KeyboardSpec.keys.forEach { key ->
                val rect = keyRect(key, pad, unit)
                val interaction = interactions[key.id]
                val light = RgbEngine.lightFor(
                    key = key,
                    settings = settings,
                    nowMs = nowMs,
                    interaction = interaction,
                    ripples = ripples,
                    keyCenterX = rect.center.x,
                    keyCenterY = rect.center.y,
                    unit = unit,
                    keyboardWidth = size.width,
                )
                drawKeycap(
                    rect = rect,
                    light = light,
                    pressed = interaction?.pressed == true,
                    unit = unit,
                    legend = legends.getValue(key.id),
                )
            }
        }
    }
}

private fun keyRect(key: KeySpec, pad: Float, unit: Float): Rect {
    val gap = unit * 0.06f
    val left = pad + key.xUnits * unit + gap / 2f
    val top = pad + key.row.toFloat() * unit + gap / 2f
    return Rect(
        left = left,
        top = top,
        right = left + key.widthUnits * unit - gap,
        bottom = top + unit - gap,
    )
}

private fun Rect.expandedBy(amount: Float): Rect = Rect(
    left = left - amount,
    top = top - amount,
    right = right + amount,
    bottom = bottom + amount,
)

private fun DrawScope.roundRect(
    rect: Rect,
    corner: Float,
    brush: Brush,
    alpha: Float = 1f,
    style: DrawStyle = Fill,
) {
    drawRoundRect(
        brush = brush,
        topLeft = Offset(rect.left, rect.top),
        size = Size(rect.width, rect.height),
        cornerRadius = CornerRadius(corner),
        alpha = alpha,
        style = style,
    )
}

private fun DrawScope.drawKeycap(
    rect: Rect,
    light: KeyLight,
    pressed: Boolean,
    unit: Float,
    legend: TextLayoutResult,
) {
    val radius = unit * 0.18f

    if (light.intensity > 0.01f) {
        roundRect(
            rect = rect.expandedBy(unit * 0.07f),
            corner = unit * 0.23f,
            brush = SolidColor(
                light.color.copy(alpha = (0.14f + 0.55f * light.intensity).coerceIn(0f, 0.85f)),
            ),
        )
    }

    val depression = if (pressed) unit * 0.11f else 0f
    val shadow = Rect(
        left = rect.left,
        top = rect.top + unit * 0.09f,
        right = rect.right,
        bottom = rect.bottom + unit * 0.09f,
    )
    roundRect(shadow, radius, SolidColor(Color.Black.copy(alpha = 0.55f)))
    roundRect(
        rect,
        radius,
        Brush.verticalGradient(listOf(Color(0xFF3B3B44), Color(0xFF1D1D23))),
    )

    val top = Rect(
        left = rect.left + unit * 0.045f,
        top = rect.top + unit * 0.04f + depression,
        right = rect.right - unit * 0.045f,
        bottom = rect.bottom - unit * 0.1f + depression,
    )
    roundRect(
        top,
        radius * 0.78f,
        Brush.verticalGradient(listOf(Color(0xFF52525D), Color(0xFF2E2E36))),
    )
    if (light.intensity > 0.01f) {
        roundRect(
            top,
            radius * 0.78f,
            SolidColor(light.color.copy(alpha = (0.12f + 0.5f * light.intensity).coerceIn(0f, 0.7f))),
        )
    }
    roundRect(
        top.expandedBy(-unit * 0.035f),
        radius * 0.6f,
        SolidColor(Color.White.copy(alpha = 0.09f)),
        style = Stroke(width = unit * 0.022f),
    )

    drawText(
        legend,
        topLeft = Offset(
            x = rect.center.x - legend.size.width / 2f,
            y = top.center.y - legend.size.height / 2f,
        ),
        alpha = 0.88f,
    )
}
