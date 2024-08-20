package com.utec.utec.pro.db.bean

data class KvDo(
  val key: String = "",
  val value: String = "",
  /**
   * type 类型参见：DatabaseHelper.KV_TYPE_*
   */
  val type: String = "",
  val desc: String = "",
  var enable: Boolean = true
)