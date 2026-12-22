package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified

/** Where the sheet sits on the board. A page is the whole of one side of a fold: the end
 *  one for a fold down the window, the bottom one for a fold across it, or the start or top
 *  one where the other is too small. A popover floats over the app's content for a fine pointer. */
internal enum class PickerContainer {
    EndSheet,
    BottomSheet,
    Dialog,
    SideSheet,
    EndPage,
    BottomPage,
    StartPage,
    TopPage,
    Popover,
}

internal val PickerContainer.isPage: Boolean
    get() = this == PickerContainer.EndPage || this == PickerContainer.BottomPage ||
        this == PickerContainer.StartPage || this == PickerContainer.TopPage

/**
 * Where a fold's hinge lies, [boundsDpRect] from the left and top edges whatever the layout
 * direction, and whether it runs down the window, [isVertical].
 */
internal class PickerFold(val boundsDpRect: DpRect, val isVertical: Boolean) {

    /** How thick the hinge is across the fold: none where the screen folds seamlessly. */
    val thicknessDp: Dp
        get() = if (isVertical) boundsDpRect.right - boundsDpRect.left else boundsDpRect.bottom -
            boundsDpRect.top

    /** This fold with its bounds measured from a corner [xDp] and [yDp] away. */
    fun movedBy(xDp: Dp, yDp: Dp) = PickerFold(
        DpRect(
            boundsDpRect.left + xDp,
            boundsDpRect.top + yDp,
            boundsDpRect.right + xDp,
            boundsDpRect.bottom + yDp,
        ),
        isVertical,
    )

    /** How far the page past the hinge runs across the fold: to the end of a [windowDpSize] laid
     *  out in [layoutDirection] for a fold down it, to the bottom for one across it. */
    fun page(windowDpSize: DpSize, layoutDirection: LayoutDirection): Dp = when {
        !isVertical -> windowDpSize.height - boundsDpRect.bottom
        layoutDirection == LayoutDirection.Ltr -> windowDpSize.width - boundsDpRect.right
        else -> boundsDpRect.left
    }

    /** How far the page before the hinge runs across the fold: from the start of a window
     *  laid out in [layoutDirection] for a fold down it, from the top for one across it. */
    fun pageBefore(windowDpSize: DpSize, layoutDirection: LayoutDirection): Dp = when {
        !isVertical -> boundsDpRect.top
        layoutDirection == LayoutDirection.Ltr -> boundsDpRect.left
        else -> windowDpSize.width - boundsDpRect.right
    }
}

/** The first fold across the window, from the device's posture, in the window's coordinates. */
@Composable
internal fun currentPickerFold(): PickerFold? =
    currentWindowAdaptiveInfo().windowPosture.hingeList.firstOrNull()?.toPickerFold(
        LocalDensity.current,
    )

/** This hinge as a fold, its bounds in dp at [density]. */
internal fun HingeInfo.toPickerFold(density: Density): PickerFold = with(density) {
    PickerFold(
        bounds.run {
            DpRect(left.toDp(), top.toDp(), right.toDp(), bottom.toDp())
        },
        isVertical,
    )
}

/** The frame for [windowDpSize], in the container [choosePickerContainer] picks with [pickerFold]. */
internal fun pickerFrame(
    windowDpSize: DpSize,
    pickerFold: PickerFold?,
    insetsPaddingValues: PaddingValues,
    layoutDirection: LayoutDirection,
    sheetPaddingDp: Dp,
    hasFinePointer: Boolean,
) = when (
    val pickerContainer =
        choosePickerContainer(
            windowDpSize,
            pickerFold,
            layoutDirection,
            sheetPaddingDp,
            hasFinePointer,
            insetsPaddingValues,
        )
) {
    PickerContainer.EndPage, PickerContainer.BottomPage -> PickerFrame(
        pickerContainer = pickerContainer,
        insetsPaddingValues = insetsPaddingValues,
        layoutDirection = layoutDirection,
        pageDp = checkNotNull(pickerFold).page(windowDpSize, layoutDirection),
        hingeDp = pickerFold.thicknessDp,
    )
    PickerContainer.StartPage, PickerContainer.TopPage -> PickerFrame(
        pickerContainer = pickerContainer,
        insetsPaddingValues = insetsPaddingValues,
        layoutDirection = layoutDirection,
        pageDp = checkNotNull(pickerFold).pageBefore(windowDpSize, layoutDirection),
        hingeDp = pickerFold.thicknessDp,
    )
    else -> PickerFrame(pickerContainer, insetsPaddingValues, layoutDirection)
}

