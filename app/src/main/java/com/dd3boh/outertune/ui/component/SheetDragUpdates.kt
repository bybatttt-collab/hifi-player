package com.dd3boh.outertune.ui.component

import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** A delayed drag write must never interrupt the animation that settles the sheet at an anchor. */
internal class SheetDragUpdates(
    private val scope: CoroutineScope,
    private val read: () -> Dp,
    private val bounds: () -> ClosedRange<Dp>,
    private val write: suspend (Dp) -> Unit,
) {
    private var requested: Dp? = null
    private var pending: Job? = null

    fun dispatch(delta: Dp) {
        val target = ((requested ?: read()) - delta).coerceIn(bounds())
        requested = target
        pending?.cancel()
        // snapTo normally completes here; when it suspends, only the newest target remains live.
        pending = scope.launch(start = CoroutineStart.UNDISPATCHED) { write(target) }
    }

    fun cancelPending() {
        pending?.cancel()
        pending = null
        requested = null
    }
}
