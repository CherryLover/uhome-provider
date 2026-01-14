package com.utec.utec.pro.db.bean

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 构建列表响应
 */
@Serializable
data class BuildsResponse(
  val success: Boolean,
  val data: BuildsData
)

/**
 * 构建数据（包含分页信息）
 */
@Serializable
data class BuildsData(
  val builds: List<BuildDo>,
  val total: Int,
  val limit: Int? = null,
  val offset: Int
)

/**
 * 构建记录信息
 */
@Serializable
data class BuildDo(
  val id: String,

  @SerialName("job_name")
  val jobName: String,

  @SerialName("build_number")
  val buildNumber: String,

  val timestamp: String,

  @SerialName("upload_time")
  val uploadTime: String,

  @SerialName("git_branch")
  val gitBranch: String,

  @SerialName("app_id")
  val appId: String,

  @SerialName("build_type")
  val buildType: String,

  val feature: String,

  @SerialName("version_name")
  val versionName: String,

  @SerialName("has_binary")
  val hasBinary: Boolean,

  @SerialName("has_git_diff")
  val hasGitDiff: Boolean,

  @SerialName("binary_filename")
  val binaryFilename: String? = null,

  @SerialName("binary_size")
  val binarySize: Long? = null
)
