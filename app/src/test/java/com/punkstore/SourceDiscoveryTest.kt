package com.punkstore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class SourceDiscoveryTest {
    @Test
    fun extractsExplicitPackageIdsFromReleaseNotes() {
        assertEquals("org.example.reader", GitHubRepo.packageIdIn("Package name: org.example.reader"))
        assertEquals("org.example.reader", GitHubRepo.packageIdIn("applicationId=org.example.reader"))
        assertEquals("org.example.reader", GitHubRepo.packageIdIn("""namespace = "org.example.reader""""))
        assertEquals("org.example.reader", GitHubRepo.packageIdIn("""applicationId "org.example.reader""""))
        assertEquals("org.example.reader", GitHubRepo.packageIdIn("""<manifest package="org.example.reader">"""))
        assertNull(GitHubRepo.packageIdIn("Release includes org.example.reader and version 1.2"))
    }

    @Test
    fun recognizesMorpheHelperReleaseApksAndIgnoresDebugBuilds() {
        assertEquals(true, GitHubRepo.curated.any { it.first == "rushiranpise/helper-for-morphe" })
        assertEquals(false, GitHubRepo.isDebugApk("apk-download-helper-v7.1.0.apk"))
        assertEquals(true, GitHubRepo.isDebugApk("apk-download-helper-v7.1.0-debug.apk"))
    }

    @Test
    fun sourceEntryAcceptsObtainiumWrappedForgeSources() {
        assertEquals("ob:owner/project", sourceEntry("ob:owner/project"))
        assertEquals("ob:gl:group/subproject", sourceEntry("ob:gl:group/subproject"))
        assertEquals("gl:group/subproject", sourceEntry("https://gitlab.com/group/subproject/-/releases"))
        assertNull(sourceEntry("ob:not-a-project"))
    }

    @Test
    fun downloadAvailabilityIncludesPlayAndDirectApks() {
        assertEquals(true, AppItem("org.example.app", "Example", source = "PLAY").hasDownloadableApk)
        assertEquals(true, AppItem("org.example.app", "Example", source = "GITHUB", apkUrl = "https://example.test/app.apk").hasDownloadableApk)
        assertEquals(false, AppItem("org.example.app", "Example", source = "GITHUB").hasDownloadableApk)
    }

    @Test
    fun equalInstalledAndAvailableVersionNamesDoNotOfferAnUpdate() {
        assertEquals(false, hasCatalogUpdate(100, "1.2.3", 101, "1.2.3"))
        assertEquals(false, hasCatalogUpdate(100, "1.2.3", 101, "v1.2.3"))
        assertEquals(true, hasCatalogUpdate(100, "1.2.3", 101, "1.2.4"))
    }

    @Test
    fun steamPricesUseTheDeviceCountry() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale("de", "DE"))
            assertEquals("de", SteamStoreApi.countryCode)
        } finally {
            Locale.setDefault(original)
        }
    }
}
