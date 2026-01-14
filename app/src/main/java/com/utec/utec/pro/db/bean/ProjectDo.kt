package com.utec.utec.pro.db.bean

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 项目列表响应
 */
@Serializable
data class ProjectsResponse(
  val success: Boolean,
  val data: List<ProjectDo>
)

/**
 * 项目信息
 */
@Serializable
data class ProjectDo(
  @SerialName("job_name")
  val jobName: String,

  @SerialName("build_count")
  val buildCount: Int,

  @SerialName("latest_build_number")
  val latestBuildNumber: String,

  @SerialName("latest_build_time")
  val latestBuildTime: String
)
