package dev.ryuya.galaxyupdateguard

import java.util.concurrent.Executor
import org.junit.Assert.*
import org.junit.Test

class GuardStateControllerTest {
    private val worker = ManualQueue()
    private val main = ManualQueue()
    private val original = UpdatePackages.ALL.associateWith { 0 }
    private val targets = UpdatePackages.ALL.associateWith { name ->
        PackageBackend.Target(name, "1", UpdatePackages.State(0, enabled = true))
    }
    private var installed = targets
    private var journal: UpdateBlocker.Journal? = UpdateBlocker.Journal(original, requested = true)
    private var current = GuardModel.State(GuardModel.Status.Available, targets, journal)
    private var rootFailure: Exception? = null
    private var restoreFailure: Exception? = null
    private var journalFails = false
    private var targetsFail = false
    private var targetReads = 0
    private var blockCalls = 0
    private var restoreCalls = 0
    private val controller = GuardStateController(
        worker = worker,
        main = main,
        loadTargets = {
            targetReads++
            if (targetsFail) throw IllegalStateException()
            installed
        },
        loadJournal = {
            if (journalFails) throw IllegalStateException()
            journal
        },
        blockAction = {
            rootFailure?.let { throw it }
            blockCalls++
            journal = UpdateBlocker.Journal(original, requested = true)
            installed.mapValues { UpdatePackages.State(3, enabled = false) }
        },
        restoreAction = {
            rootFailure?.let { throw it }
            restoreCalls++
            restoreFailure?.let { throw it }
            journal = null
            installed.mapValues { it.value.state }
        },
        currentState = { current },
        setState = { current = it },
    )

    private fun runAndDeliver(): GuardModel.State {
        worker.runNext()
        main.runNext()
        return current
    }

    @Test
    fun staleRefreshCannotOverwriteBusyStateOrAdmitAnotherOperation() {
        controller.refresh()
        worker.runNext()
        controller.change(true)
        val busy = current
        assertTrue(busy.busy)
        main.runNext()
        assertSame(busy, current)
        controller.change(false)
        assertFalse(runAndDeliver().busy)
        assertTrue(worker.tasks.isEmpty())
        assertEquals(1, blockCalls)
        assertEquals(0, restoreCalls)
    }

    @Test
    fun queuedRefreshKeepsDenialBeforeDelivery() {
        rootFailure = RootShell.Denied()
        controller.change(true)
        controller.refresh(clearError = false)
        worker.runNext()
        assertEquals(0, current.error)
        assertEquals(0, blockCalls)
        main.runNext()
        assertTrue(current.busy)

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
    fun operationTimeoutAndFailedStatusReadAreBothVisible() {
        rootFailure = RootShell.TimedOut()
        targetsFail = true
        controller.change(false)
        val state = runAndDeliver()
        assertEquals(R.string.root_timeout, state.error)
        assertEquals(GuardModel.Status.ReadFailed, state.status)
        assertTrue(state.canRestore)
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
        assertEquals(denied.copy(busy = false, error = 0, journal = null), runAndDeliver())
        assertEquals(1, restoreCalls)
    }

    @Test
    fun automaticRefreshClearsReadErrorAfterRecovery() {
        val initial = current
        rootFailure = RootShell.Denied()
        controller.change(true)
        assertEquals(R.string.root_denied, runAndDeliver().error)

        journalFails = true
        controller.refresh(clearError = false)
        val failed = runAndDeliver()
        assertEquals(R.string.state_failed, failed.error)
        assertEquals(GuardModel.Status.ReadFailed, failed.status)
        assertEquals(targets, failed.targets)
        assertEquals(initial.journal, failed.journal)
        assertTrue(failed.canRestore)
        assertFalse(failed.canBlock)

        journalFails = false
        controller.refresh(clearError = false)
        assertEquals(initial, runAndDeliver())
    }

    @Test
    fun failedInitialJournalReadAllowsRetryButNeverStartsBlock() {
        current = GuardModel.State()
        assertEquals(GuardModel.Status.Loading, current.status)
        journalFails = true
        controller.refresh()
        val failed = runAndDeliver()
        assertEquals(GuardModel.Status.ReadFailed, failed.status)
        assertNull(failed.journal)
        assertTrue(failed.canRestore)
        controller.change(true)
        assertTrue(worker.tasks.isEmpty())
        journalFails = false
        controller.change(false)
        assertFalse(runAndDeliver().canRestore)
        assertEquals(1, restoreCalls)
    }

    @Test
    fun unavailablePackagesAreDifferentFromReadFailureAndKeepRestore() {
        targetsFail = true
        controller.refresh()
        val failed = runAndDeliver()
        assertEquals(GuardModel.Status.ReadFailed, failed.status)
        assertEquals(journal, failed.journal)
        assertTrue(failed.canRestore)
        assertFalse(failed.canBlock)

        targetsFail = false
        installed = targets - UpdatePackages.ALL.first()
        controller.refresh(clearError = false)
        val missing = runAndDeliver()
        assertEquals(GuardModel.Status.Unsupported, missing.status)
        assertEquals(0, missing.error)
        assertTrue(missing.canRestore)
        assertFalse(missing.canBlock)
        controller.change(true)
        assertTrue(worker.tasks.isEmpty())
    }

    @Test
    fun incompleteRecordOnlyAllowsRestore() {
        journal = UpdateBlocker.Journal(mapOf(UpdatePackages.ALL.first() to 1), requested = false)
        controller.refresh()
        val state = runAndDeliver()
        assertFalse(state.canBlock)
        assertTrue(state.canRestore)
        controller.change(true)
        controller.change(false)
        assertFalse(runAndDeliver().canRestore)
        assertEquals(0, blockCalls)
        assertEquals(1, restoreCalls)
    }

    @Test
    fun duplicateChangeWhileBusyIsIgnoredUntilDelivery() {
        controller.change(true)
        val busy = current
        assertTrue(busy.busy)
        controller.change(false)
        worker.runNext()
        controller.change(false)
        assertSame(busy, current)
        main.runNext()
        assertFalse(current.busy)
        assertTrue(worker.tasks.isEmpty())
        assertEquals(1, blockCalls)
        assertEquals(0, restoreCalls)
    }

    @Test
    fun verifiedStatesRefreshRowsWithoutReadingLabelsAgain() {
        controller.change(true)
        val blocked = runAndDeliver()
        assertTrue(blocked.targets.values.all { it.state.raw == 3 })
        controller.change(false)
        val restored = runAndDeliver()
        assertEquals(targets, restored.targets)
        assertEquals(0, targetReads)
    }

    /** 処理の実行順と画面への通知タイミングを別々に制御する。 */
    private class ManualQueue : Executor {
        val tasks = ArrayDeque<Runnable>()

        override fun execute(command: Runnable) {
            tasks.addLast(command)
        }

        fun runNext() = tasks.removeFirst().run()
    }
}
