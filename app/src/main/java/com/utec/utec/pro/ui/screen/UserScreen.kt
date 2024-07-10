package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.ui.ApUserConfig
import com.utec.utec.pro.ui.MainViewModel
import com.utec.utec.pro.ui.composable.UserApList

@Composable
fun UserScreen(viewModel: MainViewModel, navController: NavHostController) {
  val userList by viewModel.userState.collectAsState()
  val userConfig = ApUserConfig(
    title = "User",
    list = if (userList.isLoading) emptyList() else userList.data.map {
      ApDo(it.id, it.name, it.pwd, it.current)
    },
    apHint = "User Name",
    pwdHint = "User PWD",
    saveClickInvoke = { ssid, pwd, used ->
      viewModel.addUser(ssid, pwd, used)
    },
    usedClickInvoke = {
      viewModel.changeUserUsed(it)
    },
    deleteClickInvoke = {
      viewModel.deleteUser(it)
    }
  )
  UserApList(
    Modifier
      .padding(8.dp), userConfig
  ) {
    navController.popBackStack()
  }
}