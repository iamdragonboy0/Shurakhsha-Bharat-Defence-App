package com.shurakhshabharat.defence

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManifestSecurityTest {
    private val manifest = File("src/main/AndroidManifest.xml").readText()

    @Test fun requestsNoPermissions() = assertFalse("uses-permission" in manifest)

    @Test fun backupDisabled() = assertTrue("android:allowBackup=\"false\"" in manifest)

    @Test fun onlyLauncherIsExported() =
        assertEquals(1, Regex("android:exported=\"true\"").findAll(manifest).count())
}
