package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize

/**
 * Marks the child of [PickerColumn] that takes whatever height the others leave.
 * A layout id rather than a position, because a control added or reordered above
 * it would silently make some other child the square one.
 */
internal const val PICKER_COLOR_FIELD_AREA = "colorPickerColorFieldArea"

/**
 * A column that hands the child tagged [PICKER_COLOR_FIELD_AREA] exactly what [heightBudgetDp]
 * leaves once every other child has measured, as a square, so the buttons cannot
 * be pushed out of the window by a guessed budget for what surrounds it that
 * user-scaled text outgrows. Held taller than its children, as a full-height sheet holds
 * it, it keeps its last child, by position, at its foot.
 *
 * @param smallestAreaDp the side that child keeps whatever the budget, being a
 *   control that has to stay touchable.
 */
@Composable
internal fun PickerColumn(
    heightBudgetDp: Dp,
    smallestAreaDp: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val areaIndex = measurables.indexOfFirst { it.layoutId == PICKER_COLOR_FIELD_AREA }
        check(areaIndex >= 0) { "PickerColumn needs a child tagged $PICKER_COLOR_FIELD_AREA" }

        val looseConstraints = Constraints(maxWidth = constraints.maxWidth)
        val placeables = arrayOfNulls<Placeable>(measurables.size)
        var others = 0
        measurables.forEachIndexed { index, measurable ->
            if (index != areaIndex) {
                placeables[index] =
                    measurable.measure(looseConstraints).also { others += it.height }
            }
        }

        val side = (heightBudgetDp.roundToPx() - others)
            .coerceAtLeast(smallestAreaDp.roundToPx())
            .coerceAtMost(constraints.maxWidth)
        placeables[areaIndex] = measurables[areaIndex].measure(Constraints.fixed(side, side))

        val height = maxOf(others + side, constraints.minHeight)
        layout(constraints.maxWidth, height) {
            var y = 0
            placeables.forEachIndexed { index, nullablePlaceable ->
                val placeable = checkNotNull(nullablePlaceable)
                if (index == placeables.lastIndex) y = height - placeable.height
                placeable.placeRelative(x = (constraints.maxWidth - placeable.width) / 2, y = y)
                y += placeable.height
            }
        }
    }
}

/**
 * The square color field area that picks saturation across and value down, for the hue
 * [hsvColor] already carries. It fills whatever [modifier] gives it; nothing here
 * makes it square.
 *
 * @param hsvColor the color the thumb is placed for. Only its hue is drawn.
 * @param onColorChange the same color with a new saturation and value, on every
 *   tap and on every step of a drag.
 * @param colors what the thumb is painted.
 * @param shape the color field area is clipped to. The thumb is inset by its own radius
 *   so that the clip cannot cut it in half at either end; the shape decides
 *   only how round the corner doing the cutting is.
 * @param dimensions the thumb is sized from.
 * @param colorPickerStrings the words for the steps a screen reader or a switch takes
 *   across the color field area in place of a drag.
 *
 * Focusable by keyboard: the arrow keys step saturation across and value up and down, Shift
 * taking a larger step, and a ring in [ColorPickerColors.focusRing] shows the focus.
 */
