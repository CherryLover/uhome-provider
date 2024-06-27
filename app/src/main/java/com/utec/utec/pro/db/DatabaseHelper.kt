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

    db.execSQL(createTableAp)
    db.execSQL(createTableUser)
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    db.execSQL("DROP TABLE IF EXISTS $TABLE_AP")
    db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
    onCreate(db)
  }

  companion object {
    private const val DATABASE_NAME = "config.db"
    private const val DATABASE_VERSION = 1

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
  }
}
