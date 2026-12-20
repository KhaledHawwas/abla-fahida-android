package com.example.tabkhetbayt.ui.screens.orders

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tabkhetbayt.data.model.Order
import com.example.tabkhetbayt.ui.components.OrderStatusChip
import com.example.tabkhetbayt.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
  viewModel: CustomerViewModel,
  onOrderClick: (String) -> Unit,
) {
  val allOrders by viewModel.orders.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
  var selectedTab by remember { mutableIntStateOf(0) }

  val active = allOrders.filter { it.isActive }
  val past = allOrders.filterNot { it.isActive }
  val shown = if (selectedTab == 0) active else past

  Column(modifier = Modifier.fillMaxSize()) {
    Text(
      text = "طلباتي",
      style = MaterialTheme.typography.headlineSmall,
      modifier = Modifier.padding(16.dp),
    )

    SecondaryTabRow(selectedTabIndex = selectedTab) {
      Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("حالية (${active.size})") })
      Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("سابقة (${past.size})") })
    }

    PullToRefreshBox(
      isRefreshing = isRefreshing,
      onRefresh = viewModel::refresh,
      modifier = Modifier.fillMaxSize(),
    ) {
      if (shown.isEmpty()) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
          item {
            Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
              Text("لا توجد طلبات", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(shown, key = { it.id }) { order ->
            OrderCard(order = order, onClick = { onOrderClick(order.id) })
          }
        }
      }
    }
  }
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(order.motherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OrderStatusChip(order.status)
      }
      Text(order.items.joinToString(" • ") { "${it.quantity}× ${it.dish.name}" }, style = MaterialTheme.typography.bodyMedium)
      Spacer(Modifier.height(2.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("كود الاستلام: ${order.pickupCode}", style = MaterialTheme.typography.labelLarge)
        Text("${order.totalEgp} ج.م", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
      }
    }
  }
}
