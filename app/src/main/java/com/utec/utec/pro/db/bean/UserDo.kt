package com.utec.utec.pro.db.bean

import kotlinx.serialization.Serializable

@Serializable
data class UserDo(
  val id: Long = 0,
  val name: String = "",
  val pwd: String = "",
  val current: Int = 0
)