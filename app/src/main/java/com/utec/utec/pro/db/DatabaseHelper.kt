package com.utec.utec.pro.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context?) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
  override fun onCreate(db: SQLiteDatabase) {
    val createTableAp = "CREATE TABLE " + TABLE_AP + " (" +
      COL_AP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
      COL_AP_SSID + " TEXT, " +
      COL_AP_PWD + " TEXT, " +
      COL_AP_CURRENT + " INTEGER);"

    val createTableUser = "CREATE TABLE " + TABLE_USER + " (" +
      COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
      COL_USER_NAME + " TEXT, " +
      COL_USER_PWD + " TEXT, " +
      COL_USER_CURRENT + " INTEGER);"

    val createTableKv = "CREATE TABLE " + TABLE_KV + " (" +
      COL_KV_KEY + " TEXT PRIMARY KEY, " +
      COL_KV_VALUE + " TEXT," +
      COL_KV_TYPE + " TEXT," +
      COL_KV_DESC + " TEXT," +
      COL_KV_ENABLE + " INTEGER);"

    db.execSQL(createTableAp)
    db.execSQL(createTableUser)
    db.execSQL(createTableKv)
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    db.execSQL("DROP TABLE IF EXISTS $TABLE_AP")
    db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
    onCreate(db)
  }

  companion object {
    private const val DATABASE_NAME = "config.db"
    private const val DATABASE_VERSION = 2

    const val TABLE_AP: String = "ap"
    const val COL_AP_ID: String = "id"
    const val COL_AP_SSID: String = "ssid"
    const val COL_AP_PWD: String = "pwd"
    const val COL_AP_CURRENT: String = "current"

    const val TABLE_USER: String = "user"
    const val COL_USER_ID: String = "id"
    const val COL_USER_NAME: String = "name"
    const val COL_USER_PWD: String = "pwd"
    const val COL_USER_CURRENT: String = "current"

    const val TABLE_KV: String = "kv"
    const val COL_KV_KEY: String = "key"
    const val COL_KV_VALUE: String = "value"
    const val COL_KV_TYPE: String = "type"
    const val COL_KV_DESC: String = "description"
    const val COL_KV_ENABLE: String = "enable"

    const val KV_TYPE_CHECK = "Check"
    const val KV_TYPE_RADIO = "Radio"
    const val KV_TYPE_INT = "Int"
    const val KV_TYPE_STRING = "String"
  }
}
