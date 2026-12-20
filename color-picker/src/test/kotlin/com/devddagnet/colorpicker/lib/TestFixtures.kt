package com.devddagnet.colorpicker.lib

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter

/** Words the tests find the picker's nodes by: plain, and distinct from one another. */
internal val TEST_STRINGS = ColorPickerStrings(
    title = "Choose a colour",
    colorFieldArea = "Saturation and value",
    hue = "Hue",
    opacity = "Opacity",
    selected = "Chosen colour",
    recent = "Earlier colour",
    useRecent = "Choose this colour",
    moreSaturated = "More saturated",
    lessSaturated = "Less saturated",
    lighter = "Lighter",
    darker = "Darker",
    confirm = "Done",
    cancel = "Cancel",
)

/** Opaque everywhere, so the showcase's tint turns every pixel of it into the picked colour. */
internal val TEST_SHOWCASE = ColorPainter(Color.Black)