/**
 * The container for [windowDpSize] laid out in [layoutDirection], the first of these that applies:
 * 1. the page past the [pickerFold] across it, so the sheet never spans the hinge, where that page
 *    seats the controls inside a sheet [sheetPaddingDp] in from its edges;
 * 2. the page before the fold, where that page seats the controls and the one past it does not;
 * 3. a popover, for a fine pointer, [hasFinePointer], from the expanded width and the compact
 *    height;
 * 4. by Material's window size classes: an end sheet under the compact height, a bottom sheet
 *    under the medium width, a dialog under the expanded width, and a side sheet from it.
 *
 * A window too small for either page of a fold falls to 3 or 4, and its sheet may cross the hinge.
 * A page is measured less the system bars' [insetsPaddingValues] on the window edge it runs to, which its
 * sheet takes inside itself.
 */
internal fun choosePickerContainer(
    windowDpSize: DpSize,
    pickerFold: PickerFold? = null,
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    sheetPaddingDp: Dp = ColorPickerDefaults.dimensions().sheetPadding,
    hasFinePointer: Boolean = false,
    insetsPaddingValues: PaddingValues = PaddingValues(0.dp),
): PickerContainer = when {
    pickerFold != null &&
        pickerFold.page(windowDpSize, layoutDirection) -
        pickerFold.farInset(insetsPaddingValues, layoutDirection) >=
        leastPage(pickerFold, sheetPaddingDp) ->
        if (pickerFold.isVertical) PickerContainer.EndPage else PickerContainer.BottomPage
    pickerFold != null &&
        pickerFold.pageBefore(windowDpSize, layoutDirection) -
        pickerFold.nearInset(insetsPaddingValues, layoutDirection) >=
        leastPage(pickerFold, sheetPaddingDp) ->
        if (pickerFold.isVertical) PickerContainer.StartPage else PickerContainer.TopPage
    hasFinePointer && windowDpSize.width >= EXPANDED_WIDTH_DP &&
        windowDpSize.height >= COMPACT_HEIGHT_DP ->
        PickerContainer.Popover
    windowDpSize.height < COMPACT_HEIGHT_DP -> PickerContainer.EndSheet
    windowDpSize.width < MEDIUM_WIDTH_DP -> PickerContainer.BottomSheet
    windowDpSize.width < EXPANDED_WIDTH_DP -> PickerContainer.Dialog
    else -> PickerContainer.SideSheet
}

/** The window edges a container's sheet runs to, where the board keeps no margin and
 *  the sheet's own padding takes the system bars' inset instead. */
private data class Anchors(
    val start: Boolean = false,
    val top: Boolean = false,
    val end: Boolean = false,
    val bottom: Boolean = false,
)

private val PickerContainer.anchors: Anchors
    get() = when (this) {
        PickerContainer.EndSheet, PickerContainer.SideSheet, PickerContainer.EndPage ->
            Anchors(top = true, end = true, bottom = true)
        PickerContainer.BottomSheet, PickerContainer.BottomPage -> Anchors(
            start = true,
            end = true,
            bottom = true,
        )
        PickerContainer.StartPage -> Anchors(start = true, top = true, bottom = true)
        PickerContainer.TopPage -> Anchors(start = true, top = true, end = true)
        PickerContainer.Dialog, PickerContainer.Popover -> Anchors()
    }

/**
 * Where the sheet sits, [pickerContainer], and what the system bars take from each edge of the
 * window, [insetsPaddingValues]. On the edges the sheet runs to, its surface reaches the window's edge
 * and only its contents keep clear of the bars. On a page, [pageDp] is how far the page runs
 * across the fold and [hingeDp] how thick the hinge beside it is.
 */
