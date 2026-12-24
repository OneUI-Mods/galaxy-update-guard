package dev.ryuya.galaxyupdateguard

import java.util.concurrent.AbstractExecutorService
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Test

class GuardStateControllerTest {
    private val worker = ManualWorker()
    private val name = UpdatePackages.ALL.first()
    private val targets =
        mutableMapOf<String?, PackageBackend.Target>(
            name to PackageBackend.Target(name, name, "1", 0)
        )
    private var journal: UpdateBlocker.Journal? =
        UpdateBlocker.Journal(mapOf(name to 0), requested = true)
    private var current = GuardModel.State(targets, journal, busy = false, error = 0)
    private var pending: GuardModel.State? = null
    private var rootFailure: Exception? = null
    private var restoreFailure: Exception? = null
    private var readFails = false
    private var blockCalls = 0
    private var restoreCalls = 0
    private val controller =
        GuardStateController(
            worker = worker,
            loadTargets = { targets },
            loadJournal = {
                if (readFails) throw IllegalStateException()
                journal
            },
            requireRoot = { rootFailure?.let { throw it } },
            blockAction = { blockCalls++ },
            restoreAction = {
                restoreCalls++
                restoreFailure?.let { throw it }
            },
            currentState = { current },
            setState = { current = it },
            postState = { pending = it },
        )

    private fun runAndDeliver(): GuardModel.State {
        worker.runNext()
        current = checkNotNull(pending)
        pending = null
        return current
    }

    @Test
    fun queuedRefreshKeepsDenialBeforeDelivery() {
        rootFailure = RootShell.Denied()
        controller.change(true)
        controller.refresh(clearError = false)

        // 拒否の通知を保留し、画面には操作開始時の状態が残ったまま次の処理へ進む。
        worker.runNext()
        assertEquals(R.string.root_denied, checkNotNull(pending).error)
        assertEquals(0, current.error)
        assertEquals(0, blockCalls)

        journal = null
        val refreshed = runAndDeliver()
        assertEquals(R.string.root_denied, refreshed.error)
        assertNull(refreshed.journal)
        assertFalse(refreshed.busy)
    }

    @Test
    fun automaticRefreshKeepsDeliveredDenial() {
        rootFailure = RootShell.Denied()
        controller.change(true)
        assertRetainedAfterRefresh(R.string.root_denied)
    }

    @Test
    fun automaticRefreshKeepsTimeout() {
        rootFailure = RootShell.TimedOut()
        controller.change(false)
        assertRetainedAfterRefresh(R.string.root_timeout)
    }

    @Test
    fun automaticRefreshKeepsOperationError() {
        restoreFailure = Exception()
        controller.change(false)
        assertRetainedAfterRefresh(R.string.operation_error)
    }

    private fun assertRetainedAfterRefresh(error: Int) {
        assertEquals(error, runAndDeliver().error)
        controller.refresh(clearError = false)
        assertEquals(error, runAndDeliver().error)
    }

    @Test
    fun explicitAndDefaultRefreshClearOperationErrors() {
        rootFailure = RootShell.Denied()
        controller.change(true)
        assertEquals(R.string.root_denied, runAndDeliver().error)
        controller.refresh(clearError = true)
        assertEquals(0, runAndDeliver().error)

        controller.change(true)
        assertEquals(R.string.root_denied, runAndDeliver().error)
        controller.refresh()
        assertEquals(0, runAndDeliver().error)
    }

    @Test
    fun newChangeClearsErrorImmediatelyAndFinishesIdle() {
        rootFailure = RootShell.Denied()
        controller.change(true)
        val denied = runAndDeliver()
        assertEquals(R.string.root_denied, denied.error)

        rootFailure = null
        controller.change(false)
        assertEquals(denied.copy(busy = true, error = 0), current)
        assertEquals(0, restoreCalls)

        assertEquals(denied.copy(busy = false, error = 0), runAndDeliver())
        assertEquals(1, restoreCalls)
    }

    @Test
    fun automaticRefreshClearsReadErrorAfterRecovery() {
        val original = current
        rootFailure = RootShell.Denied()
        controller.change(true)
        assertEquals(R.string.root_denied, runAndDeliver().error)

        readFails = true
        controller.refresh(clearError = false)
        val failed = runAndDeliver()
        assertEquals(R.string.state_failed, failed.error)
        assertTrue(failed.targets.isEmpty())
        assertNull(failed.journal)

        readFails = false
        controller.refresh(clearError = false)
        assertEquals(original, runAndDeliver())
    }

    @Test
    fun duplicateChangeWhileBusyIsIgnored() {
        controller.change(true)
        val busy = current
        assertTrue(busy.busy)
        controller.change(false)
        assertSame(busy, current)

        assertFalse(runAndDeliver().busy)
        assertTrue(worker.tasks.isEmpty())
        assertEquals(1, blockCalls)
        assertEquals(0, restoreCalls)
    }

    @Test
    fun closeShutsDownWorker() {
        controller.close()
        assertTrue(worker.isShutdown())
    }

    /** 処理の実行順と画面への通知タイミングを別々に制御する。 */
    private class ManualWorker : AbstractExecutorService() {
        val tasks = ArrayDeque<Runnable>()
        private var closed = false

        override fun execute(command: Runnable) {
            check(!closed)
            tasks.addLast(command)
        }

        fun runNext() = tasks.removeFirst().run()

        override fun shutdown() {
            closed = true
        }

        override fun shutdownNow(): MutableList<Runnable> {
            shutdown()
            return tasks.toMutableList().also { tasks.clear() }
        }

        override fun isShutdown() = closed

        override fun isTerminated() = closed && tasks.isEmpty()

        override fun awaitTermination(timeout: Long, unit: TimeUnit) = isTerminated()
    }
}
