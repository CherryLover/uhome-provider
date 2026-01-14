package com.utec.utec.pro.db.bean

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 构建详情响应
 */
@Serializable
data class BuildDetailResponse(
  val success: Boolean,
  val data: BuildDetailDo?
)

/**
 * 构建详情信息
 */
@Serializable
data class BuildDetailDo(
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

  @SerialName("binary_file")
  val binaryFile: FileInfo? = null,

  @SerialName("git_diff_file")
  val gitDiffFile: FileInfo? = null,

  @SerialName("config_file")
  val configFile: FileInfo? = null,

  @SerialName("apk_info")
  val apkInfo: ApkInfo? = null,

  @SerialName("download_url")
  val downloadUrl: String? = null,

  @SerialName("git_diff_url")
  val gitDiffUrl: String? = null,

  @SerialName("config_url")
  val configUrl: String? = null,

  @SerialName("detail_url")
  val detailUrl: String? = null,

  @SerialName("change_log")
  val changeLog: List<ChangeLog>? = null
)

/**
 * 文件信息
 */
@Serializable
data class FileInfo(
  val name: String,
  val path: String,
  val size: Long
)

/**
 * APK 信息
 */
@Serializable
data class ApkInfo(
  @SerialName("package_name")
  val packageName: String,

  @SerialName("version_name")
  val versionName: String,

  @SerialName("version_code")
  val versionCode: String
)

/**
 * 变更日志
 */
@Serializable
data class ChangeLog(
  val commit: String,
  val author: String,
  val message: String
)
