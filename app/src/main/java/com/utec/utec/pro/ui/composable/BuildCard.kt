package com.utec.utec.pro.ui.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.utec.utec.pro.db.bean.BuildDo

/**
 * 构建记录卡片组件
 */
@Composable
fun BuildCard(build: BuildDo, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
      .clickable(onClick = onClick)
  ) {
    Row(modifier = Modifier.padding(16.dp)) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "v${build.versionName} #${build.buildNumber}",
          style = MaterialTheme.typography.titleMedium
        )
        Text(
          text = build.gitBranch,
          style = MaterialTheme.typography.bodySmall
        )
        Text(
          text = build.uploadTime,
          style = MaterialTheme.typography.bodySmall
        )
        if (build.feature.isNotEmpty()) {
          Text(
            text = "特性: ${build.feature}",
            style = MaterialTheme.typography.bodySmall
          )
        }
      }

      // 构建类型标签
      Box(
        modifier = Modifier
          .background(
            when (build.buildType) {
              "release" -> Color(0xFF4CAF50)
              "beta" -> Color(0xFFFFC107)
              "debug" -> Color(0xFF9E9E9E)
              else -> Color.Gray
            }
          )
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Text(
          text = build.buildType,
          color = Color.White,
          style = MaterialTheme.typography.labelSmall
        )
      }
    }
  }
}
