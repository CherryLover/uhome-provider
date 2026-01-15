package com.utec.utec.pro.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.utec.utec.pro.R
import com.utec.utec.pro.tool.NetRepo
import com.utec.utec.pro.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Firebase Cloud Messaging 服务
 * 处理推送消息和 Token 更新
 */
class FcmService : FirebaseMessagingService() {

  companion object {
    private const val TAG = "FcmService"
    private const val CHANNEL_ID = "build_notifications"
    private const val CHANNEL_NAME = "构建通知"
  }

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
  }

  /**
   * 接收到推送消息时调用
   */
  override fun onMessageReceived(remoteMessage: RemoteMessage) {
    Log.d(TAG, "📨 收到推送消息，来源: ${remoteMessage.from}")

    // 检查消息是否包含 data payload
    if (remoteMessage.data.isNotEmpty()) {
      Log.d(TAG, "📦 Data payload: ${remoteMessage.data}")
      handleDataMessage(remoteMessage.data)
    }

    // 记录 notification payload（仅用于调试，不再手动处理）
    remoteMessage.notification?.let {
      Log.d(TAG, "🔔 Notification payload: ${it.title} - ${it.body}")
      Log.d(TAG, "ℹ️ 注意：notification payload 会由 Firebase SDK 自动显示，我们只处理 data payload")
    }
  }

  /**
   * FCM Token 更新时调用
   * 将 Token 上报到后端服务器
   */
  override fun onNewToken(token: String) {
    Log.d(TAG, "Refreshed FCM token: $token")

    // 获取 Android ID
    val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
    Log.d(TAG, "Device ID (Android ID): $deviceId")

    // 在协程中上报到服务器
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val response = NetRepo.registerDevice(token, deviceId)
        if (response.success) {
          Log.d(TAG, "设备注册成功: ${response.message}")
        } else {
          Log.e(TAG, "设备注册失败: ${response.message}")
        }
      } catch (e: Exception) {
        Log.e(TAG, "设备注册异常", e)
      }
    }
  }

  /**
   * 处理 data 消息
   */
  private fun handleDataMessage(data: Map<String, String>) {
    Log.d(TAG, "📦 收到 data 消息，原始数据: $data")

    // 解析推送消息数据
    val type = data["type"] ?: ""
    val jobName = data["job_name"] ?: "Unknown"
    val buildNumber = data["build_number"] ?: ""
    val versionName = data["version_name"] ?: ""
    val buildType = data["build_type"] ?: ""
    val recordId = data["record_id"]

    Log.d(TAG, "📦 解析后的数据:")
    Log.d(TAG, "  - type: $type")
    Log.d(TAG, "  - jobName: $jobName")
    Log.d(TAG, "  - buildNumber: $buildNumber")
    Log.d(TAG, "  - versionName: $versionName")
    Log.d(TAG, "  - buildType: $buildType")
    Log.d(TAG, "  - recordId: $recordId")

    // 根据 type 判断构建状态
    val isSuccess = type == "build_success"
    val statusText = if (isSuccess) "成功" else "失败"

    Log.d(TAG, "📦 构建通知 - 项目: $jobName, 构建号: #$buildNumber, 版本: $versionName, 状态: $statusText")

    // 构建通知标题和内容
    val title = "【$jobName】构建$statusText"
    val message = "v$versionName ($buildType) #$buildNumber"

    // 显示通知
    showNotification(title, message, recordId)
  }

  /**
   * 显示系统通知
   */
  private fun showNotification(title: String, message: String, recordId: String?) {
    val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    Log.d(TAG, "📢 准备显示通知: title=$title, message=$message, recordId=$recordId")

    // 创建点击通知时的 Intent
    val currentTime = System.currentTimeMillis()
    val intent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      // 如果有 recordId，可以用于跳转到详情页
      recordId?.let {
        putExtra("record_id", it)
        putExtra("navigate_to_detail", true)
        putExtra("intent_timestamp", currentTime) // 添加时间戳，确保每次点击都能触发导航
        Log.d(TAG, "✅ Intent extras 已设置: record_id=$it, navigate_to_detail=true, timestamp=$currentTime")
      } ?: run {
        Log.w(TAG, "⚠️ recordId 为 null，不设置导航 extras")
      }
    }

    val pendingIntent = PendingIntent.getActivity(
      this,
      System.currentTimeMillis().toInt(), // 使用时间戳作为 requestCode 确保每个通知独立
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    // 构建通知
    val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher) // 使用应用图标
      .setContentTitle(title)
      .setContentText(message)
      .setAutoCancel(true) // 点击后自动消失
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setContentIntent(pendingIntent)

    // 显示通知
    notificationManager.notify(
      System.currentTimeMillis().toInt(), // 使用时间戳作为通知 ID，确保每个通知都显示
      notificationBuilder.build()
    )
  }

  /**
   * 创建通知渠道（Android 8.0 及以上需要）
   */
  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        CHANNEL_NAME,
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "接收构建完成的推送通知"
        enableLights(true)
        enableVibration(true)
      }

      val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      notificationManager.createNotificationChannel(channel)

      Log.d(TAG, "Notification channel created: $CHANNEL_ID")
    }
  }
}