internal class PickerFrame(
    val pickerContainer: PickerContainer,
    private val insetsPaddingValues: PaddingValues,
    private val layoutDirection: LayoutDirection,
    val pageDp: Dp = Dp.Unspecified,
    val hingeDp: Dp = 0.dp,
) {
    private val anchors = pickerContainer.anchors

    init {
        require(pageDp.isSpecified || !pickerContainer.isPage) {
            "A page needs its extent"
        }
    }

    /** What the showcase keeps clear of, in pixels at [density]: the [sheetRect], and on a page
     *  the hinge on the sheet's near side too. */
    fun besideHinge(sheetRect: Rect, density: Density): Rect {
        val thickness = with(density) { hingeDp.toPx() }
        return when (pickerContainer) {
            PickerContainer.BottomPage -> sheetRect.copy(top = sheetRect.top - thickness)
            PickerContainer.TopPage -> sheetRect.copy(bottom = sheetRect.bottom + thickness)
            // The hinge is on an end page's start side and a start page's end side, and the
            // start is the left only left to right.
            PickerContainer.EndPage, PickerContainer.StartPage ->
                if ((pickerContainer == PickerContainer.EndPage) ==
                    (layoutDirection == LayoutDirection.Ltr)
                ) {
                    sheetRect.copy(left = sheetRect.left - thickness)
                } else {
                    sheetRect.copy(right = sheetRect.right + thickness)
                }
            else -> sheetRect
        }
    }

    /** The board's padding around the sheet: the inset and [marginDp] on every side the
     *  sheet does not run to, nothing on those it does. */
    fun boardPadding(marginDp: Dp) = PaddingValues(
        start = if (anchors.start) 0.dp else insetsPaddingValues.calculateStartPadding(
            layoutDirection,
        ) +
            marginDp,
        top = if (anchors.top) 0.dp else insetsPaddingValues.calculateTopPadding() + marginDp,
        end = if (anchors.end) 0.dp else insetsPaddingValues.calculateEndPadding(layoutDirection) +
            marginDp,
        bottom = if (anchors.bottom) 0.dp else insetsPaddingValues.calculateBottomPadding() +
            marginDp,
    )

    /** The sheet's own [paddingDp] on every side, and the inset on the sides it runs to. */
    fun sheetPadding(paddingDp: Dp) = PaddingValues(
        start =
            paddingDp +
                if (anchors.start) insetsPaddingValues.calculateStartPadding(
                    layoutDirection,
                ) else 0.dp,
        top = paddingDp + if (anchors.top) insetsPaddingValues.calculateTopPadding() else 0.dp,
        end =
            paddingDp +
                if (anchors.end) insetsPaddingValues.calculateEndPadding(layoutDirection) else 0.dp,
        bottom =
            paddingDp + if (anchors.bottom) insetsPaddingValues.calculateBottomPadding() else 0.dp,
    )

    /** What a [boardDpSize], already inside its own padding, leaves inside the sheet. */
    fun inside(boardDpSize: DpSize, paddingDp: Dp): DpSize = sheetPadding(paddingDp).let {
        val sheetDpSize = onPage(boardDpSize)
        DpSize(sheetDpSize.width - it.across(), sheetDpSize.height - it.down())
    }

    /** The part of the [windowDpSize] the layout is chosen for: a page where there is one. */
    fun area(windowDpSize: DpSize): DpSize = onPage(windowDpSize)

    private fun onPage(dpSize: DpSize) = when (pickerContainer) {
        PickerContainer.EndPage, PickerContainer.StartPage -> dpSize.copy(
            width = minOf(dpSize.width, pageDp),
        )
        PickerContainer.BottomPage, PickerContainer.TopPage -> dpSize.copy(
            height = minOf(dpSize.height, pageDp),
        )
        else -> dpSize
    }

    /** What the [windowDpSize] leaves inside the sheet. */
    fun inside(windowDpSize: DpSize, marginDp: Dp, paddingDp: Dp): DpSize =
        boardPadding(marginDp).let {
            inside(
                DpSize(windowDpSize.width - it.across(), windowDpSize.height - it.down()),
                paddingDp,
            )
        }

    /** How wide the stacked controls stand inside the sheet, [innerDpSize] being its inside. */
    fun stackedWidth(innerDpSize: DpSize, colorPickerDimensions: ColorPickerDimensions): Dp {
        val paddingDp = sheetPadding(colorPickerDimensions.sheetPadding).across()
        return when (pickerContainer) {
            PickerContainer.BottomSheet, PickerContainer.EndPage, PickerContainer.BottomPage,
            PickerContainer.StartPage, PickerContainer.TopPage,
            -> innerDpSize.width
            PickerContainer.SideSheet -> minOf(innerDpSize.width, SIDE_SHEET_WIDTH_DP - paddingDp)
            else -> minOf(innerDpSize.width, colorPickerDimensions.sheetWidthCap - paddingDp)
        }
    }

    private fun PaddingValues.across() =
        calculateStartPadding(layoutDirection) + calculateEndPadding(layoutDirection)

    private fun PaddingValues.down() = calculateTopPadding() + calculateBottomPadding()
}