@Composable
fun SaturationValueArea(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    colorPickerStrings: ColorPickerStrings,
    modifier: Modifier = Modifier,
    colors: ColorPickerColors = ColorPickerDefaults.colors(),
    shape: Shape = ColorPickerDefaults.shapes().area,
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
) {
    // The pointer reports positions in pixels, so the size is read at layout:
    // a control that waits for its first draw to learn it refuses its first
    // gesture.
    var areaSize by remember { mutableStateOf(Size.Zero) }

    // Read through state, never captured: the pointer coroutines outlive every
    // recomposition, and a drag applied to the color they were born with
    // silently discards whatever the other controls picked since.
    val currentHsvColor by rememberUpdatedState(hsvColor)
    val currentOnChange by rememberUpdatedState(onColorChange)
    val density = LocalDensity.current
    var isFocused by remember { mutableStateOf(false) }
    val focusRingColor = colors.focusRing.takeOrElse { MaterialTheme.colorScheme.secondary }

    fun update(positionOffset: Offset) {
        if (areaSize.width <= 0f || areaSize.height <= 0f) return
        val thumbRadiusPx = density.saturationValueThumbRadiusPx(dimensions.thumbRadius)
        currentOnChange(
            currentHsvColor.copy(
                saturation = areaSize.horizontalTrack(thumbRadiusPx).fractionAt(positionOffset.x),
                value = 1f - areaSize.verticalTrack(thumbRadiusPx).fractionAt(positionOffset.y),
            ),
        )
    }

    val tintBrush =
        remember(hsvColor.hue) {
            Brush.horizontalGradient(listOf(Color.White, Color.hsv(hsvColor.hue, 1f, 1f)))
        }
    Canvas(
        modifier = modifier
            .focusRing({ isFocused }, shape, focusRingColor, dimensions.focusRingWidth)
            .clip(shape)
            .onSizeChanged { areaSize = it.toSize() }
            .shadeSteps(color = {
                currentHsvColor
            }, onColorChange = { currentOnChange(it) }, colorPickerStrings)
            .onFocusChanged { isFocused = it.isFocused }
            .onKeyEvent { event -> event.shade(currentHsvColor)?.also(currentOnChange) != null }
            .focusable()
            .pointerInput(Unit) { detectTapGestures { update(it) } }
            .pointerInput(Unit) {
                detectDragGestures { pointerInputChange, _ -> update(pointerInputChange.position) }
            },
    ) {
        drawRect(tintBrush)
        drawRect(SHADE_BRUSH)

        val thumbRadiusPx = saturationValueThumbRadiusPx(dimensions.thumbRadius)
        val centreOffset = Offset(
            x = size.horizontalTrack(thumbRadiusPx).positionOf(hsvColor.saturation),
            y = size.verticalTrack(thumbRadiusPx).positionOf(1f - hsvColor.value),
        )
        drawCircle(colors.thumb, radius = thumbRadiusPx, center = centreOffset)
        drawCircle(
            colors.thumbCore,
            radius = thumbRadiusPx * dimensions.thumbCoreRatio,
            center = centreOffset,
        )
    }
}

/**
 * The full circle of hues, left to right, at full saturation and value whatever
 * [hsvColor] holds for those.
 *
 * @param hsvColor the color whose hue the thumb is placed for.
 * @param onColorChange the same color with a new hue, in degrees `0f..360f`.
 * @param colors what the thumb is painted.
 * @param shape the track is clipped to.
 * @param dimensions the track's height comes from.
 */
@Composable
fun HueSlider(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    modifier: Modifier = Modifier,
    colors: ColorPickerColors = ColorPickerDefaults.colors(),
    shape: Shape = ColorPickerDefaults.shapes().control,
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
) {
    GradientSlider(
        brush = HUES_BRUSH,
        fraction = hsvColor.hue / FULL_TURN_DEGREES,
        onFractionChange = { onColorChange(hsvColor.copy(hue = it * FULL_TURN_DEGREES)) },
        modifier = modifier,
        colors = colors,
        shape = shape,
        dimensions = dimensions,
    )
}

/**
 * Transparent to fully opaque, left to right, in the color [hsvColor] already is.
 *
 * Drawn over nothing, so a translucent thumb position reads against whatever is
 * behind the slider rather than against a checkerboard.
 *
 * @param hsvColor the color whose alpha the thumb is placed for.
 * @param onColorChange the same color with a new alpha, `0f..1f`.
 * @param colors what the thumb is painted.
 * @param shape the track is clipped to.
 * @param dimensions the track's height comes from.
 */
