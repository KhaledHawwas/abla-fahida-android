package com.example.ablafahida.ui.screens.chef

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ablafahida.ui.components.AblaTopBar
import com.example.ablafahida.ui.components.ImpactBannerChip
import com.example.ablafahida.ui.viewmodel.ChefViewModel

@Composable
fun ChefRegisterScreen(
  viewModel: ChefViewModel,
  onBack: () -> Unit,
  onRegistered: () -> Unit,
) {
  var motherName by remember { mutableStateOf("") }
  var kitchenName by remember { mutableStateOf("") }
  var area by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var story by remember { mutableStateOf("") }

  val isValid = motherName.isNotBlank() && kitchenName.isNotBlank() && area.isNotBlank()

  Scaffold(
    topBar = { AblaTopBar(title = "تسجيل مطبخ الأم 👩‍🍳", onBack = onBack) },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        ImpactBannerChip(
          text = "85% من كل طلب بتروحلك مباشرة من غير ما تسيبي بيتك 💚",
          modifier = Modifier.fillMaxWidth(),
        )
      }

      item {
        OutlinedTextField(
          value = motherName,
          onValueChange = { motherName = it },
          label = { Text("الاسم (مثال: أم عمر)") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        OutlinedTextField(
          value = kitchenName,
          onValueChange = { kitchenName = it },
          label = { Text("اسم المطبخ (مثال: مطبخ أم عمر)") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        OutlinedTextField(
          value = area,
          onValueChange = { area = it },
          label = { Text("المنطقة / الحي (مثال: مدينة نصر)") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("رقم الموبايل") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          singleLine = true,
        )
      }

      item {
        OutlinedTextField(
          value = story,
          onValueChange = { story = it },
          label = { Text("قصتك مع الطبخ (تظهر للعملاء)") },
          placeholder = { Text("احكي للناس عن أكلك وليه بتحبي الطبخ...") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          minLines = 3,
        )
      }

      item {
        Button(
          onClick = {
            viewModel.registerKitchen(motherName, kitchenName, area, phone, story)
            onRegistered()
          },
          enabled = isValid,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
          shape = RoundedCornerShape(16.dp),
        ) {
          Text(
            text = "افتحي مطبخك الآن 🍲",
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}
