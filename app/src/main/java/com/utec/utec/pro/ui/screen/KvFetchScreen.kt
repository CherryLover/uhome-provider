package com.utec.utec.pro.ui.screen

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.utec.utec.pro.db.DatabaseHelper
import com.utec.utec.pro.db.bean.KvDo
import com.utec.utec.pro.ui.MainViewModel


@Composable
fun KvFetchScreen(viewModel: MainViewModel, navController: NavHostController) {
  viewModel.fetchRemoteAllKv()

  val kvList by viewModel.kvFetchListState.collectAsState()
  Column {
    Spacer(modifier = Modifier.height(10.dp))
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Outlined.ArrowBack, contentDescription = "Back",
        Modifier
          .padding(8.dp)
          .size(24.dp)
          .clickable {
            navController.popBackStack()
          }, tint = MaterialTheme.colorScheme.primary
      )
      Text(
        text = "KvConfig", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = MaterialTheme.typography.titleLarge.fontSize
      )
      Spacer(
        modifier = Modifier
          .padding(8.dp)
          .size(24.dp)
      )
    }
    if (kvList.isLoading) {
      Text("Loading...")
    } else {
      val data = kvList.data
      LazyColumn(Modifier.padding(8.dp)) {
        itemsIndexed(data) { index, kvDo ->
          if (index == 0) {
            Spacer(modifier = Modifier.height(10.dp))
          }
          KvPreviewCard(kvDo) {
            viewModel.useRemoteKv(it)
          }
          Spacer(modifier = Modifier.height(10.dp))
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KvPreviewCard(
  kv: KvDo, onUseClick: (KvDo) -> Unit
) {
  Log.d("KvCard", "${kv.key} ${kv.enable}");
  Card(
    modifier = Modifier.fillMaxWidth(),
    enabled = kv.enable,
    onClick = {

    },
  ) {
    Row(
      Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically
    ) {
      Column(Modifier.weight(1f)) {
        Text(
          text = kv.key, Modifier.padding(10.dp), textAlign = TextAlign.Start, fontSize = 20.sp
        )
        Text(
          text = kv.desc, Modifier.padding(start = 10.dp)
        )
        Text(
          text = kv.value,
          Modifier
            .padding(10.dp)
            .height(36.dp), textAlign = TextAlign.Center, fontSize = 16.sp
        )
      }
      Column(
        Modifier
          .weight(1f)
          .padding(end = 10.dp), horizontalAlignment = Alignment.End
      ) {
        Button(onClick = {
          kv.enable = true
          onUseClick(kv)
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
          Text(text = "使用")
        }
      }
    }

  }
}

@Preview(backgroundColor = 0xFFFFFF, showBackground = true)
@Composable
private fun KvFetchPagePreview() {
  KvPreviewCard(KvDo("debug_camera_event_id_show", "value4", DatabaseHelper.KV_TYPE_STRING, "Desc4"), {

  })
}