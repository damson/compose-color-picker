package com.devddagnet.colorpicker.lib

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Test

class ThumbTrackTest {

    @Test
    fun `Should keep the thumb wholly inside the control At either end`() {
        val thumbTrack = ThumbTrack(LENGTH, RADIUS)

        assertThat(thumbTrack.positionOf(0f)).isEqualTo(RADIUS)
        assertThat(thumbTrack.positionOf(1f)).isEqualTo(LENGTH - RADIUS)
    }

    @Test
    fun `Should read back every position it draws`() {
        val thumbTrack = ThumbTrack(LENGTH, RADIUS)

        listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
            assertThat(thumbTrack.fractionAt(thumbTrack.positionOf(fraction)))
                .isCloseTo(fraction, within(TOLERANCE))
        }
    }

    @Test
    fun `Should still reach both ends From a touch outside the inset`() {
        val thumbTrack = ThumbTrack(LENGTH, RADIUS)

        assertThat(thumbTrack.fractionAt(0f)).isEqualTo(0f)
        assertThat(thumbTrack.fractionAt(LENGTH)).isEqualTo(1f)
    }

    @Test
    fun `Should report no value When the control is smaller than its own thumb`() {
        val thumbTrack = ThumbTrack(RADIUS, RADIUS)

        assertThat(thumbTrack.fractionAt(RADIUS / 2f)).isEqualTo(0f)
    }

    @Test
    fun `Should take a slider's thumb radius from its height`() {
        val sliderSize = Size(LENGTH, HEIGHT).horizontalTrackWithFullHeightThumb()

        assertThat(sliderSize.positionOf(0f)).isEqualTo(HEIGHT / 2f)
    }

    @Test
    fun `Should inset the area on both axes By the drawn thumb`() {
        val size = Size(LENGTH, HEIGHT)

        assertThat(size.horizontalTrack(RADIUS).positionOf(0f)).isEqualTo(RADIUS)
        assertThat(size.verticalTrack(RADIUS).positionOf(1f)).isEqualTo(HEIGHT - RADIUS)
    }

    @Test
    fun `Should draw the thumb at the same physical size at every density`() {
        val oneXDensity = Density(density = 1f)
        val threeXDensity = Density(density = 3f)

        val sizeAtOneX = with(oneXDensity) { saturationValueThumbRadiusPx().toDp() }
        val sizeAtThreeX = with(threeXDensity) { saturationValueThumbRadiusPx().toDp() }

        assertThat(sizeAtOneX.value).isCloseTo(sizeAtThreeX.value, within(TOLERANCE))
    }
}

private const val LENGTH = 400f
private const val HEIGHT = 60f
private const val RADIUS = 30f
private const val TOLERANCE = 0.0001f
