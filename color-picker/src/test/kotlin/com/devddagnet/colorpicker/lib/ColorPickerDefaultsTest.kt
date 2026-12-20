package com.devddagnet.colorpicker.lib

import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class ColorPickerDefaultsTest {

    @Test
    fun `Should size a recent swatch as the chosen one Unless told otherwise`() {
        assertThat(ColorPickerDefaults.dimensions(swatch = 40.dp).recentSwatch).isEqualTo(40.dp)
        assertThat(
            ColorPickerDefaults.dimensions(swatch = 40.dp, recentSwatch = 28.dp).recentSwatch,
        )
            .isEqualTo(28.dp)
    }

    @Test
    fun `Should give a fine pointer's recent swatch its chosen swatch's size`() {
        val colorPickerDimensions = ColorPickerDefaults.finePointerDimensions()

        assertThat(
            colorPickerDimensions.recentSwatch,
        ).isEqualTo(colorPickerDimensions.swatch).isEqualTo(24.dp)
    }
}
