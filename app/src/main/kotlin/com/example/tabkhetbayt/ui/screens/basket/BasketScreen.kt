package com.example.tabkhetbayt.ui.screens.basket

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tabkhetbayt.data.validation.ApiValidators
import com.example.tabkhetbayt.ui.components.TabkhetBaytTopBar
import com.example.tabkhetbayt.ui.components.ErrorBanner
import com.example.tabkhetbayt.ui.components.IconAvatar
import com.example.tabkhetbayt.ui.viewmodel.CustomerViewModel

@Composable
fun BasketScreen(
  viewModel: CustomerViewModel,
  onBack: () -> Unit,
  onOrderConfirmed: (orderId: String) -> Unit,
) {
  val state by viewModel.basketState.collectAsStateWithLifecycle()
  val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

  LaunchedEffect(Unit) { viewModel.clearError() }

  Scaffold(
    topBar = { TabkhetBaytTopBar(title = "السلة", onBack = onBack) },
  ) { innerPadding ->
    if (state.items.isEmpty()) {
      Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("السلة فارغة", color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      return@Scaffold
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = "${state.motherName} • ${state.area} (الدفع عند الاستلام)",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      items(state.items, key = { it.dish.id }) { item ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconAvatar(icon = Icons.Filled.Restaurant, sizeDp = 40)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(item.dish.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text("${item.lineTotalEgp} ج.م", color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { viewModel.updateQuantity(item.dish.id, -1) }, modifier = Modifier.size(32.dp)) {
              Icon(Icons.Filled.Remove, contentDescription = "نقص")
            }
            Text("${item.quantity}", fontWeight = FontWeight.Bold)
            IconButton(onClick = { viewModel.updateQuantity(item.dish.id, 1) }, modifier = Modifier.size(32.dp)) {
              Icon(Icons.Filled.Add, contentDescription = "زود")
            }
          }
        }
      }

      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text("وقت الاستلام", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            state.pickupSlots.forEach { slot ->
              Row(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.selectSlot(slot) },
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(selected = state.selectedSlot == slot, onClick = { viewModel.selectSlot(slot) })
                Text(slot, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
        }
      }

      item {
        val noteError = ApiValidators.validateOrderNote(state.note)
        OutlinedTextField(
          value = state.note,
          onValueChange = { if (it.length <= ApiValidators.ORDER_NOTES_MAX) viewModel.onNoteChange(it) },
          label = { Text("ملاحظة (اختياري)") },
          isError = noteError != null,
          supportingText = {
            if (noteError != null) Text(noteError) else Text("${state.note.length}/${ApiValidators.ORDER_NOTES_MAX}")
          },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
        )
      }

      item {
        ErrorBanner(message = errorMessage, onDismiss = viewModel::clearError)
      }

      item {
        Button(
          onClick = { viewModel.confirmOrder { onOrderConfirmed(it.id) } },
          modifier = Modifier.fillMaxWidth().height(52.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("تأكيد الطلب (${state.totalEgp} ج.م)", style = MaterialTheme.typography.titleMedium)
        }
      }
    }
  }
}
