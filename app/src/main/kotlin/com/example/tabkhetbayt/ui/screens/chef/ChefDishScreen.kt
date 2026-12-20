package com.example.tabkhetbayt.ui.screens.chef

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
import com.example.tabkhetbayt.data.model.FoodCategory
import com.example.tabkhetbayt.data.validation.ApiValidators
import com.example.tabkhetbayt.ui.components.TabkhetBaytTopBar
import com.example.tabkhetbayt.ui.viewmodel.ChefViewModel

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
  var selectedCategory by remember { mutableStateOf(existing?.category ?: FoodCategory.TAGINES) }
  var isAvailableToday by remember { mutableStateOf(existing?.isAvailableToday ?: true) }

  val priceInt = priceText.toIntOrNull() ?: 0
  val validationError = ApiValidators.validateDish(name, description, priceInt)
  val isValid = validationError == null

  Scaffold(
    topBar = {
      TabkhetBaytTopBar(
        title = if (existing == null) "إضافة طبق" else "تعديل طبق",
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
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("اسم الطبق") },
          placeholder = { Text("مثال: محشي ورق عنب") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("الوصف") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          minLines = 3,
        )
      }

      item {
        OutlinedTextField(
          value = priceText,
          onValueChange = { priceText = it.filter(Char::isDigit) },
          label = { Text("السعر (ج.م)") },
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
          label = { Text("الكمية") },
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
              label = { Text(cat.label) },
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
          Text("متاح اليوم", style = MaterialTheme.typography.titleMedium)
          Switch(
            checked = isAvailableToday,
            onCheckedChange = { isAvailableToday = it },
          )
        }
      }

      if (validationError != null && (name.isNotEmpty() || priceText.isNotEmpty())) {
        item {
          Text(
            text = validationError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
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
              category = selectedCategory,
              servings = servings,
              isAvailableToday = isAvailableToday,
            )
            onBack()
          },
          enabled = isValid,
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(
            text = if (existing == null) "إضافة" else "حفظ",
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}
