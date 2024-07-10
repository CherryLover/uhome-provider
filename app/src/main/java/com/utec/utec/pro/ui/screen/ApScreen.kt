package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.utec.utec.pro.ui.ApUserConfig
import com.utec.utec.pro.ui.MainViewModel
import com.utec.utec.pro.ui.composable.UserApList


@Composable
fun ApScreen(viewModel: MainViewModel, navController: NavHostController) {
  val apList by viewModel.apState.collectAsState()

  val apConfig = ApUserConfig(
    title = "AP",
    list = if (apList.isLoading) emptyList() else apList.data,
    apHint = "AP SSID",
    pwdHint = "AP PWD",
    saveClickInvoke = { ssid, pwd, used ->
      viewModel.addAp(ssid, pwd, used)
    },
    usedClickInvoke = {
      viewModel.changeApUsed(it)
    },
    deleteClickInvoke = {
      viewModel.deleteAp(it)
    }
  )

  Row(modifier = Modifier.fillMaxSize()) {
    UserApList(
      Modifier
        .weight(1f)
        .padding(8.dp), apConfig
    ) {
      navController.popBackStack()
    }
  }
}