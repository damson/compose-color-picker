package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/**
 * Measures what each arrangement would leave the color field area, from the controls as
 * they measure at this window's text size, and composes [content] for the layout
 * [choosePickerLayout] picks from that. The controls are measured in copies that are
 * never placed and carry no semantics, so neither a screen reader nor a test finds
 * them twice.
 */
@Composable
internal fun PickerLayoutChooser(
    pickerParts: PickerParts,
    windowDpSize: DpSize,
    pickerFrame: PickerFrame,
    modifier: Modifier,
    content: @Composable (PickerLayout) -> Unit,
) = with(pickerParts.dimensions) {
    // Neither the color nor the callbacks change how tall the controls stand, so the
    // copies measure with the first of each.
    val measuredPickerParts = remember(
        pickerParts.isAlphaAdjustable,
        pickerParts.recentColors.size,
        pickerParts.presetColors.size,
        pickerParts.colorPickerStrings,
        pickerParts.dimensions,
    ) {
        // Read unobserved: a read here would recompose the chooser with every new color.
        val firstHsvColor = Snapshot.withoutReadObservation(pickerParts.color)
        pickerParts.copy(color = {
            firstHsvColor
        }, onColorChange = {}, onConfirmClick = {}, onCancelClick = {})
    }
    // Text is measured in sp, so the same widths stand at other heights under another
    // density or font scale.
    val density = LocalDensity.current
    val measuredHeights = remember(measuredPickerParts, density) { MeasuredHeights() }
    SubcomposeLayout(modifier) { constraints ->
        val chosenPickerLayout =
            measureLayout(windowDpSize, pickerFrame, measuredPickerParts, measuredHeights)
        val boardPlaceable = subcompose(PickerSlot.Board) {
            content(chosenPickerLayout)
        }.single().measure(constraints)
        layout(constraints.maxWidth, constraints.maxHeight) { boardPlaceable.place(0, 0) }
    }
}

/** The layout [choosePickerLayout] picks for [windowDpSize] in [pickerFrame], or for the page of a fold
 *  the sheet keeps to, from [pickerParts]' controls as they measure in each arrangement, with
 *  each footer. */
private fun SubcomposeMeasureScope.measureLayout(
    windowDpSize: DpSize,
    pickerFrame: PickerFrame,
    pickerParts: PickerParts,
    measuredHeights: MeasuredHeights,
) = with(pickerParts.dimensions) {
    val innerDpSize = pickerFrame.inside(windowDpSize, windowMargin, sheetPadding)
    val stackedWidthDp = pickerFrame.stackedWidth(innerDpSize, this)
    val besideSideDp = besideSide(innerDpSize)
    val besideWidthDp = besideControlsWidth(innerDpSize, besideSideDp)
    if (!measuredHeights.isAt(stackedWidthDp, besideWidthDp)) {
        measuredHeights.stackedControlsHeights =
            controlsHeights(
                PickerSlot.Stacked,
                PickerSlot.StackedOneLine,
                PickerSlot.StackedOnePresetLine,
                pickerParts,
                stackedWidthDp,
                stackedSliderGapDp,
            )
        measuredHeights.besideControlsHeights =
            controlsHeights(
                PickerSlot.Beside,
                PickerSlot.BesideOneLine,
                PickerSlot.BesideOnePresetLine,
                pickerParts,
                besideWidthDp,
                besideSliderGapDp,
            )
        measuredHeights.stackedWidthDp = stackedWidthDp
        measuredHeights.besideWidthDp = besideWidthDp
    }
    choosePickerLayout(
        pickerFrame.area(windowDpSize),
        innerDpSize,
        stackedWidthDp,
        measuredHeights.stackedControlsHeights,
        besideSideDp,
        measuredHeights.besideControlsHeights,
        smallestArea,
        hasPresets = pickerParts.presetColors.isNotEmpty(),
    )
}

/**
 * The controls' heights at the widths they were last measured at. A drag moves neither
 * width, so the copies are measured again only when the window, the density or the parts
 * they measure with change, not once a frame.
 */
private class MeasuredHeights {
    var stackedWidthDp = Dp.Unspecified
    var besideWidthDp = Dp.Unspecified
    var stackedControlsHeights = ControlsHeights(0.dp, 0.dp)
    var besideControlsHeights = ControlsHeights(0.dp, 0.dp)

