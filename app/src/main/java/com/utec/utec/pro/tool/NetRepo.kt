package com.utec.utec.pro.tool

import com.utec.utec.pro.db.bean.BuildDetailResponse
import com.utec.utec.pro.db.bean.BuildsData
import com.utec.utec.pro.db.bean.BuildsResponse
import com.utec.utec.pro.db.bean.DeviceRegisterRequest
import com.utec.utec.pro.db.bean.DeviceRegisterResponse
import com.utec.utec.pro.db.bean.KvConfigResponse
import com.utec.utec.pro.db.bean.KvDo
import com.utec.utec.pro.db.bean.ProjectsResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * @description 网络请求
 * @author: Created jiangjiwei in 2024/12/3 16:12
 */
object NetRepo {

  private const val BASE_URL = "http://10.0.80.164:8802"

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

  /**
   * 获取远程 KV 配置列表
   * 从服务器获取所有可用的配置项
   */
  suspend fun fetchRemoteKvList(): List<KvDo> {
    return try {
      val response: KvConfigResponse = client.get("$BASE_URL/uhome_provider/config").body()
      android.util.Log.d("NetRepo", "✅ 获取远程 KV 配置成功，共 ${response.data.size} 项")
      response.data
    } catch (e: Exception) {
      android.util.Log.e("NetRepo", "❌ 获取远程 KV 配置失败: ${e.message}")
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

  /**
   * 注册设备以接收 Firebase 推送通知
   * @param fcmToken Firebase Cloud Messaging Token
   * @param deviceId 设备唯一标识符（Android ID）
   */
  suspend fun registerDevice(fcmToken: String, deviceId: String): DeviceRegisterResponse {
    return try {
      val request = DeviceRegisterRequest(fcm_token = fcmToken, device_id = deviceId)
      android.util.Log.d("NetRepo", "📱 注册设备 - deviceId: $deviceId")
      android.util.Log.d("NetRepo", "🔑 FCM Token: ${fcmToken.take(30)}...")

      val httpResponse = client.post("$BASE_URL/api/notifications/devices/register") {
        contentType(ContentType.Application.Json)
        setBody(request)
      }

      // 检查 HTTP 状态码
      val statusCode = httpResponse.status.value
      android.util.Log.d("NetRepo", "📡 服务器响应状态: $statusCode")

      when (statusCode) {
        200 -> {
          val response: DeviceRegisterResponse = httpResponse.body()
          android.util.Log.d("NetRepo", "✅ 设备注册成功 - ${response.message}")
          response
        }
        404 -> {
          android.util.Log.w("NetRepo", "⚠️ 服务器接口尚未部署 (404)，等待后端更新")
          DeviceRegisterResponse(success = false, message = "服务器接口未部署")
        }
        else -> {
          android.util.Log.w("NetRepo", "⚠️ 服务器返回非预期状态码: $statusCode")
          DeviceRegisterResponse(success = false, message = "服务器错误: $statusCode")
        }
      }
    } catch (e: Exception) {
      android.util.Log.e("NetRepo", "❌ 设备注册异常: ${e.message}")
      DeviceRegisterResponse(success = false, message = "注册失败: ${e.message}")
    }
  }
}