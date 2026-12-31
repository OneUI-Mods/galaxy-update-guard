package dev.ryuya.galaxyupdateguard

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.PackageManager.NameNotFoundException
import android.os.Build
import android.os.Process

class PackageBackend(context: Context) : UpdateBlocker.Backend {
    data class Target(val label: String, val version: String?, val state: UpdatePackages.State)

    private val packages = context.packageManager

    private fun stateOf(name: String, app: ApplicationInfo): UpdatePackages.State {
        val raw = packages.getApplicationEnabledSetting(name)
        UpdatePackages.validate(name, raw)
        return UpdatePackages.State(raw, app.enabled)
    }

    /** 表示用のラベルとバージョンは画面の再読込時だけ取得する。 */
    fun targets(): Map<String, Target> {
        if (!supportedDevice()) return emptyMap()
        val result = linkedMapOf<String, Target>()
        for (name in UpdatePackages.ALL) {
            try {
                val info = packages.getPackageInfo(name, PackageManager.MATCH_DISABLED_COMPONENTS)
                val app = info.applicationInfo ?: continue
                if (!app.isSystemUpdater()) continue
                result[name] = Target(
                    packages.getApplicationLabel(app).toString(),
                    info.versionName,
                    stateOf(name, app),
                )
            } catch (_: NameNotFoundException) {
                // 機種によっては片方しか存在しない。別パッケージでは代用しない。
            }
        }
        return result
    }

    private fun ApplicationInfo.isSystemUpdater() = flags and ApplicationInfo.FLAG_SYSTEM != 0

    private fun updater(name: String): ApplicationInfo? =
        try {
            packages.getApplicationInfo(name, PackageManager.MATCH_DISABLED_COMPONENTS)
                .takeIf { it.isSystemUpdater() }
        } catch (_: NameNotFoundException) {
            null
        }

    override fun states(): Map<String, UpdatePackages.State> {
        if (!supportedDevice()) return emptyMap()
        val result = linkedMapOf<String, UpdatePackages.State>()
        for (name in UpdatePackages.ALL) {
            val app = updater(name) ?: continue
            result[name] = stateOf(name, app)
        }
        return result
    }

    override fun set(name: String, state: Int) {
        UpdatePackages.validate(name, state)
        // 操作直前にも変更する対象だけを再確認する。
        check(supportedDevice() && updater(name) != null) { "更新サービスが変更されました" }
        RootShell.setEnabled(name, state)
    }

    companion object {
        fun supportedDevice(): Boolean =
            supportedDevice(Build.MANUFACTURER, Build.VERSION.SDK_INT, Process.myUid())

        internal fun supportedDevice(manufacturer: String, sdk: Int, uid: Int): Boolean =
            manufacturer.equals("samsung", ignoreCase = true) && sdk >= 36 && uid / 100_000 == 0
    }
}
