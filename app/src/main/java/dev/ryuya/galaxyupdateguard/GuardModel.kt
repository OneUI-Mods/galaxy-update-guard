package dev.ryuya.galaxyupdateguard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/** 画面が作り直されても、進行中の操作とその結果を同じコーディネータから取得する。 */
class GuardModel(app: Application) : AndroidViewModel(app) {
    enum class Status { Loading, Available, Unsupported, ReadFailed }

    data class State(
        val status: Status = Status.Loading,
        val targets: Map<String, PackageBackend.Target> = emptyMap(),
        val journal: UpdateBlocker.Journal? = null,
        val journalReadFailed: Boolean = false,
        val busy: Boolean = false,
        val error: Int = 0,
    ) {
        val canBlock: Boolean
            get() = status == Status.Available &&
                (journal == null || journal.original.keys == UpdatePackages.required)

        val canRestore: Boolean
            get() = journal != null || journalReadFailed
    }

    private val coordinator = GuardCoordinator.get(app)

    fun state(): LiveData<State> = coordinator.state

    fun refresh(clearError: Boolean = true) = coordinator.controller.refresh(clearError)

    fun change(block: Boolean) = coordinator.controller.change(block)
}

/** プロセス内で読み書きと検証を直列化し、画面の破棄ではワーカーを終了しない。 */
private class GuardCoordinator private constructor(app: Application) {
    val state = MutableLiveData(GuardModel.State())
    private val backend = PackageBackend(app)
    private val store by lazy { JournalStore(app) }
    private val blocker by lazy { UpdateBlocker(backend, store, RootShell::requireRoot) }
    val controller = GuardStateController(
        worker = BackgroundExecutors.serial("GalaxyUpdateCommands"),
        main = app.mainExecutor,
        loadTargets = backend::targets,
        loadJournal = { store.load() },
        blockAction = { blocker.block() },
        restoreAction = { blocker.restore() },
        currentState = { checkNotNull(state.value) },
        setState = { state.value = it },
    )

    companion object {
        private var instance: GuardCoordinator? = null

        @Synchronized
        fun get(app: Application): GuardCoordinator =
            instance ?: GuardCoordinator(app).also { instance = it }
    }
}
