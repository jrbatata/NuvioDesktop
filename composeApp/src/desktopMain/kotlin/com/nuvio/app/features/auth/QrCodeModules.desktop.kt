package com.nuvio.app.features.auth

import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.Encoder

internal actual fun qrCodeModules(content: String): List<BooleanArray>? = runCatching {
    val matrix = Encoder.encode(content, ErrorCorrectionLevel.M).matrix
    List(matrix.height) { y -> BooleanArray(matrix.width) { x -> matrix.get(x, y).toInt() == 1 } }
}.getOrNull()
