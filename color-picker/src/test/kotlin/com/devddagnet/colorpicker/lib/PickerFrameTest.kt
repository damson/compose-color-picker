package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.Test

/**
 * The insets are absolute, left and right, as the system bars report them, so a
 * right-to-left window turns which of them the start and the end take.
 */
class PickerFrameTest {

    @Test
    fun `Should give an end sheet's board only the start's inset and margin`() {
        val pickerFrame = PickerFrame(PickerContainer.EndSheet, INSETS, LayoutDirection.Ltr)

        assertThat(
            pickerFrame.boardPadding(MARGIN).sides(LayoutDirection.Ltr),
        ).containsExactly(34.dp, 0.dp, 0.dp, 0.dp)
        assertThat(
            pickerFrame.sheetPadding(PADDING).sides(LayoutDirection.Ltr),
        ).containsExactly(16.dp, 36.dp, 46.dp, 56.dp)
    }

    @Test
    fun `Should turn an end sheet's insets in a right-to-left window`() {
        val pickerFrame = PickerFrame(PickerContainer.EndSheet, INSETS, LayoutDirection.Rtl)

        // Right to left, the start is the right edge, inset 30dp, and the end the sheet runs to takes the left's 10dp.
        assertThat(
            pickerFrame.boardPadding(MARGIN).sides(LayoutDirection.Rtl),
        ).containsExactly(54.dp, 0.dp, 0.dp, 0.dp)
        assertThat(
            pickerFrame.sheetPadding(PADDING).sides(LayoutDirection.Rtl),
        ).containsExactly(16.dp, 36.dp, 26.dp, 56.dp)
    }

    @Test
    fun `Should give a bottom sheet's board only the top's inset and margin`() {
        val pickerFrame = PickerFrame(PickerContainer.BottomSheet, INSETS, LayoutDirection.Ltr)

        assertThat(
            pickerFrame.boardPadding(MARGIN).sides(LayoutDirection.Ltr),
        ).containsExactly(0.dp, 44.dp, 0.dp, 0.dp)
        assertThat(
            pickerFrame.sheetPadding(PADDING).sides(LayoutDirection.Ltr),
        ).containsExactly(26.dp, 16.dp, 46.dp, 56.dp)
    }

    @Test
    fun `Should keep a dialog clear of every edge with its own padding alone`() {
        val pickerFrame = PickerFrame(PickerContainer.Dialog, INSETS, LayoutDirection.Ltr)

        assertThat(
            pickerFrame.boardPadding(MARGIN).sides(LayoutDirection.Ltr),
        ).containsExactly(34.dp, 44.dp, 54.dp, 64.dp)
        assertThat(
            pickerFrame.sheetPadding(PADDING).sides(LayoutDirection.Ltr),
        ).containsExactly(16.dp, 16.dp, 16.dp, 16.dp)
    }

    @Test
    fun `Should take every inset once from the window, whichever side keeps it`() {
        // 800x600 less the insets, 40dp across and 60dp down, the sheet's 16dp a side, and
        // the 24dp margin on each side the sheet does not run to.
        val insides = PickerContainer.entries.associateWith {
            PickerFrame(
                it,
                INSETS,
                LayoutDirection.Ltr,
                PAGE,
            ).inside(DpSize(800.dp, 600.dp), MARGIN, PADDING)
        }

        assertThat(insides).containsExactlyInAnyOrderEntriesOf(
            mapOf(
                PickerContainer.EndSheet to DpSize(704.dp, 508.dp),
                PickerContainer.SideSheet to DpSize(704.dp, 508.dp),
                PickerContainer.BottomSheet to DpSize(728.dp, 484.dp),
                PickerContainer.Dialog to DpSize(680.dp, 460.dp),
                PickerContainer.Popover to DpSize(680.dp, 460.dp),
                // A page is 300dp across the fold whatever the board leaves.
                PickerContainer.EndPage to DpSize(238.dp, 508.dp),
                PickerContainer.BottomPage to DpSize(728.dp, 228.dp),
                PickerContainer.StartPage to DpSize(258.dp, 508.dp),
                PickerContainer.TopPage to DpSize(728.dp, 248.dp),
            ),
        )
    }

