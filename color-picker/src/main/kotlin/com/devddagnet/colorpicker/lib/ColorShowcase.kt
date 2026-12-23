package com.devddagnet.colorpicker.lib

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * The color being picked, shown on the board the sheet leaves free: [showcasePainter] tinted with it
 * and a stroke of it standing beside the painting at half its height, or the stroke alone in a
 * strip too thin for the painting, or nothing where no strip is wide enough for either. A new
 * color slides across it away from the sheet, the edge against the sheet taking it first and the
 * far edge last, so a change reads as coming out of the picker.
 *
 * Draws without taking input, so a tap on it still reaches the scrim and dismisses.
 *
 * @param boardRect what the showcase may use, in this composable's own coordinates.
 * @param sheetRect where the picker sits on [boardRect], which the showcase keeps clear of.
 */
@Composable
internal fun ColorShowcase(
    color: Color,
    boardRect: Rect,
    sheetRect: Rect,
    showcasePainter: Painter,
    modifier: Modifier = Modifier,
) {
    val bands = SWEEP_MILLIS.map { millis ->
        animateColorAsState(color, tween(durationMillis = millis), label = "showcase")
    }
    val stripRect = widestStrip(boardRect, sheetRect) ?: return
    val (nearOffset, farOffset) = sweepLine(stripRect, sheetRect)
    Box(
        modifier
            // Offscreen, so the sweep tints only what the children drew.
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                // The bands are read here rather than in composition, so the
                // sweep costs a redraw a frame and never a recomposition.
                val sweepBrush = Brush.linearGradient(bands.map { it.value }, nearOffset, farOffset)
                drawRect(sweepBrush, blendMode = BlendMode.SrcIn)
            },
        // The top left in a right-to-left layout too: the children's offsets are absolute,
        // like the board and sheet they come from, and a Box starts them at the top right there.
        contentAlignment = AbsoluteAlignment.TopLeft,
    ) {
        StripContents(stripRect, showcasePainter)
    }
}

/** The painting and stroke, or the stroke alone, or nothing, by what [stripRect] has room for. */
@Composable
private fun StripContents(stripRect: Rect, showcasePainter: Painter) = with(LocalDensity.current) {
    val shortSideDp = minOf(stripRect.width, stripRect.height).toDp()
    val longSideDp = maxOf(stripRect.width, stripRect.height).toDp()
    when {
        shortSideDp >= PAINTING_STRIP_DP -> PaintingAndStroke(
            stripRect,
            Color.White,
            showcasePainter,
        )
        shortSideDp >= STROKE_STRIP_DP && longSideDp >= STROKE_LENGTH_DP -> WavedStroke(
            areaRect = stripRect,
            tintColor = Color.White,
            thicknessDp = (shortSideDp * 0.35f).coerceIn(
                STROKE_MIN_THICKNESS_DP,
                STROKE_MAX_THICKNESS_DP,
            ),
            isHorizontal = stripRect.width >= stripRect.height,
        )
    }
}

/** From the middle of [stripRect]'s edge against [sheetRect] to the middle of its far edge. */
internal fun sweepLine(stripRect: Rect, sheetRect: Rect): Pair<Offset, Offset> = when {
    stripRect.left >= sheetRect.right -> stripRect.centerLeft to stripRect.centerRight
    stripRect.right <= sheetRect.left -> stripRect.centerRight to stripRect.centerLeft
    stripRect.top >= sheetRect.bottom -> stripRect.topCenter to stripRect.bottomCenter
    else -> stripRect.bottomCenter to stripRect.topCenter
}

/**
 * The strip of [boardRect] on one side of [sheetRect] whose shorter side is longest, since the shorter
 * side is what bounds a square painting; null when the sheet leaves no strip at all.
 */
