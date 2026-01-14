package com.utec.utec.pro.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.utec.utec.pro.R
import com.utec.utec.pro.ui.MainActivity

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
    Log.d(TAG, "From: ${remoteMessage.from}")

    // 检查消息是否包含 data payload
    if (remoteMessage.data.isNotEmpty()) {
      Log.d(TAG, "Message data payload: ${remoteMessage.data}")
      handleDataMessage(remoteMessage.data)
    }

    // 检查消息是否包含 notification payload
    remoteMessage.notification?.let {
      Log.d(TAG, "Message Notification Body: ${it.body}")
      // 如果只有 notification payload，也显示通知
      showNotification(
        title = it.title ?: "构建通知",
        message = it.body ?: "",
        recordId = null
      )
    }
  }

  /**
   * FCM Token 更新时调用
   * 可以将 Token 上报到后端服务器
   */
  override fun onNewToken(token: String) {
    Log.d(TAG, "Refreshed FCM token: $token")

    // 这里可以将 token 发送到你的服务器
    // sendTokenToServer(token)
  }

  /**
   * 处理 data 消息
   */
  private fun handleDataMessage(data: Map<String, String>) {
    // 解析推送消息数据
    val type = data["type"]
    val jobName = data["job_name"] ?: "Unknown"
    val buildNumber = data["build_number"] ?: ""
    val versionName = data["version_name"] ?: ""
    val buildStatus = data["build_status"] ?: "UNKNOWN"
    val recordId = data["record_id"]

    Log.d(TAG, "Build notification - Job: $jobName, Build: #$buildNumber, Status: $buildStatus")

    // 构建通知标题和内容
    val title = "【$jobName】构建${if (buildStatus == "SUCCESS") "成功" else "失败"}"
    val message = "v$versionName #$buildNumber"

    // 显示通知
    showNotification(title, message, recordId)
  }

  /**
   * 显示系统通知
   */
  private fun showNotification(title: String, message: String, recordId: String?) {
    val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // 创建点击通知时的 Intent
    val intent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      // 如果有 recordId，可以用于跳转到详情页
      recordId?.let {
        putExtra("record_id", it)
        putExtra("navigate_to_detail", true)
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