    @Test
    fun `Should choose the layout for the page past a fold as if it were the window`() {
        val areas = PickerContainer.entries.associateWith {
            PickerFrame(it, INSETS, LayoutDirection.Ltr, PAGE).area(DpSize(800.dp, 600.dp))
        }

        assertThat(areas[PickerContainer.EndPage]).isEqualTo(DpSize(300.dp, 600.dp))
        assertThat(areas[PickerContainer.BottomPage]).isEqualTo(DpSize(800.dp, 300.dp))
        assertThat(areas[PickerContainer.StartPage]).isEqualTo(DpSize(300.dp, 600.dp))
        assertThat(areas[PickerContainer.TopPage]).isEqualTo(DpSize(800.dp, 300.dp))
        assertThat(areas[PickerContainer.Dialog]).isEqualTo(DpSize(800.dp, 600.dp))
    }

    @Test
    fun `Should measure the page past a fold from the hinge's far side`() {
        val windowDpSize = DpSize(673.dp, 841.dp)
        val downPickerFold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true)
        val acrossPickerFold = PickerFold(DpRect(0.dp, 400.dp, 673.dp, 410.dp), isVertical = false)

        assertThat(
            downPickerFold.page(windowDpSize, LayoutDirection.Ltr),
        ).describedAs("the right page").isEqualTo(333.dp)
        assertThat(
            downPickerFold.page(windowDpSize, LayoutDirection.Rtl),
        ).describedAs("the left page, the end one").isEqualTo(336.dp)
        assertThat(
            acrossPickerFold.page(windowDpSize, LayoutDirection.Ltr),
        ).describedAs("the bottom page").isEqualTo(431.dp)
    }

    @Test
    fun `Should measure the page before a fold from the hinge's near side`() {
        val windowDpSize = DpSize(673.dp, 841.dp)
        val downPickerFold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true)
        val acrossPickerFold = PickerFold(DpRect(0.dp, 400.dp, 673.dp, 410.dp), isVertical = false)

        assertThat(
            downPickerFold.pageBefore(windowDpSize, LayoutDirection.Ltr),
        ).describedAs("the left page").isEqualTo(336.dp)
        assertThat(
            downPickerFold.pageBefore(windowDpSize, LayoutDirection.Rtl),
        ).describedAs("the right page, the start one")
            .isEqualTo(333.dp)
        assertThat(
            acrossPickerFold.pageBefore(windowDpSize, LayoutDirection.Ltr),
        ).describedAs("the top page").isEqualTo(400.dp)
    }

    @Test
    fun `Should give the stacked controls the sheet's width less its padding and the inset it takes`() {
        val widths = PickerContainer.entries.associateWith {
            PickerFrame(it, INSETS, LayoutDirection.Ltr, PAGE)
                .stackedWidth(DpSize(2000.dp, 2000.dp), ColorPickerDefaults.dimensions())
        }

        // The 560dp cap and the side sheet's 400dp both hold the 16dp padding a side, and an
        // anchored sheet's end padding holds the right's 30dp inset too.
        assertThat(widths).containsExactlyInAnyOrderEntriesOf(
            mapOf(
                PickerContainer.EndSheet to 498.dp,
                PickerContainer.SideSheet to 338.dp,
                PickerContainer.BottomSheet to 2000.dp,
                PickerContainer.Dialog to 528.dp,
                PickerContainer.Popover to 528.dp,
                PickerContainer.EndPage to 2000.dp,
                PickerContainer.BottomPage to 2000.dp,
                PickerContainer.StartPage to 2000.dp,
                PickerContainer.TopPage to 2000.dp,
            ),
        )
    }

    @Test
    fun `Should square the corners on the edges a sheet runs to`() {
        val corners = PickerContainer.entries.associateWith {
            (RoundedCornerShape(28.dp).forContainer(it) as CornerBasedShape).corners()
        }

        assertThat(corners[PickerContainer.EndSheet]).containsExactly(28f, 0f, 0f, 28f)
        assertThat(corners[PickerContainer.SideSheet]).containsExactly(28f, 0f, 0f, 28f)
        assertThat(corners[PickerContainer.BottomSheet]).containsExactly(28f, 28f, 0f, 0f)
        assertThat(corners[PickerContainer.Dialog]).containsExactly(28f, 28f, 28f, 28f)
        assertThat(corners[PickerContainer.Popover]).containsExactly(28f, 28f, 28f, 28f)
        assertThat(corners[PickerContainer.EndPage]).containsExactly(0f, 0f, 0f, 0f)
        assertThat(corners[PickerContainer.BottomPage]).containsExactly(0f, 0f, 0f, 0f)
        assertThat(corners[PickerContainer.StartPage]).containsExactly(0f, 0f, 0f, 0f)
        assertThat(corners[PickerContainer.TopPage]).containsExactly(0f, 0f, 0f, 0f)
    }

    @Test
    fun `Should keep the showcase off the hinge beside a page`() {
        val sheetRect = Rect(340f, 0f, 673f, 841f)
        fun clear(pickerContainer: PickerContainer, layoutDirection: LayoutDirection) = PickerFrame(
            pickerContainer,
            INSETS,
            layoutDirection,
            PAGE,
            hingeDp = 4.dp,
        ).besideHinge(sheetRect, Density(2f))

        // A 4dp hinge is 8px at a density of two.
        assertThat(clear(PickerContainer.EndPage, LayoutDirection.Ltr).left).isEqualTo(332f)
        assertThat(clear(PickerContainer.EndPage, LayoutDirection.Rtl).right).isEqualTo(681f)
        assertThat(clear(PickerContainer.BottomPage, LayoutDirection.Ltr).top).isEqualTo(-8f)
        assertThat(clear(PickerContainer.StartPage, LayoutDirection.Ltr).right).isEqualTo(681f)
        assertThat(clear(PickerContainer.StartPage, LayoutDirection.Rtl).left).isEqualTo(332f)
        assertThat(clear(PickerContainer.TopPage, LayoutDirection.Ltr).bottom).isEqualTo(849f)
        assertThat(clear(PickerContainer.SideSheet, LayoutDirection.Ltr)).isEqualTo(sheetRect)
    }

    /** The frame hands the window's insets to the container choice: a top page 264dp tall loses
     *  25dp to the status bar, too little left for the controls, so the size class decides. */
    @Test
    fun `Should choose the container with the window's insets`() {
        val acrossPickerFold = PickerFold(DpRect(0.dp, 264.dp, 800.dp, 266.dp), isVertical = false)
        fun frame(insetsPaddingValues: PaddingValues) = pickerFrame(
            DpSize(800.dp, 505.dp),
            acrossPickerFold,
            insetsPaddingValues,
            LayoutDirection.Ltr,
            PADDING,
            hasFinePointer = false,
        )

        assertThat(frame(PaddingValues(0.dp)).pickerContainer).isEqualTo(PickerContainer.TopPage)
        assertThat(
            frame(PaddingValues(top = 25.dp)).pickerContainer,
        ).isEqualTo(PickerContainer.Dialog)
    }

    @Test
    fun `Should refuse a page without its extent`() {
        assertThatThrownBy { PickerFrame(PickerContainer.EndPage, INSETS, LayoutDirection.Ltr) }
            .isInstanceOf(IllegalArgumentException::class.java)
        assertThatThrownBy { PickerFrame(PickerContainer.TopPage, INSETS, LayoutDirection.Ltr) }
            .isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `Should move a fold's bounds to a corner elsewhere in the window`() {
        val pickerFold = PickerFold(
            DpRect(336.dp, 0.dp, 340.dp, 841.dp),
            isVertical = true,
        ).movedBy((-24).dp, (-10).dp)

        assertThat(pickerFold.boundsDpRect).isEqualTo(DpRect(312.dp, (-10).dp, 316.dp, 831.dp))
    }

    private fun PaddingValues.sides(layoutDirection: LayoutDirection): List<Dp> = listOf(
        calculateStartPadding(layoutDirection),
        calculateTopPadding(),
        calculateEndPadding(layoutDirection),
        calculateBottomPadding(),
    )

    /** Top start, top end, bottom end, bottom start, in pixels at a density of one. */
    private fun CornerBasedShape.corners(): List<Float> = SIZE.let { size ->
        listOf(topStart, topEnd, bottomEnd, bottomStart).map { it.toPx(size, Density(1f)) }
    }
}

private val INSETS = PaddingValues.Absolute(
    left = 10.dp,
    top = 20.dp,
    right = 30.dp,
    bottom = 40.dp,
)
private val MARGIN = 24.dp
private val PADDING = 16.dp
private val SIZE = Size(100f, 100f)
private val PAGE = 300.dp
