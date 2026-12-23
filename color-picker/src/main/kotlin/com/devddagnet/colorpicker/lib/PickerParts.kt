package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/** Everything a sheet arrangement places, in the one order it always comes in:
 *  title, color field area, sliders, then the swatches and the buttons. */
internal data class PickerParts(
    /** Read only where the color is drawn, so a drag recomposes those controls alone. */
    val color: () -> HsvColor,
    val onColorChange: (HsvColor) -> Unit,
    val isAlphaAdjustable: Boolean,
    val recentColors: List<Int>,
    val presetColors: List<Int>,
    val onConfirmClick: () -> Unit,
    val onCancelClick: () -> Unit,
    val colorPickerStrings: ColorPickerStrings,
    val colors: ColorPickerColors,
    val shapes: ColorPickerShapes,
    val dimensions: ColorPickerDimensions,
    val isFooterOneLine: Boolean = false,
)

/** The controls in one column under the title, the color field area as large a square as
 *  the height leaves once the rest has measured. */
@Composable
internal fun Stacked(pickerParts: PickerParts, heightBudgetDp: Dp, modifier: Modifier) =
    with(pickerParts) {
        PickerColumn(
            heightBudgetDp = heightBudgetDp,
            smallestAreaDp = dimensions.smallestArea,
            modifier = modifier,
        ) {
            PickerTitle(pickerParts)
            PickerColorFieldArea(pickerParts, Modifier.layoutId(PICKER_COLOR_FIELD_AREA))
            PickerSliders(pickerParts, firstGapDp = dimensions.stackedSliderGapDp)
            PickerFooter(pickerParts)
        }
    }

/**
 * The color field area at the start, as tall as the window leaves it, and the same controls
 * in the same order beside it, for a window where that leaves a larger area than stacking.
 */
@Composable
internal fun ColorFieldAreaBeside(
    pickerParts: PickerParts,
    innerDpSize: DpSize,
    modifier: Modifier,
) = with(pickerParts) {
    val sideDp = dimensions.besideSide(innerDpSize)
    Row(
        modifier = modifier
            .widthIn(max = sideDp + dimensions.sheetPadding + CONTROLS_MOST_WIDTH_DP)
            .semantics { isTraversalGroup = true },
        horizontalArrangement = Arrangement.spacedBy(dimensions.sheetPadding),
    ) {
        PickerColorFieldArea(pickerParts, Modifier.size(sideDp))
        Column(
            modifier = Modifier.weight(1f).heightIn(min = sideDp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                PickerTitle(pickerParts)
                PickerSliders(pickerParts, firstGapDp = dimensions.besideSliderGapDp)
            }
            PickerFooter(pickerParts)
        }
    }
}

@Composable
internal fun PickerTitle(pickerParts: PickerParts) = Text(
    text = pickerParts.colorPickerStrings.title,
    style = MaterialTheme.typography.titleLarge,
    color = MaterialTheme.colorScheme.onSurface,
    // The full width, so it starts at the sheet's edge where a column centres it.
    modifier = Modifier
        .fillMaxWidth()
        // Read first, though beside the color field area it comes after it.
        .semantics { traversalIndex = -1f }
        .padding(bottom = pickerParts.dimensions.betweenControls),
)

@Composable
private fun PickerColorFieldArea(pickerParts: PickerParts, modifier: Modifier) = with(pickerParts) {
    SaturationValueArea(
        hsvColor = color(),
        onColorChange = onColorChange,
        modifier = modifier.semantics { contentDescription = colorPickerStrings.colorFieldArea },
        colors = colors,
        shape = shapes.area,
        dimensions = dimensions,
        colorPickerStrings = colorPickerStrings,
    )
}

/** Hue, then opacity where a translucent answer is taken: a slider whose value
 *  is thrown away is worse than none. */
@Composable
internal fun PickerSliders(pickerParts: PickerParts, firstGapDp: Dp) = with(pickerParts) {
    val hsvColor = color()
    HueSlider(
        hsvColor = hsvColor,
        onColorChange = onColorChange,
        modifier = Modifier
            .padding(top = firstGapDp)
            .semantics { contentDescription = colorPickerStrings.hue },
        colors = colors,
        shape = shapes.control,
        dimensions = dimensions,
    )
    if (isAlphaAdjustable) {
        AlphaSlider(
            hsvColor = hsvColor,
            onColorChange = onColorChange,
            modifier = Modifier
                .padding(top = dimensions.gapAround(dimensions.sliderHeight))
                .semantics { contentDescription = colorPickerStrings.opacity },
            colors = colors,
            shape = shapes.control,
            dimensions = dimensions,
        )
    }
}

