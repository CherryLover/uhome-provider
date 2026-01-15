package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.utec.utec.pro.ui.InstallOption
import com.utec.utec.pro.ui.MainViewModel

/**
 * 构建详情页面
 */
@Composable
fun BuildDetailScreen(
  viewModel: MainViewModel,
  navController: NavHostController,
  recordId: String
) {
  LaunchedEffect(recordId) {
    viewModel.fetchBuildDetail(recordId)
  }

  val detailState by viewModel.buildDetailState.collectAsState()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
  ) {
    // 返回按钮
    IconButton(onClick = { navController.popBackStack() }) {
      Icon(Icons.Default.ArrowBack, contentDescription = "返回")
    }

    if (detailState.isLoading) {
      CircularProgressIndicator(
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(top = 32.dp)
      )
    } else if (detailState.data != null) {
      val detail = detailState.data!!

      // 基本信息
      Text(
        text = detail.jobName,
        style = MaterialTheme.typography.titleLarge
      )
      Spacer(modifier = Modifier.height(8.dp))

      Text("版本: ${detail.versionName}", style = MaterialTheme.typography.bodyMedium)
      Text("构建号: #${detail.buildNumber}", style = MaterialTheme.typography.bodyMedium)
      Text("分支: ${detail.gitBranch}", style = MaterialTheme.typography.bodyMedium)
      Text("时间: ${detail.uploadTime}", style = MaterialTheme.typography.bodyMedium)
      Text("类型: ${detail.buildType}", style = MaterialTheme.typography.bodyMedium)

      if (detail.feature.isNotEmpty()) {
        Text("特性: ${detail.feature}", style = MaterialTheme.typography.bodyMedium)
      }

      // APK 信息
      detail.apkInfo?.let { apkInfo ->
        Spacer(modifier = Modifier.height(8.dp))
        Text("包名: ${apkInfo.packageName}", style = MaterialTheme.typography.bodySmall)
        Text("版本号: ${apkInfo.versionCode}", style = MaterialTheme.typography.bodySmall)
      }

      // 文件信息
      detail.binaryFile?.let { file ->
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          "文件大小: ${file.size / 1024 / 1024}MB",
          style = MaterialTheme.typography.bodyMedium
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 下载安装按钮
      detail.downloadUrl?.let { url ->
        val fileName = detail.binaryFile?.name ?: ""
        val isApk = fileName.endsWith(".apk", ignoreCase = true)
        val isAab = fileName.endsWith(".aab", ignoreCase = true)

        var showInstallDialog by remember { mutableStateOf(false) }
        val installCheckState by viewModel.installCheckState.collectAsState()
        val downloadProgress by viewModel.downloadProgress.collectAsState()

        Button(
          modifier = Modifier.fillMaxWidth(),
          onClick = {
            if (isApk) {
              // 检查安装状态
              val packageName = detail.appId // 使用 appId 而不是 apkInfo.packageName
              val versionCode = detail.apkInfo?.versionCode?.toLongOrNull() ?: 0

              viewModel.checkAppInstallStatus(
                packageName = packageName,
                newVersionCode = versionCode,
                onResult = {
                  showInstallDialog = true
                }
              )
            }
          },
          enabled = isApk && downloadProgress < 0 // 下载中时禁用按钮
        ) {
          val sizeText = detail.binaryFile?.let { " (${it.size / 1024 / 1024}MB)" } ?: ""
          val buttonText = when {
            isAab -> "AAB 包无法安装$sizeText"
            downloadProgress >= 0 -> "下载中... $downloadProgress%"
            isApk -> "下载并安装 APK$sizeText"
            else -> "下载文件$sizeText"
          }
          Text(buttonText)
        }

        // 下载进度条
        if (downloadProgress >= 0) {
          Spacer(modifier = Modifier.height(8.dp))
          Column(modifier = Modifier.fillMaxWidth()) {
            // 使用动画让进度条更流畅
            val animatedProgress by animateFloatAsState(
              targetValue = downloadProgress / 100f,
              animationSpec = tween(durationMillis = 300),
              label = "download_progress"
            )
            LinearProgressIndicator(
              progress = animatedProgress,
              modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "正在下载: $downloadProgress%",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }

        // 安装选项对话框
        if (showInstallDialog && installCheckState.data != null) {
          InstallOptionsDialog(
            installOption = installCheckState.data!!,
            onDismiss = { showInstallDialog = false },
            onConfirm = { option ->
              showInstallDialog = false
              viewModel.downloadAndInstallApk(
                downloadUrl = url,
                versionName = detail.versionName,
                jobName = detail.jobName,
                packageName = detail.appId, // 使用 appId
                installOption = option
              )
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Changelog
      detail.changeLog?.let { logs ->
        if (logs.isNotEmpty()) {
          Text(
            "变更记录:",
            style = MaterialTheme.typography.titleMedium
          )
          Spacer(modifier = Modifier.height(8.dp))
          LazyColumn {
            items(logs) { log ->
              Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                  "${log.commit.take(7)} - ${log.author}",
                  style = MaterialTheme.typography.bodyMedium
                )
                Text(
                  log.message,
                  style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(4.dp))
              }
            }
          }
        }
      }
    } else {
      Text(
        text = "加载失败或数据不存在",
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(top = 32.dp),
        style = MaterialTheme.typography.bodyLarge
      )
    }
  }
}

/**
 * 安装选项对话框
 */
@Composable
fun InstallOptionsDialog(
  installOption: InstallOption,
  onDismiss: () -> Unit,
  onConfirm: (InstallOption) -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = when (installOption) {
          is InstallOption.NotInstalled -> "安装应用"
          is InstallOption.NeedUpgrade -> "发现旧版本"
          is InstallOption.NeedDowngrade -> "发现新版本"
          is InstallOption.SameVersion -> "版本相同"
        }
      )
    },
    text = {
      Column {
        when (installOption) {
          is InstallOption.NotInstalled -> {
            Text("应用未安装，是否下载并安装？")
          }
          is InstallOption.NeedUpgrade -> {
            Text("本地版本：${installOption.currentVersion}")
            Text("新版本：${installOption.newVersion}")
            Spacer(modifier = Modifier.height(8.dp))
            Text("本地版本较旧，请选择安装方式：")
          }
          is InstallOption.NeedDowngrade -> {
            Text("本地版本：${installOption.currentVersion}")
            Text("目标版本：${installOption.newVersion}")
            Spacer(modifier = Modifier.height(8.dp))
            Text("⚠️ 本地版本较新，安装旧版本需要先卸载")
          }
          is InstallOption.SameVersion -> {
            Text("本地版本：${installOption.currentVersion}")
            Spacer(modifier = Modifier.height(8.dp))
            Text("版本相同，是否重新安装？")
          }
        }
      }
    },
    confirmButton = {
      when (installOption) {
        is InstallOption.NotInstalled -> {
          TextButton(onClick = { onConfirm(installOption) }) {
            Text("安装")
          }
        }
        is InstallOption.NeedUpgrade -> {
          Row {
            TextButton(onClick = { onConfirm(installOption.copy(uninstallFirst = true)) }) {
              Text("卸载后安装")
            }
            TextButton(onClick = { onConfirm(installOption.copy(uninstallFirst = false)) }) {
              Text("覆盖安装")
            }
          }
        }
        is InstallOption.NeedDowngrade -> {
          TextButton(onClick = { onConfirm(installOption) }) {
            Text("卸载后安装")
          }
        }
        is InstallOption.SameVersion -> {
          TextButton(onClick = { onConfirm(installOption) }) {
            Text("重新安装")
          }
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("取消")
      }
    }
  )
}
