package dev.ryuya.galaxyupdateguard

/** Samsung の OS 更新用に限定し、ストアや Google Play システム更新は対象に含めない。 */
object UpdatePackages {
    val ALL: List<String> = java.util.List.of("com.wssyncmldm", "com.sec.android.soagent")
    val required: Set<String> = java.util.Set.copyOf(ALL)

    enum class Status { Enabled, Disabled, DisabledUntilUsed }

    /** 復元には設定値をそのまま使い、既定設定の表示には実際の有効状態を使う。 */
    data class State(val raw: Int, val enabled: Boolean) {
        val status: Status
            get() = when (raw) {
                0 -> if (enabled) Status.Enabled else Status.Disabled
                1 -> Status.Enabled
                2, 3 -> Status.Disabled
                4 -> Status.DisabledUntilUsed
                else -> error("更新サービスの設定値が不正です")
            }
    }

    fun validate(name: String, state: Int) {
        require(name in ALL && state in 0..4) { "対象外のパッケージまたは設定値です" }
    }

    fun command(name: String, state: Int): String {
        validate(name, state)
        val operation =
            when (state) {
                0 -> "default-state"
                1 -> "enable"
                2 -> "disable"
                3 -> "disable-user"
                4 -> "disable-until-used"
                else -> throw IllegalArgumentException()
            }
        return "exec /system/bin/pm $operation --user 0 $name"
    }
}
