package com.devddagnet.colorpicker.lib

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp

/**
 * Where a color control's thumb sits for a value, and which value a touch on it
 * means. One class because the two have to agree.
 *
 * The controls clip to a rounded rectangle, so the thumb centre travels only
 * between [thumbRadius] and the far edge less the same -- otherwise half of it
 * falls outside the clip at either end. [fractionAt] is that inset read
 * backwards, so the thumb does not lag the finger; a touch past it clamps.
 *
 * @param length how long the control is, in raw pixels.
 * @param thumbRadius half the thumb's width, in raw pixels.
 */
class ThumbTrack(length: Float, private val thumbRadius: Float) {

    private val travel = length - 2f * thumbRadius

    /**
     * @param fraction `0f` at the start of the track through `1f` at its end.
     * @return where the thumb's centre belongs, in pixels from the start.
     */
    fun positionOf(fraction: Float): Float = thumbRadius + fraction * travel

    /**
     * @param position a touch, in pixels from the start of the control.
     * @return `0f..1f`, clamped, so a touch short of the inset still reaches the
     *   very start and one past it the very end. Zero for a control too small to
     *   hold its own thumb, which cannot be dragged.
     */
    fun fractionAt(position: Float): Float =
        if (travel <= 0f) 0f else ((position - thumbRadius) / travel).coerceIn(0f, 1f)
}

/**
 * The slider's thumb is as tall as the slider, so its radius is half the height.
 *
 * @receiver the control's size in raw pixels.
 */
fun Size.horizontalTrackWithFullHeightThumb() = ThumbTrack(width, height / 2f)

/**
 * @receiver the control's size in raw pixels.
 * @param thumbRadiusPx half the drawn thumb's width, in raw pixels.
 */
fun Size.horizontalTrack(thumbRadiusPx: Float) = ThumbTrack(width, thumbRadiusPx)

/**
 * Measured downwards from the top of the control, the direction a value axis
 * runs: a fraction of `0f` is its top edge.
 *
 * @receiver the control's size in raw pixels.
 * @param thumbRadiusPx half the drawn thumb's width, in raw pixels.
 */
fun Size.verticalTrack(thumbRadiusPx: Float) = ThumbTrack(height, thumbRadiusPx)

/**
 * The saturation and value area's thumb radius. Converted here rather than held
 * as a constant, because a raw pixel count passed into a `DrawScope` would draw
 * smaller as density rises.
 *
 * @return half the thumb's width, in raw pixels.
 */
internal fun Density.saturationValueThumbRadiusPx(
    radius: Dp = ColorPickerDefaults.dimensions().thumbRadius,
): Float = with(this) { radius.toPx() }
