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
     *   over every hue, but vanishes into the color field area's white corner, at
     *   saturation `0` and value `1`, and into the opacity track's transparent end
     *   over a light sheet; a host that cares can pass a color that contrasts with
     *   its own extremes instead.
     * @param thumbCore the disc inside that ring, which is what remains visible
     *   where [thumb] is not.
     * @param scrim over whatever the sheet covers: dimmed, still visible, no
     *   longer in charge.
     * @param popoverScrim over the content beside the popover: lighter than [scrim], so
     *   that content stays readable, and dark enough that the color shown on it stands
     *   out from a busy background.
     * @param focusRing the ring drawn around a control a keyboard has focused, on the surface
     *   outside it rather than over its colors, so it reads whatever hue is under the thumb.
     *   [Color.Unspecified] takes the ambient [MaterialTheme]'s `secondary`, Material 3's focus
     *   indicator color.
     */
    fun colors(
        thumb: Color = Color.White,
        thumbCore: Color = Color.Black,
        scrim: Color = Color.Black.copy(alpha = 0.6f),
        popoverScrim: Color = Color.Black.copy(alpha = 0.5f),
        focusRing: Color = Color.Unspecified,
    ): ColorPickerColors = ColorPickerColors(
        thumb = thumb,
        thumbCore = thumbCore,
        scrim = scrim,
        popoverScrim = popoverScrim,
        focusRing = focusRing,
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
     * @param swatch showing the color currently chosen.
     * @param recentSwatch beside it: the same size, the answer being told apart by its ring. Each
     *   preset color is drawn this size too.
     * @param thumbRadius of the color field area's thumb, which is drawn rather than filling
     *   a dimension of its control the way a slider's does.
     * @param thumbCoreRatio of [thumbRadius] taken by the inner disc, and of a
     *   slider thumb's radius likewise.
     * @param touchTarget the least a slider or a recent or preset swatch answers a touch
     *   across, Material's minimum, however small it is drawn.
     * @param recentsShown at most: the swatches' line shows as many of these as it holds.
     * @param focusRingWidth of the ring around a focused control, which stands as far clear of
     *   the control as it is wide. Wider than the 2dp ring around the chosen swatch, so focus
     *   does not read as a selection, and above the 2dp WCAG 2.2's focus appearance criterion asks
     *   of an indicator drawn around a control's perimeter. The ring reaches twice this beyond the
     *   control, so a [sheetPadding] narrower than that clips it at the sheet's edge.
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
        focusRingWidth: Dp = 3.dp,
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
        focusRingWidth = focusRingWidth,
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

// The three classes below and ColorPickerStrings are plain classes rather than data classes. A new
// field changes the constructor's and `copy`'s signatures, and a plain class can keep the old ones
// as hidden deprecated overloads, so a library compiled against an older version still links. A data
// class cannot keep its old `copy`, and exports `componentN` functions besides.

/** Built by [ColorPickerDefaults.colors], which documents each value. */
@Immutable
class ColorPickerColors(
    val thumb: Color,
    val thumbCore: Color,
    val scrim: Color,
    val popoverScrim: Color,
    val focusRing: Color,
) {

    /** @return these colors, with the ones named replaced. */
    fun copy(
        thumb: Color = this.thumb,
        thumbCore: Color = this.thumbCore,
        scrim: Color = this.scrim,
        popoverScrim: Color = this.popoverScrim,
        focusRing: Color = this.focusRing,
    ): ColorPickerColors = ColorPickerColors(thumb, thumbCore, scrim, popoverScrim, focusRing)

    override fun equals(other: Any?): Boolean = other is ColorPickerColors &&
        thumb == other.thumb &&
        thumbCore == other.thumbCore &&
        scrim == other.scrim &&
        popoverScrim == other.popoverScrim &&
        focusRing == other.focusRing

    override fun hashCode(): Int = hashOf(thumb, thumbCore, scrim, popoverScrim, focusRing)

    override fun toString(): String = "ColorPickerColors(thumb=$thumb, thumbCore=$thumbCore, " +
        "scrim=$scrim, popoverScrim=$popoverScrim, focusRing=$focusRing)"
}

/** Built by [ColorPickerDefaults.shapes], which documents each value. */
@Immutable
class ColorPickerShapes(val sheet: Shape, val area: Shape, val control: Shape) {

    /** @return these shapes, with the ones named replaced. */
    fun copy(
        sheet: Shape = this.sheet,
        area: Shape = this.area,
        control: Shape = this.control,
    ): ColorPickerShapes = ColorPickerShapes(sheet, area, control)

    override fun equals(other: Any?): Boolean = other is ColorPickerShapes &&
        sheet == other.sheet &&
        area == other.area &&
        control == other.control

    override fun hashCode(): Int = hashOf(sheet, area, control)

    override fun toString(): String =
        "ColorPickerShapes(sheet=$sheet, area=$area, control=$control)"
}

/** Built by [ColorPickerDefaults.dimensions], which documents each value. */
@Immutable
class ColorPickerDimensions(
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
    val focusRingWidth: Dp,
) {

    /** @return these dimensions, with the ones named replaced. */
    fun copy(
        sheetPadding: Dp = this.sheetPadding,
        betweenControls: Dp = this.betweenControls,
        windowMargin: Dp = this.windowMargin,
        sheetWidthCap: Dp = this.sheetWidthCap,
        sliderHeight: Dp = this.sliderHeight,
        smallestArea: Dp = this.smallestArea,
        swatch: Dp = this.swatch,
        recentSwatch: Dp = this.recentSwatch,
        thumbRadius: Dp = this.thumbRadius,
        thumbCoreRatio: Float = this.thumbCoreRatio,
        touchTarget: Dp = this.touchTarget,
        recentsShown: Int = this.recentsShown,
        focusRingWidth: Dp = this.focusRingWidth,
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
        focusRingWidth = focusRingWidth,
    )

    override fun equals(other: Any?): Boolean = other is ColorPickerDimensions &&
        sheetPadding == other.sheetPadding &&
        betweenControls == other.betweenControls &&
        windowMargin == other.windowMargin &&
        sheetWidthCap == other.sheetWidthCap &&
        sliderHeight == other.sliderHeight &&
        smallestArea == other.smallestArea &&
        swatch == other.swatch &&
        recentSwatch == other.recentSwatch &&
        thumbRadius == other.thumbRadius &&
        // `equals` rather than `==`, which compares Floats as IEEE numbers: NaN would be unequal
        // to itself, and a value unequal to itself never lets Compose skip.
        thumbCoreRatio.equals(other.thumbCoreRatio) &&
        touchTarget == other.touchTarget &&
        recentsShown == other.recentsShown &&
        focusRingWidth == other.focusRingWidth

    override fun hashCode(): Int = hashOf(
        sheetPadding, betweenControls, windowMargin, sheetWidthCap, sliderHeight, smallestArea,
        swatch, recentSwatch, thumbRadius, thumbCoreRatio, touchTarget, recentsShown,
        focusRingWidth,
    )

    override fun toString(): String = "ColorPickerDimensions(sheetPadding=$sheetPadding, " +
        "betweenControls=$betweenControls, windowMargin=$windowMargin, " +
        "sheetWidthCap=$sheetWidthCap, sliderHeight=$sliderHeight, smallestArea=$smallestArea, " +
        "swatch=$swatch, recentSwatch=$recentSwatch, thumbRadius=$thumbRadius, " +
        "thumbCoreRatio=$thumbCoreRatio, touchTarget=$touchTarget, recentsShown=$recentsShown, " +
        "focusRingWidth=$focusRingWidth)"
}

/** The hash a data class gives the same [fields], in order. */
internal fun hashOf(vararg fields: Any?): Int =
    fields.fold(0) { hash, field -> HASH_MULTIPLIER * hash + field.hashCode() }

private const val HASH_MULTIPLIER = 31
