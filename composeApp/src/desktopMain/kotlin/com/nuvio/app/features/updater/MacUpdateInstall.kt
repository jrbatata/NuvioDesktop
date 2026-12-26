package com.nuvio.app.features.updater

import java.io.File

private const val MAC_BUNDLE_ID = "com.nuvio.media.desktop"

/** The .app this process runs from, when it sits somewhere it can be replaced. */
internal fun replaceableMacApp(launcherPath: String?): File? {
    val app = launcherPath?.let(::File)
        ?.let { generateSequence(it) { file -> file.parentFile } }
        ?.firstOrNull { it.name.endsWith(".app") }
        ?: return null
    return app.takeIf { it.isDirectory && it.canWrite() && it.parentFile?.canWrite() == true }
}

/**
 * Swaps [app] for the one inside the disk image and opens it again. The new copy is complete before
 * the old one moves, and the old one comes back when anything fails, so there is always an app to open.
 */
internal fun macInstallerCommand(updateFile: File, app: File?, currentPid: Long): List<String> {
    if (app == null || !updateFile.extension.equals("dmg", ignoreCase = true)) {
        return listOf("open", updateFile.absolutePath)
    }
    return listOf(
        "/bin/sh", "-c", MAC_REPLACE_SCRIPT, "kino-update",
        updateFile.absolutePath, app.absolutePath, currentPid.toString(), MAC_BUNDLE_ID,
    )
}

private val MAC_REPLACE_SCRIPT = """
    dmg=${'$'}1; app=${'$'}2; pid=${'$'}3; id=${'$'}4
    new="${'$'}app.new"; old="${'$'}app.old"
    i=0
    while [ ${'$'}i -lt 150 ] && kill -0 "${'$'}pid" 2>/dev/null; do sleep 0.1; i=${'$'}((i+1)); done
    mount=${'$'}(mktemp -d /tmp/kino-update.XXXXXX) || exit 1
    replace() {
        hdiutil attach "${'$'}dmg" -nobrowse -readonly -noautoopen -quiet -mountpoint "${'$'}mount" || return 1
        src=${'$'}(find "${'$'}mount" -maxdepth 1 -name '*.app' | head -n 1)
        [ -n "${'$'}src" ] || return 1
        [ "${'$'}(/usr/libexec/PlistBuddy -c 'Print :CFBundleIdentifier' "${'$'}src/Contents/Info.plist")" = "${'$'}id" ] || return 1
        rm -rf "${'$'}new" "${'$'}old"
        ditto "${'$'}src" "${'$'}new" || return 1
        mv "${'$'}app" "${'$'}old" || return 1
        mv "${'$'}new" "${'$'}app" || { mv "${'$'}old" "${'$'}app"; return 1; }
    }
    if replace; then rm -rf "${'$'}old"; done=1; else rm -rf "${'$'}new"; done=0; fi
    hdiutil detach "${'$'}mount" -quiet || hdiutil detach "${'$'}mount" -force -quiet
    rmdir "${'$'}mount" 2>/dev/null
    if [ ${'$'}done = 1 ]; then rm -f "${'$'}dmg"; else open "${'$'}dmg"; fi
    open "${'$'}app"
""".trimIndent()
