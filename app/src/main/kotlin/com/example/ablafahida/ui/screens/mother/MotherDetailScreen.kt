package com.example.ablafahida.ui.screens.mother

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.AnimatedHeartButton
import com.example.ablafahida.ui.components.EmojiAvatar
import com.example.ablafahida.ui.components.ImpactBannerChip
import com.example.ablafahida.ui.viewmodel.MotherDetailUiState
import com.example.ablafahida.ui.viewmodel.MotherDetailViewModel

@Composable
fun MotherDetailScreen(
  motherId: String,
  viewModel: MotherDetailViewModel,
  onBack: () -> Unit,
  onOpenChat: (String) -> Unit,
  onOpenBasket: () -> Unit,
) {
  val flow = remember(motherId) { viewModel.observeMother(motherId) }
  val state by flow.collectAsStateWithLifecycle(initialValue = MotherDetailUiState())
  val mother = state.mother

  Scaffold(
    topBar = {
      AblaTopBar(
        title = mother?.kitchenName ?: "صفحة الأم",
        onBack = onBack,
        actions = {
          if (mother != null) {
            AnimatedHeartButton(
              isFavorite = state.isFavorite,
              onClick = { viewModel.toggleFavorite(mother.id) },
            )
          }
        },
      )
    },
  ) { innerPadding ->
    if (mother == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("لم يتم العثور على هذا المطبخ")
      }
      return@Scaffold
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Mother header + story
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiAvatar(emoji = mother.avatarEmoji, sizeDp = 64)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = mother.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                  )
                  Text(
                    text = "${mother.area} • على بعد ${mother.distanceKm} كم",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Filled.Star,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                      tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "${mother.rating} (${mother.ordersCompleted} طلب مكتمل)",
                      style = MaterialTheme.typography.labelMedium,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Text(
                text = "«${mother.quote}»",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = mother.story,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Spacer(modifier = Modifier.height(14.dp))

              FilledTonalButton(
                onClick = { onOpenChat(mother.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("اسأل ${mother.name} عن المكونات أو طلب تعديل")
              }
            }
          }
        }

        item {
          ImpactBannerChip(
            text = "85% من طلبك هيروح مباشرة لـ ${mother.name} 💚",
            modifier = Modifier.fillMaxWidth(),
          )
        }

        // Menu section
        item {
          Text(
            text = "قائمة اليوم 🍲",
            style = MaterialTheme.typography.titleLarge,
          )
        }

        items(state.dishes, key = { it.id }) { dish ->
          DishRowCard(
            dish = dish,
            quantity = state.quantityOf(dish.id),
            onAdd = { viewModel.addDish(dish) },
            onIncrement = { viewModel.updateQuantity(dish.id, 1) },
            onDecrement = { viewModel.updateQuantity(dish.id, -1) },
          )
        }

        // Reviews section
        if (mother.reviews.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "آراء العملاء ⭐",
              style = MaterialTheme.typography.titleLarge,
            )
          }
          items(mother.reviews, key = { it.id }) { review ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = review.authorName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${"⭐".repeat(review.rating)} • ${review.dateLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = review.comment,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }
      }

      // Sticky Basket Bar
      AnimatedVisibility(
        visible = state.basketCount > 0,
        enter = slideInVertically { it } + fadeIn(),
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(16.dp),
      ) {
        Surface(
          onClick = onOpenBasket,
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.primary,
          shadowElevation = 6.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.ShoppingBasket,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "تأكيد الحجز (${state.basketCount})",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                  text = "${state.motherShareEgp} ج.م للأم 💚",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                )
              }
            }
            Text(
              text = "${state.basketTotalEgp} ج.م",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DishRowCard(
  dish: Dish,
  quantity: Int,
  onAdd: () -> Unit,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (dish.isAvailableToday) {
        MaterialTheme.colorScheme.surface
      } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
      },
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(text = dish.emoji, fontSize = 38.sp)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = dish.name,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = dish.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "${dish.priceEgp} ج.م",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = dish.servings,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (!dish.isAvailableToday) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = "خلص النهارده",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else if (quantity == 0) {
            Surface(
              onClick = onAdd,
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primary,
            ) {
              Text(
                text = "+ أضف",
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            }
          } else {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrement, modifier = Modifier.size(34.dp)) {
                  Icon(Icons.Filled.Remove, contentDescription = "نقص", modifier = Modifier.size(18.dp))
                }
                Text(
                  text = "$quantity",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp),
                )
                IconButton(onClick = onIncrement, modifier = Modifier.size(34.dp)) {
                  Icon(Icons.Filled.Add, contentDescription = "زود", modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}
