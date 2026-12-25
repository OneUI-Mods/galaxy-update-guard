package dev.ryuya.galaxyupdateguard

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/** 固定コマンドだけを実行し、実行時間と取得する出力の長さを制限する。 */
object RootShell {
    private val reader = BackgroundExecutors.serial("GalaxyUpdateOutput")

    fun requireRoot() {
        try {
            if (run("exec /system/bin/id -u").trim() != "0") throw Denied()
        } catch (_: CommandFailed) {
            throw Denied()
        }
    }

    fun setEnabled(name: String, state: Int) {
        run(UpdatePackages.command(name, state))
    }

    private fun run(command: String): String {
        val process = try {
            ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
        } catch (_: IOException) {
            throw Denied()
        }
        val output = reader.submit<String> {
            process.inputStream.use { input ->
                val result = ByteArrayOutputStream()
                val buffer = ByteArray(1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count == -1) break
                    if (result.size() + count > 16384) throw IOException("出力が長すぎます")
                    result.write(buffer, 0, count)
                }
                result.toString(StandardCharsets.UTF_8)
            }
        }
        try {
            if (!process.waitFor(20, TimeUnit.SECONDS)) throw TimedOut()
            val text = awaitOutput(output)
            if (process.exitValue() != 0) throw CommandFailed()
            return text
        } finally {
            process.destroyForcibly()
            output.cancel(true)
        }
    }

    internal fun awaitOutput(output: Future<String>): String =
        try {
            output.get(2, TimeUnit.SECONDS)
        } catch (_: TimeoutException) {
            throw TimedOut()
        }

    class Denied : IOException()
    class CommandFailed : IOException()
    class TimedOut : IOException()
}
