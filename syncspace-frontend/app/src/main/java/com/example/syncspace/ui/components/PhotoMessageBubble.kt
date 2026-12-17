package com.example.syncspace.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Memuat foto dari Uri dengan ukuran diperkecil dan arah putar (EXIF) dibetulkan. */
private suspend fun loadBitmap(context: Context, uri: Uri, maxSide: Int): Bitmap? =
    withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

            var sample = 1
            while (bounds.outWidth / (sample * 2) >= maxSide && bounds.outHeight / (sample * 2) >= maxSide) {
                sample *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return@withContext null

            val orientation = resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) bitmap
            else Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height,
                Matrix().apply { postRotate(degrees) }, true
            )
        } catch (e: Exception) {
            null
        }
    }

/** Bubble foto di chat. Ketuk untuk melihat layar penuh. */
@Composable
fun PhotoMessageBubble(uri: Uri, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uri) {
        value = loadBitmap(context, uri, 1024)
    }
    val imageBitmap = remember(bitmap) { bitmap?.asImageBitmap() }
    var showPreview by remember { mutableStateOf(false) }
    val ratio = bitmap?.let { it.width.toFloat() / it.height } ?: 1f

    Box(
        modifier
            .width(220.dp)
            .aspectRatio(ratio.coerceIn(0.6f, 1.6f))
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE5E7EB))
            .clickable(enabled = imageBitmap != null) { showPreview = true },
        contentAlignment = Alignment.Center
    ) {
        if (imageBitmap != null) {
            Image(
                imageBitmap, "Foto yang dikirim",
                Modifier.fillMaxSize(), contentScale = ContentScale.Crop
            )
        } else {
            Text("Memuat…", fontSize = 12.sp, color = Color(0xFF4B5563))
        }
    }

    if (showPreview && imageBitmap != null) {
        Dialog(
            onDismissRequest = { showPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier.fillMaxSize().background(Color.Black).clickable { showPreview = false },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    imageBitmap, "Foto layar penuh",
                    Modifier.fillMaxSize(), contentScale = ContentScale.Fit
                )
            }
        }
    }
}