package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

/**
 * The configuration types write their own `equals`, `hashCode` and `copy`, so a field left out of
 * any of them is the mistake to catch: each field is changed through `copy` on its own, and the
 * result has to differ from the original in both equality and hash.
 */
class PickerConfigurationTest {

    @Test
    fun `Should tell colors apart by each field alone`() = assertEveryFieldCounts(
        ColorPickerDefaults.colors(),
        { it.copy(thumb = Color.Red) },
        { it.copy(thumbCore = Color.Red) },
        { it.copy(scrim = Color.Red) },
        { it.copy(popoverScrim = Color.Red) },
    ) { ColorPickerDefaults.colors() }

    @Test
    fun `Should tell shapes apart by each field alone`() = assertEveryFieldCounts(
        SHAPES,
        { it.copy(sheet = CircleShape) },
        { it.copy(area = CircleShape) },
        { it.copy(control = CircleShape) },
    ) { ColorPickerShapes(sheet = RectangleShape, area = ROUNDED, control = ROUNDED) }

    @Test
    fun `Should tell dimensions apart by each field alone`() = assertEveryFieldCounts(
        ColorPickerDefaults.dimensions(),
        { it.copy(sheetPadding = 1.dp) },
        { it.copy(betweenControls = 1.dp) },
        { it.copy(windowMargin = 1.dp) },
        { it.copy(sheetWidthCap = 1.dp) },
        { it.copy(sliderHeight = 1.dp) },
        { it.copy(smallestArea = 1.dp) },
        { it.copy(swatch = 1.dp) },
        { it.copy(recentSwatch = 1.dp) },
        { it.copy(thumbRadius = 1.dp) },
        { it.copy(thumbCoreRatio = 0.1f) },
        { it.copy(touchTarget = 1.dp) },
        { it.copy(recentsShown = 1) },
    ) { ColorPickerDefaults.dimensions() }

    @Test
    fun `Should tell strings apart by each field alone`() = assertEveryFieldCounts(
        TEST_STRINGS,
        { it.copy(title = CHANGED) },
        { it.copy(colorFieldArea = CHANGED) },
        { it.copy(hue = CHANGED) },
        { it.copy(opacity = CHANGED) },
        { it.copy(selected = CHANGED) },
        { it.copy(recent = CHANGED) },
        { it.copy(useRecent = CHANGED) },
        { it.copy(moreSaturated = CHANGED) },
        { it.copy(lessSaturated = CHANGED) },
        { it.copy(lighter = CHANGED) },
        { it.copy(darker = CHANGED) },
        { it.copy(confirm = CHANGED) },
        { it.copy(cancel = CHANGED) },
    ) { TEST_STRINGS.copy() }

    @Test
    fun `Should name every field when printed`() {
        assertThat(ColorPickerDefaults.dimensions().toString())
            .startsWith("ColorPickerDimensions(sheetPadding=16.0.dp")
            .endsWith("recentsShown=4)")
        assertThat(TEST_STRINGS.toString()).contains("cancel=${TEST_STRINGS.cancel})")
        assertThat(SHAPES.toString()).startsWith("ColorPickerShapes(sheet=")
        assertThat(ColorPickerDefaults.colors().toString()).contains("popoverScrim=")
    }

    /**
     * [original] equals and hashes as a separately built [twin] does, and every one of [changes],
     * each replacing one field, gives a value that is neither equal to it nor hashed alike.
     */
    private fun <T : Any> assertEveryFieldCounts(
        original: T,
        vararg changes: (T) -> T,
        twin: () -> T,
    ) {
        val built = twin()
        assertThat(built).isNotSameAs(original).isEqualTo(original)
        assertThat(built.hashCode()).isEqualTo(original.hashCode())
        changes.forEachIndexed { index, change ->
            val changed = change(original)
            assertThat(changed).describedAs("change $index").isNotEqualTo(original)
            assertThat(
                changed.hashCode(),
            ).describedAs("change $index").isNotEqualTo(original.hashCode())
        }
    }

    private companion object {
        const val CHANGED = "changed"
        val ROUNDED = RoundedCornerShape(4.dp)
        val SHAPES = ColorPickerShapes(sheet = RectangleShape, area = ROUNDED, control = ROUNDED)
    }
}
