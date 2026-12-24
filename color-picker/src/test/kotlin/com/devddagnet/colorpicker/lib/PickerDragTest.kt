package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composer
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.InternalComposeTracingApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.devddagnet.colorpicker.lib.testing.Recording
import com.devddagnet.colorpicker.lib.testing.Untraced
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * What a drag in the picker composes. The controls are composed twice over: once in the
 * sheet, and in the copies the layout is chosen from. A drag changes the color and nothing
 * the choice reads, so the copies stay as they are. The controls inside a copy skip either
 * way; what a drag would recompose is each copy's slot, the lambdas in `controlsHeight` and
 * `controlsHeights`. In the sheet, only the controls that draw the color read it, so the
 * picker around them is not composed again either, and what draws the color still shows the
 * one picked.
 *
 * One move a frame, as a device delivers them: a `swipe` lands all its moves before the next
 * frame, and one recomposition then stands for all of them.
 */
@OptIn(InternalComposeTracingApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PickerDragTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    private val composed = mutableListOf<String>()
    private val opened = mutableListOf<String>()
    private var picked: Int? = null

    @After
    fun stopTracing() {
        Composer.setTracer(Untraced)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `Should leave the measuring copies alone While the color field area is dragged`() {
        setPicker()

        dragFrameByFrame(TEST_STRINGS.colorFieldArea)

        assertThat(composed).contains(SHEET_SLIDERS).noneMatch { it.startsWith(MEASURING_COPY) }
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `Should leave the measuring copies alone While the hue is dragged in a turned window`() {
        setPicker()

        dragFrameByFrame(TEST_STRINGS.hue)

        assertThat(composed).contains(SHEET_SLIDERS).noneMatch { it.startsWith(MEASURING_COPY) }
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `Should recompose only what draws the color While the color field area is dragged`() {
        setPicker()

        dragFrameByFrame(TEST_STRINGS.colorFieldArea)

        assertOnlyColorRecomposed(UNDRAWN + listOf("Stacked", "PickerColumn"))
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `Should recompose only what draws the color While the hue is dragged in a turned window`() {
        setPicker()

        dragFrameByFrame(TEST_STRINGS.hue)

        assertOnlyColorRecomposed(UNDRAWN + "ColorFieldAreaBeside")
    }

    /** The current swatch and the board's preview read the color while drawing or in a part
     *  of their own, so after a drag both show exactly the color Pick hands back. */
    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `Should paint the picked color in the current swatch and the board's preview After a drag`() {
        setPicker()

        dragFrameByFrame(TEST_STRINGS.hue)
        composeContentTestRule.mainClock.advanceTimeBy(SWEEP_SETTLED_MILLIS)
        val swatch = currentSwatchFill()
        val board = boardAboveSheet()
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        assertThat(picked).describedAs("the color Pick hands back").isNotNull.isNotEqualTo(RED)
        assertThat(swatch).describedAs("the current swatch's fill").isEqualTo(picked)
        assertThat(board).describedAs("the board above the sheet").contains(picked)
    }

    /** The copies' heights are kept between measures, so a window resized under one
     *  composition, as a freeform window is, has to measure them again. */
    @Test
    @Config(qualifiers = "w891dp-h891dp")
    fun `Should measure the copies again When the window is resized`() {
        var window by mutableStateOf(DpSize(411.dp, 891.dp))
        composeContentTestRule.setContent {
            Box(Modifier.size(window)) {
                ColorPickerSheet(RED, onColorPick = {
                }, onDismissRequest = {}, colorPickerStrings = TEST_STRINGS)
            }
        }
        composeContentTestRule.waitForIdle()

        Composer.setTracer(Recording(PACKAGE, composed))
        window = DpSize(800.dp, 500.dp)
        composeContentTestRule.waitForIdle()
        Composer.setTracer(Untraced)

        assertThat(composed).anyMatch { it.startsWith(MEASURING_COPY) }
    }

    /** The copies' text is in sp, so a font scale changed under one composition has to
     *  measure them again at the same widths. */
    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `Should measure the copies again When the font scale changes`() {
        var fontScale by mutableFloatStateOf(1f)
        composeContentTestRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                ColorPickerSheet(RED, onColorPick = {
                }, onDismissRequest = {}, colorPickerStrings = TEST_STRINGS)
            }
        }
        composeContentTestRule.waitForIdle()

        Composer.setTracer(Recording(PACKAGE, composed))
        fontScale = 1.3f
        composeContentTestRule.waitForIdle()
        Composer.setTracer(Untraced)

        assertThat(composed).anyMatch { it.startsWith(MEASURING_COPY) }
    }

    /** The [undrawn] parts were composed when the picker opened, so a name that matches
     *  nothing cannot pass for one that stayed still; during the drag none of them composed,
     *  while the sliders and the board's preview, which draw the color, did. */
    private fun assertOnlyColorRecomposed(undrawn: List<String>) {
        assertThat(opened).describedAs("composed when the picker opened").containsAll(undrawn)
        assertThat(composed).contains(SHEET_SLIDERS, SHOWCASE)
            .noneMatch { name -> undrawn.any { name == it || name.startsWith("$it.") } }
    }

    private fun boardAboveSheet(): List<Int> {
        val sheetTop = composeContentTestRule.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle),
        )
            .fetchSemanticsNode().boundsInRoot.top.toInt()
        val board = composeContentTestRule.onRoot().captureToImage().asAndroidBitmap()
        return (0 until sheetTop).flatMap { y ->
            (0 until board.width).map { x -> board.getPixel(x, y) }
        }
    }

    /** The pixel at the middle of the current swatch, inside its fill. */
    private fun currentSwatchFill(): Int {
        val swatch = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.selected,
        )
            .captureToImage().asAndroidBitmap()
        return swatch.getPixel(swatch.width / 2, swatch.height / 2)
    }

    private fun setPicker() {
        Composer.setTracer(Recording(PACKAGE, opened))
        composeContentTestRule.setContent {
            ColorPickerSheet(
                RED,
                onColorPick = { picked = it },
                onDismissRequest = {},
                recentColors = listOf(RED, RED),
                colorPickerStrings = TEST_STRINGS,
                showcasePainter = TEST_SHOWCASE,
                presetColors = listOf(RED),
            )
        }
        composeContentTestRule.waitForIdle()
        Composer.setTracer(Untraced)
        // The sheet itself shows the swatches UNDRAWN names, not only the measuring copies.
        listOf(TEST_STRINGS.preset, TEST_STRINGS.recent).forEach {
            composeContentTestRule.onAllNodesWithContentDescription(it)[0].assertIsDisplayed()
        }
    }

    /** Traces only the moves, so what the first frame composes is not counted. */
    private fun dragFrameByFrame(contentDescription: String) {
        val control = composeContentTestRule.onNodeWithContentDescription(contentDescription)
        control.performTouchInput { down(percentOffset(0.1f, 0.2f)) }
        composeContentTestRule.waitForIdle()
        Composer.setTracer(Recording(PACKAGE, composed))
        for (step in 1..STEPS) {
            val at = 0.1f + 0.8f * step / STEPS
            control.performTouchInput { moveTo(percentOffset(at, at)) }
            composeContentTestRule.mainClock.advanceTimeByFrame()
            composeContentTestRule.waitForIdle()
        }
        Composer.setTracer(Untraced)
        control.performTouchInput { up() }
    }
}

