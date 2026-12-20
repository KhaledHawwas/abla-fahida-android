package com.example.ablafahida.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ablafahida.data.model.UserRole
import com.example.ablafahida.ui.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
  viewModel: AuthViewModel,
  onAuthenticated: (UserRole) -> Unit,
  onContinueAsGuest: () -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var modeTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Register
  var name by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf(UserRole.CUSTOMER) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .safeDrawingPadding()
      .verticalScroll(rememberScrollState())
      .padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = "أهلاً بك في أبلة فهيدة 🍲",
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.ExtraBold,
    )
    Text(
      text = "سجّل دخولك أو أنشئ حساب جديد كعميل أو أم شيف",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    SecondaryTabRow(selectedTabIndex = modeTab) {
      Tab(
        selected = modeTab == 0,
        onClick = {
          modeTab = 0
          viewModel.clearError()
        },
        text = { Text("تسجيل الدخول") },
      )
      Tab(
        selected = modeTab == 1,
        onClick = {
          modeTab = 1
          viewModel.clearError()
        },
        text = { Text("حساب جديد") },
      )
    }

    if (modeTab == 1) {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("الاسم الكامل") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
      )
    }

    OutlinedTextField(
      value = phone,
      onValueChange = { phone = it },
      label = { Text("رقم الموبايل") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      singleLine = true,
    )

    OutlinedTextField(
      value = password,
      onValueChange = { password = it },
      label = { Text("كلمة المرور") },
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      singleLine = true,
    )

    if (modeTab == 1) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "نوع الحساب",
          style = MaterialTheme.typography.titleSmall,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          UserRole.entries.forEach { role ->
            FilterChip(
              selected = selectedRole == role,
              onClick = { selectedRole = role },
              label = {
                Text(if (role == UserRole.CUSTOMER) "🍽️ عميل" else "👩‍🍳 أم شيف")
              },
            )
          }
        }
      }
    }

    uiState.errorMessage?.let { err ->
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
      ) {
        Text(
          text = err,
          modifier = Modifier.padding(12.dp),
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
        )
      }
    }

    Button(
      onClick = {
        if (modeTab == 0) {
          viewModel.login(phone, password) { session -> onAuthenticated(session.role) }
        } else {
          viewModel.register(name, phone, password, selectedRole) { session -> onAuthenticated(session.role) }
        }
      },
      enabled = !uiState.isLoading,
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp),
      shape = RoundedCornerShape(16.dp),
    ) {
      if (uiState.isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(22.dp),
          color = MaterialTheme.colorScheme.onPrimary,
          strokeWidth = 2.dp,
        )
      } else {
        Text(
          text = if (modeTab == 0) "دخول" else "إنشاء الحساب",
          style = MaterialTheme.typography.titleMedium,
        )
      }
    }

    TextButton(onClick = onContinueAsGuest) {
      Text("تصفّح التطبيق مباشرة بدون تسجيل")
    }
  }
}
