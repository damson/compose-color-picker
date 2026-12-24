package com.devddagnet.colorpicker.lib

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import com.devddagnet.colorpicker.lib.testing.GoldenScreenshots
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the `@Preview` functions rather than rebuilding the picker, so a
 * preview cannot go stale without a golden changing with it. One per container
 * the picker chooses, each in both modes, and together they are the gallery in
 * `docs/gallery.md` and the frames of the README's animation; the bottom sheet and the
 * popover with a host's preset colors and those presets on the buttons' line of a short window,
 * and the controls focused by a keyboard, which only the gallery shows.
 *
 * At mdpi, so a pixel is a dp and the images keep the windows' proportions to
 * each other. The whole window, scrim and all, over a photograph standing in for
 * the host's screen: the sheet composes into the host window, so `onRoot` sees it.
 *
 * `@GraphicsMode(NATIVE)` is required, or every `Canvas` call is a no-op and
 * every image records blank.
 */
abstract class ColorPickerScreenshots : GoldenScreenshots() {

    @Test
    @Config(qualifiers = "+w411dp-h891dp-port-mdpi")
    fun `a bottom sheet on a phone`() =
        capture("color-picker-1-bottom-sheet") { OverPhoto { ColorPickerSheetPreview() } }

    @Test
    @Config(qualifiers = "+w891dp-h411dp-land-mdpi")
    fun `an end sheet on a phone held sideways, its color as a stroke beside it`() =
        capture("color-picker-2-end-sheet") { OverPhoto { ColorPickerShowcaseStrokePreview() } }

    @Test
    @Config(qualifiers = "+w640dp-h800dp-port-mdpi")
    fun `a dialog on a small tablet`() =
        capture("color-picker-3-dialog") { OverPhoto { ColorPickerDialogPreview() } }

    @Test
    @Config(qualifiers = "+w1280dp-h800dp-land-mdpi")
    fun `a side sheet on a tablet held sideways, its color beside it`() =
        capture("color-picker-4-side-sheet") { OverPhoto { ColorPickerShowcasePreview() } }

    @Test
    @Config(qualifiers = "+w673dp-h841dp-port-mdpi")
    fun `the page past the fold of an open foldable`() =
        capture("color-picker-5-fold-page") { OverPhoto { ColorPickerFoldPagePreview() } }

    @Test
    @Config(qualifiers = "+w1280dp-h800dp-land-mdpi")
    fun `a popover for a mouse or a trackpad`() =
        capture("color-picker-6-popover") { OverPhoto { ColorPickerPopoverPreview() } }

    @Test
    @Config(qualifiers = "+w411dp-h891dp-port-mdpi")
    fun `a bottom sheet on a phone with the host's preset colors`() =
        capture("color-picker-presets-bottom-sheet") { OverPhoto { ColorPickerPresetsPreview() } }

    @Test
    @Config(qualifiers = "+w1280dp-h800dp-land-mdpi")
    fun `a popover with the host's preset colors`() =
        capture("color-picker-presets-popover") { OverPhoto { ColorPickerPopoverPresetsPreview() } }

    @Test
    @Config(qualifiers = "+w411dp-h891dp-port-mdpi")
    fun `a bottom sheet on a phone with more presets than their lines hold`() =
        capture("color-picker-presets-capped") { OverPhoto { ColorPickerManyPresetsPreview() } }

    @Test
    @Config(qualifiers = "+w891dp-h240dp-land-mdpi")
    fun `the presets on the buttons' line in a window too short for their own`() =
        capture("color-picker-presets-buttons-line") {
            OverPhoto { ColorPickerShortPresetsPreview() }
        }

    /** The controls alone, on the sheet's surface: the ring is the subject, not a container. */
    @Test
    @Config(qualifiers = "+w320dp-h380dp-port-mdpi")
    fun `the controls with the hue slider focused by a keyboard`() =
        capture("controls-keyboard-focus") { ControlsKeyboardFocusPreview() }
}

/** Trunk Bay, St John, US Virgin Islands: Ben Whitney's photograph, which he released
 *  into the public domain, from https://commons.wikimedia.org/wiki/File:StJohnTrunkBay.jpg */
@Composable
private fun OverPhoto(content: @Composable () -> Unit) {
    val backdrop = remember {
        val stream = checkNotNull(ColorPickerScreenshots::class.java.getResourceAsStream(BACKDROP))
        BitmapPainter(stream.use { BitmapFactory.decodeStream(it) }.asImageBitmap())
    }
    CompositionLocalProvider(LocalPreviewBackdrop provides backdrop, content = content)
}

private const val BACKDROP = "/trunk-bay.jpg"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "+notnight")
class ColorPickerLightScreenshotTest : ColorPickerScreenshots() {
    override val suffix = "-light"
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "+night")
class ColorPickerDarkScreenshotTest : ColorPickerScreenshots() {
    override val suffix = "-dark"
}
