package com.utec.utec.pro.arch

data class UiState<T>(
  val isLoading: Boolean = true,
  val data: T
)