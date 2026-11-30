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
    fun sourceEntryAcceptsObtainiumWrappedForgeSources() {
        assertEquals("ob:owner/project", sourceEntry("ob:owner/project"))
        assertEquals("ob:gl:group/subproject", sourceEntry("ob:gl:group/subproject"))
        assertEquals("gl:group/subproject", sourceEntry("https://gitlab.com/group/subproject/-/releases"))
        assertNull(sourceEntry("ob:not-a-project"))
    }

    @Test
    fun sourceInputAcceptsObtainiumAppJsonAndJsonExport() {
        assertEquals(
            listOf("ob:owner/project::pkg=org.example.app"),
            sourceEntries("""{"id":"org.example.app","url":"https://github.com/owner/project"}"""),
        )
        assertEquals(
            listOf("ob:owner/project"),
            sourceEntries("""{"apps":[{"url":"https://github.com/owner/project"}],"settings":{}}"""),
        )
        assertEquals(
            listOf("ob:gl:group/project::pkg=org.example.app"),
            sourceEntries("""[{"id":"org.example.app","url":"https://gitlab.com/group/project"}]"""),
        )
    }

    @Test
    fun downloadAvailabilityIncludesPlayAndDirectApks() {
        assertEquals(true, AppItem("org.example.app", "Example", source = "PLAY").hasDownloadableApk)
        assertEquals(true, AppItem("org.example.app", "Example", source = "GITHUB", apkUrl = "https://example.test/app.apk").hasDownloadableApk)
        assertEquals(false, AppItem("org.example.app", "Example", source = "GITHUB").hasDownloadableApk)
    }

    @Test
    fun updatesPreferTheSourceThatInstalledTheApp() {
        val play = AppItem("org.example.app", "Example", source = "PLAY")
        val github = AppItem("org.example.app", "Example", source = "GITHUB", apkUrl = "https://example.test/app.apk")
        assertEquals(github, preferredUpdateSource(listOf(play, github), "GITHUB"))
        assertEquals(github, preferredUpdateSource(listOf(play, github), null))
        assertEquals(play, preferredUpdateSource(listOf(play, github), "PLAY"))
    }

    @Test
    fun equalInstalledAndAvailableVersionNamesDoNotOfferAnUpdate() {
        assertEquals(false, hasCatalogUpdate(100, "1.2.3", 101, "1.2.3"))
        assertEquals(false, hasCatalogUpdate(100, "1.2.3", 101, "v1.2.3"))
        assertEquals(false, hasCatalogUpdate(100, "1.2", 101, "1.2.0"))
        assertEquals(false, hasCatalogUpdate(100, "1.19", 101, "1.19 (build 5)"))
        assertEquals(false, hasCatalogUpdate(100, "Claude 1.19", 101, "1.19"))
        assertEquals(true, hasCatalogUpdate(100, "1.2.3", 101, "1.2.4"))
        assertEquals(false, Updater.isNewer("v1.19", "Claude v1.19 (build 5)"))
        assertEquals(true, Updater.isNewer("v1.20", "Claude v1.19"))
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
