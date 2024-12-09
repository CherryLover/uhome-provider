package com.utec.utec.pro.ui.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelLazy
import androidx.navigation.NavHostController
import com.utec.utec.pro.db.bean.KvDo
import com.utec.utec.pro.ui.ApUserConfig
import com.utec.utec.pro.ui.MainViewModel
import com.utec.utec.pro.ui.composable.KvPage
import com.utec.utec.pro.ui.composable.UserApList


@Composable
fun KvScreen(viewModel: MainViewModel, navController: NavHostController) {
  viewModel.fetchAllKv()

  val kvList by viewModel.kvListState.collectAsState()

  Row(modifier = Modifier.fillMaxSize()) {
    KvPage(
      Modifier
        .weight(1f)
        .padding(8.dp),
      if (kvList.isLoading) emptyList() else kvList.data,
      {
        viewModel.addKv(it)
        viewModel.fetchAllKv()
      },
      {
        viewModel.updateKv(it)
        viewModel.fetchAllKv()
      },
      {
        viewModel.deleteKv(it.key)
        viewModel.fetchAllKv()
      },
      {
        navController.popBackStack()
      }, {
        navController.navigate("kvScreen_fetch")
      }
    )
  }
}