@Composable
fun AlphaSlider(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    modifier: Modifier = Modifier,
    colors: ColorPickerColors = ColorPickerDefaults.colors(),
    shape: Shape = ColorPickerDefaults.shapes().control,
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
) {
    val fadeBrush = remember(hsvColor.hue, hsvColor.saturation, hsvColor.value) {
        Brush.horizontalGradient(
            listOf(Color.Transparent, Color.hsv(hsvColor.hue, hsvColor.saturation, hsvColor.value)),
        )
    }
    GradientSlider(
        brush = fadeBrush,
        fraction = hsvColor.alpha,
        onFractionChange = { onColorChange(hsvColor.copy(alpha = it)) },
        modifier = modifier,
        colors = colors,
        shape = shape,
        dimensions = dimensions,
    )
}

/**
 * A horizontal track painted with any [brush], carrying a thumb as tall as the
 * track. The building block the hue and opacity sliders are, and the one to
 * reach for to add a third: a temperature or a lightness ramp is this with
 * another gradient.
 *
 * @param brush painted across the whole track, so its stops are what the
 *   positions mean.
 * @param fraction `0f` at the left end of the track through `1f` at the right.
 * @param onFractionChange the fraction touched, on every tap and on every step
 *   of a drag. Clamped to `0f..1f`, a touch past either end reaching it.
 * @param colors what the thumb is painted.
 * @param shape the track and its thumb are clipped to.
 * @param dimensions the track's height comes from.
 *
 * Focusable by keyboard: left and right step the fraction, Shift taking a larger step, Home and
 * End go to the ends, and a ring in [ColorPickerColors.focusRing] shows the focus. Up and down
 * stay free to move focus between stacked controls.
 */
@Composable
fun GradientSlider(
    brush: Brush,
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    colors: ColorPickerColors = ColorPickerDefaults.colors(),
    shape: Shape = ColorPickerDefaults.shapes().control,
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
) {
    // At layout, like the area's, so the first gesture already knows it.
    var sliderSize by remember { mutableStateOf(Size.Zero) }

    // Through state for the same reason as the area's: the drag handlers are
    // as old as the slider, the lambda they were given is not.
    val currentOnFraction by rememberUpdatedState(onFractionChange)
    val currentFraction by rememberUpdatedState(fraction)
    var isFocused by remember { mutableStateOf(false) }
    val focusRingColor = colors.focusRing.takeOrElse { MaterialTheme.colorScheme.secondary }

    fun update(x: Float) {
        if (sliderSize.width <= 0f) return
        currentOnFraction(sliderSize.horizontalTrackWithFullHeightThumb().fractionAt(x))
    }

    // The touch is taken across the whole box and the track drawn in its
    // middle, both full width, so a touch's x is already the track's.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensions.touchTarget)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                setProgress { target ->
                    currentOnFraction(target.coerceIn(0f, 1f))
                    true
                }
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onKeyEvent { event ->
                event.sliderFraction(currentFraction)?.also(currentOnFraction) != null
            }
            .focusable()
            .pointerInput(Unit) { detectTapGestures { update(it.x) } }
            .pointerInput(Unit) {
                detectDragGestures { pointerInputChange, _ ->
                    update(pointerInputChange.position.x)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensions.sliderHeight)
                .focusRing({ isFocused }, shape, focusRingColor, dimensions.focusRingWidth)
                .clip(shape)
                .onSizeChanged { sliderSize = it.toSize() },
        ) {
            drawRect(brush)

            val radius = size.height / 2f
            val centreOffset =
                Offset(size.horizontalTrackWithFullHeightThumb().positionOf(fraction), radius)
            drawCircle(colors.thumb, radius = radius, center = centreOffset)
            drawCircle(
                colors.thumbCore,
                radius = radius * dimensions.thumbCoreRatio,
                center = centreOffset,
            )
        }
    }
}

/**
 * Saturation and value as four steps, since a screen reader or a switch cannot
 * drag across the color field area. Read through [color] at the moment of the step, so a
 * step taken after another control moved keeps what that control picked.
 */
