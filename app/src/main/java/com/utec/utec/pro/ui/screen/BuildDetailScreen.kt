package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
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

      // 下载按钮
      detail.downloadUrl?.let { url ->
        Button(
          modifier = Modifier.fillMaxWidth(),
          onClick = {
            viewModel.downloadApk(url, detail.versionName, detail.jobName)
          }
        ) {
          val sizeText = detail.binaryFile?.let { " (${it.size / 1024 / 1024}MB)" } ?: ""
          Text("下载 APK$sizeText")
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
