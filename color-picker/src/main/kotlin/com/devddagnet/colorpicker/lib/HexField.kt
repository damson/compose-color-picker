package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale

/**
 * The color as hex digits, `#RRGGBB`, or `#AARRGGBB` while it is translucent, to read or to type an
 * exact one into. It takes `RRGGBB` or `AARRGGBB`, with or without the `#`, in either case.
 *
 * A color typed in full is handed back at once, so the other controls follow as it is typed.
 * Packed ARGB holds no hue for a grey and no saturation for black, so those are kept from
 * [hsvColor]: typing a grey leaves the hue slider where it was. While the field holds text that is
 * not yet a color, nothing is handed back; submitting it from the keyboard marks the field in error
 * and announces [ColorPickerStrings.invalidHex], and leaving the field puts the color's own digits
 * back.
 *
 * Follows [hsvColor] whenever it changes to a color other than the one the text spells, so a color
 * picked elsewhere replaces the digits, while the host handing back the color just typed leaves
 * them as typed.
 *
 * Focusable by keyboard, taking the keys a text field edits with. Tab moves focus on, and Escape is
 * left to whatever holds the field, so the sheet still dismisses on it.
 *
 * @param hsvColor the color the digits spell.
 * @param onColorChange the color typed, each time the text becomes a whole color other than
 *   [hsvColor].
 * @param colorPickerStrings [ColorPickerStrings.hexField] announces the field, which shows no label
 *   of its own, and [ColorPickerStrings.invalidHex] is its error.
 * @param shape the outline is drawn in.
 * @param dimensions the field is [ColorPickerDimensions.touchTarget] tall, and as wide as eight
 *   digits and the `#` stand in the theme's `bodyLarge`.
 */
@Composable
fun HexField(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    colorPickerStrings: ColorPickerStrings,
    modifier: Modifier = Modifier,
    shape: Shape = ColorPickerDefaults.shapes().control,
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
) = HexField(
    hsvColor = hsvColor,
    onColorChange = onColorChange,
    colorPickerStrings = colorPickerStrings,
    modifier = modifier,
    shape = shape,
    dimensions = dimensions,
    refusedText = null,
)

/** [HexField] opening on [refusedText], already refused, rather than on the color's digits: the
 *  state a preview cannot reach without a keyboard. */
@Composable
internal fun HexField(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    colorPickerStrings: ColorPickerStrings,
    modifier: Modifier,
    shape: Shape,
    dimensions: ColorPickerDimensions,
    refusedText: String?,
) {
    val hexText = rememberHexText(hsvColor, onColorChange, refusedText)
    val keyboardController = LocalSoftwareKeyboardController.current
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        color = MaterialTheme.colorScheme.onSurface,
        // Every digit as wide as every other, so the text holds still while a drag rewrites it.
        fontFeatureSettings = "tnum",
    )
    HexTextField(
        hexText = hexText,
        onSubmit = { if (hexText.submit()) keyboardController?.hide() },
        textStyle = textStyle,
        shape = shape,
        modifier = modifier
            .width(hexFieldWidth(textStyle))
            .height(dimensions.touchTarget)
            .semantics {
                contentDescription = colorPickerStrings.hexField
                if (hexText.isInvalid) error(colorPickerStrings.invalidHex)
            },
    )
}

/** A single line of hex in Material's outlined text field, without its label or its 56dp. */
@Composable
private fun HexTextField(
    hexText: HexText,
    onSubmit: () -> Unit,
    textStyle: TextStyle,
    shape: Shape,
    modifier: Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val textFieldColors = OutlinedTextFieldDefaults.colors()
    BasicTextField(
        value = hexText.textFieldValue,
        onValueChange = hexText::type,
        modifier = modifier.onFocusChanged { hexText.focus(it.isFocused) },
        textStyle = textStyle,
        keyboardOptions = HEX_KEYBOARD_OPTIONS,
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        singleLine = true,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(
            textFieldColors.run { if (hexText.isInvalid) errorCursorColor else cursorColor },
        ),
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = hexText.text,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            isError = hexText.isInvalid,
            colors = textFieldColors,
            contentPadding = PaddingValues(horizontal = HEX_FIELD_PADDING_DP),
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = hexText.isInvalid,
                    interactionSource = interactionSource,
                    colors = textFieldColors,
                    shape = shape,
                )
            },
        )
    }
}