    fun isAt(stackedWidthDp: Dp, besideWidthDp: Dp) =
        stackedWidthDp == this.stackedWidthDp && besideWidthDp == this.besideWidthDp
}

private enum class PickerSlot {
    Stacked,
    StackedOneLine,
    StackedOnePresetLine,
    Beside,
    BesideOneLine,
    BesideOnePresetLine,
    Board,
}

/** How tall the controls stand at [widthDp], measured in a copy nothing places or reads. */
private fun SubcomposeMeasureScope.controlsHeight(
    pickerSlot: PickerSlot,
    widthDp: Dp,
    controls: @Composable () -> Unit,
): Dp = subcompose(pickerSlot) { Box(Modifier.clearAndSetSemantics { }) { controls() } }
    .single()
    .measure(Constraints(maxWidth = widthDp.roundToPx().coerceAtLeast(0)))
    .height
    .toDp()

/** How tall [pickerParts]' controls stand at [widthDp] with each footer, measured in
 *  [fullPickerSlot], [oneLinePickerSlot]'s and, where there are presets,
 *  [onePresetLinePickerSlot]'s copies. */
private fun SubcomposeMeasureScope.controlsHeights(
    fullPickerSlot: PickerSlot,
    oneLinePickerSlot: PickerSlot,
    onePresetLinePickerSlot: PickerSlot,
    pickerParts: PickerParts,
    widthDp: Dp,
    firstGapDp: Dp,
): ControlsHeights {
    val fullDp =
        controlsHeight(fullPickerSlot, widthDp) { PickerControls(pickerParts, firstGapDp) }
    return ControlsHeights(
        fullDp = fullDp,
        oneLineDp = controlsHeight(oneLinePickerSlot, widthDp) {
            PickerControls(pickerParts.copy(isFooterOneLine = true), firstGapDp)
        },
        onePresetLineDp = if (pickerParts.presetColors.isEmpty()) {
            fullDp
        } else {
            controlsHeight(onePresetLinePickerSlot, widthDp) {
                PickerControls(pickerParts.copy(presetLines = 1), firstGapDp)
            }
        },
    )
}

/** Everything but the color field area, in the order both arrangements give it. */
@Composable
private fun PickerControls(pickerParts: PickerParts, firstGapDp: Dp) = Column {
    PickerTitle(pickerParts)
    PickerSliders(pickerParts, firstGapDp)
    PickerFooter(pickerParts)
}

/** What a window gets: which arrangement, whether the swatches keep to one line beside the
 *  buttons, and how many lines the presets take above them otherwise. */
internal data class PickerLayout(
    val isColorFieldAreaBeside: Boolean,
    val isFooterOneLine: Boolean,
    val presetLines: Int = PRESET_LINES_MOST,
)

/** How tall the controls stand with the swatches on lines of their own, [fullDp], on one line
 *  beside the buttons, [oneLineDp], and with the presets held to a single line,
 *  [onePresetLineDp]. */
internal data class ControlsHeights(
    val fullDp: Dp,
    val oneLineDp: Dp,
    val onePresetLineDp: Dp = fullDp,
)

/** Which footer a window gets: the swatches on the buttons' line, or the presets on [presetLines]
 *  lines of their own above it. */
private data class Footer(val isOneLine: Boolean, val presetLines: Int = PRESET_LINES_MOST)

/** With presets: every line of them where the controls stand within [roomDp], a single line
 *  where only that does, and the buttons' line where not even one does. */
private fun ControlsHeights.presetFooter(roomDp: Dp): Footer = when {
    fullDp <= roomDp -> Footer(isOneLine = false)
    onePresetLineDp <= roomDp -> Footer(isOneLine = false, presetLines = 1)
    else -> Footer(isOneLine = true)
}

