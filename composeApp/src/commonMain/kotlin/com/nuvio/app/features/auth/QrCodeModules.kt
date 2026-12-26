package com.nuvio.app.features.auth

/** The dark and light squares of a QR code, row by row; null where the platform draws none. */
internal expect fun qrCodeModules(content: String): List<BooleanArray>?
