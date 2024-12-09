package com.utec.utec.pro.ui.composable

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utec.utec.pro.db.DatabaseHelper
import com.utec.utec.pro.db.bean.KvDo

/**
 * @description
 * @author: Created jiangjiwei in 2024/8/19 16:58
 */
@Composable
fun KvPage(
  modifier: Modifier = Modifier,
  list: List<KvDo> = mutableListOf(),
  onSaveClick: (KvDo) -> Unit,
  onUpdateClick: (KvDo) -> Unit,
  onDeleteClick: (KvDo) -> Unit,
  onBackClick: () -> Unit,
  onFetchClick:()-> Unit
) {
  Column(modifier) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Outlined.ArrowBack, contentDescription = "Back",
        Modifier
          .padding(8.dp)
          .size(24.dp)
          .clickable {
            onBackClick()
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


    Column(Modifier.padding(top = 20.dp)) {
      var inputKey by remember { mutableStateOf("") }
      var inputValue by remember { mutableStateOf("") }
      var inputType by remember { mutableStateOf(DatabaseHelper.KV_TYPE_STRING) }
      var inputDesc by remember { mutableStateOf("") }
      val typeEnable by remember {
        mutableStateOf(false)
      }
      OutlinedTextField(
        value = inputKey,
        modifier = Modifier.fillMaxWidth(),
        onValueChange = {
          inputKey = it
        },
        placeholder = {
          Text(text = "Key: 代码里设置的")
        },
        maxLines = 1,
        keyboardOptions = KeyboardOptions.Default.copy(
          imeAction = androidx.compose.ui.text.input.ImeAction.Next,
          keyboardType = androidx.compose.ui.text.input.KeyboardType.Ascii
        )
      )
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(value = inputDesc, modifier = Modifier.fillMaxWidth(), onValueChange = {
        inputDesc = it
      }, placeholder = {
        Text(text = "描述内容")
      }, maxLines = 1, keyboardOptions = KeyboardOptions.Default.copy(imeAction = androidx.compose.ui.text.input.ImeAction.Next)
      )
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = inputValue,
        modifier = Modifier.fillMaxWidth(),
        onValueChange = {
          inputValue = it
        },
        placeholder = {
          Text(text = "值")
        },
        maxLines = 1,
        keyboardOptions = KeyboardOptions.Default.copy(
          imeAction = androidx.compose.ui.text.input.ImeAction.Done,
          keyboardType = androidx.compose.ui.text.input.KeyboardType.Ascii
        )
      )
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = inputType,
        modifier = Modifier.fillMaxWidth(),
        onValueChange = {
          inputType = it
        },
        placeholder = {
          Text(text = "类型")
        },
        maxLines = 1,
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
        enabled = typeEnable
      )
      Spacer(modifier = Modifier.height(20.dp))
      Row {
        Button(
          onClick = {
            onFetchClick()
            inputKey = ""
            inputValue = ""
            inputDesc = ""
          }, enabled = true
        ) {
          Text(text = "获取")
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
          onClick = {
            onSaveClick(KvDo(inputKey, inputValue, inputType, inputDesc))
            inputKey = ""
            inputValue = ""
            inputDesc = ""
          }, enabled = inputKey.isNotEmpty() && inputValue.isNotEmpty() && inputDesc.isNotEmpty()
        ) {
          Text(text = "添加")
        }
      }
    }


    LazyColumn {
      itemsIndexed(list, key = { idx, kv ->
        idx
      }) { idx, kv ->
        if (idx == 0) {
          Spacer(modifier = Modifier.height(10.dp))
        }
        KvCard(kv, onUpdateClick, onDeleteClick)
        Spacer(modifier = Modifier.height(10.dp))
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KvCard(kv: KvDo,
           onUpdateClick: (KvDo) -> Unit,
           onDeleteClick: (KvDo) -> Unit,) {
  Log.d("KvCard", "${kv.key} ${kv.enable}");
  Card(
    modifier = Modifier.fillMaxWidth(),
    enabled = kv.enable,
    onClick = {

    },
  ) {
    Row(Modifier.fillMaxSize(),
      verticalAlignment = Alignment.CenterVertically) {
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
          .padding(end = 10.dp),
        horizontalAlignment = Alignment.End
      ) {
        if (kv.enable) {
          Button(onClick = {
            kv.enable = false
            onUpdateClick(kv)
          },colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
            Text(text = "禁用")
          }
        } else {
          Button(onClick = {
            kv.enable = true
            onUpdateClick(kv)
          }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text(text = "启用")
          }
        }
        Button(onClick = {
          onDeleteClick(kv)
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
          Text(text = "删除")
        }
      }
    }

  }
}

@Preview(backgroundColor = 0xFFFFFF, showBackground = true)
@Composable
private fun KvPagePreview() {
  val testList = mutableListOf<KvDo>()
  testList.add(KvDo("key1", "value1", DatabaseHelper.KV_TYPE_CHECK, "Desc1"))
  testList.add(KvDo("key2", "value2", DatabaseHelper.KV_TYPE_RADIO, "Desc2", false))
  testList.add(KvDo("key3", "value3", DatabaseHelper.KV_TYPE_INT, "Desc3"))
  testList.add(KvDo("key4", "value4", DatabaseHelper.KV_TYPE_STRING, "Desc4"))
  KvPage(list = testList, onSaveClick = { saveKv ->

  }, onUpdateClick = {

  }, onDeleteClick = {

  }, onBackClick = {

  }, onFetchClick = {

  })
}