/**
 * The layout for [windowDpSize], or the page of a fold the sheet keeps to, from the side
 * of color field area each arrangement leaves inside a sheet [innerDpSize] across and down.
 *
 * Under the expanded width, whichever leaves the larger area: by the size class alone, a
 * window just over the compact height stacks into an area about half what beside gives.
 * From the expanded width, beside only under the compact height: taller, a beside sheet
 * fills the board and leaves the showcase no strip.
 *
 * The swatches keep the line of their own [PickerFooter] gives them wherever the height has
 * room for it. Where it has not, they keep to one line beside the buttons with as many
 * recents as it holds: stacked, where the height rather than the width decides the area's
 * side, so a swatch line would come out of the area; beside, where the controls are taller
 * than the sheet. Either way only where the one line is shorter: swatches that already
 * share the buttons' line stay as they are.
 *
 * With presets, [hasPresets], the color field area gives up height for their lines instead:
 * stacked, down to [smallestAreaDp]; beside, as long as the controls fit the sheet. Where every
 * line of them does not fit, a single one; where not even that does, the buttons' line.
 */
internal fun choosePickerLayout(
    windowDpSize: DpSize,
    innerDpSize: DpSize,
    stackedWidthDp: Dp,
    stackedControlsHeights: ControlsHeights,
    besideSideDp: Dp,
    besideControlsHeights: ControlsHeights,
    smallestAreaDp: Dp,
    hasPresets: Boolean = false,
): PickerLayout {
    fun stackedSide(controlsDp: Dp) =
        minOf(stackedWidthDp, innerDpSize.height - controlsDp).coerceAtLeast(smallestAreaDp)
    val stackedFooter = if (hasPresets) {
        stackedControlsHeights.presetFooter(innerDpSize.height - smallestAreaDp)
    } else {
        Footer(
            isOneLine = stackedControlsHeights.oneLineDp < stackedControlsHeights.fullDp &&
                stackedSide(stackedControlsHeights.fullDp) < stackedWidthDp,
        )
    }
    val stackedSideDp = stackedSide(stackedControlsHeights.heightWith(stackedFooter))
    val isBeside =
        if (windowDpSize.width <
            EXPANDED_WIDTH_DP
        ) besideSideDp > stackedSideDp else windowDpSize.height <
            COMPACT_HEIGHT_DP
    val besideFooter = if (hasPresets) {
        besideControlsHeights.presetFooter(innerDpSize.height)
    } else {
        Footer(
            isOneLine = besideControlsHeights.oneLineDp < besideControlsHeights.fullDp &&
                besideControlsHeights.fullDp > innerDpSize.height,
        )
    }
    val footer = if (isBeside) besideFooter else stackedFooter
    return PickerLayout(isBeside, footer.isOneLine, footer.presetLines)
}

private fun ControlsHeights.heightWith(footer: Footer): Dp = when {
    footer.isOneLine -> oneLineDp
    footer.presetLines < PRESET_LINES_MOST -> onePresetLineDp
    else -> fullDp
}

/**
 * The most lines the presets take, above which they are left out: two hold a phone's bottom sheet
 * with its field still as wide as the sheet, and sit beside the field in a phone's end sheet. A
 * third takes another touch target from the field in either.
 */
internal const val PRESET_LINES_MOST = 2

/** The color field area has no touch margin to add to the hue track's, so stacked, the
 *  track takes a second one: it then sits as far from the area as two tracks sit apart. */
internal val ColorPickerDimensions.stackedSliderGapDp: Dp
    get() = gapAround(sliderHeight) + touchMargin(sliderHeight)

/** Beside the area, the hue track comes under the title, which has no touch margin either. */
internal val ColorPickerDimensions.besideSliderGapDp: Dp
    get() = gapAround(sliderHeight)

/** The side of color field area the beside arrangement leaves in [innerDpSize], the sheet's inside. */
internal fun ColorPickerDimensions.besideSide(innerDpSize: DpSize): Dp = minOf(
    innerDpSize.height,
    innerDpSize.width - sheetPadding - CONTROLS_LEAST_WIDTH_DP,
).coerceAtLeast(smallestArea)

/** The width the controls get beside an area [sideDp] across. */
private fun ColorPickerDimensions.besideControlsWidth(innerDpSize: DpSize, sideDp: Dp): Dp =
    (innerDpSize.width - sheetPadding - sideDp).coerceIn(
        CONTROLS_LEAST_WIDTH_DP,
        CONTROLS_MOST_WIDTH_DP,
    )

/** The controls' column beside the color field area: the least that seats the buttons on
 *  one line, and the most before the sliders read as a stretched bar. */
internal val CONTROLS_LEAST_WIDTH_DP = 240.dp

internal val CONTROLS_MOST_WIDTH_DP = 360.dp
