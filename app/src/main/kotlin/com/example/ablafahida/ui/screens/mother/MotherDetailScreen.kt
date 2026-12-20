package com.example.ablafahida.ui.screens.mother

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.IconAvatar
import com.example.ablafahida.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotherDetailScreen(
  motherId: String,
  viewModel: CustomerViewModel,
  onBack: () -> Unit,
  onOpenChat: (String) -> Unit,
  onOpenBasket: () -> Unit,
) {
  val mother by remember(motherId) { viewModel.observeMother(motherId) }
    .collectAsStateWithLifecycle(initialValue = null)
  val dishes by remember(motherId) { viewModel.observeDishes(motherId) }
    .collectAsStateWithLifecycle(initialValue = emptyList())
  val basket by viewModel.basket.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

  val myBasket = basket.filter { it.dish.motherId == motherId }
  val basketCount = myBasket.sumOf { it.quantity }
  val basketTotal = myBasket.sumOf { it.lineTotalEgp }

  Scaffold(
    topBar = { AblaTopBar(title = mother?.kitchenName ?: "تفاصيل المطبخ", onBack = onBack) },
  ) { innerPadding ->
    val currentMother = mother
    if (currentMother == null) {
      Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("المطبخ غير موجود")
      }
      return@Scaffold
    }

    PullToRefreshBox(
      isRefreshing = isRefreshing,
      onRefresh = viewModel::refresh,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // نبذة عن الأم وزر المحادثة
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconAvatar(sizeDp = 56)
                Spacer(Modifier.width(12.dp))
                Column {
                  Text(currentMother.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${currentMother.area} • ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(2.dp))
                    Text("${currentMother.rating}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
              Spacer(Modifier.height(10.dp))
              Text(currentMother.story, style = MaterialTheme.typography.bodyMedium)
              Spacer(Modifier.height(12.dp))
              FilledTonalButton(
                onClick = { onOpenChat(currentMother.id) },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("تواصل مع ${currentMother.name}")
              }
            }
          }
        }

        item {
          Text("الأطباق", style = MaterialTheme.typography.titleLarge)
        }

        items(dishes, key = { it.id }) { dish ->
          val qty = myBasket.find { it.dish.id == dish.id }?.quantity ?: 0
          SimpleDishCard(
            dish = dish,
            quantity = qty,
            onAdd = { viewModel.addDish(dish) },
            onIncrement = { viewModel.updateQuantity(dish.id, 1) },
            onDecrement = { viewModel.updateQuantity(dish.id, -1) },
          )
        }
      }

      if (basketCount > 0) {
        Button(
          onClick = onOpenBasket,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(16.dp)
            .height(52.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Filled.ShoppingBasket, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("السلة ($basketCount) • $basketTotal ج.م")
        }
      }
    }
  }
}

@Composable
private fun SimpleDishCard(
  dish: Dish,
  quantity: Int,
  onAdd: () -> Unit,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconAvatar(icon = Icons.Filled.Restaurant, sizeDp = 44)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(dish.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(dish.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text("${dish.priceEgp} ج.م • ${dish.servings}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
      }
      if (!dish.isAvailableToday) {
        Text("غير متاح", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else if (quantity == 0) {
        Button(onClick = onAdd, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
          Text("أضف")
        }
      } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onDecrement, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Remove, contentDescription = "نقص")
          }
          Text("$quantity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          IconButton(onClick = onIncrement, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Add, contentDescription = "زود")
          }
        }
      }
    }
  }
}
