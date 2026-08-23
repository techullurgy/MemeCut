package com.techullurgy.memecut.presentation.core.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import org.koin.core.annotation.Singleton
import java.io.File

@Singleton
actual class PlatformShareSheet(
    private val context: Context
) {
    actual fun shareFile(filePath: String) {
        val file = File(filePath)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val chooser = Intent.createChooser(intent, null).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(chooser)
    }
}