package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.utec.utec.pro.ui.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel, navController: NavHostController, openFilePicker: () -> Unit) {
  Column(Modifier.padding(8.dp)) {
    Row {
      Text(
        text = "Uhome Provider",
        modifier = Modifier.weight(1f),
        textAlign = TextAlign.Center,
        fontSize = MaterialTheme.typography.titleLarge.fontSize
      )
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(text = "备份与恢复")
    Row {
      Button(onClick = {
        viewModel.exportConfig()
      }) {
        Text(text = "导出")
      }
      Spacer(modifier = Modifier.width(10.dp))
      Button(onClick = {
        openFilePicker()
      }) {
        Text(text = "导入")
      }
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(text = "行为配置")
    Button(modifier = Modifier.fillMaxWidth(), onClick = {
      navController.navigate("userScreen")
    }) {
      Text(text = "用户配置")
    }
    Spacer(modifier = Modifier.height(10.dp))
    Button(modifier = Modifier.fillMaxWidth(), onClick = {
      navController.navigate("apScreen")
    }) {
      Text(text = "AP 配置")
    }
    Spacer(modifier = Modifier.height(10.dp))
    Button(modifier = Modifier.fillMaxWidth(), onClick = {
      navController.navigate("kvScreen")
    }) {
      Text(text = "KV 配置")
    }
    Spacer(modifier = Modifier.height(10.dp))
    Button(modifier = Modifier.fillMaxWidth(), onClick = {
      navController.navigate("projectList")
    }) {
      Text(text = "打包记录")
    }
  }
}