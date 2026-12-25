package dev.ryuya.galaxyupdateguard

import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import org.junit.Assert.*
import org.junit.Test

class RootShellTest {
    @Test
    fun outputTimeoutIsReportedAsRootTimeout() {
        val stalled = object : CompletableFuture<String>() {
            override fun get(timeout: Long, unit: TimeUnit): String {
                assertEquals(2_000, unit.toMillis(timeout))
                throw TimeoutException()
            }
        }
        assertThrows(RootShell.TimedOut::class.java) { RootShell.awaitOutput(stalled) }
    }

    @Test
    fun completedOutputIsReturnedUnchanged() {
        assertEquals("0\n", RootShell.awaitOutput(CompletableFuture.completedFuture("0\n")))
    }
}
