package com.utec.utec.pro.db.bean

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KvDo(
  val key: String = "",
  val value: String = "",
  /**
   * type 类型参见：DatabaseHelper.KV_TYPE_*
   */
  val type: String = "",
  @SerialName("description")
  val desc: String = "",
  var enable: Boolean = true
)

/**
 * 远程 KV 配置响应包装类
 */
@Serializable
data class KvConfigResponse(
  val data: List<KvDo> = emptyList()
)