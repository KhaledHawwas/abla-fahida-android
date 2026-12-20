package com.example.tabkhetbayt.ui.screens.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tabkhetbayt.data.model.UserRole
import com.example.tabkhetbayt.di.AppContainer
import com.example.tabkhetbayt.ui.components.IconAvatar
import com.example.tabkhetbayt.ui.viewmodel.AuthViewModel

@Composable
fun AccountScreen(
  authViewModel: AuthViewModel,
  onOpenAuth: () -> Unit,
  onOpenChefDashboard: () -> Unit,
) {
  val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text("حسابي", style = MaterialTheme.typography.headlineSmall)

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconAvatar(icon = Icons.Filled.Person, sizeDp = 52)
          Spacer(Modifier.width(12.dp))
          Column {
            Text(currentUser?.name?.ifBlank { "مستخدم" } ?: "زائر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              text = currentUser?.let { "${it.phone} • ${it.role.arabicLabel}" } ?: "غير مسجل الدخول",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(Modifier.height(12.dp))
        if (currentUser == null) {
          Button(onClick = onOpenAuth, modifier = Modifier.fillMaxWidth()) {
            Text("تسجيل الدخول")
          }
        } else {
          OutlinedButton(onClick = { authViewModel.logout() }, modifier = Modifier.fillMaxWidth()) {
            Text("تسجيل الخروج")
          }
        }
      }
    }

    val canOpenChef = !AppContainer.USE_REAL_API || currentUser?.role == UserRole.CHEF
    if (canOpenChef) {
      Button(
        onClick = onOpenChefDashboard,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text("لوحة الشيف", style = MaterialTheme.typography.titleMedium)
      }
    } else {
      Text(
        text = "سجّل الدخول بحساب أم شيف لفتح لوحة الشيف.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Text(
      text = "مصدر البيانات: ${AppContainer.activeMode.label}",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
