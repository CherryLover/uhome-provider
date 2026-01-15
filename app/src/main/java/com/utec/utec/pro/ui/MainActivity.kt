package com.utec.utec.pro.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.messaging.FirebaseMessaging
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.tool.NetRepo
import com.utec.utec.pro.ui.composable.KvPage
import com.utec.utec.pro.ui.composable.UserApList
import com.utec.utec.pro.ui.screen.ApScreen
import com.utec.utec.pro.ui.screen.BuildDetailScreen
import com.utec.utec.pro.ui.screen.BuildListScreen
import com.utec.utec.pro.ui.screen.KvFetchScreen
import com.utec.utec.pro.ui.screen.KvScreen
import com.utec.utec.pro.ui.screen.MainScreen
import com.utec.utec.pro.ui.screen.ProjectListScreen
import com.utec.utec.pro.ui.screen.UserScreen
import com.utec.utec.pro.ui.theme.UhomeProviderTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await


class MainActivity : ComponentActivity() {

  companion object {
    private const val TAG = "MainActivity"
  }

  private val viewmodel by viewModels<MainViewModel>()

  // 用于触发 Compose 重新检查 Intent 的状态
  private var intentUpdateTrigger by mutableStateOf(0)

  // 通知权限请求
  private val requestPermissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { isGranted: Boolean ->
    if (isGranted) {
      Log.d(TAG, "✅ 通知权限已授予")
    } else {
      Log.w(TAG, "⚠️ 通知权限被拒绝，无法接收推送通知")
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // 详细打印 onCreate 收到的 Intent 信息
    Log.d(TAG, "🚀 onCreate 收到 Intent:")
    Log.d(TAG, "  - action: ${intent.action}")
    Log.d(TAG, "  - flags: ${intent.flags}")
    Log.d(TAG, "  - extras: ${intent.extras?.keySet()?.joinToString()}")
    intent.extras?.let { bundle ->
      for (key in bundle.keySet()) {
        Log.d(TAG, "    $key = ${bundle.get(key)}")
      }
    }

    // 请求通知权限（Android 13+）
    requestNotificationPermission()

    // 注册 Firebase 推送设备
    registerDeviceForPush()

    setContent {
      UhomeProviderTheme {
        Scaffold(modifier = Modifier
          .fillMaxSize()
          .padding(
            top = 20.dp
          ), snackbarHost = {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color.Gray),
            contentAlignment = Alignment.Center
          ) {
            val status = viewmodel.exportState.collectAsState()
            if (status.value.data == 1) {
              Text(
                text = "导出成功",
                modifier = Modifier.padding(vertical = 10.dp)
              )
            }
          }
        }) { _ ->
          ComposeNavigation(viewmodel, intentUpdateTrigger) {
            openFilePicker()
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)

    // 详细打印收到的 Intent 信息
    Log.d(TAG, "🔔 onNewIntent 收到 Intent:")
    Log.d(TAG, "  - action: ${intent.action}")
    Log.d(TAG, "  - flags: ${intent.flags}")
    Log.d(TAG, "  - extras: ${intent.extras?.keySet()?.joinToString()}")
    intent.extras?.let { bundle ->
      for (key in bundle.keySet()) {
        Log.d(TAG, "    $key = ${bundle.get(key)}")
      }
    }

    setIntent(intent) // 重要：更新 Activity 的 intent
    // 触发 Compose 重新检查 Intent（处理前台收到通知点击的情况）
    intentUpdateTrigger++
    Log.d(TAG, "🔄 onNewIntent 触发，intentUpdateTrigger: $intentUpdateTrigger")
  }

  private fun openFilePicker() {
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
    intent.addCategory(Intent.CATEGORY_OPENABLE)
    intent.setType("application/json")
    startActivityForResult(intent, 1)
  }

  override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    if (requestCode == 1) {
      val uri = data?.data
      if (uri != null) {
        viewmodel.importConfig(uri)
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewmodel.fetchData()
  }

  /**
   * 请求通知权限（Android 13+ 需要）
   */
  private fun requestNotificationPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      when {
        ContextCompat.checkSelfPermission(
          this,
          Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED -> {
          Log.d(TAG, "✅ 通知权限已授予")
        }
        else -> {
          Log.d(TAG, "🔔 请求通知权限...")
          requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      }
    } else {
      Log.d(TAG, "✅ Android 13 以下，无需请求通知权限")
    }
  }

  /**
   * 注册设备以接收 Firebase 推送通知
   * 每次应用启动时都会调用，上报设备信息到服务器
   */
  private fun registerDeviceForPush() {
    lifecycleScope.launch {
      try {
        // 获取 Android ID 作为设备唯一标识
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        Log.d(TAG, "📱 Android ID: $deviceId")

        // 获取 FCM Token
        val fcmToken = FirebaseMessaging.getInstance().token.await()
        Log.d(TAG, "🔑 FCM Token: ${fcmToken.take(30)}...")

        // 调用注册接口
        Log.d(TAG, "🚀 开始注册 Firebase 推送设备...")
        val response = NetRepo.registerDevice(fcmToken, deviceId)

        if (response.success) {
          Log.d(TAG, "✅ 设备注册成功: ${response.message}")
        } else {
          // 如果是 404，说明服务器接口还没部署，这是正常情况
          if (response.message?.contains("未部署") == true) {
            Log.w(TAG, "⚠️ ${response.message}（代码已就绪，等待服务器部署接口）")
          } else {
            Log.w(TAG, "⚠️ 设备注册失败: ${response.message}")
          }
        }
      } catch (e: Exception) {
        Log.e(TAG, "❌ 设备注册异常: ${e.message}")
      }
    }
  }
}

@Composable
fun ComposeNavigation(
  viewModel: MainViewModel,
  intentUpdateTrigger: Int,
  openFilePicker: () -> Unit
) {
  val navController = rememberNavController()
  val context = LocalContext.current
  val activity = context as? MainActivity

  // 用于追踪是否已处理过通知导航（避免重复导航）
  var handledIntentTimestamp by remember { mutableStateOf(0L) }

  // 检查并处理通知点击导航（监听 intentUpdateTrigger 的变化）
  LaunchedEffect(intentUpdateTrigger) {
    activity?.intent?.let { intent ->
      val recordId = intent.getStringExtra("record_id")

      // Firebase 后台通知处理说明：
      // - App 在前台：onMessageReceived 被调用，我们手动设置 navigate_to_detail 和 intent_timestamp
      // - App 在后台/被杀死：Firebase 自动处理通知，只传递 data payload 的键值对（如 record_id）
      // 因此，我们直接根据 record_id 是否存在来判断是否需要导航

      val navigateToDetail = intent.getBooleanExtra("navigate_to_detail", false)
      val intentTimestamp = intent.getLongExtra("intent_timestamp", 0L)

      // 如果没有 intent_timestamp（后台通知），使用 recordId 的 hashCode 作为唯一标识
      val uniqueId = if (intentTimestamp != 0L) intentTimestamp else recordId?.hashCode()?.toLong() ?: 0L

      android.util.Log.d("MainActivity", "🔍 检查通知导航 (trigger=$intentUpdateTrigger):")
      android.util.Log.d("MainActivity", "  recordId=$recordId")
      android.util.Log.d("MainActivity", "  navigate_to_detail=$navigateToDetail")
      android.util.Log.d("MainActivity", "  intent_timestamp=$intentTimestamp")
      android.util.Log.d("MainActivity", "  uniqueId=$uniqueId")
      android.util.Log.d("MainActivity", "  handledTimestamp=$handledIntentTimestamp")

      // 只要有 recordId 就导航（不再依赖 navigate_to_detail）
      if (recordId != null && uniqueId != 0L && uniqueId != handledIntentTimestamp) {
        android.util.Log.d("MainActivity", "🔔 收到通知导航请求: $recordId, uniqueId: $uniqueId")

        // 等待 NavHost 初始化完成
        while (navController.currentBackStackEntry == null) {
          android.util.Log.d("MainActivity", "⏳ 等待 NavHost 初始化...")
          kotlinx.coroutines.delay(50)
        }

        android.util.Log.d("MainActivity", "🔄 NavHost 已就绪，开始导航到详情页: $recordId")
        navController.navigate("buildDetail/$recordId") {
          popUpTo("enter") { inclusive = false }
        }

        // 标记为已处理
        handledIntentTimestamp = uniqueId
        android.util.Log.d("MainActivity", "✅ 导航完成，已标记 uniqueId: $uniqueId")

        // 清除 Intent extras，避免旋转屏幕等情况重复导航
        intent.removeExtra("record_id")
      }
    }
  }

  NavHost(
    navController = navController,
    startDestination = "enter"
  ) {
    composable("enter") {
      MainScreen(viewModel = viewModel, navController, openFilePicker)
    }
    composable("userScreen") {
      UserScreen(viewModel, navController)
    }
    composable("apScreen") {
      ApScreen(viewModel, navController)
    }
    composable("kvScreen") {
      KvScreen(viewModel, navController)
    }
    composable("kvScreen_fetch") {
      KvFetchScreen(viewModel, navController)
    }
    composable("projectList") {
      ProjectListScreen(viewModel, navController)
    }
    composable(
      route = "buildList/{jobName}",
      arguments = listOf(navArgument("jobName") { type = NavType.StringType })
    ) { backStackEntry ->
      val jobName = backStackEntry.arguments?.getString("jobName") ?: ""
      BuildListScreen(viewModel, navController, jobName)
    }
    composable(
      route = "buildDetail/{recordId}",
      arguments = listOf(navArgument("recordId") { type = NavType.StringType })
    ) { backStackEntry ->
      val recordId = backStackEntry.arguments?.getString("recordId") ?: ""
      BuildDetailScreen(viewModel, navController, recordId)
    }
  }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
  UhomeProviderTheme {
    val apConfig = ApUserConfig(
      title = "AP",
      list = listOf(ApDo(1, "ssid1", "pwd1", 1)),
      apHint = "Ap SSID",
      pwdHint = "Ap PWD",
      saveClickInvoke = { ssid, pwd, used ->
      },
      usedClickInvoke = {
      },
      deleteClickInvoke = {
      }
    )
    UserApList(Modifier.fillMaxSize(), apConfig) {

    }
  }
}