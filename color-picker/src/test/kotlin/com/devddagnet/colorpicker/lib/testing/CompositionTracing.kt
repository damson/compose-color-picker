package com.devddagnet.colorpicker.lib.testing

import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi

/**
 * Each composable body that runs, by the name the compiler gives it inside [packageName]:
 * `PickerSliders`, or `controlsHeight.<anonymous>` for a lambda. A body from another package
 * keeps its full name. Install it with `Composer.setTracer`, and put [Untraced] back after.
 */
@OptIn(InternalComposeTracingApi::class)
class Recording(private val packageName: String, private val composed: MutableList<String>) :
    CompositionTracer {
    override fun isTraceInProgress() = true

    override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) {
        composed += info.substringBefore(" (").removePrefix("$packageName.")
    }

    override fun traceEventEnd() = Unit
}

@OptIn(InternalComposeTracingApi::class)
object Untraced : CompositionTracer {
    override fun isTraceInProgress() = false

    override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) = Unit

    override fun traceEventEnd() = Unit
}
