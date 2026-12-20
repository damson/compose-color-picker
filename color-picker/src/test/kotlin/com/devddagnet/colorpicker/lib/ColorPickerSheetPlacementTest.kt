package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Test
import org.robolectric.annotation.Config

class ColorPickerSheetPlacementTest : ColorPickerDialogTestBase() {

    @Test
    @Config(qualifiers = "w411dp-h891dp-port")
    fun `Should run the sheet along the bottom edge in a window under the medium width`() {
        setPicker(recentColors = FOUR_RECENTS)

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(
            listOf(sheetDpRect.left, sheetDpRect.right, sheetDpRect.bottom),
        ).isEqualTo(listOf(rootDpRect.left, rootDpRect.right, rootDpRect.bottom))
        assertThat(sheetDpRect.top).describedAs("the sheet's top").isGreaterThan(rootDpRect.top)
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `Should run the sheet along the end edge in a window under the compact height`() {
        setPicker(recentColors = FOUR_RECENTS)

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(
            listOf(sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom),
        ).isEqualTo(listOf(rootDpRect.top, rootDpRect.right, rootDpRect.bottom))
        assertThat(sheetDpRect.left).describedAs("the sheet's start").isGreaterThan(rootDpRect.left)
    }

    @Test
    @Config(qualifiers = "w640dp-h800dp-port")
    fun `Should centre the sheet clear of every edge in a window under the expanded width`() {
        setPicker(recentColors = FOUR_RECENTS)

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(
            sheetDpRect.left - rootDpRect.left,
        ).describedAs("the gap at the start").isGreaterThan(0.dp)
            .isEqualTo(rootDpRect.right - sheetDpRect.right)
        assertThat(
            sheetDpRect.top - rootDpRect.top,
        ).describedAs("the gap above").isGreaterThan(0.dp)
            .isEqualTo(rootDpRect.bottom - sheetDpRect.bottom)
    }

    /** Material's side sheet: the end edge, the window's height, 400dp across, and the
     *  buttons at its foot rather than under the controls. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should run a side sheet along the end edge from the expanded width`() {
        setPicker(recentColors = FOUR_RECENTS)

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        val pickDpRect = composeContentTestRule.onNodeWithText(
            TEST_STRINGS.confirm,
        ).getBoundsInRoot()
        assertThat(
            listOf(sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom),
        ).isEqualTo(listOf(rootDpRect.top, rootDpRect.right, rootDpRect.bottom))
        assertThat(
            sheetDpRect.right - sheetDpRect.left,
        ).describedAs("the side sheet's width").isEqualTo(400.dp)
        assertThat(
            sheetDpRect.bottom - pickDpRect.bottom,
        ).describedAs("pick above the sheet's foot").isLessThanOrEqualTo(24.dp)
    }

    @Test
    @Config(qualifiers = "w673dp-h841dp-port")
    fun `Should fill the end page past a fold down the window`() {
        setPicker(
            recentColors = FOUR_RECENTS,
            fold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true),
        )

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(listOf(sheetDpRect.left, sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom))
            .isEqualTo(listOf(340.dp, rootDpRect.top, rootDpRect.right, rootDpRect.bottom))
        assertStacked()
    }

    @Test
    @Config(qualifiers = "w841dp-h673dp-land")
    fun `Should fill the bottom page past a fold across the window`() {
        setPicker(
            recentColors = FOUR_RECENTS,
            fold = PickerFold(DpRect(0.dp, 336.dp, 841.dp, 337.dp), isVertical = false),
        )

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(listOf(sheetDpRect.left, sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom))
            .isEqualTo(listOf(rootDpRect.left, 337.dp, rootDpRect.right, rootDpRect.bottom))
        assertBeside(largerThanDp = 0.dp)
    }

    @Test
    @Config(qualifiers = "w673dp-h841dp-port")
    fun `Should fill the left page past a fold In a right-to-left layout`() {
        setPicker(
            recentColors = FOUR_RECENTS,
            fold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true),
            direction = LayoutDirection.Rtl,
        )

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(listOf(sheetDpRect.left, sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom))
            .isEqualTo(listOf(rootDpRect.left, rootDpRect.top, 336.dp, rootDpRect.bottom))
    }

    /** A window straddling the fold off centre leaves a 271dp page past it, too small for
     *  the controls, so the sheet fills the page before the hinge and never crosses it. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should fill the start page When the page past a fold is too small`() {
        setPicker(
            recentColors = FOUR_RECENTS,
            fold = PickerFold(DpRect(1005.dp, 0.dp, 1009.dp, 800.dp), isVertical = true),
        )

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(listOf(sheetDpRect.left, sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom))
            .isEqualTo(listOf(rootDpRect.left, rootDpRect.top, 1005.dp, rootDpRect.bottom))
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should fill the right page When the left page past a fold is too small In a right-to-left layout`() {
        setPicker(
            recentColors = FOUR_RECENTS,
            fold = PickerFold(DpRect(271.dp, 0.dp, 275.dp, 800.dp), isVertical = true),
            direction = LayoutDirection.Rtl,
        )

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(listOf(sheetDpRect.left, sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom))
            .isEqualTo(listOf(275.dp, rootDpRect.top, rootDpRect.right, rootDpRect.bottom))
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should fill the top page When the page below a fold is too short`() {
        setPicker(
            recentColors = FOUR_RECENTS,
            fold = PickerFold(DpRect(0.dp, 600.dp, 1280.dp, 604.dp), isVertical = false),
        )

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(listOf(sheetDpRect.left, sheetDpRect.top, sheetDpRect.right, sheetDpRect.bottom))
            .isEqualTo(listOf(rootDpRect.left, rootDpRect.top, rootDpRect.right, 600.dp))
    }

    /** The hinge's bounds are the window's: a picker that starts 24dp in still stops its
     *  sheet at the hinge, not 24dp past it. */
    @Test
    @Config(qualifiers = "w697dp-h841dp-port")
    fun `Should keep the sheet at the hinge When the picker starts away from the window's corner`() {
        composeContentTestRule.setContent {
            Box(Modifier.padding(start = 24.dp)) {
                ColorPickerDialog(
                    RED,
                    {},
                    {},
                    colorPickerStrings = TEST_STRINGS,
                    pickerFold = PickerFold(
                        DpRect(360.dp, 0.dp, 364.dp, 841.dp),
                        isVertical = true,
                    ),
                )
            }
        }

        assertThat(
            sheetBounds().left,
        ).describedAs("the sheet's start, at the hinge's end").isEqualTo(364.dp)
    }

    /** 320dp and 32dp are the fine pointer's sheet width cap and touch target, and 24dp the
     *  board's margin. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should float a popover at the bottom start For a fine pointer`() {
        var dismissals = 0
        composeContentTestRule.setContent {
            ColorPickerDialog(
                RED,
                {
                },
                {
                    dismissals++
                },
                colorPickerStrings = TEST_STRINGS,
                pickerFold = null,
                hasFinePointer = true,
            )
        }

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val sheetDpRect = sheetBounds()
        assertThat(
            sheetDpRect.right - sheetDpRect.left,
        ).describedAs("the popover's width").isEqualTo(320.dp)
        assertThat(
            listOf(sheetDpRect.left, rootDpRect.bottom - sheetDpRect.bottom),
        ).isEqualTo(listOf(24.dp, 24.dp))
        val hueDpRect = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.hue,
        ).getBoundsInRoot()
        assertThat(
            hueDpRect.bottom - hueDpRect.top,
        ).describedAs("the hue slider's target").isEqualTo(32.dp)
        composeContentTestRule.onNodeWithText(
            TEST_STRINGS.title,
        ).performClick()
        assertThat(dismissals).describedAs("after a click on the popover").isEqualTo(0)
        composeContentTestRule.onRoot().performTouchInput { click(Offset(right - 10f, 10f)) }
        assertThat(dismissals).describedAs("after a click beside it").isEqualTo(1)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should offer the popover's own count of recents`() {
        composeContentTestRule.setContent {
            ColorPickerDialog(
                RED,
                {},
                {},
                recentColors = FOUR_RECENTS,
                colorPickerStrings = TEST_STRINGS,
                dimensions = ColorPickerDefaults.dimensions(recentsShown = 1),
                pickerFold = null,
                hasFinePointer = true,
            )
        }

        assertThat(placedRecents()).describedAs("the popover's recents").hasSizeGreaterThan(1)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should dim the board beside a popover by its own scrim and show the colour there`() {
        composeContentTestRule.setContent {
            Box(Modifier.fillMaxSize().background(Color.White))
            ColorPickerDialog(
                RED,
                {},
                {},
                colorPickerStrings = TEST_STRINGS,
                showcasePainter = TEST_SHOWCASE,
                pickerFold = null,
                hasFinePointer = true,
            )
        }

        val boardBitmap = composeContentTestRule.onRoot().captureToImage().asAndroidBitmap()
        val dimmedColor = ColorPickerDefaults.colors().popoverScrim.compositeOver(Color.White)
        val cornerColor = Color(boardBitmap.getPixel(boardBitmap.width - 4, 4))
        assertThat(
            listOf(cornerColor.red, cornerColor.green, cornerColor.blue),
        ).describedAs("the board's top end corner")
            .allSatisfy { assertThat(it).isCloseTo(dimmedColor.red, within(1 / 255f)) }
        val drawn = (boardBitmap.width / 2 until boardBitmap.width step 8).flatMap { x ->
            (0 until boardBitmap.height step 8).map { y -> boardBitmap.getPixel(x, y) }
        }
        assertThat(drawn).describedAs("the board's right half").contains(RED)
    }
}

private const val RED = 0xFFFF0000.toInt()
private const val TEAL = 0xFF17A2B8.toInt()
private val THREE_RECENTS = listOf(TEAL, 0xFF8E4585.toInt(), 0xFFE0A100.toInt())
private val FOUR_RECENTS = THREE_RECENTS + 0xFF2E7D32.toInt()
