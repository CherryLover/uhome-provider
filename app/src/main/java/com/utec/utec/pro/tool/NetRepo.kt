package com.utec.utec.pro.tool

import com.utec.utec.pro.db.bean.BuildDetailResponse
import com.utec.utec.pro.db.bean.BuildsData
import com.utec.utec.pro.db.bean.BuildsResponse
import com.utec.utec.pro.db.bean.KvDo
import com.utec.utec.pro.db.bean.ProjectsResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * @description 网络请求
 * @author: Created jiangjiwei in 2024/12/3 16:12
 */
object NetRepo {

  private const val BASE_URL = "http://10.0.25.27:8802"

  private val client = HttpClient(Android) {
    install(ContentNegotiation) {
      json(Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
      })
    }

    install(Logging) {
      logger = Logger.ANDROID
      level = LogLevel.INFO
    }

    install(HttpTimeout) {
      requestTimeoutMillis = 8000
      connectTimeoutMillis = 8000
    }
  }

  suspend fun fetchRemoteKvList(): List<KvDo> {
    return try {
      client.get("https://py-service.flyooo.uk/uhome_provider/config").body()
    } catch (e: Exception) {
      e.printStackTrace()
      emptyList()
    }
  }

  /**
   * 获取项目列表
   */
  suspend fun fetchProjects(): ProjectsResponse {
    return try {
      client.get("$BASE_URL/api/jenkins/projects").body()
    } catch (e: Exception) {
      e.printStackTrace()
      ProjectsResponse(success = false, data = emptyList())
    }
  }

  /**
   * 获取构建列表（支持分页和筛选）
   * @param jobName 项目名称（可选）
   * @param limit 每页条数
   * @param offset 偏移量
   */
  suspend fun fetchBuilds(
    jobName: String? = null,
    limit: Int = 20,
    offset: Int = 0
  ): BuildsResponse {
    return try {
      client.get("$BASE_URL/api/jenkins/builds") {
        jobName?.let { parameter("job_name", it) }
        parameter("limit", limit)
        parameter("offset", offset)
      }.body()
    } catch (e: Exception) {
      e.printStackTrace()
      BuildsResponse(
        success = false,
        data = BuildsData(builds = emptyList(), total = 0, limit = limit, offset = offset)
      )
    }
  }

  /**
   * 获取构建详情
   * @param recordId 构建记录 ID
   */
  suspend fun fetchBuildDetail(recordId: String): BuildDetailResponse {
    return try {
      client.get("$BASE_URL/api/jenkins/builds/$recordId").body()
    } catch (e: Exception) {
      e.printStackTrace()
      BuildDetailResponse(success = false, data = null)
    }
  }
}