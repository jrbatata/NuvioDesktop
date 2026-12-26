package com.nuvio.app.core.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import coil3.Image
import coil3.toBitmap

internal actual fun sampleArtwork(image: Image): ArtworkSample? = null

internal actual fun readArtworkPixels(image: Image): ArtworkPixels {
    val bitmap = requireNotNull(image.toBitmap().copy(Bitmap.Config.ARGB_8888, false))
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    return ArtworkPixels(pixels, bitmap.width, bitmap.height)
}

internal actual fun ArtworkPixels.toImageBitmap(): ImageBitmap =
    Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
