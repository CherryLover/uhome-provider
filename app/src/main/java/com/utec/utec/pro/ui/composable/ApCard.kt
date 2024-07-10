package com.utec.utec.pro.ui.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.utec.utec.pro.db.bean.ApDo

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