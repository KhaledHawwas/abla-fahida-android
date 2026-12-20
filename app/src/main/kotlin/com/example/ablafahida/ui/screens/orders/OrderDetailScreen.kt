package com.example.ablafahida.ui.screens.orders

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.ImpactBannerChip
import com.example.ablafahida.ui.viewmodel.OrdersViewModel

@Composable
fun OrderDetailScreen(
  orderId: String,
  viewModel: OrdersViewModel,
  onBack: () -> Unit,
  onOpenChat: (String) -> Unit,
) {
  val flow = remember(orderId) { viewModel.observeOrder(orderId) }
  val order by flow.collectAsStateWithLifecycle(initialValue = null)

  var appeared by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { appeared = true }
  val checkScale by animateFloatAsState(
    targetValue = if (appeared) 1f else 0.4f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "check_pop",
  )

  Scaffold(
    topBar = { AblaTopBar(title = "تفاصيل الطلب", onBack = onBack) },
  ) { innerPadding ->
    val currentOrder = order
    if (currentOrder == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("الطلب غير موجود")
      }
      return@Scaffold
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Pickup Code Hero Card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .scale(checkScale)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(32.dp),
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "كود الاستلام الخاص بك",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = currentOrder.pickupCode,
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "ميعاد الاستلام: ${currentOrder.pickupTimeSlot} • ${currentOrder.area}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      // 4-step status tracker
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = "تتبّع حالة الطلب 📍",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            val progressSteps = listOf(
              OrderStatus.PENDING,
              OrderStatus.ACCEPTED,
              OrderStatus.READY,
              OrderStatus.PICKED_UP,
            )
            progressSteps.forEach { step ->
              val isDone = currentOrder.status.stepIndex >= 0 && step.stepIndex <= currentOrder.status.stepIndex
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                      if (isDone) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    ),
                  contentAlignment = Alignment.Center,
                ) {
                  if (isDone) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSecondary,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = step.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                    color = if (isDone) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            if (currentOrder.isActive) {
              OutlinedButton(
                onClick = { viewModel.advanceStatus(currentOrder.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
              ) {
                Text("محاكاة انتقال الطلب للمرحلة التالية ⏭️")
              }
            }
          }
        }
      }

      // Items & impact
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "ملخص الطلب من ${currentOrder.motherName} ${currentOrder.motherEmoji}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            currentOrder.items.forEach { item ->
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${item.quantity}× ${item.dish.name}", style = MaterialTheme.typography.bodyMedium)
                Text("${item.lineTotalEgp} ج.م", fontWeight = FontWeight.SemiBold)
              }
            }
            if (currentOrder.note.isNotBlank()) {
              Text(
                text = "ملاحظتك: ${currentOrder.note}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            ImpactBannerChip(
              text = "إجمالي ${currentOrder.totalEgp} ج.م • منها ${currentOrder.motherShareEgp} ج.م للأم 💚",
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      // Chat shortcut
      item {
        Button(
          onClick = { onOpenChat(currentOrder.motherId) },
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
          shape = RoundedCornerShape(16.dp),
        ) {
          Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text("مراسلة ${currentOrder.motherName}")
        }
      }
    }
  }
}
