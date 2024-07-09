package com.utec.utec.pro

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.ui.ApUserConfig
import com.utec.utec.pro.ui.MainViewModel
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
          Column {
            Row {
              Button(onClick = {
                viewmodel.exportConfig()
              }) {
                Text(text = "导出")
              }
              Button(onClick = {
                openFilePicker()
              }) {
                Text(text = "导入")
              }
            }
            DbList(viewmodel)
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
private fun DbList(viewModel: MainViewModel) {
  val apList by viewModel.apState.collectAsState()
  val userList by viewModel.userState.collectAsState()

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

  val userConfig = ApUserConfig(
    title = "User",
    list = if (apList.isLoading) emptyList() else userList.data.map {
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

  Row(modifier = Modifier.fillMaxSize()) {
    UserApList(
      Modifier
        .weight(1f)
        .padding(8.dp), userConfig)
    UserApList(
      Modifier
        .weight(1f)
        .padding(8.dp), apConfig)
  }
}

@Composable
private fun UserApList(
  modifier: Modifier,
  config: ApUserConfig<ApDo>
) {

  var ssid by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  val isEnable = ssid.isNotEmpty() && password.isNotEmpty()

  Column(modifier) {
    Text(
      text = config.title,
      modifier = Modifier.fillMaxWidth(),
      textAlign = TextAlign.Center,
      fontSize = MaterialTheme.typography.titleLarge.fontSize
    )

    Spacer(modifier = Modifier.height(20.dp))
    OutlinedTextField(value = ssid, onValueChange = {
      ssid = it
    }, placeholder = {
      Text(text = config.apHint)
    }, maxLines = 1, keyboardOptions = KeyboardOptions.Default.copy(imeAction = androidx.compose.ui.text.input.ImeAction.Next)
    )
    Spacer(modifier = Modifier.height(10.dp))
    OutlinedTextField(value = password, onValueChange = {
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

@Composable
fun ApCard(modifier: Modifier = Modifier, ap: ApDo, usedClick: () -> Unit, deleteClick: () -> Unit) {
  Card(
  ) {
    Row(
      modifier = modifier
        .fillMaxWidth()
        .padding(10.dp), verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(text = ap.id.toString(), fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, color = Color.Red.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = ap.ssid)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = ap.pwd, maxLines = 2, overflow = TextOverflow.Ellipsis)
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        if (ap.current == 1) {
          Button(enabled = false, onClick = { /*TODO*/ }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
            Text(text = "停用")
          }
        } else {
          Button(onClick = { usedClick() }) {
            Text(text = "使用")
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = { deleteClick() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
          Text(text = "删除")
        }
      }
    }
  }
}

@Composable
private fun UserList(modifier: Modifier) {
  Column(modifier) {
    Text(text = "UserList")
    Text(text = "UserList")
  }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(
    text = "Hello $name!", modifier = modifier
  )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
  UhomeProviderTheme {
//    Greeting("Android")
//    DbList()
//    ApCard(ap = ApDo(1, "ssid1", "pwd1", 1))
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
    UserApList(Modifier.fillMaxSize(), apConfig)
  }
}