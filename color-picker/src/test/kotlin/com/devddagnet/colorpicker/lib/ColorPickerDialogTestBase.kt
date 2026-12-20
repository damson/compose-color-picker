package com.devddagnet.colorpicker.lib

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** `NATIVE`, because some tests read the pixels the picker draws, and under the legacy
 *  graphics every `Canvas` call is a no-op. Here rather than on each subclass, so a new one
 *  cannot leave it out; Robolectric and JUnit read both annotations from the superclass. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class ColorPickerDialogTestBase {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    protected fun assertBeside(largerThanDp: Dp) {
        val areaDpRect = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        ).getBoundsInRoot()
        val hueDpRect = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.hue,
        ).getBoundsInRoot()
        assertThat(
            areaDpRect.right,
        ).describedAs("the colour field area's end").isLessThanOrEqualTo(hueDpRect.left)
        assertThat(
            areaDpRect.bottom - areaDpRect.top,
        ).describedAs("the colour field area's side").isGreaterThan(largerThanDp)
    }

    /** The hue of the pixel [across] and [down] the node labelled [contentDescription]. */
    protected fun hueOf(contentDescription: String, across: Float, down: Float): Float {
        val imageBitmap = composeContentTestRule.onNodeWithContentDescription(
            contentDescription,
        ).captureToImage().asAndroidBitmap()
        val pixel = imageBitmap.getPixel(
            (imageBitmap.width * across).toInt(),
            (
                imageBitmap.height *
                    down
                ).toInt(),
        )
        return FloatArray(3).also { android.graphics.Color.colorToHSV(pixel, it) }[0]
    }

    protected fun sheetBounds() = composeContentTestRule.onNode(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle),
    ).getBoundsInRoot()

    /** The recents laid out on the sheet; those a line leaves out are composed but never placed. */
    protected fun placedRecents(): List<DpRect> {
        val recents = composeContentTestRule.onAllNodesWithContentDescription(
            TEST_STRINGS.recent,
        )
        return recents.fetchSemanticsNodes().indices
            .filter { recents[it].fetchSemanticsNode().layoutInfo.isPlaced }
            .map { recents[it].getBoundsInRoot() }
    }

    protected fun assertStacked() {
        val areaDpRect = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        ).getBoundsInRoot()
        val hueDpRect = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.hue,
        ).getBoundsInRoot()
        assertThat(
            areaDpRect.bottom,
        ).describedAs("the colour field area's bottom").isLessThanOrEqualTo(hueDpRect.top)
    }

    protected fun selectedSwatch(): DpRect = composeContentTestRule.onNodeWithContentDescription(
        TEST_STRINGS.selected,
    ).getBoundsInRoot()

    /** Through the public picker, which reads the window's posture, unless a [fold] is given. */
    internal fun setPicker(
        recentColors: List<Int> = emptyList(),
        fold: PickerFold? = null,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) {
        composeContentTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                val strings = TEST_STRINGS
                if (fold == null) {
                    ColorPickerDialog(RED, onColorPick = {
                    }, onDismissRequest = {
                    }, recentColors = recentColors, colorPickerStrings = strings)
                } else {
                    ColorPickerDialog(RED, {
                    }, {
                    }, recentColors = recentColors, colorPickerStrings = strings, pickerFold = fold)
                }
            }
        }
    }
}

/** An upright phone, with room for every recent. Robolectric's default window, 320x470, is
 *  short enough that its height decides a stacked area's side, so its swatches keep to the
 *  buttons' line, where they hold none. */
internal const val ROOM_FOR_EVERY_RECENT = "w411dp-h891dp-port"

private const val RED = 0xFFFF0000.toInt()