internal fun widestStrip(boardRect: Rect, sheetRect: Rect): Rect? = listOf(
    Rect(boardRect.left, boardRect.top, boardRect.right, sheetRect.top),
    Rect(boardRect.left, sheetRect.bottom, boardRect.right, boardRect.bottom),
    Rect(boardRect.left, boardRect.top, sheetRect.left, boardRect.bottom),
    Rect(sheetRect.right, boardRect.top, boardRect.right, boardRect.bottom),
).filter { it.width > 0f && it.height > 0f }.maxByOrNull { minOf(it.width, it.height) }

/** The painting and its stroke as one group, centred in [stripRect], shrinking together to fit it. */
@Composable
private fun PaintingAndStroke(stripRect: Rect, tintColor: Color, showcasePainter: Painter) =
    with(LocalDensity.current) {
        // Seven tenths of the strip's shorter side leaves three twentieths of it at each end of the
        // painting across that side: 24dp in the narrowest strip that takes one, [PAINTING_STRIP_DP].
        // Where the width is the shorter side, the stroke beside the painting takes part of that.
        var sideDp = (
            minOf(
                stripRect.width,
                stripRect.height,
            ).toDp() * 0.7f
            ).coerceAtMost(PAINTING_MAX_SIDE_DP)
        val thicknessDp = (sideDp * 0.08f).coerceIn(
            STROKE_MIN_THICKNESS_DP,
            STROKE_MAX_THICKNESS_DP,
        )
        val gapDp = sideDp * 0.08f
        val widthLimitDp = stripRect.width.toDp() * 0.9f
        if (sideDp + gapDp + thicknessDp > widthLimitDp) sideDp = widthLimitDp - gapDp - thicknessDp
        val left = stripRect.center.x - (sideDp + gapDp + thicknessDp).toPx() / 2
        val top = stripRect.center.y - sideDp.toPx() / 2
        Image(
            painter = showcasePainter,
            contentDescription = null,
            colorFilter = ColorFilter.tint(tintColor),
            modifier = Modifier
                .absoluteOffset { IntOffset(left.roundToInt(), top.roundToInt()) }
                .size(sideDp),
        )
        val strokeLeft = left + (sideDp + gapDp).toPx()
        WavedStroke(
            areaRect = Rect(
                strokeLeft,
                top + sideDp.toPx() / 4,
                strokeLeft + thicknessDp.toPx(),
                top + sideDp.toPx() * 3 / 4,
            ),
            tintColor = tintColor,
            thicknessDp = thicknessDp,
            isHorizontal = false,
            isFilling = true,
        )
    }

/**
 * A gently waved stroke along [areaRect], centred in it: seven tenths of its length, or all of it
 * when [isFilling], the round caps then reaching its ends exactly.
 */
@Composable
private fun WavedStroke(
    areaRect: Rect,
    tintColor: Color,
    thicknessDp: Dp,
    isHorizontal: Boolean,
    isFilling: Boolean = false,
) = with(LocalDensity.current) {
    Spacer(
        Modifier
            .absoluteOffset { IntOffset(areaRect.left.roundToInt(), areaRect.top.roundToInt()) }
            .size(areaRect.width.toDp(), areaRect.height.toDp())
            // Cached, because the sweep redraws the showcase every frame of a color change.
            .drawWithCache {
                val path = wavedPath(thicknessDp.toPx(), isHorizontal, isFilling)
                val stroke = Stroke(width = thicknessDp.toPx(), cap = StrokeCap.Round)
                onDrawBehind { drawPath(path, tintColor, style = stroke) }
            },
    )
}

