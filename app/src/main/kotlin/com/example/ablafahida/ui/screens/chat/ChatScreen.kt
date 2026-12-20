package com.example.ablafahida.ui.screens.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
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
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.viewmodel.MessagesViewModel

private val quickReplies = listOf(
  "هل الأكل فيه شطة؟",
  "ممكن أقلل الملح؟",
  "الأكل هيكون جاهز إمتى؟",
)

@Composable
fun ChatScreen(
  motherId: String,
  viewModel: MessagesViewModel,
  onBack: () -> Unit,
) {
  val threadFlow = remember(motherId) { viewModel.observeThread(motherId) }
  val thread by threadFlow.collectAsStateWithLifecycle(initialValue = null)
  var draft by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(motherId) {
    viewModel.markAsRead(motherId)
    // Poll every 5 seconds when connected to REST backend
    while (true) {
      viewModel.refreshChat(motherId)
      kotlinx.coroutines.delay(5_000)
    }
  }

  LaunchedEffect(thread?.messages?.size, thread?.isMotherTyping) {
    val count = thread?.messages?.size ?: 0
    if (count > 0) {
      listState.animateScrollToItem(count - 1)
    }
  }

  Scaffold(
    topBar = {
      AblaTopBar(
        title = "${thread?.motherEmoji ?: "🍲"} ${thread?.motherName ?: "المحادثة"}",
        onBack = onBack,
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding(),
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val messages = thread?.messages.orEmpty()
        if (messages.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "ابدأ المحادثة مع ${thread?.motherName ?: "الأم"} واسأل عن المكونات أو أي تعديل تحبه 🍲",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }

        items(messages, key = { it.id }) { msg ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (msg.isFromCustomer) Arrangement.Start else Arrangement.End,
          ) {
            Surface(
              shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (msg.isFromCustomer) 4.dp else 18.dp,
                bottomEnd = if (msg.isFromCustomer) 18.dp else 4.dp,
              ),
              color = if (msg.isFromCustomer) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.surfaceVariant
              },
              modifier = Modifier.widthIn(max = 290.dp),
            ) {
              Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                  text = msg.text,
                  style = MaterialTheme.typography.bodyMedium,
                  color = if (msg.isFromCustomer) {
                    MaterialTheme.colorScheme.onPrimary
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = msg.timeLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (msg.isFromCustomer) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                )
              }
            }
          }
        }

        item {
          AnimatedVisibility(visible = thread?.isMotherTyping == true) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = "${thread?.motherName ?: "الأم"} تكتب الآن...",
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
        }
      }

      // Quick chips
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(quickReplies) { suggestion ->
          AssistChip(
            onClick = { viewModel.sendMessage(motherId, suggestion) },
            label = { Text(suggestion) },
          )
        }
      }

      // Input bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          modifier = Modifier.weight(1f),
          placeholder = { Text("اكتب رسالتك هنا...") },
          shape = RoundedCornerShape(24.dp),
          maxLines = 3,
        )
        Spacer(modifier = Modifier.width(8.dp))
        FilledIconButton(
          onClick = {
            if (draft.isNotBlank()) {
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