/** The sheet's size in [pickerFrame]'s container, for the arrangement [isBeside] names. A beside sheet
 *  sizes itself from its color field area, so only a stacked one takes the width cap. */
internal fun Modifier.sheetSize(
    pickerFrame: PickerFrame,
    isBeside: Boolean,
    colorPickerDimensions: ColorPickerDimensions,
) = when (pickerFrame.pickerContainer) {
    PickerContainer.EndPage, PickerContainer.StartPage -> fillMaxHeight().width(
        pickerFrame.pageDp,
    )
    PickerContainer.BottomPage, PickerContainer.TopPage -> fillMaxWidth().height(
        pickerFrame.pageDp,
    )
    PickerContainer.BottomSheet -> fillMaxWidth()
    PickerContainer.SideSheet -> fillMaxHeight().width(SIDE_SHEET_WIDTH_DP)
    PickerContainer.EndSheet -> fillMaxHeight().stackedCap(isBeside, colorPickerDimensions)
    PickerContainer.Dialog, PickerContainer.Popover -> stackedCap(
        isBeside,
        colorPickerDimensions,
    )
}

/** Capped ahead of the padding, so the cap is the sheet's width. */
private fun Modifier.stackedCap(isBeside: Boolean, colorPickerDimensions: ColorPickerDimensions) =
    if (isBeside) this else widthIn(max = colorPickerDimensions.sheetWidthCap)

/** The sheet's shape in [pickerContainer]: no rounding on the edges it runs to. A shape without
 *  corners to square, a custom one, is kept as it is. */
internal fun Shape.forContainer(pickerContainer: PickerContainer): Shape {
    val cornerBasedShape = this as? CornerBasedShape ?: return this
    val squareCornerSize = CornerSize(0.dp)
    return when (pickerContainer) {
        PickerContainer.EndSheet, PickerContainer.SideSheet ->
            cornerBasedShape.copy(topEnd = squareCornerSize, bottomEnd = squareCornerSize)
        PickerContainer.BottomSheet -> cornerBasedShape.copy(
            bottomStart = squareCornerSize,
            bottomEnd = squareCornerSize,
        )
        PickerContainer.Dialog, PickerContainer.Popover -> cornerBasedShape
        PickerContainer.EndPage,
        PickerContainer.BottomPage,
        PickerContainer.StartPage,
        PickerContainer.TopPage,
        -> {
            cornerBasedShape.copy(
                squareCornerSize,
                squareCornerSize,
                squareCornerSize,
                squareCornerSize,
            )
        }
    }
}

/** Material's compact window height: from the expanded width, under it, the color field
 *  area goes beside the controls. */
internal val COMPACT_HEIGHT_DP = 480.dp

/** Material's medium window width: under it, the sheet runs along the bottom edge. */
private val MEDIUM_WIDTH_DP = 600.dp

/** Material's expanded window width: under it, the arrangement leaving the larger area wins. */
internal val EXPANDED_WIDTH_DP = 840.dp

/** The least page past [pickerFold] the sheet keeps to: across a page down the fold, the
 *  controls' least width and the sheet's [paddingDp] either side; down a page across it, the
 *  shortest window the picker is tested to fit. */
private fun leastPage(pickerFold: PickerFold, paddingDp: Dp): Dp = if (pickerFold.isVertical) {
    CONTROLS_LEAST_WIDTH_DP + paddingDp * 2
} else {
    SHORTEST_TESTED_HEIGHT_DP
}

/** The inset on the window edge the page past this fold runs to: its end, or its bottom. */
private fun PickerFold.farInset(
    insetsPaddingValues: PaddingValues,
    layoutDirection: LayoutDirection,
): Dp = if (isVertical) insetsPaddingValues.calculateEndPadding(
    layoutDirection,
) else insetsPaddingValues.calculateBottomPadding()

/** The inset on the window edge the page before this fold runs to: its start, or its top. */
private fun PickerFold.nearInset(
    insetsPaddingValues: PaddingValues,
    layoutDirection: LayoutDirection,
): Dp = if (isVertical) insetsPaddingValues.calculateStartPadding(
    layoutDirection,
) else insetsPaddingValues.calculateTopPadding()

/** The 891x240 window `ColorPickerDialogTest` keeps the buttons inside. */
private val SHORTEST_TESTED_HEIGHT_DP = 240.dp

/** Material's side sheet width, its contents and padding included. */
private val SIDE_SHEET_WIDTH_DP = 400.dp
