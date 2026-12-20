package com.example.ablafahida.ui.screens.chef

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.viewmodel.ChefViewModel

private val dishEmojis = listOf("🍲", "🫑", "🍝", "🍗", "🫓", "🥣", "🍮", "🍨", "🥗")

@Composable
fun ChefDishScreen(
  dishId: String?,
  viewModel: ChefViewModel,
  onBack: () -> Unit,
) {
  val existing = remember(dishId) { dishId?.let { viewModel.getDishById(it) } }

  var name by remember { mutableStateOf(existing?.name.orEmpty()) }
  var description by remember { mutableStateOf(existing?.description.orEmpty()) }
  var priceText by remember { mutableStateOf(existing?.priceEgp?.toString().orEmpty()) }
  var servings by remember { mutableStateOf(existing?.servings ?: "يكفي فردين") }
  var selectedEmoji by remember { mutableStateOf(existing?.emoji ?: "🍲") }
  var selectedCategory by remember { mutableStateOf(existing?.category ?: FoodCategory.TAGINES) }
  var isAvailableToday by remember { mutableStateOf(existing?.isAvailableToday ?: true) }

  val priceInt = priceText.toIntOrNull() ?: 0
  val isValid = name.isNotBlank() && priceInt > 0

  Scaffold(
    topBar = {
      AblaTopBar(
        title = if (existing == null) "إضافة طبق جديد 🍲" else "تعديل الطبق",
        onBack = onBack,
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text("اختاري رمز الطبق", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(dishEmojis) { emoji ->
            FilterChip(
              selected = selectedEmoji == emoji,
              onClick = { selectedEmoji = emoji },
              label = { Text(emoji, fontSize = 22.sp) },
            )
          }
        }
      }

      item {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("اسم الطبق") },
          placeholder = { Text("مثال: حلة محشي ورق عنب") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("وصف الطبق والمكونات") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          minLines = 3,
        )
      }

      item {
        OutlinedTextField(
          value = priceText,
          onValueChange = { priceText = it.filter(Char::isDigit) },
          label = { Text("السعر بالجنيه المصري (ج.م)") },
          supportingText = {
            if (priceInt > 0) {
              Text("صافي ربحك (85%): ${(priceInt * 85) / 100} ج.م 💚")
            }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        OutlinedTextField(
          value = servings,
          onValueChange = { servings = it },
          label = { Text("الكمية (يكفي كام فرد؟)") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        Text("التصنيف", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(FoodCategory.entries.filter { it != FoodCategory.ALL }) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text("${cat.emoji} ${cat.label}") },
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("متاح للحجز النهارده؟", style = MaterialTheme.typography.titleMedium)
          Switch(
            checked = isAvailableToday,
            onCheckedChange = { isAvailableToday = it },
          )
        }
      }

      item {
        Button(
          onClick = {
            viewModel.saveDish(
              existingDishId = existing?.id,
              name = name,
              description = description,
              priceEgp = priceInt,
              emoji = selectedEmoji,
              category = selectedCategory,
              servings = servings,
              isAvailableToday = isAvailableToday,
            )
            onBack()
          },
          enabled = isValid,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
          shape = RoundedCornerShape(16.dp),
        ) {
          Text(
            text = if (existing == null) "حفظ وإضافة الطبق ✅" else "حفظ التعديلات ✅",
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}
