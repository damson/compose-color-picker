package com.devddagnet.colorpicker.lib

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the frames of the README's animation: one window per container the picker chooses,
 * each in light and then dark. Skipped unless `-Pcolorpicker.readmeMedia=true` is passed, since
 * it pins nothing and writes outside the goldens; `docs/media/make-adaptive-gif.py` says how to
 * run it and stitches what it writes into `docs/media/adaptive.gif`.
 *
 * At mdpi, so a pixel is a dp and the frames keep the windows' real proportions to each other.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReadmeMediaCapture {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    @Before
    fun onlyWhenAsked() {
        assumeTrue(System.getProperty(READ_ME_MEDIA_PROPERTY).toBoolean())
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-port-mdpi")
    fun `1 a bottom sheet on a phone`() = captureBothModes("1-bottom-sheet")

    @Test
    @Config(qualifiers = "w891dp-h411dp-land-mdpi")
    fun `2 an end sheet on a phone held sideways`() =
        captureBothModes("2-end-sheet", isShowcased = true)

    @Test
    @Config(qualifiers = "w640dp-h800dp-port-mdpi")
    fun `3 a dialog on a small tablet`() = captureBothModes("3-dialog")

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun `4 a side sheet on a tablet held sideways`() =
        captureBothModes("4-side-sheet", isShowcased = true)

    @Test
    @Config(qualifiers = "w673dp-h841dp-port-mdpi")
    fun `5 the page past the fold of an open foldable`() = captureBothModes(
        "5-fold-page",
        isShowcased = true,
        pickerFold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true),
    )

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun `6 a popover for a mouse or a trackpad`() =
        captureBothModes("6-popover", isShowcased = true, hasFinePointer = true)

    /** One composition, its theme flipped between the two captures, so both frames share
     *  every other input. The surface behind the picker stands in for a host's screen. */
    private fun captureBothModes(
        name: String,
        isShowcased: Boolean = false,
        pickerFold: PickerFold? = null,
        hasFinePointer: Boolean = false,
    ) {
        var isDark by mutableStateOf(false)
        composeContentTestRule.setContent {
            val landscape = rememberVectorPainter(PREVIEW_LANDSCAPE)
            MaterialTheme(colorScheme = if (isDark) darkColorScheme() else lightColorScheme()) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                ColorPickerDialog(
                    initialColor = PREVIEW_HSV_COLOR.toArgb(),
                    onColorPick = {},
                    onDismissRequest = {},
                    recentColors = listOf(PREVIEW_RECENT_TEAL, PREVIEW_RECENT_PLUM),
                    colorPickerStrings = PREVIEW_STRINGS,
                    showcasePainter = landscape.takeIf { isShowcased },
                    pickerFold = pickerFold,
                    hasFinePointer = hasFinePointer,
                )
            }
        }
        write("$name-light")
        isDark = true
        composeContentTestRule.waitForIdle()
        write("$name-dark")
    }

    private fun write(frameName: String) {
        val bitmap = composeContentTestRule.onRoot().captureToImage().asAndroidBitmap()
        val file = File(FRAMES_DIRECTORY, "$frameName.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}

private const val READ_ME_MEDIA_PROPERTY = "colorpicker.readmeMedia"

/** Relative to the module, which is the test's working directory. */
private const val FRAMES_DIRECTORY = "build/readme-media"
