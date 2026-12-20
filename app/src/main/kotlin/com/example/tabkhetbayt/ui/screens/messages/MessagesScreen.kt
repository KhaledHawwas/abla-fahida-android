package com.example.tabkhetbayt.ui.screens.messages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tabkhetbayt.ui.components.IconAvatar
import com.example.tabkhetbayt.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
  viewModel: CustomerViewModel,
  onOpenChat: (String) -> Unit,
) {
  val threads by viewModel.chatThreads.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

  Column(modifier = Modifier.fillMaxSize()) {
    Text("الرسائل", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))

    PullToRefreshBox(
      isRefreshing = isRefreshing,
      onRefresh = viewModel::refresh,
      modifier = Modifier.fillMaxSize(),
    ) {
      if (threads.isEmpty()) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
          item {
            Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
              Text("لا توجد رسائل", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(threads, key = { it.motherId }) { thread ->
            Card(
              modifier = Modifier.fillMaxWidth().clickable { onOpenChat(thread.motherId) },
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconAvatar(sizeDp = 48)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(thread.motherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Text(thread.lastMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
        }
      }
    }
  }
}
