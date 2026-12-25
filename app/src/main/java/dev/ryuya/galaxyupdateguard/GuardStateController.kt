package dev.ryuya.galaxyupdateguard

import androidx.annotation.MainThread
import java.util.concurrent.Executor

internal class GuardStateController(
    private val worker: Executor,
    private val main: Executor,
    private val loadTargets: () -> Map<String, PackageBackend.Target>,
    private val loadJournal: () -> UpdateBlocker.Journal?,
    private val blockAction: () -> Map<String, UpdatePackages.State>,
    private val restoreAction: () -> Map<String, UpdatePackages.State>?,
    private val currentState: () -> GuardModel.State,
    private val setState: (GuardModel.State) -> Unit,
) {
    // 世代と画面の状態はメインスレッドだけで更新する。
    private var generation = 0L

    // 通知を待たずに次の読込に引き継ぐため、以下は直列ワーカーだけで扱う。
    private var lastError = 0
    private var lastJournal: UpdateBlocker.Journal? = null

    @MainThread
    fun refresh(clearError: Boolean = true) {
        val ticket = ++generation
        worker.execute {
            publish(ticket, clearError = clearError, readTargets = loadTargets)
        }
    }

    @MainThread
    fun change(block: Boolean) {
        val current = currentState()
        val allowed = if (block) current.canBlock else current.canRestore
        if (current.busy || !allowed) return
        val ticket = ++generation
        setState(current.copy(busy = true, error = 0))
        worker.execute {
            var verified: Map<String, UpdatePackages.State>? = null
            val error = try {
                verified = if (block) blockAction() else restoreAction()
                0
            } catch (_: RootShell.Denied) {
                R.string.root_denied
            } catch (_: RootShell.TimedOut) {
                R.string.root_timeout
            } catch (_: Exception) {
                R.string.operation_error
            }
            publish(ticket, operationError = error) {
                // 対象が同じなら画面の表示名と検証済みの状態を組み合わせる。
                val states = verified
                if (states == null || states.keys != current.targets.keys) loadTargets()
                else current.targets.mapValues { (name, target) ->
                    target.copy(state = states.getValue(name))
                }
            }
        }
    }

    private fun publish(
        ticket: Long,
        operationError: Int = 0,
        clearError: Boolean = true,
        readTargets: () -> Map<String, PackageBackend.Target>,
    ) {
        val targets = try {
            readTargets()
        } catch (_: Exception) {
            null
        }
        // 片方の読み込みが失敗しても、復元の手掛かりを失わない。
        val journalReadFailed = try {
            lastJournal = loadJournal()
            false
        } catch (_: Exception) {
            true
        }
        val status = when {
            targets == null || journalReadFailed -> GuardModel.Status.ReadFailed
            targets.keys == UpdatePackages.required -> GuardModel.Status.Available
            else -> GuardModel.Status.Unsupported
        }
        lastError = when {
            operationError != 0 -> operationError
            status == GuardModel.Status.ReadFailed -> R.string.state_failed
            clearError || lastError == R.string.state_failed -> 0
            else -> lastError
        }
        val next = GuardModel.State(
            status, targets.orEmpty(), lastJournal, journalReadFailed, error = lastError,
        )
        main.execute {
            // 通知の配送時点で再確認し、新しい操作の開始表示を上書きしない。
            if (ticket == generation) setState(next)
        }
    }
}
