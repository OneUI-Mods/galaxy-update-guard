package dev.ryuya.galaxyupdateguard

import org.junit.Assert.*
import org.junit.Test

class UpdatePackagesTest {
    @Test
    fun disabledUntilUsedIsNeverDisplayedAsEnabled() {
        for (enabled in listOf(false, true)) {
            val state = UpdatePackages.State(4, enabled)
            assertEquals(UpdatePackages.Status.DisabledUntilUsed, state.status)
            assertEquals(R.string.service_disabled_until_used, state.statusLabel())
            assertEquals(4, state.raw)
        }
    }

    @Test
    fun defaultUsesEffectiveEnabledFlagWithoutChangingOriginalSetting() {
        val enabled = UpdatePackages.State(0, enabled = true)
        val disabled = UpdatePackages.State(0, enabled = false)
        assertEquals(UpdatePackages.Status.Enabled, enabled.status)
        assertEquals(UpdatePackages.Status.Disabled, disabled.status)
        assertEquals(R.string.service_default_enabled, enabled.statusLabel())
        assertEquals(R.string.service_default_disabled, disabled.statusLabel())
        assertEquals(0, enabled.raw)
        assertEquals(0, disabled.raw)
    }

    @Test
    fun explicitDisabledSettingsAreNotActive() {
        for (raw in 2..3) {
            assertEquals(UpdatePackages.Status.Disabled, UpdatePackages.State(raw, true).status)
        }
    }
}
