package com.devddagnet.colorpicker.lib.testing

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule

/**
 * The Compose test rule and the capture every Compose golden shares.
 *
 * `@RunWith`, `@GraphicsMode` and `@Config` stay on the subclasses rather than
 * here, so the file a golden is named in says how it was rendered.
 */
abstract class GoldenScreenshots {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    /** Appended to every golden's name, so each concrete class records its own image. */
    protected abstract val suffix: String

    /**
     * Composes [content] and records the root as `<name><suffix>.png` under [SCREENSHOTS].
     *
     * @param roborazziOptions passed to the comparison, for a capture that needs a tolerance.
     * @param clockStoppedAtMillis stops the clock before composing and advances it this far
     *   after, for a screen that animates: left running, it records whichever frame the
     *   machine reached.
     * @param beforeCapture runs once the content is composed, for a press held down.
     */
    protected fun capture(
        name: String,
        roborazziOptions: RoborazziOptions = RoborazziOptions(),
        clockStoppedAtMillis: Long? = null,
        beforeCapture: () -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        if (clockStoppedAtMillis != null) composeContentTestRule.mainClock.autoAdvance = false
        composeContentTestRule.setContent { content() }
        if (clockStoppedAtMillis != null) {
            composeContentTestRule.mainClock.advanceTimeBy(clockStoppedAtMillis)
        }
        beforeCapture()

        composeContentTestRule.onRoot().captureRoboImage(
            "$SCREENSHOTS/$name$suffix.png",
            roborazziOptions,
        )
    }
}

internal const val SCREENSHOTS = "src/test/screenshots"
