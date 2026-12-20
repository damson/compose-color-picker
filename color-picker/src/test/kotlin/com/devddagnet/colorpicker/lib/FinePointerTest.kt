package com.devddagnet.colorpicker.lib

import android.view.InputDevice
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class FinePointerTest {

    @Test
    fun `Should count a mouse and a trackpad as a fine pointer`() {
        assertThat(isFinePointerSource(InputDevice.SOURCE_MOUSE)).isTrue()
        assertThat(isFinePointerSource(InputDevice.SOURCE_TOUCHPAD)).isTrue()
        assertThat(
            isFinePointerSource(InputDevice.SOURCE_MOUSE or InputDevice.SOURCE_KEYBOARD),
        ).isTrue()
        assertThat(
            isFinePointerSource(InputDevice.SOURCE_STYLUS or InputDevice.SOURCE_MOUSE),
        ).isTrue()
    }

    @Test
    fun `Should not count a stylus Nor the touchscreen that takes it`() {
        assertThat(isFinePointerSource(InputDevice.SOURCE_STYLUS)).isFalse()
        assertThat(
            isFinePointerSource(InputDevice.SOURCE_TOUCHSCREEN or InputDevice.SOURCE_STYLUS),
        ).isFalse()
        assertThat(isFinePointerSource(InputDevice.SOURCE_TOUCHSCREEN)).isFalse()
        assertThat(isFinePointerSource(InputDevice.SOURCE_KEYBOARD)).isFalse()
        assertThat(
            isFinePointerSource(InputDevice.SOURCE_MOUSE_RELATIVE),
        ).describedAs("relative motion alone").isFalse()
    }
}
