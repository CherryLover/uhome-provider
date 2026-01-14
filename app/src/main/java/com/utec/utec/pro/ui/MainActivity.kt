package com.utec.utec.pro.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.utec.utec.pro.db.bean.ApDo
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


class MainActivity : ComponentActivity() {

  private val viewmodel by viewModels<MainViewModel>()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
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
          ComposeNavigation(viewmodel) {
            openFilePicker()
          }
        }
      }
    }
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
}

@Composable
fun ComposeNavigation(viewModel: MainViewModel, openFilePicker: () -> Unit) {
  val navController = rememberNavController()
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