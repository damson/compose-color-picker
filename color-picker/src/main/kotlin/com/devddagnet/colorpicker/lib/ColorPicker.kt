package com.devddagnet.colorpicker.lib

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize

/**
 * A saturation and value area with hue and opacity sliders.
 *
 * Composed into the host window rather than a [androidx.compose.ui.window.Dialog]
 * of its own: a new window takes no input until its first frame is committed, so the
 * tap right after the opening, the picking tap, would land in that gap and be dropped.
 * It fills what its host gives it and dismisses on a tap outside the sheet.
 *
 * On a foldable, the sheet keeps to one page of the hinge where a page seats it. With a
 * mouse or a trackpad in a window from the expanded width and the compact height, it is a
 * popover at the window's bottom start instead, over a lighter scrim, sized by
 * [finePointerDimensions].
 *
 * @param initialColor the color to open on, packed as ARGB. Changing it
 *   restarts the picker on the new value and discards anything picked since.
 * @param onColorPick the chosen color, packed as ARGB, when the confirm
 *   button is pressed. This does not dismiss the picker: the caller does.
 * @param onDismissRequest called for the cancel button, a tap on the scrim, the
 *   back gesture and Escape alike.
 * @param onColorChange the color being picked, packed as ARGB, each time it changes while the
 *   picker is open: a drag, a slider, a recent or a preset swatch. Not called on opening, nor
 *   when a new [initialColor] restarts the picker, nor for a change that leaves the packed color
 *   as it was.
 *   Dismissing does not call it back with [initialColor]: a host previewing the color restores
 *   its own in [onDismissRequest].
 * @param recentColors offered beside the swatch, newest first, packed as ARGB.
 *   At most [ColorPickerDimensions.recentsShown] are shown, fewer where their line holds fewer.
 * @param isAlphaAdjustable whether the opacity slider is offered. Without it, the
 *   color keeps the opacity it opened on, or the one a recent or a preset swatch carries.
 * @param colorPickerStrings every word shown or announced, from the host's own resources.
 * @param colors what the thumbs and the scrim are painted.
 * @param shapes how the sheet and the controls are rounded.
 * @param dimensions how the sheet and the controls are sized.
 * @param finePointerDimensions how the popover and its controls are sized.
 * @param showcasePainter a picture shown in the color being picked, in the widest
 *   strip of the window the sheet leaves free. None shows nothing there.
 * @param presetColors the host's own colors, such as a brand palette, packed as ARGB and offered
 *   in this order above the recents, on at most two lines of their own: those past the second
 *   are left out. The color field area gives up height for those lines, down to
 *   [ColorPickerDimensions.smallestArea], and where two do not fit they take one. Only a window
 *   too short for even one line has them follow the recents on the buttons' line, as many as it
 *   holds. Empty shows nothing.
 */
@Composable
fun ColorPickerSheet(
    initialColor: Int,
    onColorPick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    onColorChange: (Int) -> Unit = {},
    isAlphaAdjustable: Boolean = true,
    recentColors: List<Int> = emptyList(),
    colorPickerStrings: ColorPickerStrings,
    colors: ColorPickerColors = ColorPickerDefaults.colors(),
    shapes: ColorPickerShapes = ColorPickerDefaults.shapes(),
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
    finePointerDimensions: ColorPickerDimensions = ColorPickerDefaults.finePointerDimensions(),
    showcasePainter: Painter? = null,
    presetColors: List<Int> = emptyList(),
) = ColorPickerSheet(
    initialColor = initialColor,
    onColorPick = onColorPick,
    onDismissRequest = onDismissRequest,
    onColorChange = onColorChange,
    isAlphaAdjustable = isAlphaAdjustable,
    recentColors = recentColors,
    presetColors = presetColors,
    colorPickerStrings = colorPickerStrings,
    colors = colors,
    shapes = shapes,
    dimensions = dimensions,
    finePointerDimensions = finePointerDimensions,
    showcasePainter = showcasePainter,
    pickerFold = currentPickerFold(),
    hasFinePointer = isPointerFine(),
)

