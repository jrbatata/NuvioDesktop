package com.nuvio.app.features.auth

// A phone signs in by opening the link, so it never shows a code to scan.
internal actual fun qrCodeModules(content: String): List<BooleanArray>? = null
