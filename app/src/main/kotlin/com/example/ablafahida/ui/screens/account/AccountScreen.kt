package com.example.ablafahida.ui.screens.account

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.di.AppContainer
import com.example.ablafahida.ui.components.EmojiAvatar
import com.example.ablafahida.ui.viewmodel.AuthViewModel
import com.example.ablafahida.ui.viewmodel.ChefViewModel

@Composable
fun AccountScreen(
  authViewModel: AuthViewModel,
  chefViewModel: ChefViewModel,
  onOpenAuth: () -> Unit,
  onEnterChefMode: (isRegistered: Boolean) -> Unit,
) {
  val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
  val chefState by chefViewModel.uiState.collectAsStateWithLifecycle()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = "حسابي 👤",
        style = MaterialTheme.typography.headlineSmall,
      )
    }

    // Logged-in user card (persisted via DataStore)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(emoji = if (currentUser != null) "🧑🏽" else "👋", sizeDp = 56)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = currentUser?.name?.ifBlank { "مستخدم" } ?: "زائر",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = currentUser?.let { "${it.phone} • ${it.role.arabicLabel}" }
                  ?: "لم تقم بتسجيل الدخول بعد",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          if (currentUser == null) {
            Button(
              onClick = onOpenAuth,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("تسجيل الدخول / إنشاء حساب")
            }
          } else {
            OutlinedButton(
              onClick = { authViewModel.logout() },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("تسجيل الخروج")
            }
          }
        }
      }
    }

    // Chef Mode CTA Card
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(
            text = "وضع الأم الشيف 👩‍🍳",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.ExtraBold,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = if (chefState.kitchen.isRegistered) {
              "مرحباً يا ${chefState.kitchen.motherName}! مطبخك (${chefState.kitchen.kitchenName}) شغال ومفتوح للطلبات."
            } else {
              "بتحبي الطبخ وعايزة تزوّدي دخلك من البيت؟ سجّلي مطبخك في دقيقتين وخدي 85% من كل طلب."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { onEnterChefMode(chefState.kitchen.isRegistered) },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(14.dp),
          ) {
            Text(
              text = if (chefState.kitchen.isRegistered) "افتح لوحة مطبخي 🍲" else "سجّلي مطبخك الآن ✨",
              style = MaterialTheme.typography.titleMedium,
            )
          }
        }
      }
    }

    // Backend mode info card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "عن التطبيق",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "• مبني بـ Kotlin + Jetpack Compose + Material 3 + MVVM",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = "• مصدر البيانات الحالي: ${AppContainer.activeMode.label}",
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    }
  }
}
