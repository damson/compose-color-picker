package com.devddagnet.colorpicker.lib

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter

/** Words the tests find the picker's nodes by: plain, and distinct from one another. */
internal val TEST_STRINGS = ColorPickerStrings(
    title = "Choose a color",
    colorFieldArea = "Saturation and value",
    hue = "Hue",
    opacity = "Opacity",
    selected = "Chosen color",
    recent = "Earlier color",
    useRecent = "Choose this color",
    moreSaturated = "More saturated",
    lessSaturated = "Less saturated",
    lighter = "Lighter",
    darker = "Darker",
    confirm = "Done",
    cancel = "Cancel",
    preset = "Offered color",
    usePreset = "Choose this offered color",
)

/** Opaque everywhere, so the showcase's tint turns every pixel of it into the picked color. */
internal val TEST_SHOWCASE = ColorPainter(Color.Black)
