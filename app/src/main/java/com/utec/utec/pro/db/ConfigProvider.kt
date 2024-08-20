package com.utec.utec.pro.db

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.util.Log
import kotlin.math.log

class ConfigProvider : ContentProvider() {
  private var db: SQLiteDatabase? = null

  override fun onCreate(): Boolean {
    val dbHelper = DatabaseHelper(context)
    db = dbHelper.writableDatabase
    return true
  }

  override fun query(
    uri: Uri, projection: Array<String>?, selection: String?,
    selectionArgs: Array<String>?, sortOrder: String?
  ): Cursor? {
    val table: String
    val currentSelection = "current = 1" // 限定 current 为 1 的记录

    val cos = mutableListOf<String>()
    // 设置排序方式为按 id 升序排列
    val order = "id ASC"
    Log.d(TAG, "query uri ${uri.toString()} selection $selection args ${selectionArgs?.contentToString()}");
    val cursor = when (uri.lastPathSegment) {
      "ap" -> {
        table = DatabaseHelper.TABLE_AP
        cos.add(DatabaseHelper.COL_AP_ID)
        cos.add(DatabaseHelper.COL_AP_SSID)
        cos.add(DatabaseHelper.COL_AP_PWD)
        db!!.query(table, cos.toTypedArray(), currentSelection, null, null, null, order)
      }

      "user" -> {
        table = DatabaseHelper.TABLE_USER
        cos.add(DatabaseHelper.COL_USER_ID)
        cos.add(DatabaseHelper.COL_USER_NAME)
        cos.add(DatabaseHelper.COL_USER_PWD)
        db!!.query(table, cos.toTypedArray(), currentSelection, null, null, null, order)
      }

      "kv" -> {
        table = DatabaseHelper.TABLE_KV
        cos.add(DatabaseHelper.COL_KV_KEY)
        cos.add(DatabaseHelper.COL_KV_VALUE)

        db!!.query(
          table,
          cos.toTypedArray(),
          "${DatabaseHelper.COL_KV_KEY} =? AND ${DatabaseHelper.COL_KV_ENABLE} = 1",
          selectionArgs,
          null,
          null,
          null
        )
      }

      else -> throw IllegalArgumentException("Unsupported URI: $uri")
    }


    // 查询数据库
//    val cursor = db!!.query(table, cos.toTypedArray(), currentSelection, null, null, null, order)

    // 如果有多条记录，移动到第一条（即 id 最小的那条）
    if (cursor != null && cursor.moveToFirst()) {
      return cursor
    }

    return null
  }


  override fun getType(uri: Uri): String? {
    return null
  }

  override fun insert(uri: Uri, values: ContentValues?): Uri? {
    // Implement this to handle requests to insert a new row.
    return null
  }

  override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
    // Implement this to handle requests to delete one or more rows.
    return 0
  }

  override fun update(
    uri: Uri, values: ContentValues?, selection: String?,
    selectionArgs: Array<String>?
  ): Int {
    // Implement this to handle requests to update one or more rows.
    return 0
  }

  companion object {
    //    const val AUTHORITY: String = "com.example.configprovider"
//    const val CONTENT_PATH: String = "config"
//    val CONTENT_URI: Uri = Uri.parse("content://" + AUTHORITY + "/" + CONTENT_PATH)
    private const val TAG = "ConfigProvider"
  }
}
