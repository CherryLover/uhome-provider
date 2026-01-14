package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.utec.utec.pro.ui.MainViewModel
import com.utec.utec.pro.ui.composable.ProjectCard

/**
 * 项目列表页面
 */
@Composable
fun ProjectListScreen(
  viewModel: MainViewModel,
  navController: NavHostController
) {
  LaunchedEffect(Unit) {
    viewModel.fetchProjects()
  }

  val projectsState by viewModel.projectsState.collectAsState()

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
      Text("项目列表", style = MaterialTheme.typography.titleLarge)
      IconButton(onClick = { viewModel.fetchProjects() }) {
        Icon(Icons.Default.Refresh, contentDescription = "刷新")
      }
    }

    // 加载中或列表
    if (projectsState.isLoading && projectsState.data.isEmpty()) {
      CircularProgressIndicator(
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(top = 32.dp)
      )
    } else if (projectsState.data.isEmpty()) {
      Text(
        text = "暂无项目数据",
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(top = 32.dp),
        style = MaterialTheme.typography.bodyLarge
      )
    } else {
      LazyColumn {
        items(projectsState.data) { project ->
          ProjectCard(project) {
            navController.navigate("buildList/${project.jobName}")
          }
        }
      }
    }
  }
}
