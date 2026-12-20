package com.devddagnet.colorpicker.lib

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * What the picker's parts are painted, rounded and sized with when the caller
 * states nothing, so a host can restyle the picker without forking it.
 */
object ColorPickerDefaults {

    /**
     * @param thumb the ring drawn around a thumb's position. White is legible
     *   over every hue, but vanishes into the colour field area's white corner, at
     *   saturation `0` and value `1`, and into the opacity track's transparent end
     *   over a light sheet; a host that cares can pass a colour that contrasts with
     *   its own extremes instead.
     * @param thumbCore the disc inside that ring, which is what remains visible
     *   where [thumb] is not.
     * @param scrim over whatever the sheet covers: dimmed, still visible, no
     *   longer in charge.
     * @param popoverScrim over the content beside the popover: lighter than [scrim], so
     *   that content stays readable, and dark enough that the colour shown on it stands
     *   out from a busy background.
     */
    fun colors(
        thumb: Color = Color.White,
        thumbCore: Color = Color.Black,
        scrim: Color = Color.Black.copy(alpha = 0.6f),
        popoverScrim: Color = Color.Black.copy(alpha = 0.5f),
    ): ColorPickerColors = ColorPickerColors(
        thumb = thumb,
        thumbCore = thumbCore,
        scrim = scrim,
        popoverScrim = popoverScrim,
    )

    /**
     * Rounding, taken from the ambient [MaterialTheme] so the picker reads as
     * the same kind of surface as the host's own dialogs.
     *
     * @param sheet the floating panel the controls sit on.
     * @param area the saturation and value area.
     * @param control a slider track, and every swatch.
     */
    @Composable
    fun shapes(
        sheet: Shape = MaterialTheme.shapes.extraLarge,
        area: Shape = MaterialTheme.shapes.medium,
        control: Shape = MaterialTheme.shapes.small,
    ): ColorPickerShapes = ColorPickerShapes(sheet = sheet, area = area, control = control)

    /**
     * @param sheetPadding in from the edge of the sheet.
     * @param betweenControls between the stacked controls. Tighter than
     *   [sheetPadding], because every step given up here is a step the
     *   saturation and value area gains.
     * @param windowMargin kept clear around the sheet, where a tap dismisses.
     * @param sheetWidthCap the width the sheet stops growing at, so it keeps a
     *   dialog's proportions on anything wider than a phone.
     * @param sliderHeight of a hue or opacity track.
     * @param smallestArea the side the saturation and value area never shrinks
     *   below, a bare touch target, whatever the window leaves it.
     * @param swatch showing the colour currently chosen.
     * @param recentSwatch beside it: the same size, the answer being told apart by its ring.
     * @param thumbRadius of the colour field area's thumb, which is drawn rather than filling
     *   a dimension of its control the way a slider's does.
     * @param thumbCoreRatio of [thumbRadius] taken by the inner disc, and of a
     *   slider thumb's radius likewise.
     * @param touchTarget the least a slider or a recent swatch answers a touch
     *   across, Material's minimum, however small it is drawn.
     * @param recentsShown at most: the swatches' line shows as many of these as it holds.
     */
    fun dimensions(
        sheetPadding: Dp = 16.dp,
        betweenControls: Dp = 8.dp,
        windowMargin: Dp = 24.dp,
        sheetWidthCap: Dp = 560.dp,
        sliderHeight: Dp = 20.dp,
        smallestArea: Dp = 48.dp,
        swatch: Dp = 32.dp,
        recentSwatch: Dp = swatch,
        thumbRadius: Dp = 7.dp,
        thumbCoreRatio: Float = 0.6f,
        touchTarget: Dp = 48.dp,
        recentsShown: Int = 4,
    ): ColorPickerDimensions = ColorPickerDimensions(
        sheetPadding = sheetPadding,
        betweenControls = betweenControls,
        windowMargin = windowMargin,
        sheetWidthCap = sheetWidthCap,
        sliderHeight = sliderHeight,
        smallestArea = smallestArea,
        swatch = swatch,
        recentSwatch = recentSwatch,
        thumbRadius = thumbRadius,
        thumbCoreRatio = thumbCoreRatio,
        touchTarget = touchTarget,
        recentsShown = recentsShown,
    )

    /** The sizes a fine pointer gets in the popover. Every size not set here is
     *  [dimensions]'s default, not the `dimensions` a host passes the picker. */
    fun finePointerDimensions(): ColorPickerDimensions = dimensions(
        sheetWidthCap = 320.dp,
        sliderHeight = 12.dp,
        swatch = 24.dp,
        thumbRadius = 5.dp,
        touchTarget = 32.dp,
    )
}

/** Built by [ColorPickerDefaults.colors], which documents each value. */
@Immutable
data class ColorPickerColors(
    val thumb: Color,
    val thumbCore: Color,
    val scrim: Color,
    val popoverScrim: Color,
)

/** Built by [ColorPickerDefaults.shapes], which documents each value. */
@Immutable
data class ColorPickerShapes(val sheet: Shape, val area: Shape, val control: Shape)

/** Built by [ColorPickerDefaults.dimensions], which documents each value. */
@Immutable
data class ColorPickerDimensions(
    val sheetPadding: Dp,
    val betweenControls: Dp,
    val windowMargin: Dp,
    val sheetWidthCap: Dp,
    val sliderHeight: Dp,
    val smallestArea: Dp,
    val swatch: Dp,
    val recentSwatch: Dp,
    val thumbRadius: Dp,
    val thumbCoreRatio: Float,
    val touchTarget: Dp,
    val recentsShown: Int,
)
