package com.utec.utec.pro.ui

/**
 * @description
 * @author: Created jiangjiwei in 2024/6/26 15:31
 */
data class ApUserConfig<T>(
  val title: String,
  val list: List<T>,
  val apHint: String,
  val pwdHint: String,
  val saveClickInvoke: (ssid: String, pwd: String, used: Boolean) -> Unit,
  val usedClickInvoke: (id: Long) -> Unit,
  val deleteClickInvoke: (id: Long) -> Unit,
)