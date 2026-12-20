package com.example.ablafahida.ui.screens.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.validation.ApiValidators
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.ErrorBanner
import com.example.ablafahida.ui.viewmodel.CustomerViewModel
import kotlinx.coroutines.delay

@Composable
fun ChatScreen(
  motherId: String,
  viewModel: CustomerViewModel,
  onBack: () -> Unit,
) {
  val thread by remember(motherId) { viewModel.observeChat(motherId) }
    .collectAsStateWithLifecycle(initialValue = null)
  val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
  var draft by remember { mutableStateOf("") }

  // تحديث الرسائل تلقائياً كل 5 ثوانٍ عند الاتصال بالسيرفر
  LaunchedEffect(motherId) {
    while (true) {
      viewModel.refreshChat(motherId)
      delay(5_000)
    }
  }

  Scaffold(
    topBar = { AblaTopBar(title = thread?.motherName ?: "المحادثة", onBack = onBack) },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding(),
    ) {
      ErrorBanner(
        message = errorMessage,
        onDismiss = viewModel::clearError,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      )
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(thread?.messages.orEmpty(), key = { it.id }) { msg ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (msg.isFromCustomer) Arrangement.Start else Arrangement.End,
          ) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (msg.isFromCustomer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.widthIn(max = 280.dp),
            ) {
              Text(
                text = msg.text,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                color = if (msg.isFromCustomer) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { if (it.length <= ApiValidators.MESSAGE_MAX) draft = it },
          modifier = Modifier.weight(1f),
          placeholder = { Text("اكتب رسالة...") },
          shape = RoundedCornerShape(24.dp),
          singleLine = true,
        )
        Spacer(Modifier.width(8.dp))
        FilledIconButton(
          onClick = {
            if (ApiValidators.validateMessage(draft) == null) {
              viewModel.sendMessage(motherId, draft)
              draft = ""
            }
          },
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال")
        }
      }
    }
  }
}
