package com.example.mediadiary.data

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class StorageHelper(private val context: Context) {

    // 1. File API (Privado)
    suspend fun savePrivateNote(filename: String, content: String): String {
        return withContext(Dispatchers.IO) {
            val file = File(context.filesDir, filename)
            file.writeText(content)
            file.absolutePath
        }
    }

    // 2. MediaStore (Leer info pública)
    suspend fun getImageNameFromMediaStore(uri: Uri): String {
        return withContext(Dispatchers.IO) {
            var result = "Desconocido"
            val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                    result = cursor.getString(idx)
                }
            }
            result
        }
    }

    // 3. DocumentFile (SAF - Exportar)
    suspend fun exportNoteToSaf(uri: Uri, content: String) {
        withContext(Dispatchers.IO) {
            val documentFile = DocumentFile.fromSingleUri(context, uri)
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(content.toByteArray())
            }
        }
    }
}