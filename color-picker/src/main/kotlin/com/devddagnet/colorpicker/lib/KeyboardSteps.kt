package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp

/**
 * Where [key] moves a slider at [fraction]: left and right by a step, Shift taking a larger one,
 * Home and End to the ends. Up and down are left to move focus between the stacked controls.
 *
 * @return the new fraction, or null for a key that does not move it, including one that would
 *   leave it where it is: that key goes on to move focus, so a D-pad reaching the end of a track
 *   moves on rather than being held there.
 */
internal fun sliderFractionFor(key: Key, isShiftPressed: Boolean, fraction: Float): Float? {
    val step = if (isShiftPressed) KEY_LARGE_STEP else KEY_STEP
    val target = when (key) {
        Key.DirectionLeft -> fraction - step
        Key.DirectionRight -> fraction + step
        Key.MoveHome -> 0f
        Key.MoveEnd -> 1f
        else -> return null
    }.coerceIn(0f, 1f)
    return target.takeIf { it != fraction }
}

/**
 * Where [key] moves the color field area's thumb at [hsvColor]: left and right for saturation, up
 * for lighter and down for darker, as the area is laid out, Shift taking a larger step.
 *
 * @return the new color, or null for a key that does not move the thumb, including one at the
 *   edge it points past, which then goes on to move focus as [sliderFractionFor]'s does.
 */
internal fun shadeFor(key: Key, isShiftPressed: Boolean, hsvColor: HsvColor): HsvColor? {
    val step = if (isShiftPressed) KEY_LARGE_STEP else KEY_STEP
    val moved = when (key) {
        Key.DirectionLeft -> hsvColor.copy(saturation = hsvColor.saturation - step)
        Key.DirectionRight -> hsvColor.copy(saturation = hsvColor.saturation + step)
        Key.DirectionUp -> hsvColor.copy(value = hsvColor.value + step)
        Key.DirectionDown -> hsvColor.copy(value = hsvColor.value - step)
        else -> return null
    }.let {
        it.copy(saturation = it.saturation.coerceIn(0f, 1f), value = it.value.coerceIn(0f, 1f))
    }
    return moved.takeIf { it != hsvColor }
}

/** [sliderFractionFor] for a key press, ignoring its release. */
internal fun KeyEvent.sliderFraction(fraction: Float): Float? =
    if (type == KeyEventType.KeyDown) sliderFractionFor(key, isShiftPressed, fraction) else null

/** [shadeFor] for a key press, ignoring its release. */
internal fun KeyEvent.shade(hsvColor: HsvColor): HsvColor? =
    if (type == KeyEventType.KeyDown) shadeFor(key, isShiftPressed, hsvColor) else null

/**
 * A ring [width] wide around this control's [shape], standing [width] clear of it, while
 * [isFocused] says so. Drawn outside the control, on whatever surface holds it, so the colors
 * inside cannot swallow it. Read inside the draw, so focus moving redraws without recomposing.
 * Goes before any clip in the chain, which would cut it off.
 */
internal fun Modifier.focusRing(isFocused: () -> Boolean, shape: Shape, color: Color, width: Dp) =
    drawBehind {
        if (!isFocused()) return@drawBehind
        val widthPx = width.toPx()
        // The stroke is centred on the outline, so the gap of one width plus half the stroke.
        val outsetPx = widthPx * RING_CENTRE_IN_WIDTHS
        translate(-outsetPx, -outsetPx) {
            drawOutline(ringOutline(shape, outsetPx), color, style = Stroke(widthPx))
        }
    }

/**
 * [shape] grown by [outsetPx] on every side, its corners growing by as much, so the ring runs
 * concentric with the control: a shape scaled up keeps its corners' radius, which then reads tight
 * at that distance. A shape without corners to grow is scaled up instead.
 */
private fun DrawScope.ringOutline(shape: Shape, outsetPx: Float): Outline {
    val grownSize = Size(size.width + 2 * outsetPx, size.height + 2 * outsetPx)
    val cornerBasedShape = shape as? CornerBasedShape
        ?: return shape.createOutline(grownSize, layoutDirection, this)
    fun grown(cornerSize: CornerSize) = CornerSize(cornerSize.toPx(size, this) + outsetPx)
    return cornerBasedShape.copy(
        topStart = grown(cornerBasedShape.topStart),
        topEnd = grown(cornerBasedShape.topEnd),
        bottomEnd = grown(cornerBasedShape.bottomEnd),
        bottomStart = grown(cornerBasedShape.bottomStart),
    ).createOutline(grownSize, layoutDirection, this)
}

/** A hundredth: the hue in 3.6° steps, finer than a finger lands on a phone-width track. */
internal const val KEY_STEP = 0.01f

/** Ten of [KEY_STEP], so a track is crossed in ten presses. */
internal const val KEY_LARGE_STEP = 0.1f

private const val RING_CENTRE_IN_WIDTHS = 1.5f
