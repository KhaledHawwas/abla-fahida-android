package com.example.ablafahida.ui.screens.basket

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.ImpactBannerChip
import com.example.ablafahida.ui.viewmodel.BasketViewModel

@Composable
fun BasketScreen(
  viewModel: BasketViewModel,
  onBack: () -> Unit,
  onOrderConfirmed: (orderId: String) -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    topBar = { AblaTopBar(title = "تأكيد الحجز 🧺", onBack = onBack) },
  ) { innerPadding ->
    if (state.items.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "السلة فاضية دلوقتي.. اختار أكلة بيتي من الرئيسية 🍲",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
      state.mother?.let { mother ->
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(mother.avatarEmoji, fontSize = 32.sp)
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = mother.kitchenName,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "الاستلام من ${mother.area} • الدفع عند الاستلام",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Basket items
      items(state.items, key = { it.dish.id }) { item ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(item.dish.emoji, fontSize = 30.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.dish.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${item.lineTotalEgp} ج.م",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { viewModel.updateQuantity(item.dish.id, -1) },
                modifier = Modifier.size(32.dp),
              ) {
                Icon(Icons.Filled.Remove, contentDescription = "نقص")
              }
              Text(
                text = "${item.quantity}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 6.dp),
              )
              IconButton(
                onClick = { viewModel.updateQuantity(item.dish.id, 1) },
                modifier = Modifier.size(32.dp),
              ) {
                Icon(Icons.Filled.Add, contentDescription = "زود")
              }
            }
          }
        }
      }

      // Pickup time selector
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "اختار ميعاد الاستلام اليوم ⏰",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "أقرب موعد متاح بعد ساعتين عشان الأكل يتطبخ طازة",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            state.pickupSlots.forEach { slot ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { viewModel.selectSlot(slot) }
                  .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(
                  selected = state.selectedSlot == slot,
                  onClick = { viewModel.selectSlot(slot) },
                )
                Text(text = slot, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
        }
      }

      // Note to mother
      item {
        OutlinedTextField(
          value = state.note,
          onValueChange = viewModel::onNoteChange,
          modifier = Modifier.fillMaxWidth(),
          label = { Text("ملاحظة للأم (اختياري)") },
          placeholder = { Text("مثال: ملح خفيف، بدون شطة، ليمون زيادة...") },
          shape = RoundedCornerShape(14.dp),
          minLines = 2,
        )
      }

      // Price + 85% impact summary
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
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("نصيب الأم الشيف (85%)", color = MaterialTheme.colorScheme.secondary)
              Text(
                "${state.motherShareEgp} ج.م",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
              )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("رسوم تشغيل المنصة (15%)", color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("${state.platformShareEgp} ج.م", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("الإجمالي (الدفع عند الاستلام)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                "${state.totalEgp} ج.م",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            ImpactBannerChip(
              text = "بطلبك ده ${state.motherShareEgp} ج.م رايحين مباشرة لـ ${state.mother?.name ?: "الأم"} 💚",
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      // Confirm button
      item {
        Button(
          onClick = {
            viewModel.confirmOrder { createdOrder ->
              onOrderConfirmed(createdOrder.id)
            }
          },
          enabled = !state.isSubmitting,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
          shape = RoundedCornerShape(16.dp),
        ) {
          if (state.isSubmitting) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
            )
          } else {
            Text(
              text = "تأكيد الحجز الآن (${state.totalEgp} ج.م)",
              style = MaterialTheme.typography.titleMedium,
            )
          }
        }
      }
    }
  }
}
