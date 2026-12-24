package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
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
 * not yet a color, nothing is handed back. Submitting from the keyboard settles it: text that is
 * not a color is refused, the outline turning to the theme's `error` and
 * [ColorPickerStrings.invalidHex] shown under the field and announced; text that is one is replaced
 * by the digits of the color [hsvColor] then holds, which shows where a host kept only part of it.
 * Leaving the field puts the color's own digits back too.
 *
 * Follows [hsvColor] whenever it changes to a color other than the one the text spells, so a color
 * picked elsewhere replaces the digits, while the host handing back the color just typed leaves
 * them as typed. The text and whether it was refused survive a configuration change.
 *
 * Focusable by keyboard, taking the keys a text field edits with. Tab moves focus on, and Escape is
 * left to whatever holds the field, so the sheet still dismisses on it.
 *
 * @param hsvColor the color the digits spell.
 * @param onColorChange the color typed, each time the text becomes a whole color other than
 *   [hsvColor].
 * @param colorPickerStrings [ColorPickerStrings.hexField] announces the field, which shows no label
 *   of its own, and [ColorPickerStrings.invalidHex] is its error.
 * @param shape the outline is drawn in. Material's outlined text field shape by default.
 * @param dimensions the field is at least [ColorPickerDimensions.touchTarget] tall, taller where
 *   the text is, and as wide as eight digits and the `#` stand in the theme's `bodyLarge`.
 */
@Composable
fun HexField(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    colorPickerStrings: ColorPickerStrings,
    modifier: Modifier = Modifier,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    dimensions: ColorPickerDimensions = ColorPickerDefaults.dimensions(),
) = HexFieldWithError(
    hsvColor = hsvColor,
    onColorChange = onColorChange,
    colorPickerStrings = colorPickerStrings,
    modifier = modifier,
    shape = shape,
    dimensions = dimensions,
    refusedText = null,
)

/** [HexField] with its error under it, opening on [refusedText], already refused, where one is
 *  given: the state a preview cannot reach without a keyboard. The error line is no wider than the
 *  field, wrapping under it rather than widening what holds it. */
@Composable
private fun HexFieldWithError(
    hsvColor: HsvColor,
    onColorChange: (HsvColor) -> Unit,
    colorPickerStrings: ColorPickerStrings,
    modifier: Modifier,
    shape: Shape,
    dimensions: ColorPickerDimensions,
    refusedText: String?,
) {
    val currentHsvColor = rememberUpdatedState(hsvColor)
    val color = remember { { currentHsvColor.value } }
    val hexFieldState = rememberHexFieldState(color, key = Unit, refusedText = refusedText)
    Column(modifier.width(IntrinsicSize.Min)) {
        HexField(
            hexFieldState = hexFieldState,
            color = color,
            onColorChange = onColorChange,
            colorPickerStrings = colorPickerStrings,
            modifier = Modifier,
            shape = shape,
            dimensions = dimensions,
        )
        HexFieldError(hexFieldState, colorPickerStrings)
    }
}

/**
 * The field alone, its state held by the caller, reading the color through [color] only in an
 * effect and in its handlers: composed into the sheet, a drag elsewhere recomposes the digits it
 * draws and nothing around them.
 */
