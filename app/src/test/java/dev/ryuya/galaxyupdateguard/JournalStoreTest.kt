package dev.ryuya.galaxyupdateguard

import java.io.File
import java.io.IOException
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class JournalStoreTest {
    @get:Rule val directory = TemporaryFolder()
    private val file get() = File(directory.root, "restore_journal.json")
    private val first = UpdatePackages.ALL.first()
    private val second = UpdatePackages.ALL.last()
    private val original = mapOf(first to 0, second to 4)
    private val saved = UpdateBlocker.Journal(original, requested = true)
    private var legacy: String? = null
    private fun store() = JournalStore(file, { legacy }, { legacy = null })

    @Test
    fun blockSurvivesRestartAndRestoresRawValuesBeforeClearing() {
        assertNull(store().load())
        val packages = UpdateBlockerTest.Fake()
        packages.values.putAll(original)
        UpdateBlocker(packages, store()) {}.block()
        assertEquals(saved, store().load())
        assertTrue(packages.values.values.all { it == 3 })

        UpdateBlocker(packages, store()) {}.restore()
        assertEquals(original, packages.values)
        assertNull(store().load())
    }

    @Test
    fun failedReplacementAndClearLeaveCommittedStateIntact() {
        val current = store()
        current.save(saved)
        // 書き込み先と同名の空でないディレクトリで、権限に依存せず保存失敗を再現する。
        val blocked = directory.newFolder(file.name + ".new")
        File(blocked, "occupied").writeText("x")
        val restoring = UpdateBlocker.Journal(original, requested = false)
        assertThrows(IOException::class.java) { current.save(restoring) }
        assertEquals(saved, current.load())
        assertThrows(IOException::class.java) { current.clear() }
        assertEquals(saved, store().load())
    }

    @Test
    fun failedRestoreSurvivesRestartWithOriginalSettingsForRetry() {
        val packages = UpdateBlockerTest.Fake()
        packages.values.putAll(original)
        UpdateBlocker(packages, store()) {}.block()
        packages.fail = first
        assertThrows(IOException::class.java) { UpdateBlocker(packages, store()) {}.restore() }
        assertEquals(UpdateBlocker.Journal(original, requested = false), store().load())
        UpdateBlocker(packages, store()) {}.restore()
        assertEquals(original, packages.values)
        assertNull(store().load())
    }

    @Test
    fun incompleteWriteCannotReplaceOriginalAfterRestart() {
        store().save(saved)
        File(directory.root, file.name + ".new").writeText("{")
        assertEquals(saved, store().load())
        store().clear()
        assertNull(store().load())
    }

    @Test
    fun failedMigrationKeepsLegacyRecordForRetry() {
        legacy = """{"format":1,"user":0,"requested":false,"original":{"$first":4}}"""
        val blocked = directory.newFolder(file.name + ".new")
        val child = File(blocked, "occupied").apply { writeText("x") }
        assertThrows(IOException::class.java) { store().load() }
        assertNotNull(legacy)
        assertFalse(file.exists())
        assertTrue(child.delete())
        assertTrue(blocked.delete())
        val expected = UpdateBlocker.Journal(mapOf(first to 4), requested = false)
        assertEquals(expected, store().load())
        assertNull(legacy)
        assertEquals(expected, store().load())
    }

    @Test
    fun clearedStateCannotResurrectStalePreferences() {
        legacy = """{"format":1,"user":0,"requested":true,"original":{"$first":0}}"""
        val interrupted = JournalStore(file, { legacy }, {})
        assertNotNull(interrupted.load())
        store().clear()
        assertNull(store().load())
    }

    @Test
    fun corruptOrForeignFileCannotFallBackToOldPreferences() {
        legacy = """{"format":1,"user":0,"requested":true,"original":{"$first":0}}"""
        for (encoded in listOf(
            "{",
            """{"format":1,"user":1,"requested":true,"original":{"$first":0}}""",
            """{"format":1,"user":0,"requested":true,"original":{"other":0}}""",
            """{"format":1,"user":0,"requested":true,"original":{"$first":5}}""",
        )) {
            file.writeText(encoded)
            assertThrows(Exception::class.java) { store().load() }
            assertEquals(encoded, file.readText())
            assertNotNull(legacy)
        }
    }
}
