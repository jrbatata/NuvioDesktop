package com.nuvio.app.features.updater

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MacUpdateInstallTest {
    @Test
    fun `finds the app around its launcher`() {
        val root = Files.createTempDirectory("mac-update").toFile()
        try {
            val launcher = File(root, "Kino.app/Contents/MacOS/Kino").apply { parentFile.mkdirs(); writeText("") }
            assertEquals(File(root, "Kino.app"), replaceableMacApp(launcher.path))
            assertNull(replaceableMacApp("/usr/bin/java"))
            assertNull(replaceableMacApp(null))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `only opens the image when the app cannot be replaced`() {
        val dmg = File("/tmp/Kino.dmg")
        assertEquals(listOf("open", "/tmp/Kino.dmg"), macInstallerCommand(dmg, app = null, currentPid = 1))
        assertEquals("/bin/sh", macInstallerCommand(dmg, File("/Applications/Kino.app"), currentPid = 1).first())
    }
}
