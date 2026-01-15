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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

  // 保存从通知点击传来的 recordId（用于导航到详情页）
  private var notificationRecordId by mutableStateOf<String?>(null)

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

    // 请求通知权限（Android 13+）
    requestNotificationPermission()

    // 注册 Firebase 推送设备
    registerDeviceForPush()

    // 检查是否从通知点击启动
    handleNotificationIntent(intent)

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
          // 将 notificationRecordId 传递给导航组件
          ComposeNavigation(viewmodel, notificationRecordId) {
            openFilePicker()
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent) // 重要：更新 Activity 的 intent
    // 处理 Activity 已在运行时收到的新 Intent（从通知点击）
    handleNotificationIntent(intent)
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
   * 处理从通知点击传来的 Intent
   */
  private fun handleNotificationIntent(intent: Intent?) {
    intent?.let {
      val recordId = it.getStringExtra("record_id")
      val navigateToDetail = it.getBooleanExtra("navigate_to_detail", false)

      if (navigateToDetail && recordId != null) {
        Log.d(TAG, "🔔 从通知点击启动，recordId: $recordId")
        notificationRecordId = recordId
      }
    }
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
  notificationRecordId: String?,
  openFilePicker: () -> Unit
) {
  val navController = rememberNavController()

  // 当 notificationRecordId 变化时，导航到详情页
  LaunchedEffect(notificationRecordId) {
    notificationRecordId?.let { recordId ->
      android.util.Log.d("MainActivity", "🔄 导航到详情页: $recordId")
      // 导航到详情页
      navController.navigate("buildDetail/$recordId") {
        // 保持主页在回退栈中，这样按返回键可以回到主页
        popUpTo("enter") { inclusive = false }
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