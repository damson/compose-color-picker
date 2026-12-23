package com.devddagnet.colorpicker.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devddagnet.colorpicker.lib.AlphaSlider
import com.devddagnet.colorpicker.lib.ColorPickerSheet
import com.devddagnet.colorpicker.lib.ColorPickerStrings
import com.devddagnet.colorpicker.lib.GradientSlider
import com.devddagnet.colorpicker.lib.HsvColor
import com.devddagnet.colorpicker.lib.HsvColorSaver
import com.devddagnet.colorpicker.lib.HueSlider
import com.devddagnet.colorpicker.lib.SaturationValueArea
import com.devddagnet.colorpicker.lib.toHsvColor

/**
 * The library's pieces composed into a layout of this app's own, and the full sheet
 * one tap away. The color lives here, hoisted, and every piece reads and writes it.
 */
@Composable
fun SampleScreen() {
    // HsvColor, not packed ARGB: ARGB keeps 8 bits a channel and no hue for a grey, and a color
    // rebuilt from it after each change snaps every thumb to the rounded value.
    var hsvColor by rememberSaveable(stateSaver = HsvColorSaver) {
        mutableStateOf(START_COLOR.toHsvColor())
    }
    var recentColors by rememberSaveable { mutableStateOf(listOf<Int>()) }
    var isSheetOpen by rememberSaveable { mutableStateOf(false) }
    val strings = pickerStrings()

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PiecesColumn(
            hsvColor = hsvColor,
            onColorChange = { hsvColor = it },
            onOpenSheetClick = { isSheetOpen = true },
            colorPickerStrings = strings,
        )
        if (isSheetOpen) {
            ColorPickerSheet(
                initialColor = hsvColor.toArgb(),
                onColorPick = {
                    hsvColor = it.toHsvColor()
                    recentColors = (listOf(it) + recentColors).distinct().take(RECENTS_KEPT)
                    isSheetOpen = false
                },
                onDismissRequest = { isSheetOpen = false },
                recentColors = recentColors,
                colorPickerStrings = strings,
                presetColors = BRAND_PALETTE,
            )
        }
    }
}

@Composable
private fun PiecesColumn(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    onOpenSheetClick: () -> Unit,
    colorPickerStrings: ColorPickerStrings,
) = Column(
    modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .verticalScroll(rememberScrollState())
        .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(20.dp),
) {
    val pieceModifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
    Text(stringResource(R.string.sample_heading), style = MaterialTheme.typography.headlineSmall)
    ColorCard(hsvColor, pieceModifier)
    SaturationValueArea(
        hsvColor = hsvColor,
        onColorChange = onColorChange,
        colorPickerStrings = colorPickerStrings,
        modifier = pieceModifier.aspectRatio(3f / 2f),
    )
    HueSlider(hsvColor = hsvColor, onColorChange = onColorChange, modifier = pieceModifier)
    AlphaSlider(hsvColor = hsvColor, onColorChange = onColorChange, modifier = pieceModifier)
    BrightnessSlider(hsvColor, onColorChange, pieceModifier)
    Button(onClick = onOpenSheetClick) { Text(stringResource(R.string.sample_open_sheet)) }
}

/** A control the library does not ship, built on the track geometry it does. */
@Composable
private fun BrightnessSlider(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    modifier: Modifier,
) = Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(stringResource(R.string.sample_brightness), style = MaterialTheme.typography.labelLarge)
    GradientSlider(
        brush = Brush.horizontalGradient(
            listOf(Color.Black, Color(hsvColor.copy(value = 1f, alpha = 1f).toArgb())),
        ),
        fraction = hsvColor.value,
        onFractionChange = { onColorChange(hsvColor.copy(value = it)) },
    )
}

@Composable
private fun ColorCard(hsvColor: HsvColor, modifier: Modifier) = Surface(
    modifier = modifier.height(88.dp),
    shape = RoundedCornerShape(16.dp),
    color = Color(hsvColor.toArgb()),
) {
    Box(contentAlignment = Alignment.BottomStart, modifier = Modifier.padding(16.dp)) {
        val hex = "#%08X".format(hsvColor.toArgb())
        Text(
            text = stringResource(R.string.sample_hex, hex),
            color = if (hsvColor.value > 0.6f &&
                hsvColor.saturation < 0.5f
            ) Color.Black else Color.White,
        )
    }
}

@Composable
private fun pickerStrings(): ColorPickerStrings = ColorPickerStrings(
    title = stringResource(R.string.picker_title),
    colorFieldArea = stringResource(R.string.picker_color_field_area),
    hue = stringResource(R.string.picker_hue),
    opacity = stringResource(R.string.picker_opacity),
    selected = stringResource(R.string.picker_selected),
    recent = stringResource(R.string.picker_recent),
    useRecent = stringResource(R.string.picker_use_recent),
    moreSaturated = stringResource(R.string.picker_more_saturated),
    lessSaturated = stringResource(R.string.picker_less_saturated),
    lighter = stringResource(R.string.picker_lighter),
    darker = stringResource(R.string.picker_darker),
    confirm = stringResource(R.string.picker_confirm),
    cancel = stringResource(R.string.picker_cancel),
    preset = stringResource(R.string.picker_preset),
    usePreset = stringResource(R.string.picker_use_preset),
)

@Preview(widthDp = 411, heightDp = 891)
@Composable
private fun SampleScreenPreview() = MaterialTheme { SampleScreen() }

private const val START_COLOR = 0xFF2F7DE1.toInt()
private const val RECENTS_KEPT = 4

/** A host's own colors, offered as presets in the sheet. */
private val BRAND_PALETTE = listOf(
    0xFF2F7DE1.toInt(),
    0xFF1B3A5C.toInt(),
    0xFF3FA796.toInt(),
    0xFFF2C14E.toInt(),
    0xFFD64550.toInt(),
    0xFFF4F1EA.toInt(),
)
