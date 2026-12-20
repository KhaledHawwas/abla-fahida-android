package com.example.ablafahida.ui.screens.chef

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.OrderStatusChip
import com.example.ablafahida.ui.viewmodel.ChefViewModel

@Composable
fun ChefDashboardScreen(
  viewModel: ChefViewModel,
  onBack: () -> Unit,
  onAddDish: () -> Unit,
  onEditDish: (String) -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val animatedEarnings by animateIntAsState(state.totalEarningsEgp, label = "chef_earnings")

  Scaffold(
    topBar = {
      AblaTopBar(
        title = state.kitchen.kitchenName.ifBlank { "لوحة الأم الشيف 👩‍🍳" },
        onBack = onBack,
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = onAddDish,
        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
        text = { Text("إضافة طبق") },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Earnings card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "أرباحك الصافية (85%) 💚",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "$animatedEarnings ج.م",
              style = MaterialTheme.typography.displaySmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "${state.incomingOrders.size} طلبات واردة • ${state.availableDishesCount} أطباق متاحة اليوم",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }

      // Incoming orders
      item {
        Text(
          text = "الطلبات الواردة 📦",
          style = MaterialTheme.typography.titleLarge,
        )
      }

      if (state.incomingOrders.isEmpty()) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = "مفيش طلبات واردة حالياً. أضيفي أطباقك المتاحة اليوم عشان تبدأي تستقبلي طلبات!",
              modifier = Modifier.padding(16.dp),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      } else {
        items(state.incomingOrders, key = { it.id }) { order ->
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "كود ${order.pickupCode} • ${order.pickupTimeSlot}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                OrderStatusChip(order.status)
              }
              Text(
                text = order.items.joinToString(" • ") { "${it.quantity}× ${it.dish.name}" },
                style = MaterialTheme.typography.bodyMedium,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "صافي ربحك: ${order.motherShareEgp} ج.م",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
              if (order.isActive) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  when (order.status) {
                    OrderStatus.PENDING -> {
                      FilledTonalButton(
                        onClick = { viewModel.setOrderStatus(order.id, OrderStatus.ACCEPTED) },
                        modifier = Modifier.weight(1f),
                      ) { Text("قبول ✅") }
                      OutlinedButton(
                        onClick = { viewModel.setOrderStatus(order.id, OrderStatus.REJECTED) },
                        modifier = Modifier.weight(1f),
                      ) { Text("رفض ❌") }
                    }
                    OrderStatus.ACCEPTED -> {
                      FilledTonalButton(
                        onClick = { viewModel.setOrderStatus(order.id, OrderStatus.READY) },
                        modifier = Modifier.fillMaxWidth(),
                      ) { Text("الأكل جاهز للاستلام 🍲") }
                    }
                    OrderStatus.READY -> {
                      FilledTonalButton(
                        onClick = { viewModel.setOrderStatus(order.id, OrderStatus.PICKED_UP) },
                        modifier = Modifier.fillMaxWidth(),
                      ) { Text("تم الاستلام 🎉") }
                    }
                    else -> Unit
                  }
                }
              }
            }
          }
        }
      }

      // Dishes management
      item {
        Text(
          text = "إدارة أكلات مطبخي 🍲",
          style = MaterialTheme.typography.titleLarge,
        )
      }

      if (state.myDishes.isEmpty()) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = "لسه مضفتيش أطباق. اضغطي على زر (إضافة طبق) تحت لإضافة أول أكلة في مطبخك!",
              modifier = Modifier.padding(16.dp),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      } else {
        items(state.myDishes, key = { it.id }) { dish ->
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(dish.emoji, fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${dish.priceEgp} ج.م • ${dish.servings}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                IconButton(onClick = { onEditDish(dish.id) }) {
                  Icon(Icons.Filled.Edit, contentDescription = "تعديل")
                }
                IconButton(onClick = { viewModel.deleteDish(dish.id) }) {
                  Icon(
                    Icons.Filled.Delete,
                    contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.error,
                  )
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (dish.isAvailableToday) "متاح للحجز النهارده ✅" else "غير متاح اليوم",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (dish.isAvailableToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Switch(
                  checked = dish.isAvailableToday,
                  onCheckedChange = { viewModel.toggleAvailability(dish.id) },
                )
              }
            }
          }
        }
      }
    }
  }
}
