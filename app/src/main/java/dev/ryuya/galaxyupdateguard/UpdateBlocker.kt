package dev.ryuya.galaxyupdateguard

/** 直列ワーカー内で変更前に同期保存し、復元を検証できるまで記録を保持する。 */
class UpdateBlocker(
    private val backend: Backend,
    private val store: Store,
    private val requireRoot: () -> Unit,
) {
    /** 保存後の書き換えを防ぐ。旧版が記録した単一の対象も復元できる。 */
    class Journal(original: Map<String, Int>, val requested: Boolean) {
        val original: Map<String, Int> = java.util.Map.copyOf(original)

        init {
            require(this.original.isNotEmpty()) { "復元記録が空です" }
            this.original.forEach { (name, state) -> UpdatePackages.validate(name, state) }
        }

        override fun equals(other: Any?): Boolean =
            other is Journal && original == other.original && requested == other.requested

        override fun hashCode(): Int = 31 * original.hashCode() + requested.hashCode()
    }

    interface Backend {
        fun states(): Map<String, UpdatePackages.State>
        fun set(name: String, state: Int)
    }

    interface Store {
        fun load(): Journal?
        fun save(journal: Journal)
        fun clear()
    }

    fun block(): Map<String, UpdatePackages.State> {
        val current = backend.states()
        check(current.keys == UpdatePackages.required) { "更新サービスが揃っていません" }
        val previous = store.load()
        check(previous == null || previous.original.keys == current.keys) {
            "以前の復元記録と対象が一致しません"
        }
        val original = previous?.original ?: current.mapValues { it.value.raw }
        val journal = Journal(original, requested = true)
        requireRoot()
        store.save(journal)
        try {
            for (name in UpdatePackages.ALL) backend.set(name, 3)
            val actual = backend.states()
            check(UpdatePackages.ALL.all { actual[it]?.raw == 3 }) { "停止を確認できません" }
            return actual
        } catch (failure: Exception) {
            try {
                restoreSaved(journal)
            } catch (rollback: Exception) {
                failure.addSuppressed(rollback)
            }
            throw failure
        }
    }

    fun restore(): Map<String, UpdatePackages.State>? {
        // 管理していない設定を変更せず、記録がなければ権限も要求しない。
        val saved = store.load() ?: return null
        requireRoot()
        return restoreSaved(saved)
    }

    private fun restoreSaved(saved: Journal): Map<String, UpdatePackages.State> {
        store.save(Journal(saved.original, requested = false))
        var failure: Exception? = null
        for ((name, state) in saved.original) {
            try {
                backend.set(name, state)
            } catch (error: Exception) {
                if (failure == null) failure = error else failure.addSuppressed(error)
            }
        }
        val actual = backend.states()
        failure?.let { throw it }
        check(saved.original.all { (name, state) -> actual[name]?.raw == state }) {
            "復元を確認できません"
        }
        store.clear()
        return actual
    }
}