/** The wave [WavedStroke] draws, across the cache's size; [thicknessPx] is in pixels. */
private fun CacheDrawScope.wavedPath(
    thicknessPx: Float,
    isHorizontal: Boolean,
    isFilling: Boolean,
): Path {
    val along = if (isHorizontal) size.width else size.height
    val across = if (isHorizontal) size.height else size.width
    val length = if (isFilling) along - thicknessPx else along * 0.7f
    val start = (along - length) / 2
    val wave = thicknessPx * if (isFilling) 0.4f else 1f
    fun point(a: Float, b: Float) = if (isHorizontal) Offset(a, b) else Offset(b, a)
    return Path().apply {
        point(start, across / 2).let { moveTo(it.x, it.y) }
        val first = point(start + length * 0.33f, across / 2 - wave)
        val second = point(start + length * 0.66f, across / 2 + wave)
        val end = point(start + length, across / 2)
        cubicTo(first.x, first.y, second.x, second.y, end.x, end.y)
    }
}

/** From the edge nearest the sheet to the far one: the whole sweep lands in under a second. */
private val SWEEP_MILLIS = listOf(120, 420, 720)

/** Under this, seven tenths of the strip is a painting too small to read as one. */
private val PAINTING_STRIP_DP = 160.dp

private val PAINTING_MAX_SIDE_DP = 360.dp

/** The thinnest stroke and its wave stand about 16dp across, so this leaves them 4dp clear of
 *  either edge. */
private val STROKE_STRIP_DP = 24.dp

/** Under this, seven tenths of the strip is a stroke too short to read as a line. */
private val STROKE_LENGTH_DP = 120.dp

private val STROKE_MIN_THICKNESS_DP = 10.dp
private val STROKE_MAX_THICKNESS_DP = 24.dp

@Preview(
    name = "Its color on a tablet held sideways",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 1280,
    heightDp = 800,
)
@Composable
internal fun ColorPickerShowcasePreview() = ColorPickerOverShowcase()

@Preview(
    name = "Its color as a stroke alone",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 891,
    heightDp = 411,
)
@Composable
internal fun ColorPickerShowcaseStrokePreview() = ColorPickerOverShowcase()

/** The hinge 4dp wide down the middle, where an open book-style foldable has it. */
@Preview(
    name = "Its color on the page before the fold of an open foldable",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 673,
    heightDp = 841,
)
@Composable
internal fun ColorPickerFoldPagePreview() = ColorPickerOverShowcase(
    pickerFold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true),
)

@Preview(
    name = "Its color beside the popover a mouse or a trackpad gets",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 1280,
    heightDp = 800,
)
@Composable
internal fun ColorPickerPopoverPreview() = ColorPickerOverShowcase(hasFinePointer = true)

@Preview(
    name = "The popover, with the host's preset colors",
    group = PICKER_PREVIEW_GROUP,
    widthDp = 1280,
    heightDp = 800,
)
@Composable
internal fun ColorPickerPopoverPresetsPreview() =
    ColorPickerOverShowcase(hasFinePointer = true, presetColors = PREVIEW_PRESETS)

/** The fold and the pointer are passed rather than read, since a preview has neither. */
@Composable
private fun ColorPickerOverShowcase(
    pickerFold: PickerFold? = null,
    hasFinePointer: Boolean = false,
    presetColors: List<Int> = emptyList(),
) = PreviewWindow {
    ColorPickerSheet(
        initialColor = PREVIEW_HSV_COLOR.toArgb(),
        recentColors = listOf(PREVIEW_RECENT_CORAL, PREVIEW_RECENT_PLUM),
        presetColors = presetColors,
        onColorPick = {},
        onDismissRequest = {},
        colorPickerStrings = PREVIEW_STRINGS,
        showcasePainter = rememberVectorPainter(PREVIEW_LANDSCAPE),
        pickerFold = pickerFold,
        hasFinePointer = hasFinePointer,
    )
}

/** A sun over two hills, drawn opaque on transparent so the tint leaves it a silhouette. */
private val PREVIEW_LANDSCAPE = ImageVector.Builder(
    name = "PreviewLandscape",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(2f, 20f)
        lineTo(9f, 10f)
        lineTo(13f, 15f)
        lineTo(16f, 12f)
        lineTo(22f, 20f)
        close()
        moveTo(17f, 4f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, 0f, 5f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, 0f, -5f)
        close()
    }
}.build()
