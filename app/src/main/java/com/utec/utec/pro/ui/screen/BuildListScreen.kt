package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.utec.utec.pro.ui.MainViewModel
import com.utec.utec.pro.ui.composable.BuildCard

/**
 * 构建列表页面（支持分页加载）
 */
@Composable
fun BuildListScreen(
  viewModel: MainViewModel,
  navController: NavHostController,
  jobName: String
) {
  LaunchedEffect(jobName) {
    viewModel.fetchBuilds(jobName = jobName, limit = 20, offset = 0)
  }

  val buildsState by viewModel.buildsState.collectAsState()
  val listState = rememberLazyListState()

  // 检测是否滚动到底部，加载更多
  LaunchedEffect(listState) {
    snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
      .collect { lastIndex ->
        val total = buildsState.data.builds.size
        if (lastIndex != null && lastIndex >= total - 3 && total < buildsState.data.total && !buildsState.isLoading) {
          viewModel.loadMoreBuilds(jobName = jobName, limit = 20)
        }
      }
  }

  Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
    // 顶部栏
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = { navController.popBackStack() }) {
        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = jobName,
          style = MaterialTheme.typography.titleLarge
        )
        Text(
          text = "构建记录 (${buildsState.data.total})",
          style = MaterialTheme.typography.bodyMedium
        )
      }
      IconButton(onClick = { viewModel.fetchBuilds(jobName = jobName, limit = 20, offset = 0) }) {
        Icon(Icons.Default.Refresh, contentDescription = "刷新")
      }
    }

    // 构建列表
    if (buildsState.data.builds.isEmpty() && buildsState.isLoading) {
      CircularProgressIndicator(
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(top = 32.dp)
      )
    } else if (buildsState.data.builds.isEmpty()) {
      Text(
        text = "暂无构建记录",
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(top = 32.dp),
        style = MaterialTheme.typography.bodyLarge
      )
    } else {
      LazyColumn(state = listState) {
        items(buildsState.data.builds) { build ->
          BuildCard(build) {
            navController.navigate("buildDetail/${build.id}")
          }
        }

        // 加载更多提示
        if (buildsState.data.builds.size < buildsState.data.total) {
          item {
            CircularProgressIndicator(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .then(Modifier.align(Alignment.CenterHorizontally))
            )
          }
        }
      }
    }
  }
}
