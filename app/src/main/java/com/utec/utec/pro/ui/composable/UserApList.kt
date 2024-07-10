package com.utec.utec.pro.ui.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.unit.dp
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.ui.ApUserConfig

@Composable
fun UserApList(
  modifier: Modifier,
  config: ApUserConfig<ApDo>,
  onBackClick: () -> Unit
) {

  var ssid by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  val isEnable = ssid.isNotEmpty() && password.isNotEmpty()

  Column(modifier) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Outlined.ArrowBack, contentDescription = "Back", Modifier
          .padding(8.dp)
          .size(24.dp)
          .clickable {
            onBackClick()
          }, tint = MaterialTheme.colorScheme.primary
      )
      Text(
        text = config.title,
        modifier = Modifier.weight(1f),
        textAlign = TextAlign.Center,
        fontSize = MaterialTheme.typography.titleLarge.fontSize
      )
      Spacer(
        modifier = Modifier
          .padding(8.dp)
          .size(24.dp)
      )
    }


    Spacer(modifier = Modifier.height(20.dp))
    OutlinedTextField(
      value = ssid, modifier = Modifier.fillMaxWidth(), onValueChange = {
        ssid = it
      }, placeholder = {
        Text(text = config.apHint)
      }, maxLines = 1, keyboardOptions = KeyboardOptions.Default.copy(imeAction = androidx.compose.ui.text.input.ImeAction.Next)
    )
    Spacer(modifier = Modifier.height(10.dp))
    OutlinedTextField(
      value = password, modifier = Modifier.fillMaxWidth(), onValueChange = {
        password = it
      }, placeholder = {
        Text(text = config.pwdHint)
      }, maxLines = 1, keyboardOptions = KeyboardOptions.Default.copy(imeAction = androidx.compose.ui.text.input.ImeAction.Done)
    )
    Spacer(modifier = Modifier.height(20.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      var addAndUsed by remember { mutableStateOf(true) }
      Checkbox(checked = addAndUsed, onCheckedChange = {
        addAndUsed = it
      })
      Text(text = "马上用")
      Spacer(modifier = Modifier.weight(1f))
      Button(onClick = {
//        saveCLick(ssid.trim(), password.trim(), addAndUsed)
        config.saveClickInvoke(ssid.trim(), password.trim(), addAndUsed)
        ssid = ""
        password = ""
      }, enabled = isEnable) {
        Text(text = "添加")
      }
    }

    Spacer(modifier = Modifier.height(20.dp))
    if (config.list.isEmpty()) {
      Text(text = "没有数据，请添加", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    } else {
      LazyColumn {
        items(config.list) { ap ->
          ApCard(ap = ap, usedClick = {
            config.usedClickInvoke(ap.id)
          }) {
            config.deleteClickInvoke(ap.id)
          }
          Spacer(modifier = Modifier.height(10.dp))
        }
      }
    }
  }
}