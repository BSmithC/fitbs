package com.fitbs.app.ui.components

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Decodes the locally stored profile photo URI into a bitmap without extra dependencies. */
@Composable
fun rememberProfilePhoto(uriString: String): Bitmap? {
    val context = LocalContext.current
    return produceState<Bitmap?>(initialValue = null, uriString) {
        value = withContext(Dispatchers.IO) {
            decodeProfilePhoto(context.contentResolver, uriString)
        }
    }.value
}

private fun decodeProfilePhoto(resolver: ContentResolver, uriString: String): Bitmap? {
    if (uriString.isBlank()) return null
    return runCatching {
        val uri = Uri.parse(uriString)
        resolver.openInputStream(uri)?.use { stream ->
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeStream(stream, null, bounds)
            val target = 512
            val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
            val sample = maxOf(1, maxSide / target)
            resolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(
                    input,
                    null,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )
            }
        }
    }.getOrNull()
}
