package dev.ryuya.galaxyupdateguard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PackageBackendTest {
    @Test
    fun samsungMainUserIsSupportedFromApi36() {
        for (sdk in listOf(36, 37, 38)) {
            assertTrue("API $sdk", PackageBackend.supportedDevice("Samsung", sdk, uid = 10_000))
        }
    }

    @Test
    fun api35AndEarlierAreUnsupported() {
        for (sdk in 1..35) {
            assertFalse("API $sdk", PackageBackend.supportedDevice("samsung", sdk, uid = 10_000))
        }
    }

    @Test
    fun api36StillRequiresSamsungAndMainUser() {
        assertFalse(PackageBackend.supportedDevice("Google", sdk = 36, uid = 10_000))
        assertFalse(PackageBackend.supportedDevice("samsung", sdk = 36, uid = 110_000))
    }
}
