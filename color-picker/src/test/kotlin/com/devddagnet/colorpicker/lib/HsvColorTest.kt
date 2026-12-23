package com.devddagnet.colorpicker.lib

import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Test

class HsvColorTest {

    @Test
    fun `Should decompose a primary color into its hue`() {
        assertThat(RED.toHsvColor().hue).isCloseTo(0f, TOLERANCE)
        assertThat(GREEN.toHsvColor().hue).isCloseTo(120f, TOLERANCE)
        assertThat(BLUE.toHsvColor().hue).isCloseTo(240f, TOLERANCE)
    }

    @Test
    fun `Should report a hue in the positive turn For the magenta sector`() {
        // Magenta takes the red branch of the conversion with green < blue, which
        // yields a negative angle before it is wrapped. Left unwrapped it drives
        // the hue slider off the left edge and the picker jumps to red.
        val magenta = MAGENTA.toHsvColor()

        assertThat(magenta.hue).isBetween(0f, 360f)
        assertThat(magenta.hue).isCloseTo(300f, TOLERANCE)
    }

    @Test
    fun `Should treat a grey as unsaturated rather than dividing by zero`() {
        val grey = GREY.toHsvColor()

        assertThat(grey.saturation).isCloseTo(0f, TOLERANCE)
        assertThat(grey.hue).isCloseTo(0f, TOLERANCE)
        assertThat(grey.value).isCloseTo(0.5f, within(0.01f))
    }

    @Test
    fun `Should treat black as unsaturated rather than dividing by zero`() {
        val black = BLACK.toHsvColor()

        assertThat(black.value).isCloseTo(0f, TOLERANCE)
        assertThat(black.saturation).isCloseTo(0f, TOLERANCE)
    }

    @Test
    fun `Should preserve alpha through a decompose`() {
        assertThat(RED.toHsvColor().alpha).isCloseTo(1f, TOLERANCE)
        assertThat(TRANSPARENT_RED.toHsvColor().alpha).isCloseTo(0f, TOLERANCE)
    }

    @Test
    fun `Should round-trip every sector back to the color it came from`() {
        // One color at the start of each 60-degree sector, the hues toArgb's branch table
        // switches on, then the colors with no hue and one with no alpha.
        listOf(RED, YELLOW, GREEN, CYAN, BLUE, MAGENTA, GREY, BLACK, WHITE, TRANSPARENT_RED)
            .forEach { original ->
                assertThat(original.toHsvColor().toArgb())
                    .describedAs("round trip of %s", Integer.toHexString(original))
                    .isEqualTo(original)
            }
    }

    /** At a sector's edge its two neighbours give the same color; only mid-sector does a hue
     *  read the wrong entry of toArgb's table. */
    @Test
    fun `Should pack a hue in the middle of each sector`() {
        mapOf(
            30f to 0xFFFF8000,
            90f to 0xFF80FF00,
            150f to 0xFF00FF80,
            210f to 0xFF0080FF,
            270f to 0xFF8000FF,
            330f to 0xFFFF0080,
        ).forEach { (hue, argb) ->
            assertThat(HsvColor(hue, 1f, 1f, 1f).toArgb())
                .describedAs("hue %s", hue)
                .isEqualTo(argb.toInt())
        }
    }

    @Test
    fun `Should round-trip an arbitrary color`() {
        val original = 0xFF3A7BD5.toInt()

        assertThat(original.toHsvColor().toArgb()).isEqualTo(original)
    }

    @Test
    fun `Should clamp a channel that the maths pushes out of range`() {
        val overshootHsvColor = HsvColor(hue = 0f, saturation = 1f, value = 2f, alpha = 2f)

        assertThat(overshootHsvColor.toArgb()).isEqualTo(RED)
    }

    @Test
    fun `Should keep a grey's hue through saving`() {
        val saved = with(HsvColorSaver) { SaverScope { true }.save(GREY_BEING_MIXED) }

        assertThat(HsvColorSaver.restore(checkNotNull(saved))).isEqualTo(GREY_BEING_MIXED)
    }

    @Test
    fun `Should restore nothing from a list it did not save`() {
        assertThat(HsvColorSaver.restore(listOf(0.5f, 0.5f))).isNull()
    }

    @Test
    fun `Should decompose a Display P3 color as its sRGB equivalent`() {
        val displayP3Red =
            Color(red = 1f, green = 0f, blue = 0f, colorSpace = ColorSpaces.DisplayP3)

        assertThat(displayP3Red.toHsvColor()).isEqualTo(RED.toHsvColor())
    }

    @Test
    fun `Should decompose an unspecified color as transparent black`() {
        assertThat(Color.Unspecified.toHsvColor())
            .isEqualTo(HsvColor(hue = 0f, saturation = 0f, value = 0f, alpha = 0f))
    }

    @Test
    fun `Should convert to the Compose color of the same ARGB`() {
        assertThat(RED.toHsvColor().toColor()).isEqualTo(Color.Red)
        assertThat(TRANSPARENT_RED.toHsvColor().toColor()).isEqualTo(Color(TRANSPARENT_RED))
    }

    @Test
    fun `Should decompose a Compose color as its packed ARGB`() {
        assertThat(Color(MAGENTA).toHsvColor()).isEqualTo(MAGENTA.toHsvColor())
        assertThat(Color(GREY).toHsvColor()).isEqualTo(GREY.toHsvColor())
    }
}

private val TOLERANCE = within(0.001f)

/** A grey with a hue still set, the state packed ARGB cannot hold. */
private val GREY_BEING_MIXED = HsvColor(hue = 210f, saturation = 0f, value = 0.5f, alpha = 0.8f)

private const val RED = 0xFFFF0000.toInt()
private const val YELLOW = 0xFFFFFF00.toInt()
private const val GREEN = 0xFF00FF00.toInt()
private const val CYAN = 0xFF00FFFF.toInt()
private const val BLUE = 0xFF0000FF.toInt()
private const val MAGENTA = 0xFFFF00FF.toInt()
private const val GREY = 0xFF808080.toInt()
private const val BLACK = 0xFF000000.toInt()
private const val WHITE = 0xFFFFFFFF.toInt()
private const val TRANSPARENT_RED = 0x00FF0000