/**
 * The field's text and whether it was refused, kept in step with [hsvColor]: when the color
 * changes to one the text does not spell, the text becomes its digits.
 */
@Composable
private fun rememberHexText(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    refusedText: String?,
): HexText {
    val currentHsvColor = rememberUpdatedState(hsvColor)
    val currentOnColorChange = rememberUpdatedState(onColorChange)
    val hexText = remember {
        val hexText = HexText(
            color = { currentHsvColor.value },
            onColorChange = { currentOnColorChange.value(it) },
        )
        hexText.apply { if (refusedText != null) refuse(refusedText) }
    }
    val argb = hsvColor.toArgb()
    LaunchedEffect(argb) { hexText.follow(argb) }
    return hexText
}

/** What the field holds, and what typing, submitting and leaving it do to that and to [color]. */
private class HexText(
    private val color: () -> HsvColor,
    private val onColorChange: (HsvColor) -> Unit,
) {
    /** With the cursor after the last digit wherever the text is set rather than typed. */
    var textFieldValue by mutableStateOf(color().toHex().withCursorAtEnd())
        private set
    val text: String
        get() = textFieldValue.text
    var isInvalid by mutableStateOf(false)
        private set
    private var followedArgb = color().toArgb()
    private var isFocused = false

    /** A cursor or a selection moved changes neither the color nor whether the text was refused. */
    fun type(typed: TextFieldValue) {
        val isTextChanged = typed.text != text
        textFieldValue = typed
        if (!isTextChanged) return
        isInvalid = false
        val typedArgb = parseHexArgb(typed.text) ?: return
        val hsvColor = color()
        if (typedArgb != hsvColor.toArgb()) onColorChange(hsvColor.withTyped(typedArgb))
    }

    /** @return whether the text is a color, which it is then shown as; otherwise it is refused. */
    fun submit(): Boolean {
        isInvalid = parseHexArgb(text) == null
        if (!isInvalid) showColor()
        return !isInvalid
    }

    fun refuse(refused: String) {
        textFieldValue = refused.withCursorAtEnd()
        isInvalid = true
    }

    /** Leaving the field shows the color's own digits, whatever was left typed in it. */
    fun focus(isFocused: Boolean) {
        if (this.isFocused && !isFocused) showColor()
        this.isFocused = isFocused
    }

    /** A new color replaces the text unless the text already spells it. */
    fun follow(argb: Int) {
        if (argb == followedArgb) return
        followedArgb = argb
        if (parseHexArgb(text) != argb) showColor()
    }

    private fun showColor() {
        textFieldValue = color().toHex().withCursorAtEnd()
        isInvalid = false
    }
}

private fun String.withCursorAtEnd() = TextFieldValue(this, TextRange(length))

/**
 * How wide the field stands for `#` and eight digits in [textStyle], each digit as wide as the
 * widest, with Material's padding either side and room for the cursor after the last one, so a
 * whole color never scrolls.
 */
@Composable
private fun hexFieldWidth(textStyle: TextStyle): Dp {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(textMeasurer, textStyle, density) {
        fun widthOf(text: String) = textMeasurer.measure(text, textStyle).size.width
        val digitPx = HEX_DIGITS.maxOf { widthOf(it.toString()) }
        val textPx = widthOf(HEX_PREFIX) + digitPx * ARGB_DIGITS
        with(density) { textPx.toDp() } + HEX_FIELD_PADDING_DP * 2 + CURSOR_WIDTH_DP
    }
}

