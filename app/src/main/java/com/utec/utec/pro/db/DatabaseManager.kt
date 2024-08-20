package com.utec.utec.pro.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.db.bean.KvDo
import com.utec.utec.pro.db.bean.UserDo

class DatabaseManager(context: Context) {

  private val dbHelper = DatabaseHelper(context)
  private var database: SQLiteDatabase? = null

  init {
    open()
  }

  @Throws(SQLException::class)
  private fun open() {
    database = dbHelper.writableDatabase
  }

  fun close() {
    dbHelper.close()
  }

  /**
   *  添加 AP 记录
   */
  fun addAp(ap: ApDo): Long {
    val values = ContentValues()
    values.put(DatabaseHelper.COL_AP_SSID, ap.ssid)
    values.put(DatabaseHelper.COL_AP_PWD, ap.pwd)
    values.put(DatabaseHelper.COL_AP_CURRENT, ap.current)

    return database?.insert(DatabaseHelper.TABLE_AP, null, values) ?: -1L
  }

  /**
   *  添加 User 记录
   */
  fun addUser(user: UserDo): Long {
    val values = ContentValues()
    values.put(DatabaseHelper.COL_USER_NAME, user.name)
    values.put(DatabaseHelper.COL_USER_PWD, user.pwd)
    values.put(DatabaseHelper.COL_USER_CURRENT, user.current)

    return database?.insert(DatabaseHelper.TABLE_USER, null, values) ?: -1L
  }

  /**
   *  删除 AP 记录
   */
  fun deleteAp(id: Long): Boolean {
    val rowsAffected = database?.delete(DatabaseHelper.TABLE_AP, DatabaseHelper.COL_AP_ID + " = ?", arrayOf(id.toString())) ?: -1
    return rowsAffected > 0
  }

  /**
   *  删除 User 记录
   */
  fun deleteUser(id: Long): Boolean {
    val rowsAffected = database?.delete(DatabaseHelper.TABLE_USER, DatabaseHelper.COL_USER_ID + " = ?", arrayOf(id.toString())) ?: -1
    return rowsAffected > 0
  }

  /**
   *  更新 AP 记录
   */
  fun updateAp(ap: ApDo): Boolean {
    val values = ContentValues()
    values.put(DatabaseHelper.COL_AP_SSID, ap.ssid)
    values.put(DatabaseHelper.COL_AP_PWD, ap.pwd)
    values.put(DatabaseHelper.COL_AP_CURRENT, ap.current)

    val rowsAffected = database?.update(DatabaseHelper.TABLE_AP, values, DatabaseHelper.COL_AP_ID + " = ?", arrayOf(ap.id.toString())) ?: -1
    return rowsAffected > 0
  }

  /**
   *  更新 User 记录
   */
  fun updateUser(user: UserDo): Boolean {
    val values = ContentValues()
    values.put(DatabaseHelper.COL_USER_NAME, user.name)
    values.put(DatabaseHelper.COL_USER_PWD, user.pwd)
    values.put(DatabaseHelper.COL_USER_CURRENT, user.current)

    val rowsAffected = database?.update(DatabaseHelper.TABLE_USER, values, DatabaseHelper.COL_USER_ID + " = ?", arrayOf(user.id.toString())) ?: -1
    return rowsAffected > 0
  }

  val allAps: Cursor
    /**
     *  查询所有 AP 记录
     */
    get() = database!!.query(DatabaseHelper.TABLE_AP, null, null, null, null, null, null)

  fun getAllAp(): List<ApDo> {
    val cursor = database?.query(DatabaseHelper.TABLE_AP, null, null, null, null, null, "${DatabaseHelper.COL_AP_ID} DESC") ?: return emptyList()
    val list = mutableListOf<ApDo>()
    while (cursor.moveToNext()) {
      list.add(
        cursor2Ap(cursor)
      )
    }
    cursor.close()
    return list
  }

  fun getAllUser(): List<UserDo> {
    val cursor = database?.query(DatabaseHelper.TABLE_USER, null, null, null, null, null, null) ?: return emptyList()
    val list = mutableListOf<UserDo>()
    while (cursor.moveToNext()) {
      list.add(
        cursor2User(cursor)
      )
    }
    cursor.close()
    return list
  }

