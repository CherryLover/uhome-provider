package com.utec.utec.pro.db.bean

import kotlinx.serialization.Serializable

@Serializable
data class ApDo(
  val id: Long = 0,
  val ssid: String = "",
  val pwd: String = "",
  val current: Int = 0
)
