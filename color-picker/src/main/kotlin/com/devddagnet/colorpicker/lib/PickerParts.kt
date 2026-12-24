package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
import androidx.compose.ui.unit.Constraints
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
    val onConfirmClick: () -> Unit,
    val onCancelClick: () -> Unit,
    val colorPickerStrings: ColorPickerStrings,
    /** Held by the sheet rather than the field, so it outlives a change of arrangement. */
    val hexFieldState: HexFieldState,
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

/** The title, with the hex field at the end of its line, and the field's error under both while
 *  its text is refused. At the sheet's top, the field stays above a soft keyboard rising from the
 *  bottom, and shares a line every arrangement has. */
@Composable
internal fun PickerTitle(pickerParts: PickerParts) = with(pickerParts) {
    // The full width, so it starts at the sheet's edge where a column centres it.
    Column(Modifier.fillMaxWidth().padding(bottom = dimensions.betweenControls)) {
        TitleBesideField(gapDp = dimensions.betweenControls) {
            Text(
                text = colorPickerStrings.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                // Read first, though beside the color field area it comes after it.
                modifier = Modifier.semantics { traversalIndex = -1f },
            )
            PickerHexField(pickerParts)
        }
        HexFieldError(hexFieldState, colorPickerStrings)
    }
}

/**
 * The first child, the title, and the second, the field, on one line, the field at its end and the
 * title wrapping in what the field leaves. Where that is narrower than the title's longest word, as
 * in large text, the field goes under the title instead, so no word is broken.
 */
@Composable
internal fun TitleBesideField(gapDp: Dp, content: @Composable () -> Unit) =
    Layout(content = content) { measurables, constraints ->
        val width = constraints.maxWidth
        val fieldPlaceable = measurables[1].measure(Constraints(maxWidth = width))
        val gap = gapDp.roundToPx()
        val room = width - fieldPlaceable.width - gap
        val isBeside = measurables[0].minIntrinsicWidth(Constraints.Infinity) <= room
        val titlePlaceable =
            measurables[0].measure(Constraints(maxWidth = if (isBeside) room else width))
        val height = if (isBeside) {
            maxOf(titlePlaceable.height, fieldPlaceable.height)
        } else {
            titlePlaceable.height + gap + fieldPlaceable.height
        }
        layout(width, height) {
            if (isBeside) {
                titlePlaceable.placeRelative(0, (height - titlePlaceable.height) / 2)
                fieldPlaceable.placeRelative(
                    width - fieldPlaceable.width,
                    (height - fieldPlaceable.height) / 2,
                )
            } else {
                titlePlaceable.placeRelative(0, 0)
                fieldPlaceable.placeRelative(0, titlePlaceable.height + gap)
            }
        }
    }

/** Reads the color only through [PickerParts.color], in the field's effect and handlers, so a drag
 *  recomposes the digits and not the title's line. Where the sheet takes no opacity, a typed
 *  `AARRGGBB` keeps the opacity the color has, as the sheet's other controls do. */
@Composable
private fun PickerHexField(pickerParts: PickerParts) = with(pickerParts) {
    HexField(
        hexFieldState = hexFieldState,
        color = color,
        onColorChange = { typed ->
            onColorChange(if (isAlphaAdjustable) typed else typed.copy(alpha = color().alpha))
        },
        colorPickerStrings = colorPickerStrings,
        modifier = Modifier,
        shape = OutlinedTextFieldDefaults.shape,
        dimensions = dimensions,
    )
}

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
 * The swatches beside the buttons, a touch target clear of them, showing as many as that
 * line holds. Where it holds fewer than the color being mixed and [RECENTS_BESIDE] recents,
 * they take a line of their own above the buttons instead, unless
 * [PickerParts.isFooterOneLine] says the height has no room for that line: then they keep
 * to the buttons' line down to the color being mixed alone.
 */
@Composable
internal fun PickerFooter(pickerParts: PickerParts) = with(pickerParts) {
    SwatchesBesideButtons(
        gapDp = dimensions.touchTarget * SWATCHES_CLEAR_OF_BUTTONS,
        leastDp = dimensions.swatchesWidth(recents = if (isFooterOneLine) 0 else RECENTS_BESIDE),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensions.gapAround(dimensions.swatch)),
    ) {
        PickerSwatches(pickerParts)
        Row { PickerButtons(pickerParts) }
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

/** The color being mixed, ringed, then the recents, on one line: the ones past its end
 *  are left out rather than squeezing the buttons. */
@Composable
private fun PickerSwatches(pickerParts: PickerParts) = with(pickerParts) {
    FlowRow(maxLines = 1, itemVerticalAlignment = Alignment.CenterVertically) {
        CurrentSwatch(pickerParts)
        recentColors.forEach { recent ->
            RecentSwatch(
                recent = recent,
                colorPickerStrings = colorPickerStrings,
                shape = shapes.control,
                dimensions = dimensions,
                onRecentClick = { onColorChange(recent.toHsvColor()) },
            )
        }
    }
}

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
 * A color picked before, offered again. The tap and the click action a screen
 * reader or a switch performs pick it alike.
 */
@Composable
private fun RecentSwatch(
    recent: Int,
    colorPickerStrings: ColorPickerStrings,
    shape: Shape,
    dimensions: ColorPickerDimensions,
    onRecentClick: () -> Unit,
) {
    val currentOnRecentClick by rememberUpdatedState(onRecentClick)
    Box(
        modifier = Modifier
            .padding(start = dimensions.gapAround(dimensions.recentSwatch))
            .sizeIn(minWidth = dimensions.touchTarget, minHeight = dimensions.touchTarget)
            .semantics {
                contentDescription = colorPickerStrings.recent
                role = Role.Button
                onClick(label = colorPickerStrings.useRecent) {
                    currentOnRecentClick()
                    true
                }
            }
            .pointerInput(recent) { detectTapGestures { currentOnRecentClick() } },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(dimensions.recentSwatch)
                .clip(shape)
                .background(Color(recent)),
        )
    }
}

/**
 * What goes before a control drawn [drawnDp] across, so the drawn edges stay
 * [ColorPickerDimensions.betweenControls] apart: the margin its touch target
 * leaves around the drawing already counts towards that.
 */
internal fun ColorPickerDimensions.gapAround(drawnDp: Dp): Dp =
    (betweenControls - touchMargin(drawnDp)).coerceAtLeast(0.dp)

/** What a control's touch target leaves on each side of a drawing [drawnDp] across. */
internal fun ColorPickerDimensions.touchMargin(drawnDp: Dp): Dp = (touchTarget - drawnDp) / 2
