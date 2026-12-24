package dev.ryuya.galaxyupdateguard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmRecord

/** 構成変更をまたいで状態を保持し、画面からの操作時だけルート権限を要求する。 */
class GuardModel(app: Application) : AndroidViewModel(app) {
    @JvmRecord
    data class State(
        val targets: MutableMap<String?, PackageBackend.Target>,
        val journal: UpdateBlocker.Journal?,
        val busy: Boolean,
        val error: Int,
    ) {
        override fun toString(): String =
            "State[targets=$targets, journal=$journal, busy=$busy, error=$error]"
    }

    private val state = MutableLiveData<State>()
    private val controller: GuardStateController

    init {
        val backend = PackageBackend(app)
        val store = JournalStore(app)
        val blocker = UpdateBlocker(backend, store)
        controller =
            GuardStateController(
                worker = BackgroundExecutors.serial("GalaxyUpdateCommands"),
                loadTargets = backend::targets,
                loadJournal = store::load,
                requireRoot = RootShell::requireRoot,
                blockAction = blocker::block,
                restoreAction = blocker::restore,
                currentState = { state.value },
                setState = { state.value = it },
                postState = state::postValue,
            )
        refresh(clearError = true)
    }

    fun state(): LiveData<State> = state

    @JvmOverloads
    fun refresh(clearError: Boolean = true) {
        controller.refresh(clearError)
    }

    fun change(block: Boolean) {
        controller.change(block)
    }

    override fun onCleared() {
        controller.close()
    }
}