/**
 * The color [text] spells as packed ARGB: `RRGGBB` opaque, or `AARRGGBB`, with or without a
 * leading `#`, in either case, and blanks around it ignored.
 *
 * @return the color, or null for text that is not one of those.
 */
internal fun parseHexArgb(text: String): Int? {
    val digits = text.trim().removePrefix(HEX_PREFIX)
    val isHex = digits.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
    if (!isHex || (digits.length != RGB_DIGITS && digits.length != ARGB_DIGITS)) return null
    val packed = digits.toLong(radix = HEX_RADIX).toInt()
    return if (digits.length == RGB_DIGITS) packed or OPAQUE_ALPHA else packed
}

/** This color as `#RRGGBB` while it is opaque and `#AARRGGBB` otherwise, in capitals. */
internal fun HsvColor.toHex(): String {
    val argb = toArgb()
    val digits = argb.toUInt().toString(HEX_RADIX).uppercase(Locale.ROOT).padStart(ARGB_DIGITS, '0')
    return HEX_PREFIX + if (argb ushr ALPHA_SHIFT == OPAQUE) digits.takeLast(RGB_DIGITS) else digits
}

/**
 * The color [typedArgb] packs, keeping from this one what packing loses: a grey's hue, and black's
 * hue and saturation, so typing either leaves the thumbs those set where they were.
 */
internal fun HsvColor.withTyped(typedArgb: Int): HsvColor {
    val typed = typedArgb.toHsvColor()
    return when {
        typed.value == 0f -> typed.copy(hue = hue, saturation = saturation)
        typed.saturation == 0f -> typed.copy(hue = hue)
        else -> typed
    }
}

private val HEX_KEYBOARD_OPTIONS = KeyboardOptions(
    capitalization = KeyboardCapitalization.Characters,
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Ascii,
    imeAction = ImeAction.Done,
)

private const val HEX_PREFIX = "#"
private const val HEX_DIGITS = "0123456789ABCDEF"
private const val HEX_RADIX = 16
private const val RGB_DIGITS = 6
private const val ARGB_DIGITS = 8
private const val ALPHA_SHIFT = 24
private const val OPAQUE = 0xFF
private const val OPAQUE_ALPHA = OPAQUE shl ALPHA_SHIFT

/** Material's outlined text field padding, `TextFieldPadding`, which it keeps internal. */
private val HEX_FIELD_PADDING_DP = 16.dp

/** The cursor foundation draws, `DefaultCursorThickness`, which it keeps internal. */
private val CURSOR_WIDTH_DP = 2.dp

@Preview(name = "Hex field", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun HexFieldPreview() = ColorPickerPreview {
    HexField(hsvColor = PREVIEW_HSV_COLOR, onColorChange = {}, colorPickerStrings = PREVIEW_STRINGS)
}

/** Eight digits, the most it shows, which its width is measured for. */
@Preview(name = "Hex field, translucent", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun HexFieldTranslucentPreview() = ColorPickerPreview {
    HexField(
        hsvColor = PREVIEW_HSV_COLOR.copy(alpha = 0.5f),
        onColorChange = {},
        colorPickerStrings = PREVIEW_STRINGS,
    )
}

/** Five digits submitted from the keyboard: refused, and focused for the fix. Focus is requested
 *  once composed, which the interactive preview and the screenshot test both run. */
@Preview(name = "Hex field, refusing five digits", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun HexFieldInvalidPreview() = ColorPickerPreview {
    val focusRequester = remember { FocusRequester() }
    HexField(
        hsvColor = PREVIEW_HSV_COLOR,
        onColorChange = {},
        colorPickerStrings = PREVIEW_STRINGS,
        modifier = Modifier.focusRequester(focusRequester),
        shape = ColorPickerDefaults.shapes().control,
        dimensions = ColorPickerDefaults.dimensions(),
        refusedText = PREVIEW_INVALID_TEXT,
    )
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
}

private const val PREVIEW_INVALID_TEXT = "1FD8F"