private fun Modifier.shadeSteps(
    color: () -> HsvColor,
    onColorChange: (HsvColor) -> Unit,
    colorPickerStrings: ColorPickerStrings,
) = semantics {
    fun step(label: String, saturation: Float = 0f, value: Float = 0f) =
        CustomAccessibilityAction(label) {
            val hsvColor = color()
            onColorChange(
                hsvColor.copy(
                    saturation = (hsvColor.saturation + saturation).coerceIn(0f, 1f),
                    value = (hsvColor.value + value).coerceIn(0f, 1f),
                ),
            )
            true
        }
    customActions = listOf(
        step(colorPickerStrings.moreSaturated, saturation = SHADE_STEP),
        step(colorPickerStrings.lessSaturated, saturation = -SHADE_STEP),
        step(colorPickerStrings.lighter, value = SHADE_STEP),
        step(colorPickerStrings.darker, value = -SHADE_STEP),
    )
}

/** A twentieth, the step a screen reader's own gesture moves a slider by, so the
 *  color field area answers as finely as the hue and opacity sliders beside it. */
private const val SHADE_STEP = 0.05f

private val HUES_BRUSH = Brush.horizontalGradient(
    listOf(0f, 60f, 120f, 180f, 240f, 300f, 360f).map {
        Color.hsv(it, 1f, 1f)
    },
)

private val SHADE_BRUSH = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))

internal fun HsvColor.toComposeColor(): Color = Color(toArgb())

/** The controls are only ever seen on the dialog's surface, at its width. */
@Composable
internal fun ColorPickerPreview(content: @Composable () -> Unit) {
    PreviewTheme {
        Column(
            modifier = Modifier
                .width(PREVIEW_SURFACE_WIDTH_DP)
                .background(MaterialTheme.colorScheme.surface)
                .padding(ColorPickerDefaults.dimensions().sheetPadding),
        ) {
            content()
        }
    }
}

@Preview(name = "Saturation and value", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun SaturationValueAreaPreview() = ColorPickerPreview {
    SaturationValueArea(
        hsvColor = PREVIEW_HSV_COLOR,
        onColorChange = {},
        colorPickerStrings = PREVIEW_STRINGS,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

/** The thumb sits on the corner here, which is where clipping would first show. */
@Preview(name = "Saturation and value, fully saturated", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun SaturationValueAreaSaturatedPreview() = ColorPickerPreview {
    SaturationValueArea(
        hsvColor = PREVIEW_HSV_COLOR.copy(saturation = 1f, value = 1f),
        onColorChange = {},
        colorPickerStrings = PREVIEW_STRINGS,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

@Preview(name = "Hue slider", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun HueSliderPreview() = ColorPickerPreview {
    HueSlider(hsvColor = PREVIEW_HSV_COLOR, onColorChange = {})
}

@Preview(name = "Alpha slider", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun AlphaSliderPreview() = ColorPickerPreview {
    AlphaSlider(hsvColor = PREVIEW_HSV_COLOR, onColorChange = {})
}

/** The thumb mid-track: the track is the same at any opacity, and only the thumb moves. */
@Preview(name = "Alpha slider, half transparent", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun AlphaSliderHalfPreview() = ColorPickerPreview {
    AlphaSlider(hsvColor = PREVIEW_HSV_COLOR.copy(alpha = 0.5f), onColorChange = {})
}

/** The controls as a keyboard leaves them, the hue slider focused and ringed. Focus is requested
 *  once composed, which the interactive preview and the screenshot test both run. */
@Preview(name = "Controls, the hue slider focused by a keyboard", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun ControlsKeyboardFocusPreview() = ColorPickerPreview {
    val focusRequester = remember { FocusRequester() }
    val dimensions = ColorPickerDefaults.dimensions()
    SaturationValueArea(
        hsvColor = PREVIEW_HSV_COLOR,
        onColorChange = {},
        colorPickerStrings = PREVIEW_STRINGS,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.5f),
    )
    HueSlider(
        hsvColor = PREVIEW_HSV_COLOR,
        onColorChange = {},
        modifier = Modifier
            .padding(top = dimensions.betweenControls)
            .focusRequester(focusRequester),
    )
    AlphaSlider(hsvColor = PREVIEW_HSV_COLOR, onColorChange = {})
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
}

private val PREVIEW_SURFACE_WIDTH_DP = 320.dp
