package com.utec.utec.pro.ui.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.utec.utec.pro.db.bean.ProjectDo

/**
 * 项目卡片组件
 */
@Composable
fun ProjectCard(project: ProjectDo, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
      .clickable(onClick = onClick)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = project.jobName,
        style = MaterialTheme.typography.titleMedium
      )
      Text(
        text = "构建次数: ${project.buildCount}",
        style = MaterialTheme.typography.bodyMedium
      )
      Text(
        text = "最新构建: #${project.latestBuildNumber}",
        style = MaterialTheme.typography.bodyMedium
      )
      Text(
        text = "更新时间: ${project.latestBuildTime}",
        style = MaterialTheme.typography.bodySmall
      )
    }
  }
}
