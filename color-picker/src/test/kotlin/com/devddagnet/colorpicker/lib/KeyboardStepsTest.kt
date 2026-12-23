package com.devddagnet.colorpicker.lib

import androidx.compose.ui.input.key.Key
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Test

class KeyboardStepsTest {

    @Test
    fun `Should step a slider left and right, further With Shift`() {
        assertThat(sliderFractionFor(Key.DirectionRight, false, 0.5f)).isCloseTo(0.51f, TOLERANCE)
        assertThat(sliderFractionFor(Key.DirectionLeft, false, 0.5f)).isCloseTo(0.49f, TOLERANCE)
        assertThat(sliderFractionFor(Key.DirectionRight, true, 0.5f)).isCloseTo(0.6f, TOLERANCE)
        assertThat(sliderFractionFor(Key.DirectionLeft, true, 0.5f)).isCloseTo(0.4f, TOLERANCE)
    }

    @Test
    fun `Should send a slider to its ends On Home and End`() {
        assertThat(sliderFractionFor(Key.MoveHome, false, 0.5f)).isEqualTo(0f)
        assertThat(sliderFractionFor(Key.MoveEnd, false, 0.5f)).isEqualTo(1f)
    }

    @Test
    fun `Should stop a slider at its end rather than past it`() {
        assertThat(sliderFractionFor(Key.DirectionRight, true, 0.95f)).isEqualTo(1f)
    }

    @Test
    fun `Should let a key that would not move a slider go on to move focus`() {
        assertThat(sliderFractionFor(Key.DirectionRight, false, 1f)).isNull()
        assertThat(sliderFractionFor(Key.MoveHome, false, 0f)).isNull()
        assertThat(sliderFractionFor(Key.DirectionUp, false, 0.5f)).isNull()
        assertThat(sliderFractionFor(Key.DirectionDown, false, 0.5f)).isNull()
        assertThat(sliderFractionFor(Key.Enter, false, 0.5f)).isNull()
    }

    @Test
    fun `Should step the color field area's saturation across and value up and down`() {
        assertThat(shadeFor(Key.DirectionRight, false, MID)?.saturation).isCloseTo(0.51f, TOLERANCE)
        assertThat(shadeFor(Key.DirectionLeft, false, MID)?.saturation).isCloseTo(0.49f, TOLERANCE)
        assertThat(shadeFor(Key.DirectionUp, false, MID)?.value).isCloseTo(0.51f, TOLERANCE)
        assertThat(shadeFor(Key.DirectionDown, true, MID)?.value).isCloseTo(0.4f, TOLERANCE)
    }

    @Test
    fun `Should keep the hue and opacity While a shade is stepped`() {
        val stepped = checkNotNull(shadeFor(Key.DirectionUp, false, MID))

        assertThat(stepped.hue).isEqualTo(MID.hue)
        assertThat(stepped.alpha).isEqualTo(MID.alpha)
        assertThat(stepped.saturation).isEqualTo(MID.saturation)
    }

    @Test
    fun `Should stop the color field area's thumb at the edge rather than past it`() {
        assertThat(shadeFor(Key.DirectionUp, true, MID.copy(value = 0.95f))?.value).isEqualTo(1f)
    }

    @Test
    fun `Should let a key pointing past the color field area's edge go on to move focus`() {
        assertThat(shadeFor(Key.DirectionUp, false, MID.copy(value = 1f))).isNull()
        assertThat(shadeFor(Key.DirectionLeft, false, MID.copy(saturation = 0f))).isNull()
        assertThat(shadeFor(Key.MoveHome, false, MID)).isNull()
    }
}

private val TOLERANCE = within(0.0001f)

private val MID = HsvColor(hue = 200f, saturation = 0.5f, value = 0.5f, alpha = 0.8f)
