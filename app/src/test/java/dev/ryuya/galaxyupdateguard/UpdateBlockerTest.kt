package dev.ryuya.galaxyupdateguard

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class UpdateBlockerTest {
    class Fake : UpdateBlocker.Backend, UpdateBlocker.Store {
        val values = linkedMapOf(FIRST to 0, SECOND to 1)
        var journal: UpdateBlocker.Journal? = null
        var fail: String? = null
        var persistFails = false
        var refuseChange = false
        var writes = 0
        var rootRequests = 0

        override fun states() = values.mapValues { (_, raw) ->
            UpdatePackages.State(raw, enabled = raw == 0 || raw == 1)
        }

        override fun set(name: String, state: Int) {
            writes++
            if (fail == name) {
                fail = null
                throw IOException("書き込みに失敗しました")
            }
            if (!refuseChange) values[name] = state
        }

        override fun load() = journal

        override fun save(journal: UpdateBlocker.Journal) {
            if (persistFails) throw IOException("空き容量がありません")
            this.journal = journal
        }

        override fun clear() {
            journal = null
        }

        fun controller() = UpdateBlocker(this, this) { rootRequests++ }
    }

    @Test
    fun blockRequiresBothPackagesBeforeSavingOrRequestingRoot() {
        for (missing in UpdatePackages.ALL) {
            val fake = Fake()
            fake.values.remove(missing)
            assertThrows(IllegalStateException::class.java) { fake.controller().block() }
            assertNull(fake.journal)
            assertEquals(0, fake.rootRequests)
            assertEquals(0, fake.writes)
            fake.values[missing] = 0
            val verified = fake.controller().block()
            assertEquals(UpdatePackages.required, verified.keys)
            assertTrue(verified.values.all { it.raw == 3 })
            assertEquals(UpdatePackages.required, fake.journal!!.original.keys)
        }
    }

    @Test
    fun partialLegacyJournalPreventsBlockButOnlyRestoresRecordedTarget() {
        val fake = Fake()
        fake.values[FIRST] = 3
        fake.values[SECOND] = 2
        val legacy = UpdateBlocker.Journal(mapOf(FIRST to 4), requested = true)
        fake.save(legacy)
        assertThrows(IllegalStateException::class.java) { fake.controller().block() }
        assertSame(legacy, fake.journal)
        assertEquals(0, fake.rootRequests)
        assertEquals(0, fake.writes)
        fake.controller().restore()
        assertNull(fake.journal)
        assertEquals(1, fake.writes)
        assertEquals(mapOf(FIRST to 4, SECOND to 2), fake.values)
    }

    @Test
    fun missingUpdaterPreventsReblockingWithoutReplacingExistingRecord() {
        val fake = Fake()
        fake.controller().block()
        val journal = fake.journal
        fake.values.remove(SECOND)
        assertThrows(IllegalStateException::class.java) { fake.controller().block() }
        assertSame(journal, fake.journal)
        assertEquals(2, fake.writes)
    }

    @Test
    fun roundTripRestoresDefaultAndExplicitEnabled() {
        val fake = Fake()
        val original = fake.values.toMap()
        fake.controller().block()
        assertEquals(
            mapOf(FIRST to 3, SECOND to 3),
            fake.values,
        )
        assertTrue(fake.journal!!.requested)
        fake.controller().restore()
        assertEquals(original, fake.values)
        assertNull(fake.journal)
    }

    @Test
    fun initiallyDisabledServicesStayDisabledAfterRestore() {
        val fake = Fake()
        fake.values.put(SECOND, 2)
        fake.controller().block()
        fake.controller().restore()
        assertEquals(2, fake.values.get(SECOND))
    }

    @Test
    fun repeatedBlockNeverOverwritesOriginalState() {
        val fake = Fake()
        fake.controller().block()
        fake.controller().block()
        fake.controller().restore()
        assertEquals(0, fake.values.get(FIRST))
    }

    @Test
    fun failedBlockRollsBackEveryTarget() {
        val fake = Fake()
        val original = fake.values.toMap()
        fake.fail = SECOND
        assertThrows(IOException::class.java, { fake.controller().block() })
        assertEquals(original, fake.values)
        assertNull(fake.journal)
    }

    @Test
    fun failedSaveCannotChangePackages() {
        val fake = Fake()
        fake.persistFails = true
        assertThrows(IOException::class.java, { fake.controller().block() })
        assertEquals(0, fake.writes)
    }

    @Test
    fun restoreFailureRetainsOriginalStateForRetry() {
        val fake = Fake()
        fake.controller().block()
        fake.fail = FIRST
        assertThrows(IOException::class.java, { fake.controller().restore() })
        assertNotNull(fake.journal)
        assertFalse(fake.journal!!.requested)
        fake.controller().restore()
        assertNull(fake.journal)
        assertEquals(0, fake.values.get(FIRST))
    }

    @Test
    fun processDeathDuringBlockCanBeRecovered() {
        val fake = Fake()
        val original = fake.values.toMap()
        fake.save(UpdateBlocker.Journal(original, true))
        fake.values.put(FIRST, 3)
        fake.controller().restore()
        assertEquals(original, fake.values)
        assertNull(fake.journal)
    }

    @Test
    fun unownedDisableCannotBeUndone() {
        val fake = Fake()
        fake.values.put(FIRST, 3)
        fake.controller().restore()
        assertEquals(0, fake.writes)
        assertEquals(0, fake.rootRequests)
        assertEquals(3, fake.values.get(FIRST))
    }

    @Test
    fun verificationFailureIsNotSuccess() {
        val fake = Fake()
        fake.refuseChange = true
        assertThrows(IllegalStateException::class.java, { fake.controller().block() })
        assertNull(fake.journal)
    }

    @Test
    fun commandScopeRejectsUnrelatedPackagesAndInvalidStates() {
        assertThrows(
            IllegalArgumentException::class.java,
            { UpdatePackages.command("com.google.android.modulemetadata", 3) },
        )
        assertThrows(
            IllegalArgumentException::class.java,
            { UpdatePackages.command(FIRST + "; reboot", 3) },
        )
        assertThrows(
            IllegalArgumentException::class.java,
            { UpdatePackages.command(FIRST, 5) },
        )
        assertTrue(
            UpdatePackages.command(FIRST, 0).contains("default-state --user 0")
        )
    }

    @Test
    fun allFiveOriginalStatesRoundTrip() {
        for (state in 0..4) {
            val fake = Fake()
            fake.values.put(FIRST, state)
            fake.controller().block()
            fake.controller().restore()
            assertEquals(state, fake.values.get(FIRST))
        }
    }

    @Test
    fun missingUpdaterDoesNotEraseRestoreJournal() {
        val fake = Fake()
        fake.controller().block()
        fake.values.remove(FIRST)
        fake.refuseChange = true
        assertThrows(IllegalStateException::class.java, { fake.controller().restore() })
        assertNotNull(fake.journal)
    }

    companion object {
        private val FIRST: String = UpdatePackages.ALL.get(0)
        private val SECOND: String = UpdatePackages.ALL.get(1)
    }
}
