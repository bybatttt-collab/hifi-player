package com.dd3boh.outertune.ui.component

import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.coroutines.CoroutineContext

class SheetDragUpdatesTest {
    private class QueuedDispatcher : CoroutineDispatcher() {
        private val tasks = ArrayDeque<Runnable>()
        override fun dispatch(context: CoroutineContext, block: Runnable) { tasks.addLast(block) }
        fun drain() { while (tasks.isNotEmpty()) tasks.removeFirst().run() }
    }

    @Test fun delayedDragCannotInterruptTheCollapsedPosition() {
        val dispatcher = QueuedDispatcher()
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        var position = 120.dp
        try {
            val updates = SheetDragUpdates(scope, { position }, { 0.dp..800.dp }) {
                yield() // models a snap waiting for the preceding animation's cancellation
                position = it
            }
            updates.dispatch(8.dp)
            updates.cancelPending() // the release now owns the sheet and returns it to its anchor
            position = 120.dp
            dispatcher.drain()
            assertEquals(120.dp, position)
        } finally { scope.cancel() }
    }

    @Test fun rapidDeltasAccumulateEvenWhileAWritingCoroutineIsSuspended() {
        val dispatcher = QueuedDispatcher()
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        var position = 120.dp
        try {
            val updates = SheetDragUpdates(scope, { position }, { 0.dp..800.dp }) {
                yield()
                position = it
            }
            updates.dispatch(30.dp)
            updates.dispatch(20.dp)
            dispatcher.drain()
            assertEquals(70.dp, position)
        } finally { scope.cancel() }
    }

    @Test fun reversingAtTheLimitDoesNotKeepAnInvisibleOvershoot() {
        val dispatcher = QueuedDispatcher()
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        var position = 10.dp
        try {
            val updates = SheetDragUpdates(scope, { position }, { 0.dp..800.dp }) { position = it }
            updates.dispatch(100.dp)
            assertEquals(0.dp, position)
            updates.dispatch((-5).dp)
            assertEquals(5.dp, position)
        } finally { scope.cancel() }
    }
}
