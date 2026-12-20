package com.example.ablafahida.ui.screens.chef

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.ErrorBanner
import com.example.ablafahida.ui.components.IconAvatar
import com.example.ablafahida.ui.components.OrderStatusChip
import com.example.ablafahida.ui.viewmodel.ChefViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChefDashboardScreen(
  viewModel: ChefViewModel,
  onBack: () -> Unit,
  onAddDish: () -> Unit,
  onEditDish: (String) -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
  val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

  Scaffold(
    topBar = { AblaTopBar(title = "لوحة الشيف", onBack = onBack) },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = onAddDish,
        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
        text = { Text("إضافة طبق") },
      )
    },
  ) { innerPadding ->
    PullToRefreshBox(
      isRefreshing = isRefreshing,
      onRefresh = viewModel::refresh,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
      item {
        ErrorBanner(message = errorMessage, onDismiss = viewModel::clearError)
      }

      // أرباح اليوم
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Text("إجمالي اليوم", style = MaterialTheme.typography.titleSmall)
            Text("${state.totalEarningsEgp} ج.م", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
          }
        }
      }

      // الطلبات الواردة
      item { Text("الطلبات", style = MaterialTheme.typography.titleLarge) }

      items(state.incomingOrders, key = { it.id }) { order ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("كود ${order.pickupCode} • ${order.totalEgp} ج.م", fontWeight = FontWeight.Bold)
              OrderStatusChip(order.status)
            }
            Text(order.items.joinToString(" • ") { "${it.quantity}× ${it.dish.name}" })
            if (order.isActive) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (order.status) {
                  OrderStatus.PENDING -> {
                    FilledTonalButton(onClick = { viewModel.setOrderStatus(order.id, OrderStatus.ACCEPTED) }, modifier = Modifier.weight(1f)) { Text("قبول") }
                    OutlinedButton(onClick = { viewModel.setOrderStatus(order.id, OrderStatus.REJECTED) }, modifier = Modifier.weight(1f)) { Text("رفض") }
                  }
                  OrderStatus.ACCEPTED -> {
                    FilledTonalButton(onClick = { viewModel.setOrderStatus(order.id, OrderStatus.READY) }, modifier = Modifier.fillMaxWidth()) { Text("جاهز") }
                  }
                  OrderStatus.READY -> {
                    FilledTonalButton(onClick = { viewModel.setOrderStatus(order.id, OrderStatus.PICKED_UP) }, modifier = Modifier.fillMaxWidth()) { Text("تم الاستلام") }
                  }
                  else -> Unit
                }
              }
            }
          }
        }
      }

      // إدارة الأطباق
      item { Text("أطباقي", style = MaterialTheme.typography.titleLarge) }

      items(state.myDishes, key = { it.id }) { dish ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconAvatar(icon = Icons.Filled.Restaurant, sizeDp = 42)
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(dish.name, fontWeight = FontWeight.Bold)
                Text("${dish.priceEgp} ج.م", color = MaterialTheme.colorScheme.primary)
              }
              IconButton(onClick = { onEditDish(dish.id) }) { Icon(Icons.Filled.Edit, contentDescription = "تعديل") }
              IconButton(onClick = { viewModel.deleteDish(dish.id) }) { Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(if (dish.isAvailableToday) "متاح اليوم" else "غير متاح اليوم", style = MaterialTheme.typography.labelLarge)
              Switch(checked = dish.isAvailableToday, onCheckedChange = { viewModel.toggleAvailability(dish.id) })
            }
          }
        }
      }
      }
    }
  }
}
