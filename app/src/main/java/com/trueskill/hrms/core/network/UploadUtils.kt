package com.trueskill.hrms.core.network

import android.content.Context
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Reads a content Uri into an OkHttp multipart part for upload.
 * Returns null if the Uri can't be read.
 */
fun Context.toMultipart(uriString: String, partName: String): MultipartBody.Part? {
    val uri = android.net.Uri.parse(uriString)
    val resolver = contentResolver
    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
    val mime = resolver.getType(uri) ?: "application/octet-stream"
    val name = queryName(uriString) ?: "upload"
    val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(partName, name, body)
}

private fun Context.queryName(uriString: String): String? {
    val uri = android.net.Uri.parse(uriString)
    return contentResolver.query(uri, null, null, null, null)?.use { c ->
        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
    }
}
