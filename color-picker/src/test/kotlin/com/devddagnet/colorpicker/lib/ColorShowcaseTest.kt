package com.devddagnet.colorpicker.lib

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ColorShowcaseTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    @Test
    fun `Should take the wider side strip When the sheet stands off centre on a wide board`() {
        val stripRect =
            widestStrip(
                boardRect = Rect(0f, 0f, 1280f, 800f),
                sheetRect = Rect(400f, 40f, 960f, 760f),
            )

        assertThat(stripRect).isEqualTo(Rect(0f, 0f, 400f, 800f))
    }

    @Test
    fun `Should take the strip whose shorter side is longest Rather than the largest strip`() {
        // The side strip has the larger area, 200 by 1280, but the top and bottom ones, 800 by
        // 300, hold a painting 300 across to its 200. They tie, and the top comes first.
        val stripRect =
            widestStrip(
                boardRect = Rect(0f, 0f, 800f, 1280f),
                sheetRect = Rect(200f, 300f, 800f, 980f),
            )

        assertThat(stripRect).isEqualTo(Rect(0f, 0f, 800f, 300f))
    }

    @Test
    fun `Should find no strip When the sheet covers the board`() {
        val boardRect = Rect(0f, 0f, 411f, 891f)

        assertThat(widestStrip(boardRect = boardRect, sheetRect = boardRect)).isNull()
    }

    @Test
    fun `Should sweep leftwards When the strip lies left of the sheet`() {
        val (nearOffset, farOffset) = sweepLine(
            stripRect = Rect(0f, 0f, 400f, 800f),
            sheetRect = Rect(400f, 40f, 960f, 760f),
        )

        assertThat(nearOffset).isEqualTo(Offset(400f, 400f))
        assertThat(farOffset).isEqualTo(Offset(0f, 400f))
    }

    @Test
    fun `Should sweep downwards When the strip lies under the sheet`() {
        val (nearOffset, farOffset) = sweepLine(
            stripRect = Rect(0f, 900f, 800f, 1280f),
            sheetRect = Rect(40f, 100f, 760f, 900f),
        )

        assertThat(nearOffset).isEqualTo(Offset(400f, 900f))
        assertThat(farOffset).isEqualTo(Offset(400f, 1280f))
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should still dismiss When the tap lands on the colour shown on the board`() {
        var dismissals = 0
        composeContentTestRule.setContent {
            ColorPickerDialog(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = { dismissals++ },
                colorPickerStrings = TEST_STRINGS,
                showcasePainter = TEST_SHOWCASE,
            )
        }

        val painted = firstRedPixel(inQuarter = 0)
        assertThat(painted).describedAs("the colour drawn on the board").isNotNull()
        composeContentTestRule.onRoot().performTouchInput { click(painted!!) }

        assertThat(dismissals).isEqualTo(1)
    }

    /** A right-to-left side sheet sits at the left edge, so the colour goes to its right. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should draw the colour on the board beside the sheet In a right-to-left layout`() {
        composeContentTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ColorPickerDialog(
                    initialColor = RED,
                    onColorPick = {},
                    onDismissRequest = {},
                    colorPickerStrings = TEST_STRINGS,
                    showcasePainter = TEST_SHOWCASE,
                )
            }
        }

        assertThat(
            firstRedPixel(inQuarter = 3),
        ).describedAs("the colour drawn right of the sheet").isNotNull()
    }

    /** The first red pixel in the board's [inQuarter]th quarter across, counting from the left. */
    private fun firstRedPixel(inQuarter: Int): Offset? {
        val boardBitmap = composeContentTestRule.onRoot().captureToImage().asAndroidBitmap()
        val quarter = boardBitmap.width / 4
        for (y in 0 until boardBitmap.height step 4) {
            for (x in quarter * inQuarter until quarter * (inQuarter + 1)) {
                val pixel = boardBitmap.getPixel(x, y)
                if (pixel.red > 200 && pixel.green < 60 &&
                    pixel.blue < 60
                ) return Offset(x.toFloat(), y.toFloat())
            }
        }
        return null
    }
}

private const val RED = 0xFFFF0000.toInt()
