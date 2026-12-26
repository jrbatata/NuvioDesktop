package com.nuvio.app.features.settings

import com.nuvio.app.features.player.desktop.DesktopHostOs
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WindowsAppIconTest {
    @Test
    fun everyWindowsIconHasTransparentFramesForTaskbarAndExplorerSizes() {
        for (icon in AppIconOption.entries) {
            val frames = icon.windowIcons(DesktopHostOs.WINDOWS)
            assertEquals(listOf(16, 32, 48, 64, 128, 256), frames.map { it.width })
            for (frame in frames) {
                val size = frame.width
                val label = "${icon.key} ${size}px"
                assertEquals(size, frame.height, label)
                assertEquals(0, frame.getRGB(0, 0) ushr 24, label)
                assertTrue(frame.getRGB(size / 2, size / 2) ushr 24 >= 200, label)
            }
        }
    }

    @Test
    fun onlyExistingShortcutsWithThePreviousArtworkAreRefreshed() {
        val icon = AppIconOption.ORIGINAL
        val root = Files.createTempDirectory("shortcut-icons")
        try {
            val file = root.resolve("${icon.desktopIconPath}.ico")
            WindowsAppShortcutIconUpdater.replaceLegacyIcon(icon, root)
            assertFalse(Files.exists(file))
            Files.createDirectories(file.parent)
            val legacy = ByteArray(22) + javaClass.getResourceAsStream("/${icon.desktopIconPath}.png")!!.use { it.readBytes() }
            val custom = legacy.copyOf().apply { this[lastIndex] = 1 }
            Files.write(file, custom)
            WindowsAppShortcutIconUpdater.replaceLegacyIcon(icon, root)
            assertContentEquals(custom, Files.readAllBytes(file))
            Files.write(file, legacy)
            WindowsAppShortcutIconUpdater.replaceLegacyIcon(icon, root)
            val expected = javaClass.getResourceAsStream("/${icon.desktopIconPath}.ico")!!.use { it.readBytes() }
            assertContentEquals(expected, Files.readAllBytes(file))
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    @Test
    fun otherDesktopsKeepTheirExistingPng() {
        for (os in listOf(DesktopHostOs.MACOS, DesktopHostOs.LINUX)) {
            val frame = AppIconOption.ORIGINAL.windowIcons(os).single()
            assertEquals(256, frame.width)
            assertEquals(0, frame.getRGB(0, 0) ushr 24)
            assertEquals(255, frame.getRGB(128, 128) ushr 24)
        }
    }
}