@Composable
internal fun HexField(
    hexFieldState: HexFieldState,
    color: () -> HsvColor,
    onColorChange: (HsvColor) -> Unit,
    colorPickerStrings: ColorPickerStrings,
    modifier: Modifier,
    shape: Shape,
    dimensions: ColorPickerDimensions,
) {
    val currentColor by rememberUpdatedState(color)
    val currentOnColorChange by rememberUpdatedState(onColorChange)
    LaunchedEffect(hexFieldState) {
        snapshotFlow { currentColor().toArgb() }
            .collect { hexFieldState.follow(it, currentColor()) }
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val textStyle = hexTextStyle()
    HexTextField(
        hexFieldState = hexFieldState,
        onValueChange = { hexFieldState.type(it, currentColor(), currentOnColorChange) },
        onSubmit = { if (hexFieldState.submit(currentColor())) keyboardController?.hide() },
        onFocusChange = { hexFieldState.focus(it, currentColor()) },
        textStyle = textStyle,
        shape = shape,
        modifier = modifier
            .width(hexFieldWidth(textStyle))
            .heightIn(min = dimensions.touchTarget)
            .semantics {
                contentDescription = colorPickerStrings.hexField
                if (hexFieldState.isInvalid) error(colorPickerStrings.invalidHex)
            },
    )
}

/**
 * [ColorPickerStrings.invalidHex] in the theme's `error`, while the field's text is refused. The
 * region around it stays composed whether or not the line shows, so the line appearing is a change
 * inside a live region, which a screen reader announces while focus stays in the field; the
 * field's own `error` is what it reads on the field after.
 */
@Composable
internal fun HexFieldError(
    hexFieldState: HexFieldState,
    colorPickerStrings: ColorPickerStrings,
    modifier: Modifier = Modifier,
) = Box(modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
    if (hexFieldState.isInvalid) {
        Text(
            text = colorPickerStrings.invalidHex,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = SUPPORTING_TOP_PADDING_DP),
        )
    }
}

/** The theme's `bodyLarge`, Material's text field input, in tabular digits. */
@Composable
private fun hexTextStyle() = MaterialTheme.typography.bodyLarge.copy(
    color = MaterialTheme.colorScheme.onSurface,
    // Every digit as wide as every other, so the text holds still while a drag rewrites it.
    fontFeatureSettings = "tnum",
)

/** A single line of hex in Material's outlined text field, without its label or its 56dp. */
@Composable
private fun HexTextField(
    hexFieldState: HexFieldState,
    onValueChange: (TextFieldValue) -> Unit,
    onSubmit: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    textStyle: TextStyle,
    shape: Shape,
    modifier: Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val textFieldColors = OutlinedTextFieldDefaults.colors()
    val isInvalid = hexFieldState.isInvalid
    BasicTextField(
        value = hexFieldState.textFieldValue,
        onValueChange = onValueChange,
        modifier = modifier.onFocusChanged { onFocusChange(it.isFocused) },
        textStyle = textStyle,
        keyboardOptions = HEX_KEYBOARD_OPTIONS,
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        singleLine = true,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(
            textFieldColors.run { if (isInvalid) errorCursorColor else cursorColor },
        ),
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = hexFieldState.textFieldValue.text,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            isError = isInvalid,
            colors = textFieldColors,
            contentPadding = PaddingValues(horizontal = HEX_FIELD_PADDING_DP),
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = isInvalid,
                    interactionSource = interactionSource,
                    colors = textFieldColors,
                    shape = shape,
                )
            },
        )
    }
}

/**
 * A [HexFieldState] that survives a configuration change, opening on the digits of the color
 * [color] holds, read once and unobserved so that the caller is not recomposed by the color, or on
 * [refusedText], already refused. A new [key] starts it again.
 */
@Composable
internal fun rememberHexFieldState(
    color: () -> HsvColor,
    key: Any?,
    refusedText: String? = null,
): HexFieldState = rememberSaveable(key, saver = HexFieldStateSaver) {
    newHexFieldState(Snapshot.withoutReadObservation { color() }, refusedText)
}

/** A state opening on [hsvColor]'s digits, or on [refusedText], already refused. */
internal fun newHexFieldState(hsvColor: HsvColor, refusedText: String? = null): HexFieldState {
    val text = refusedText ?: hsvColor.toHex()
    return HexFieldState(TextFieldValue(text, TextRange(text.length)), refusedText != null)
}

/** What the field holds, whether that was refused, and whether the field has focus; and what
 *  typing, submitting, focus and a new color do to them. */
internal class HexFieldState(textFieldValue: TextFieldValue, isInvalid: Boolean) {

    /** With the cursor after the last digit wherever the text is set rather than typed. */
    var textFieldValue by mutableStateOf(textFieldValue)
        private set
    var isInvalid by mutableStateOf(isInvalid)
        private set
    var isFocused by mutableStateOf(false)
        private set