/** [ColorPickerSheet] under the name it shipped with in 0.1.0, which said it was a dialog. It takes
 *  no preset colors, which keeps its signature as it shipped: the replacement offers them. */
@Deprecated(
    "Renamed ColorPickerSheet: it composes into the host window, not a Dialog, and a dialog " +
        "is only one of the shapes it takes.",
    ReplaceWith(
        "ColorPickerSheet(initialColor, onColorPick, onDismissRequest, onColorChange, " +
            "isAlphaAdjustable, recentColors, colorPickerStrings, colors, shapes, dimensions, " +
            "finePointerDimensions, showcasePainter)",
    ),
)
@Composable
fun ColorPickerDialog(
    initialColor: Int,
    onColorPick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    onColorChange: (Int) -> Unit = {},
    isAlphaAdjustable: Boolean = true,
    recentColors: List<Int> = emptyList(),
    colorPickerStrings: ColorPickerStrings,
    colors: ColorPickerColors = ColorPickerDefaults.colors(),
    shapes: ColorPickerShapes = ColorPickerDefaults.shapes(),
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
    finePointerDimensions: ColorPickerDimensions = ColorPickerDefaults.finePointerDimensions(),
    showcasePainter: Painter? = null,
) = ColorPickerSheet(
    initialColor = initialColor,
    onColorPick = onColorPick,
    onDismissRequest = onDismissRequest,
    onColorChange = onColorChange,
    isAlphaAdjustable = isAlphaAdjustable,
    recentColors = recentColors,
    colorPickerStrings = colorPickerStrings,
    colors = colors,
    shapes = shapes,
    dimensions = dimensions,
    finePointerDimensions = finePointerDimensions,
    showcasePainter = showcasePainter,
)

/** The picker, with the [pickerFold] across the window, in the window's coordinates, or none, and
 *  [hasFinePointer] when a mouse or a trackpad is there to point with. */