  /**
   *  根据 ID 查询单个 AP 记录
   */
  fun getApById(id: Long): ApDo? {
    val cursor = database?.query(DatabaseHelper.TABLE_AP, null, DatabaseHelper.COL_AP_ID + " = ?", arrayOf(id.toString()), null, null, null)
    if (cursor != null && cursor.moveToFirst()) {
      val ap = cursor2Ap(cursor)
      cursor.close()
      return ap
    }
    return null
  }

  private fun cursor2Ap(cursor: Cursor): ApDo {
    return ApDo(
      cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AP_ID)),
      cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AP_SSID)),
      cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AP_PWD)),
      cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AP_CURRENT))
    )
  }

  /**
   *  根据 ID 查询单个 User 记录
   */
  fun getUserById(id: Long): UserDo? {
    val cursor = database?.query(DatabaseHelper.TABLE_USER, null, DatabaseHelper.COL_USER_ID + " = ?", arrayOf(id.toString()), null, null, null)
    if (cursor != null && cursor.moveToFirst()) {
      val user = cursor2User(cursor)
      cursor.close()
      return user
    }
    return null
  }

  private fun cursor2User(cursor: Cursor) = UserDo(
    cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)),
    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME)),
    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PWD)),
    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_CURRENT)),
  )

  fun deleteAllUser() {
    database?.delete(DatabaseHelper.TABLE_USER, null, null)
  }

  fun deleteAllAp() {
    database?.delete(DatabaseHelper.TABLE_AP, null, null)
  }

  fun addAllUser(userList: List<UserDo>) {
    userList.forEach {
      addUser(it)
    }
  }

  fun addAllAp(apList: List<ApDo>) {
    apList.forEach {
      addAp(it)
    }
  }

  fun listKv(): MutableList<KvDo> {
    val cursor = database?.query(DatabaseHelper.TABLE_KV, null, null, null, null, null, null)
    val result = mutableListOf<KvDo>()
    cursor?.let {
      while (it.moveToNext()) {
        val key = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COL_KV_KEY))
        val value = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COL_KV_VALUE))
        val type = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COL_KV_TYPE))
        val desc = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COL_KV_DESC))
        val enable = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COL_KV_ENABLE)) == 1
        result.add(KvDo(key, value, type, desc, enable))
      }
      it.close()
    }
    return result
  }

  fun addKv(kv: KvDo): Long {
    val values = ContentValues()
    values.put(DatabaseHelper.COL_KV_KEY, kv.key)
    values.put(DatabaseHelper.COL_KV_VALUE, kv.value)
    values.put(DatabaseHelper.COL_KV_TYPE, kv.type)
    values.put(DatabaseHelper.COL_KV_DESC, kv.desc)
    values.put(DatabaseHelper.COL_KV_ENABLE, if (kv.enable) 1 else 0)
    return database?.insert(DatabaseHelper.TABLE_KV, null, values) ?: -1L
  }

  fun deleteKv(key: String): Boolean {
    val rowsAffected = database?.delete(DatabaseHelper.TABLE_KV, DatabaseHelper.COL_KV_KEY + " = ?", arrayOf(key)) ?: -1
    return rowsAffected > 0
  }

  fun updateKv(kv: KvDo): Boolean {
    val values = ContentValues()
    values.put(DatabaseHelper.COL_KV_VALUE, kv.value)
    values.put(DatabaseHelper.COL_KV_TYPE, kv.type)
    values.put(DatabaseHelper.COL_KV_DESC, kv.desc)
    values.put(DatabaseHelper.COL_KV_ENABLE, if (kv.enable) 1 else 0)
    val rowsAffected = database?.update(DatabaseHelper.TABLE_KV, values, DatabaseHelper.COL_KV_KEY + " = ?", arrayOf(kv.key)) ?: -1
    return rowsAffected > 0
  }

  fun getKv(key: String): KvDo? {
    val cursor = database?.query(DatabaseHelper.TABLE_KV, null, DatabaseHelper.COL_KV_KEY + " = ?", arrayOf(key), null, null, null)
    if (cursor != null && cursor.moveToFirst()) {
      val kv = KvDo(
        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_KV_KEY)),
        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_KV_VALUE)),
        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_KV_TYPE)),
        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_KV_DESC)),
        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_KV_ENABLE)) == 1
      )
      cursor.close()
      return kv
    }
    return null
  }

  fun deleteAllKv() {
    database?.delete(DatabaseHelper.TABLE_KV, null, null)
  }

  fun addAllKv(kvList: List<KvDo>) {
    kvList.forEach {
      addKv(it)
    }
  }
}
