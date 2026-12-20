package com.example.ablafahida.ui.screens.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
  orderId: String,
  viewModel: CustomerViewModel,
  onBack: () -> Unit,
  onOpenChat: (String) -> Unit,
) {
  val order by remember(orderId) { viewModel.observeOrder(orderId) }
    .collectAsStateWithLifecycle(initialValue = null)
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

  Scaffold(
    topBar = { AblaTopBar(title = "تفاصيل الطلب", onBack = onBack) },
  ) { innerPadding ->
    val current = order
    if (current == null) {
      Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("الطلب غير موجود")
      }
      return@Scaffold
    }

    PullToRefreshBox(
      isRefreshing = isRefreshing,
      onRefresh = viewModel::refresh,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
      // كود الاستلام
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("كود الاستلام", style = MaterialTheme.typography.labelLarge)
            Text(current.pickupCode, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
            Text("${current.pickupTimeSlot} • ${current.area}", style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      // تتبع حالة الطلب
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("حالة الطلب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val steps = listOf(OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.READY, OrderStatus.PICKED_UP)
            steps.forEach { step ->
              val isDone = current.status.stepIndex >= 0 && step.stepIndex <= current.status.stepIndex
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isDone) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant),
                  contentAlignment = Alignment.Center,
                ) {
                  if (isDone) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(step.label, fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal)
              }
            }
          }
        }
      }

      // الأصناف
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("الأصناف من ${current.motherName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            current.items.forEach { item ->
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${item.quantity}× ${item.dish.name}")
                Text("${item.lineTotalEgp} ج.م", fontWeight = FontWeight.SemiBold)
              }
            }
            if (current.note.isNotBlank()) {
              Text("ملاحظة: ${current.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Text("الإجمالي: ${current.totalEgp} ج.م", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
          }
        }
      }

      item {
        Button(
          onClick = { onOpenChat(current.motherId) },
          modifier = Modifier.fillMaxWidth().height(50.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("مراسلة ${current.motherName}")
        }
      }
      }
    }
  }
}
