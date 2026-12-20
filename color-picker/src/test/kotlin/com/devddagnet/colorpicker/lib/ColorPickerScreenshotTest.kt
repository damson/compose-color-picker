package com.devddagnet.colorpicker.lib

import com.devddagnet.colorpicker.lib.testing.GoldenScreenshots
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the `@Preview` functions rather than rebuilding the picker, so a
 * preview cannot go stale without a golden changing with it.
 *
 * The whole sheet, scrim and all, in both modes: it composes into the host
 * window, so `onRoot` sees it, and every control is in it. Its colour beside the
 * sheet, in [ColorPickerScreenshotTest], is taken by night only: the tint is
 * the picked colour in either mode.
 *
 * `@GraphicsMode(NATIVE)` is required, or every `Canvas` call is a no-op and
 * every image records blank.
 */
@Config(qualifiers = DEVICE)
abstract class ColorPickerScreenshots : GoldenScreenshots() {

    @Test
    fun `the whole sheet in the window`() =
        capture("colour-picker-sheet") { ColorPickerSheetPreview() }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "+night")
class ColorPickerScreenshotTest : ColorPickerScreenshots() {
    override val suffix = ""

    @Test
    @Config(qualifiers = "+w1280dp-h800dp-land-mdpi")
    fun `its colour beside a side sheet`() =
        capture("colour-picker-showcase") { ColorPickerShowcasePreview() }

    @Test
    @Config(qualifiers = "+w891dp-h411dp-land")
    fun `its colour as a stroke alone`() =
        capture("colour-picker-showcase-stroke") { ColorPickerShowcaseStrokePreview() }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "+notnight")
class ColorPickerLightScreenshotTest : ColorPickerScreenshots() {
    override val suffix = "-light"
}

private const val DEVICE = "w411dp-h891dp-normal-long-notround-any-420dpi-keyshidden-nonav"