private const val PACKAGE = "com.devddagnet.colorpicker.lib"
private const val RED = 0xFFFF0000.toInt()
private const val STEPS = 12
private const val MEASURING_COPY = "controlsHeight"

/** Composed by the sheet on every drag step, so a trace that holds it recorded the drag. */
private const val SHEET_SLIDERS = "PickerSliders"

/** Past the board preview's slowest sweep to a new color, 720ms. */
private const val SWEEP_SETTLED_MILLIS = 2_000L

/** The board's color preview, which reads the color for the sweep it draws. */
private const val SHOWCASE = "PickerShowcase"

/** What draws no part of the color, from the picker itself down to its buttons, each matched
 *  as a body and as its lambdas (`PickerBoard`, `PickerBoard.<anonymous>`). The current swatch draws the color
 *  but reads it while drawing, so it is not composed again either. Each arrangement wraps the
 *  sliders and joins this list in the test that lays it out. */
private val UNDRAWN = listOf(
    "ColorPickerSheet",
    "PickerLayoutChooser",
    "PickerBoard",
    "PickerSheet",
    "PickerTitle",
    "PickerFooter",
    "PickerSwatches",
    "CurrentSwatch",
    "OfferedSwatch",
    "PresetLines",
    "PresetSwatch",
    "PickerButtons",
)
