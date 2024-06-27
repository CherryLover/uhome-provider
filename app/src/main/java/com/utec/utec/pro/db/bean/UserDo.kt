package com.utec.utec.pro.db.bean

data class UserDo(
  val id: Long = 0,
  val name: String = "",
  val pwd: String = "",
  val current: Int = 0
)