package dev.ryuya.galaxyupdateguard

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import org.json.JSONObject

/** 直列ワーカーからのみ使用し、毎回確定済みのファイルから読み直す。 */
class JournalStore internal constructor(
    private val file: File,
    private val readLegacy: () -> String?,
    private val removeLegacy: () -> Unit,
) : UpdateBlocker.Store {
    constructor(context: Context) : this(context.createDeviceProtectedStorageContext(), FILE_NAME)

    private constructor(storage: Context, name: String) : this(
        File(storage.noBackupFilesDir, name),
        { storage.getSharedPreferences(LEGACY_NAME, Context.MODE_PRIVATE).getString("journal", null) },
        { storage.deleteSharedPreferences(LEGACY_NAME) },
    )

    override fun load(): UpdateBlocker.Journal? {
        val encoded = try {
            Files.readAllBytes(file.toPath()).toString(Charsets.UTF_8)
        } catch (_: NoSuchFileException) {
            val legacy = readLegacy() ?: return null
            val journal = decode(legacy)
            save(journal)
            removeLegacy()
            return journal
        }
        return if (encoded == CLEARED) null else decode(encoded)
    }

    private fun decode(encoded: String): UpdateBlocker.Journal {
        val value = JSONObject(encoded)
        if (value.get("format") != 1 || value.get("user") != 0) {
            throw IOException("復元記録の形式またはユーザーが異なります")
        }
        val states = value.getJSONObject("original")
        val original = linkedMapOf<String, Int>()
        for (name in states.keys()) {
            original[name] = states.get(name) as? Int ?: throw IOException("復元する設定値が不正です")
        }
        val requested = value.get("requested") as? Boolean ?: throw IOException("操作の記録が不正です")
        return UpdateBlocker.Journal(original, requested)
    }

    override fun save(journal: UpdateBlocker.Journal) {
        val value = JSONObject()
            .put("format", 1)
            .put("user", 0)
            .put("requested", journal.requested)
            .put("original", JSONObject(journal.original))
        replace(value.toString())
    }

    override fun clear() {
        // 移行直後にプロセスが終了して旧記録が残っても、復元済みの値を再移行しない。
        replace(CLEARED)
    }

    private fun replace(encoded: String) {
        val temporary = File(file.parentFile, file.name + ".new")
        try {
            FileOutputStream(temporary).use { output ->
                output.write(encoded.toByteArray(Charsets.UTF_8))
                output.fd.sync()
            }
            Files.move(temporary.toPath(), file.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
        } catch (failure: IOException) {
            temporary.delete()
            throw failure
        }
    }

    private companion object {
        const val LEGACY_NAME = "restore_journal"
        const val FILE_NAME = "restore_journal.json"
        const val CLEARED = """{"cleared":true}"""
    }
}
