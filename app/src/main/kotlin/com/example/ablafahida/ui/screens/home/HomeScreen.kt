package com.example.ablafahida.ui.screens.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.ui.components.IconAvatar
import com.example.ablafahida.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  viewModel: CustomerViewModel,
  onMotherClick: (String) -> Unit,
  onOpenBasket: () -> Unit,
) {
  val state by viewModel.homeState.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

  PullToRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = viewModel::refresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text("أبلة فهيدة", style = MaterialTheme.typography.headlineSmall)

      }

      // شريط البحث
      item {
        OutlinedTextField(
          value = state.searchQuery,
          onValueChange = viewModel::onSearchChange,
          modifier = Modifier.fillMaxWidth(),
          placeholder = { Text("ابحث عن مطبخ أو أكلة...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
        )
      }

      // تصنيفات الأكل
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(FoodCategory.entries) { category ->
            FilterChip(
              selected = category == state.selectedCategory,
              onClick = { viewModel.onCategoryChange(category) },
              label = { Text(category.label) },
            )
          }
        }
      }

      // قائمة المطابخ
      if (state.mothers.isEmpty()) {
        item {
          Text(
            text = "لا توجد نتائج",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        items(state.mothers, key = { it.id }) { mother ->
          KitchenCard(mother = mother, onClick = { onMotherClick(mother.id) })
        }
      }
    }

    // زر السلة العائم
    if (state.basketCount > 0) {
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
        Text("السلة (${state.basketCount}) • ${state.basketTotalEgp} ج.م")
      }
    }
  }
}

@Composable
private fun KitchenCard(mother: Mother, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconAvatar(sizeDp = 54)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(mother.kitchenName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(Modifier.width(3.dp))
          Text("${mother.area} • ${mother.distanceKm} كم", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.tertiary)
          Spacer(Modifier.width(3.dp))
          Text("${mother.rating}", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}