@Composable
internal fun ColorPickerSheet(
    initialColor: Int,
    onColorPick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    onColorChange: (Int) -> Unit = {},
    isAlphaAdjustable: Boolean = true,
    recentColors: List<Int> = emptyList(),
    presetColors: List<Int> = emptyList(),
    colorPickerStrings: ColorPickerStrings,
    colors: ColorPickerColors = ColorPickerDefaults.colors(),
    shapes: ColorPickerShapes = ColorPickerDefaults.shapes(),
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
    finePointerDimensions: ColorPickerDimensions = ColorPickerDefaults.finePointerDimensions(),
    showcasePainter: Painter? = null,
    pickerFold: PickerFold?,
    hasFinePointer: Boolean = false,
) {
    var hsvColor by rememberSaveable(initialColor, stateSaver = HsvColorSaver) {
        mutableStateOf(initialColor.toHsvColor())
    }

    // Guarded, because the IDE's preview host has no back dispatcher to hand.
    if (!LocalInspectionMode.current) {
        BackHandler(onBack = onDismissRequest)
    }
    val pickerParts = PickerParts(
        color = { hsvColor },
        onColorChange = { changed ->
            val changedArgb = changed.toArgb()
            if (changedArgb != hsvColor.toArgb()) onColorChange(changedArgb)
            hsvColor = changed
        },
        isAlphaAdjustable = isAlphaAdjustable,
        recentColors = recentColors.take(dimensions.recentsShown),
        presetColors = presetColors,
        onConfirmClick = { onColorPick(hsvColor.toArgb()) },
        onCancelClick = onDismissRequest,
        colorPickerStrings = colorPickerStrings,
        colors = colors,
        shapes = shapes,
        dimensions = dimensions,
    )
    // Keyboard focus moves into the sheet as it opens, onto the sheet itself rather than a
    // control so nothing is ringed for a touch, and stays there until it closes: the sheet
    // shares the host's window, and a key reaching a host control behind it would change
    // the host's color, which a host passes back as initialColor and so restarts the sheet.
    val sheetFocusRequester = remember { FocusRequester() }
    LaunchedEffect(sheetFocusRequester) { sheetFocusRequester.requestFocus() }
    // Where the picker starts in the window, which the hinge's bounds are measured from:
    // the host's content can start under a bar where it does not draw edge to edge.
    var originDpOffset by remember { mutableStateOf<DpOffset?>(null) }
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            // No control inside takes Escape. On the release, which a held key sends once
            // where it repeats the press.
            .onKeyEvent { event ->
                (event.key == Key.Escape && event.type == KeyEventType.KeyUp)
                    .also { if (it) onDismissRequest() }
            }
            .focusRequester(sheetFocusRequester)
            .focusProperties { onExit = { cancelFocusChange() } }
            .focusTarget()
            .onGloballyPositioned {
                originDpOffset =
                    with(density) { it.positionInWindow().run { DpOffset(x.toDp(), y.toDp()) } }
            },
    ) {
        // The picker's size stands for the window's, which Material's breakpoints are
        // classes of: the picker fills the host's content, the window less any bar it
        // does not draw under.
        val windowDpSize = DpSize(maxWidth, maxHeight)
        val layoutDirection = LocalLayoutDirection.current
        // A fold cannot be placed before the picker knows where it sits, so its first
        // frame draws nothing rather than a sheet on the wrong page.
        val localPickerFold = if (pickerFold == null) {
            null
        } else {
            originDpOffset?.let { pickerFold.movedBy(-it.x, -it.y) } ?: return@BoxWithConstraints
        }
        val pickerFrame = pickerFrame(
            windowDpSize = windowDpSize,
            pickerFold = localPickerFold,
            insetsPaddingValues = WindowInsets.safeDrawing.asPaddingValues(),
            layoutDirection = layoutDirection,
            sheetPaddingDp = dimensions.sheetPadding,
            hasFinePointer = hasFinePointer,
        )
        val isPopover = pickerFrame.pickerContainer == PickerContainer.Popover
        val sizedPickerParts = if (isPopover) {
            pickerParts.copy(
                dimensions = finePointerDimensions,
                recentColors = recentColors.take(finePointerDimensions.recentsShown),
            )
        } else {
            pickerParts
        }
        Box(
            // The sheet's sibling, never its parent, so a tap on the sheet
            // cannot fall through to the dismissal behind it.
            modifier = Modifier
                .fillMaxSize()
                .background(if (isPopover) colors.popoverScrim else colors.scrim)
                .pointerInput(Unit) { detectTapGestures { onDismissRequest() } },
        )
        PickerLayoutChooser(
            sizedPickerParts,
            windowDpSize,
            pickerFrame,
            Modifier.fillMaxSize(),
        ) { pickerLayout ->
            PickerBoard(
                pickerParts = sizedPickerParts.copy(
                    isFooterOneLine = pickerLayout.isFooterOneLine,
                    presetLines = pickerLayout.presetLines,
                ),
                pickerLayout = pickerLayout,
                pickerFrame = pickerFrame,
                showcasePainter = showcasePainter,
            )
        }
    }
}

/**
 * The board the sheet sits on, inside the margin a tap dismisses through, with the
 * showcase in what the sheet leaves of it. No scroll behind the sheet, deliberately:
 * a scrollable sheet contests the vertical drags that do the picking, so the color
 * field area shrinks to fit instead, down to a bare touch target if it must.
 */
@Composable
private fun PickerBoard(
    pickerParts: PickerParts,
    pickerLayout: PickerLayout,
    pickerFrame: PickerFrame,
    showcasePainter: Painter?,
) = with(pickerParts) {
    var placedSheetRect by remember { mutableStateOf<Rect?>(null) }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(pickerFrame.boardPadding(dimensions.windowMargin)),
        contentAlignment = when (pickerFrame.pickerContainer) {
            PickerContainer.EndSheet,
            PickerContainer.SideSheet,
            PickerContainer.EndPage,
            -> Alignment.CenterEnd
            PickerContainer.BottomSheet, PickerContainer.BottomPage -> Alignment.BottomCenter
            PickerContainer.StartPage -> Alignment.CenterStart
            PickerContainer.TopPage -> Alignment.TopCenter
            PickerContainer.Dialog -> Alignment.Center
            PickerContainer.Popover -> Alignment.BottomStart
        },
    ) {
        val sheetRect = placedSheetRect
        if (showcasePainter != null && sheetRect != null) {
            PickerShowcase(
                color = color,
                boardRect = Rect(
                    0f,
                    0f,
                    constraints.maxWidth.toFloat(),
                    constraints.maxHeight.toFloat(),
                ),
                sheetRect = pickerFrame.besideHinge(sheetRect, LocalDensity.current),
                showcasePainter = showcasePainter,
                modifier = Modifier.matchParentSize(),
            )
        }
        PickerSheet(
            pickerParts,
            pickerLayout,
            pickerFrame,
            boardDpSize = DpSize(maxWidth, maxHeight),
            onPlaced = { placedSheetRect = it },
        )
    }
}

