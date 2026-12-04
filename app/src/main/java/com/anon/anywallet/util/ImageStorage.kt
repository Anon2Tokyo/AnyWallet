package com.anon.anywallet.util

import android.content.Context
import android.net.Uri
import java.io.File

object ImageStorage {
    fun copyUriToInternalStorage(context: Context, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "card_images").apply {
                if (!exists()) mkdirs()
            }
            val outFile = File(dir, "card_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            outFile.absolutePath
        }.getOrNull()
    }
}
