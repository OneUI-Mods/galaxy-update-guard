package dev.ryuya.galaxyupdateguard

import java.util.concurrent.ExecutorService
import kotlin.concurrent.Volatile

internal class GuardStateController(
    private val worker: ExecutorService,
    private val loadTargets: () -> MutableMap<String?, PackageBackend.Target>,
    private val loadJournal: () -> UpdateBlocker.Journal?,
    private val requireRoot: () -> Unit,
    private val blockAction: () -> Unit,
    private val restoreAction: () -> Unit,
    private val currentState: () -> GuardModel.State?,
    private val setState: (GuardModel.State) -> Unit,
    private val postState: (GuardModel.State) -> Unit,
) {
    @Volatile private var busy = false

    // 画面への通知が遅れても直前の結果を引き継げるよう、直列ワーカー内だけで読み書きする。
    private var lastError: Int = 0

    fun refresh(clearError: Boolean = true) {
        worker.execute {
            // 自動更新では、再読み込みで解消できるエラーだけを消す。
            val nextError = if (clearError || lastError == R.string.state_failed) 0 else lastError
            publish(nextError)
        }
    }

    fun change(block: Boolean) {
        if (busy) return
        busy = true
        currentState()?.let { setState(it.copy(busy = true, error = 0)) }
        worker.execute {
            lastError = 0
            var error = 0
            try {
                requireRoot()
                if (block) blockAction() else restoreAction()
            } catch (_: RootShell.Denied) {
                error = R.string.root_denied
            } catch (_: RootShell.TimedOut) {
                error = R.string.root_timeout
            } catch (_: Exception) {
                error = R.string.operation_error
            } finally {
                busy = false
                publish(error)
            }
        }
    }

    private fun publish(error: Int) {
        val next =
            try {
                GuardModel.State(loadTargets(), loadJournal(), busy, error)
            } catch (_: Exception) {
                GuardModel.State(mutableMapOf(), null, busy, R.string.state_failed)
            }
        lastError = next.error
        postState(next)
    }

    fun close() {
        worker.shutdown()
    }
}