/** The showcase in the color being picked, read from [color] here so that a new color
 *  recomposes this and not the board around it. */
@Composable
private fun PickerShowcase(
    color: () -> HsvColor,
    boardRect: Rect,
    sheetRect: Rect,
    showcasePainter: Painter,
    modifier: Modifier,
) = ColorShowcase(color().toComposeColor(), boardRect, sheetRect, showcasePainter, modifier)

/** The sheet in the container [pickerFrame] names and the arrangement [pickerLayout] names, sized from
 *  the [boardDpSize] it sits on. */
@Composable
private fun PickerSheet(
    pickerParts: PickerParts,
    pickerLayout: PickerLayout,
    pickerFrame: PickerFrame,
    boardDpSize: DpSize,
    onPlaced: (Rect) -> Unit,
) = with(pickerParts) {
    val sheetModifier = Modifier
        .onPlaced { onPlaced(it.boundsInParent()) }
        .sheetSize(pickerFrame, pickerLayout.isColorFieldAreaBeside, dimensions)
        .pickerSheet(pickerParts, pickerFrame, MaterialTheme.colorScheme.surface)
    val innerDpSize = pickerFrame.inside(boardDpSize, dimensions.sheetPadding)
    if (pickerLayout.isColorFieldAreaBeside) {
        ColorFieldAreaBeside(pickerParts, innerDpSize, sheetModifier)
    } else {
        Stacked(pickerParts, innerDpSize.height, sheetModifier)
    }
}

private fun Modifier.pickerSheet(
    pickerParts: PickerParts,
    pickerFrame: PickerFrame,
    surfaceColor: Color,
): Modifier = with(pickerParts) {
    this@pickerSheet
        // A pane, not `dialog()`: the sheet is deliberately no window,
        // and the screenshot harness hunts for the window a dialog node
        // promises.
        .semantics { paneTitle = colorPickerStrings.title }
        .clip(shapes.sheet.forContainer(pickerFrame.pickerContainer))
        .background(surfaceColor)
        // Swallows what the controls do not: without this, a tap that
        // just misses a button falls through to the scrim behind the
        // sheet and reads as a dismissal.
        .pointerInput(Unit) { detectTapGestures { } }
        .padding(pickerFrame.sheetPadding(dimensions.sheetPadding))
}

internal const val PICKER_PREVIEW_GROUP = "Color picker"

/** Material's own scheme, dark or light with the system: the picker brings no theme, its host does. */
@Composable
internal fun PreviewTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
    content = content,
)

/** The host's screen behind the scrim in [PreviewWindow]: the theme's background when null.
 *  The screenshot tests provide a photograph, which stays in the tests' resources rather than
 *  in the library every consumer ships. */
internal val LocalPreviewBackdrop = staticCompositionLocalOf<Painter?> { null }

/** [PreviewTheme] over [LocalPreviewBackdrop], standing in for the host's screen behind the scrim. */
@Composable
internal fun PreviewWindow(content: @Composable () -> Unit) = PreviewTheme {
    val backdrop = LocalPreviewBackdrop.current
    if (backdrop == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
    } else {
        Image(
            backdrop,
            contentDescription = null,
            Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
    content()
}

/** The phone's sheet, from the bottom edge, with two recent colors beside the swatch. */
@Preview(name = "The sheet on a phone", group = PICKER_PREVIEW_GROUP, widthDp = 411, heightDp = 891)
@Composable
internal fun ColorPickerSheetPreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL, PREVIEW_RECENT_PLUM),
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

@Preview(
    name = "A dialog, half a tablet held upright",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 640,
    heightDp = 800,
)
@Composable
internal fun ColorPickerDialogPreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL, PREVIEW_RECENT_PLUM),
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