/**
 * The presets on lines of their own, then the swatches beside the buttons, a touch target
 * clear of them, showing as many as that line holds. Where it holds fewer than the color
 * being mixed and [RECENTS_BESIDE] recents, they take a line of their own above the buttons
 * instead, unless [PickerParts.isFooterOneLine] says the height has no room for that line:
 * then they keep to the buttons' line down to the color being mixed alone, and the presets
 * join them there after the recents.
 */
@Composable
internal fun PickerFooter(pickerParts: PickerParts) = with(pickerParts) {
    Column {
        if (!isFooterOneLine && presetColors.isNotEmpty()) PresetLines(pickerParts)
        SwatchesBesideButtons(
            gapDp = dimensions.touchTarget * SWATCHES_CLEAR_OF_BUTTONS,
            leastDp = dimensions.swatchesWidth(
                recents = if (isFooterOneLine) 0 else RECENTS_BESIDE,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensions.gapAround(dimensions.swatch)),
        ) {
            PickerSwatches(pickerParts)
            Row { PickerButtons(pickerParts) }
        }
    }
}

/** The presets wrapped onto as many lines as they fill, each a touch target across and
 *  spaced as the recents are, so a preset stands in the same column as the swatch below it. */
@Composable
private fun PresetLines(pickerParts: PickerParts) = with(pickerParts) {
    val gapDp = dimensions.gapAround(dimensions.recentSwatch)
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = gapDp),
        horizontalArrangement = Arrangement.spacedBy(gapDp),
        verticalArrangement = Arrangement.spacedBy(gapDp),
    ) {
        presetColors.forEach { preset -> PresetSwatch(preset, pickerParts, Modifier) }
    }
}

/** How wide the color being mixed and [recents] recents stand side by side: a recent is a
 *  touch target across, or its swatch where that is larger. */
private fun ColorPickerDimensions.swatchesWidth(recents: Int): Dp =
    touchTarget + (gapAround(recentSwatch) + maxOf(touchTarget, recentSwatch)) * recents

