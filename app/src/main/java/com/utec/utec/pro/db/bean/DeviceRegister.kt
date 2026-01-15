package com.utec.utec.pro.db.bean

import kotlinx.serialization.Serializable

/**
 * 设备注册请求
 */
@Serializable
data class DeviceRegisterRequest(
  val fcm_token: String,
  val device_id: String
)

/**
 * 设备注册响应
 */
@Serializable
data class DeviceRegisterResponse(
  val success: Boolean,
  val message: String? = null,
  val device_id: String? = null
)