/** Not captured: `color-picker-4-side-sheet` pins this window already. */
@Preview(
    name = "A side sheet, a tablet held sideways",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 1280,
    heightDp = 800,
)
@Composable
internal fun ColorPickerSideSheetPreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL, PREVIEW_RECENT_PLUM),
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

/** Not captured: `color-picker-2-end-sheet` pins this window already. */
@Preview(
    name = "The color field area beside the controls",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 891,
    heightDp = 411,
)
@Composable
internal fun ColorPickerShortWindowPreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL, PREVIEW_RECENT_PLUM),
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

/** Not captured: the 891x240 test in `ColorPickerSheetTest` holds the swatches' line there. */
@Preview(
    name = "The swatches on the buttons' line, in a window too short for their own",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 891,
    heightDp = 240,
)
@Composable
internal fun ColorPickerShortSwatchLinePreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(
            PREVIEW_RECENT_CORAL,
            PREVIEW_RECENT_PLUM,
            PREVIEW_RECENT_CORAL,
            PREVIEW_RECENT_PLUM,
        ),
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

/** The phone's sheet with a host's palette on lines of its own, more than one line holds. */
@Preview(
    name = "The sheet on a phone, with the host's preset colors",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 411,
    heightDp = 891,
)
@Composable
internal fun ColorPickerPresetsPreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL, PREVIEW_RECENT_PLUM),
        presetColors = PREVIEW_PRESETS,
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

/** Forty presets, of which the phone shows the two lines' worth and leaves the rest out. */
@Preview(
    name = "The sheet on a phone, with more presets than their lines hold",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 411,
    heightDp = 891,
)
@Composable
internal fun ColorPickerManyPresetsPreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL, PREVIEW_RECENT_PLUM),
        presetColors = PREVIEW_PRESETS + PREVIEW_PRESETS + PREVIEW_PRESETS + PREVIEW_PRESETS,
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

/** The presets after the recent on the buttons' line, as many as it holds. */
@Preview(
    name = "The presets on the buttons' line, in a window too short for their own",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 891,
    heightDp = 240,
)
@Composable
internal fun ColorPickerShortPresetsPreview() = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL),
        presetColors = PREVIEW_PRESETS,
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

internal val PREVIEW_HSV_COLOR = HsvColor(hue = 186f, saturation = 0.85f, value = 0.95f, alpha = 1f)

internal const val PREVIEW_RECENT_CORAL = 0xFFFF6047.toInt()

internal const val PREVIEW_RECENT_PLUM = 0xFF8E4585.toInt()

/** A palette across the hues and down to its neutrals, ten of them: more than one line holds,
 *  on a phone and in the popover. */
internal val PREVIEW_PRESETS = listOf(
    0xFF1B3A5C.toInt(),
    0xFF2F7DE1.toInt(),
    0xFF3FA796.toInt(),
    0xFF8BC34A.toInt(),
    0xFFF2C14E.toInt(),
    0xFFF28C38.toInt(),
    0xFFD64550.toInt(),
    0xFFB0A8B9.toInt(),
    0xFFF4F1EA.toInt(),
    0xFF3D3A40.toInt(),
)

internal val PREVIEW_STRINGS = ColorPickerStrings(
    title = "Pick a color",
    colorFieldArea = "Saturation and brightness",
    hue = "Hue",
    opacity = "Opacity",
    selected = "Current color",
    recent = "Recent color",
    useRecent = "Use this color",
    moreSaturated = "More saturated",
    lessSaturated = "Less saturated",
    lighter = "Lighter",
    darker = "Darker",
    confirm = "Pick",
    cancel = "Cancel",
    preset = "Preset color",
    usePreset = "Use this color",
)
