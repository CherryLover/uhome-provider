package com.utec.utec.pro.tool

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader


/**
 * @description
 * @author: Created jiangjiwei in 2024/7/9 16:26
 */
class FileUtil {
  companion object {
    private const val TAG = "FileUtil"

    @RequiresApi(Build.VERSION_CODES.Q)
    fun writeJsonToDownload(context: Context, fileName: String, jsonString: String) {
      val contentResolver = context.contentResolver

      // 检查是否存在同名文件
      val externalContentUri = MediaStore.Downloads.EXTERNAL_CONTENT_URI
      val selection = MediaStore.Downloads.DISPLAY_NAME + "=?"
      val selectionArgs = arrayOf(fileName)

      val cursor = contentResolver.query(externalContentUri, null, selection, selectionArgs, null)
      if (cursor != null && cursor.moveToFirst()) {
        // 存在同名文件，删除它
        val id = cursor.getInt(cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID))
        val deleteUri = Uri.withAppendedPath(externalContentUri, id.toString())
        contentResolver.delete(deleteUri, null, null)
        cursor.close()
      }

      val values = ContentValues()
      values.put(MediaStore.Downloads.DISPLAY_NAME, fileName)
      values.put(MediaStore.Downloads.MIME_TYPE, "application/json")
      values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)

      val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)

      if (uri != null) {
        try {
          context.contentResolver.openOutputStream(uri).use { outputStream ->
            if (outputStream != null) {
              outputStream.write(jsonString.toByteArray())
              outputStream.flush()
            }
          }
        } catch (e: java.lang.Exception) {
          e.printStackTrace()
        }
      }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    fun readJsonFromDownload(context: Context, fileName: String): String {
      val contentResolver = context.contentResolver

      // 查找同名文件
      val externalContentUri = MediaStore.Downloads.EXTERNAL_CONTENT_URI
      val selection = MediaStore.Downloads.DISPLAY_NAME + "=?"
      val selectionArgs = arrayOf(fileName)

      val cursor = contentResolver.query(externalContentUri, null, selection, selectionArgs, null)
      if (cursor != null) {
        try {
          if (cursor.moveToFirst()) {
            // 获取文件的 Uri
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID))
            val fileUri = Uri.withAppendedPath(externalContentUri, id.toString())
            Log.d(TAG, "File found: $fileUri")

            // 读取文件内容
            try {
              contentResolver.openInputStream(fileUri).use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                  val stringBuilder = StringBuilder()
                  var line: String?
                  while ((reader.readLine().also { line = it }) != null) {
                    stringBuilder.append(line)
                  }
                  return stringBuilder.toString()
                }
              }
            } catch (e: Exception) {
              e.printStackTrace()
              Log.e(TAG, "Error reading file: " + e.message)
            }
          } else {
            Log.d(TAG, "File not found in media store.")
          }
        } finally {
          cursor.close()
        }
      } else {
        Log.d(TAG, "Cursor is null.")
      }

      return ""
    }

    fun readTextByUri(context: Context, uri: Uri): String {
      try {
        val inputStream: InputStream? = context.getContentResolver().openInputStream(uri)
        if (inputStream == null) {
          return ""
        }
        val reader = BufferedReader(InputStreamReader(inputStream))
        val stringBuilder = java.lang.StringBuilder()
        var line: String?
        while ((reader.readLine().also { line = it }) != null) {
          stringBuilder.append(line).append('\n')
        }
        reader.close()
        return stringBuilder.toString()
      } catch (e: IOException) {
        e.printStackTrace()
      }
      return ""
    }
  }
}