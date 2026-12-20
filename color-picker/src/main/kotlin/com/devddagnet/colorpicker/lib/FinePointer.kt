package com.devddagnet.colorpicker.lib

import android.hardware.input.InputManager
import android.os.Handler
import android.os.Looper
import android.view.InputDevice
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * Whether a mouse or a trackpad is there to point with, kept current as one is plugged in
 * or taken away. Read from the input devices rather than Compose's `mediaQuery`, whose fine
 * pointer counts a stylus too: a pen tablet held with a finger would get a fine pointer's
 * small targets. It reads presence, not use: a game controller's touchpad or a receiver
 * that always lists a mouse counts as well, which only a touch on the controls could tell.
 */
@Composable
internal fun isPointerFine(): Boolean {
    // The IDE's preview has no input devices to list.
    if (LocalInspectionMode.current) return false
    val inputManager =
        LocalContext.current.getSystemService(InputManager::class.java) ?: return false
    var isFine by remember(inputManager) { mutableStateOf(inputManager.hasFinePointer()) }
    DisposableEffect(inputManager) {
        val listener = object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) = update()
            override fun onInputDeviceRemoved(deviceId: Int) = update()
            override fun onInputDeviceChanged(deviceId: Int) = update()
            private fun update() {
                isFine = inputManager.hasFinePointer()
            }
        }
        inputManager.registerInputDeviceListener(listener, Handler(Looper.getMainLooper()))
        // A device plugged in between the first read and the registration sends no event.
        isFine = inputManager.hasFinePointer()
        onDispose { inputManager.unregisterInputDeviceListener(listener) }
    }
    return isFine
}

private fun InputManager.hasFinePointer(): Boolean =
    inputDeviceIds.any { id -> getInputDevice(id)?.sources?.let(::isFinePointerSource) == true }

/** Whether an input device reporting [sources] is a mouse or a trackpad. A stylus is not,
 *  nor is a touchscreen that takes one: its sources share the pointer class bit with a
 *  mouse's, so each source is matched whole. */
internal fun isFinePointerSource(sources: Int): Boolean =
    (sources and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE ||
        (sources and InputDevice.SOURCE_TOUCHPAD) == InputDevice.SOURCE_TOUCHPAD