    /** The color last followed; none yet where the state is new or restored, so the first color it
     *  is told of keeps the text as it is. */
    private var followedArgb: Int? = null

    /** A cursor or a selection moved changes neither the color nor whether the text was refused. */
    fun type(typed: TextFieldValue, hsvColor: HsvColor, onColorChange: (HsvColor) -> Unit) {
        val isTextChanged = typed.text != textFieldValue.text
        textFieldValue = typed
        if (!isTextChanged) return
        isInvalid = false
        val typedArgb = parseHexArgb(typed.text) ?: return
        if (typedArgb != hsvColor.toArgb()) onColorChange(hsvColor.withTyped(typedArgb))
    }

    /**
     * Text that is a color is replaced by [hsvColor]'s digits, which differ where the host kept
     * only part of it; text that is not is refused.
     *
     * @return whether the text was a color.
     */
    fun submit(hsvColor: HsvColor): Boolean {
        isInvalid = parseHexArgb(textFieldValue.text) == null
        if (!isInvalid) show(hsvColor)
        return !isInvalid
    }

    /** Leaving the field shows the color's own digits, whatever was left typed in it. */
    fun focus(isFocused: Boolean, hsvColor: HsvColor) {
        if (this.isFocused && !isFocused) show(hsvColor)
        this.isFocused = isFocused
    }

    /** A new color replaces the text unless the text already spells it. */
    fun follow(argb: Int, hsvColor: HsvColor) {
        val previousArgb = followedArgb
        followedArgb = argb
        val isNewColor = previousArgb != null && argb != previousArgb
        if (isNewColor && parseHexArgb(textFieldValue.text) != argb) show(hsvColor)
    }

    private fun show(hsvColor: HsvColor) {
        val digits = hsvColor.toHex()
        textFieldValue = TextFieldValue(digits, TextRange(digits.length))
        isInvalid = false
    }
}

/** Keeps the text, the cursor and whether the text was refused. Focus is not kept: a restored
 *  window gives it back by its own rules. */
private val HexFieldStateSaver: Saver<HexFieldState, Any> = listSaver(
    save = {
        val value = it.textFieldValue
        listOf(value.text, value.selection.start, value.selection.end, it.isInvalid)
    },
    restore = { saved ->
        HexFieldState(
            TextFieldValue(saved[0] as String, TextRange(saved[1] as Int, saved[2] as Int)),
            isInvalid = saved[SAVED_IS_INVALID] as Boolean,
        )
    },
)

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
 * leading `#`, in either case, and spaces or tabs around it ignored.
 *
 * @return the color, or null for text that is not one of those.
 */
internal fun parseHexArgb(text: String): Int? {
    val digits = text.trim { it == ' ' || it == '\t' }.removePrefix(HEX_PREFIX)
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
private const val SAVED_IS_INVALID = 3

/** Material's outlined text field padding, `TextFieldPadding`, which it keeps internal. */
private val HEX_FIELD_PADDING_DP = 16.dp

/** Material's gap above a text field's supporting text, `SupportingTopPadding`, kept internal. */
private val SUPPORTING_TOP_PADDING_DP = 4.dp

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

/** Five digits submitted from the keyboard: refused, its error under it, and focused for the fix.
 *  Focus is requested once composed, which the interactive preview and the screenshot test both
 *  run. */
@Preview(name = "Hex field, refusing five digits", group = PICKER_PREVIEW_GROUP)
@Composable
internal fun HexFieldInvalidPreview() = ColorPickerPreview {
    val focusRequester = remember { FocusRequester() }
    HexFieldWithError(
        hsvColor = PREVIEW_HSV_COLOR,
        onColorChange = {},
        colorPickerStrings = PREVIEW_STRINGS,
        modifier = Modifier.focusRequester(focusRequester),
        shape = OutlinedTextFieldDefaults.shape,
        dimensions = ColorPickerDefaults.dimensions(),
        refusedText = PREVIEW_INVALID_TEXT,
    )
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
}

private const val PREVIEW_INVALID_TEXT = "1FD8F"