@Composable
private fun PickerButtons(pickerParts: PickerParts) = with(pickerParts) {
    TextButton(onClick = onCancelClick) {
        Text(text = colorPickerStrings.cancel, color = MaterialTheme.colorScheme.onSurface)
    }
    TextButton(onClick = onConfirmClick) {
        Text(text = colorPickerStrings.confirm, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** The color being mixed, ringed, then the recents, and the presets where
 *  [PickerParts.isFooterOneLine] keeps them here, on one line: the ones past its end are left
 *  out rather than squeezing the buttons. */
@Composable
private fun PickerSwatches(pickerParts: PickerParts) = with(pickerParts) {
    FlowRow(maxLines = 1, itemVerticalAlignment = Alignment.CenterVertically) {
        CurrentSwatch(pickerParts)
        val besideModifier = Modifier.padding(start = dimensions.gapAround(dimensions.recentSwatch))
        recentColors.forEach { recent ->
            OfferedSwatch(
                color = recent,
                description = colorPickerStrings.recent,
                clickLabel = colorPickerStrings.useRecent,
                pickerParts = pickerParts,
                modifier = besideModifier,
            )
        }
        if (isFooterOneLine) {
            presetColors.forEach { preset -> PresetSwatch(preset, pickerParts, besideModifier) }
        }
    }
}

@Composable
private fun PresetSwatch(preset: Int, pickerParts: PickerParts, modifier: Modifier) = OfferedSwatch(
    color = preset,
    description = pickerParts.colorPickerStrings.preset,
    clickLabel = pickerParts.colorPickerStrings.usePreset,
    pickerParts = pickerParts,
    modifier = modifier,
)

/** The color being mixed, with a ring a gap away that says which swatch is the answer. */
@Composable
private fun CurrentSwatch(pickerParts: PickerParts) = with(pickerParts) {
    Box(
        modifier = Modifier
            .size(dimensions.touchTarget)
            .semantics { contentDescription = colorPickerStrings.selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                // A border is drawn inside its box, so the box takes the ring's
                // width on top of the gap for the gap to show whole.
                .size(dimensions.swatch + (SELECTION_RING_GAP_DP + SELECTION_RING_WIDTH_DP) * 2)
                .border(
                    SELECTION_RING_WIDTH_DP,
                    MaterialTheme.colorScheme.onSurface,
                    shapes.control.grownBy(
                        SELECTION_RING_GAP_DP + SELECTION_RING_WIDTH_DP,
                        dimensions.swatch,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .size(dimensions.swatch)
                .clip(shapes.control)
                // Drawn, not composed in: the color changes every frame of a drag.
                .drawBehind { drawRect(color().toComposeColor()) },
        )
    }
}

/**
 * This shape as drawn [gapDp] further out on every side of a [sizeDp] square, its
 * corners widened by as much, so a ring in it runs parallel to the swatch it
 * surrounds. A shape without corners to widen is returned as it is.
 */
@Composable
private fun Shape.grownBy(gapDp: Dp, sizeDp: Dp): Shape {
    val cornerBasedShape = this as? CornerBasedShape ?: return this
    val density = LocalDensity.current
    return remember(cornerBasedShape, gapDp, sizeDp, density) {
        val side = with(density) { sizeDp.toPx() }
        val corner = cornerBasedShape.topStart.toPx(Size(side, side), density)
        RoundedCornerShape(with(density) { corner.toDp() } + gapDp)
    }
}

/** How many recents the swatches' line beside the buttons holds, at least, before the
 *  swatches take a line of their own where the height has one. */
private const val RECENTS_BESIDE = 2

/** How many touch targets wide the gap between the swatches and the buttons stays, at
 *  least, where they share a line. */
private const val SWATCHES_CLEAR_OF_BUTTONS = 1

private val SELECTION_RING_GAP_DP = 1.dp

private val SELECTION_RING_WIDTH_DP = 2.dp

/**
 * The first child, the swatches, and the second, the buttons, on one line with at least
 * [gapDp] kept clear between them: the swatches get the width that leaves and show as many
 * as it holds. Where that is under [leastDp], the buttons keep the line and the swatches go
 * on one of their own above it, never under the buttons.
 */
@Composable
internal fun SwatchesBesideButtons(
    gapDp: Dp,
    leastDp: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val width = constraints.maxWidth
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val buttonsPlaceable = measurables[1].measure(looseConstraints)
        val room = width - buttonsPlaceable.width - gapDp.roundToPx()
        val isBeside = room >= leastDp.roundToPx()
        val swatchesPlaceable = measurables[0].measure(
            looseConstraints.copy(maxWidth = if (isBeside) room else width),
        )
        val height = if (isBeside) {
            maxOf(swatchesPlaceable.height, buttonsPlaceable.height)
        } else {
            swatchesPlaceable.height + buttonsPlaceable.height
        }
        layout(width, height) {
            if (isBeside) {
                swatchesPlaceable.placeRelative(0, (height - swatchesPlaceable.height) / 2)
                buttonsPlaceable.placeRelative(
                    width - buttonsPlaceable.width,
                    (height - buttonsPlaceable.height) / 2,
                )
            } else {
                swatchesPlaceable.placeRelative(0, 0)
                buttonsPlaceable.placeRelative(
                    width - buttonsPlaceable.width,
                    swatchesPlaceable.height,
                )
            }
        }
    }
}

/**
 * A recent or a preset [color], offered to pick, announced as [description]. The tap, the
 * click action a screen reader or a switch performs, and a confirming key once a keyboard has
 * focused it pick it alike.
 */
@Composable
private fun OfferedSwatch(
    color: Int,
    description: String,
    clickLabel: String,
    pickerParts: PickerParts,
    modifier: Modifier,
) = with(pickerParts) {
    val currentOnClick by rememberUpdatedState { onColorChange(color.toHsvColor()) }
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .sizeIn(minWidth = dimensions.touchTarget, minHeight = dimensions.touchTarget)
            .semantics {
                contentDescription = description
                role = Role.Button
                onClick(label = clickLabel) {
                    currentOnClick()
                    true
                }
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onKeyEvent { event -> event.confirms { currentOnClick() } }
            .focusable()
            .pointerInput(color) { detectTapGestures { currentOnClick() } },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(dimensions.recentSwatch)
                .focusRing(
                    { isFocused },
                    shapes.control,
                    colors.focusRing.takeOrElse { MaterialTheme.colorScheme.secondary },
                    dimensions.focusRingWidth,
                )
                .clip(shapes.control)
                .background(Color(color)),
        )
    }
}

/** Calls [onConfirm] on the release of a key that confirms a focused button, as a click does,
 *  and takes its press as well, so neither reaches the host behind the sheet. */
private fun KeyEvent.confirms(onConfirm: () -> Unit): Boolean = (key in CONFIRMING_KEYS).also {
    if (it && type == KeyEventType.KeyUp) onConfirm()
}

/** The keys Compose's own `clickable` confirms with. */
private val CONFIRMING_KEYS = setOf(Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar)

/**
 * What goes before a control drawn [drawnDp] across, so the drawn edges stay
 * [ColorPickerDimensions.betweenControls] apart: the margin its touch target
 * leaves around the drawing already counts towards that.
 */
internal fun ColorPickerDimensions.gapAround(drawnDp: Dp): Dp =
    (betweenControls - touchMargin(drawnDp)).coerceAtLeast(0.dp)

/** What a control's touch target leaves on each side of a drawing [drawnDp] across. */
internal fun ColorPickerDimensions.touchMargin(drawnDp: Dp): Dp = (touchTarget - drawnDp) / 2
