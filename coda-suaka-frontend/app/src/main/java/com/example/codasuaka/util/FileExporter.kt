package com.example.codasuaka.util

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import java.io.IOException

/**
 * Helper I/O MediaStore untuk menyimpan berkas unduhan/ekspor ke folder
 * Download publik.
 *
 * Menerima [Context] per-panggilan (bukan disimpan sebagai field di ViewModel)
 * supaya ViewModel tidak memegang referensi Context — menghindari lint
 * `StaticFieldLeak` dan menjaga batas lapisan (UI/VM tidak menangani I/O
 * penyimpanan secara langsung).
 */
object FileExporter {

    /** MIME type ditentukan dari ekstensi berkas, bukan hardcode. */
    fun mimeTypeFor(filename: String): String {
        return when (filename.substringAfterLast('.', "").lowercase()) {
            "pdf" -> "application/pdf"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "xls" -> "application/vnd.ms-excel"
            "csv" -> "text/csv"
            else -> "application/octet-stream"
        }
    }

    /**
     * Menyimpan [bytes] ke folder Download via MediaStore.
     *
     * @return nama berkas jika sukses.
     * @throws IOException bila entri MediaStore atau output stream gagal dibuat.
     */
    fun saveToDownloads(
        context: Context,
        filename: String,
        bytes: ByteArray,
        mimeType: String = mimeTypeFor(filename)
    ): String {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw IOException("Gagal membuat entri file di Downloads")
        resolver.openOutputStream(uri)?.use { outputStream ->
            outputStream.write(bytes)
        } ?: throw IOException("Gagal membuka output stream")
        return filename
    }
}
