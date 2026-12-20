package com.example.ablafahida

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.ablafahida.data.model.UserRole
import com.example.ablafahida.ui.screens.account.AccountScreen
import com.example.ablafahida.ui.screens.auth.AuthScreen
import com.example.ablafahida.ui.screens.basket.BasketScreen
import com.example.ablafahida.ui.screens.chat.ChatScreen
import com.example.ablafahida.ui.screens.chef.ChefDashboardScreen
import com.example.ablafahida.ui.screens.chef.ChefDishScreen
import com.example.ablafahida.ui.screens.home.HomeScreen
import com.example.ablafahida.ui.screens.messages.MessagesScreen
import com.example.ablafahida.ui.screens.mother.MotherDetailScreen
import com.example.ablafahida.ui.screens.orders.OrderDetailScreen
import com.example.ablafahida.ui.screens.orders.OrdersScreen
import com.example.ablafahida.ui.viewmodel.AuthViewModel
import com.example.ablafahida.ui.viewmodel.ChefViewModel
import com.example.ablafahida.ui.viewmodel.CustomerViewModel

private data class BottomTab(val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
  BottomTab("الرئيسية", Icons.Filled.Home),
  BottomTab("طلباتي", Icons.AutoMirrored.Filled.ReceiptLong),
  BottomTab("الرسائل", Icons.AutoMirrored.Filled.Chat),
  BottomTab("حسابي", Icons.Filled.Person),
)

// دوال مساعدة تمنع فراغ الـ BackStack نهائياً
private fun MutableList<NavKey>.replaceAllWith(vararg keys: NavKey) {
  if (keys.isEmpty()) return
  add(keys.first())
  while (size > 1) removeAt(0)
  for (i in 1 until keys.size) add(keys[i])
}

private fun MutableList<NavKey>.replaceTopWith(key: NavKey) {
  if (isEmpty()) add(key) else this[lastIndex] = key
}

private fun MutableList<NavKey>.popSafely() {
  if (size > 1) removeAt(lastIndex)
}

@Composable
fun MainNavigation() {
  // 3 ViewModels فقط للمشروع كله: Auth, Customer, Chef
  val authViewModel: AuthViewModel = viewModel()
  val customerViewModel: CustomerViewModel = viewModel()
  val chefViewModel: ChefViewModel = viewModel()

  val backStack = rememberNavBackStack(AuthKey)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.popSafely() },
    entryProvider = entryProvider {
      entry<AuthKey> {
        AuthScreen(
          viewModel = authViewModel,
          onAuthenticated = { role ->
            if (role == UserRole.CHEF) {
              backStack.replaceAllWith(MainTabsKey, ChefDashboardKey)
            } else {
              backStack.replaceAllWith(MainTabsKey)
            }
          },
          onContinueAsGuest = { backStack.replaceAllWith(MainTabsKey) },
        )
      }

      entry<MainTabsKey> {
        MainTabsShell(
          authViewModel = authViewModel,
          customerViewModel = customerViewModel,
          onMotherClick = { backStack.add(MotherDetailKey(it)) },
          onOpenBasket = { backStack.add(BasketKey) },
          onOrderClick = { backStack.add(OrderDetailKey(it)) },
          onOpenChat = { backStack.add(ChatKey(it)) },
          onOpenAuth = { backStack.add(AuthKey) },
          onOpenChefDashboard = { backStack.add(ChefDashboardKey) },
        )
      }

      entry<MotherDetailKey> { key ->
        MotherDetailScreen(
          motherId = key.motherId,
          viewModel = customerViewModel,
          onBack = { backStack.popSafely() },
          onOpenChat = { backStack.add(ChatKey(it)) },
          onOpenBasket = { backStack.add(BasketKey) },
        )
      }

      entry<BasketKey> {
        BasketScreen(
          viewModel = customerViewModel,
          onBack = { backStack.popSafely() },
          onOrderConfirmed = { orderId -> backStack.replaceTopWith(OrderDetailKey(orderId)) },
        )
      }

      entry<OrderDetailKey> { key ->
        OrderDetailScreen(
          orderId = key.orderId,
          viewModel = customerViewModel,
          onBack = { backStack.popSafely() },
          onOpenChat = { backStack.add(ChatKey(it)) },
        )
      }

      entry<ChatKey> { key ->
        ChatScreen(
          motherId = key.motherId,
          viewModel = customerViewModel,
          onBack = { backStack.popSafely() },
        )
      }

      entry<ChefDashboardKey> {
        ChefDashboardScreen(
          viewModel = chefViewModel,
          onBack = { backStack.popSafely() },
          onAddDish = { backStack.add(ChefDishKey(null)) },
          onEditDish = { dishId -> backStack.add(ChefDishKey(dishId)) },
        )
      }

      entry<ChefDishKey> { key ->
        ChefDishScreen(
          dishId = key.dishId,
          viewModel = chefViewModel,
          onBack = { backStack.popSafely() },
        )
      }
    },
  )
}

@Composable
private fun MainTabsShell(
  authViewModel: AuthViewModel,
  customerViewModel: CustomerViewModel,
  onMotherClick: (String) -> Unit,
  onOpenBasket: () -> Unit,
  onOrderClick: (String) -> Unit,
  onOpenChat: (String) -> Unit,
  onOpenAuth: () -> Unit,
  onOpenChefDashboard: () -> Unit,
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }

  Scaffold(
    bottomBar = {
      NavigationBar {
        bottomTabs.forEachIndexed { index, tab ->
          NavigationBarItem(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            icon = { Icon(tab.icon, contentDescription = tab.label) },
            label = { Text(tab.label) },
          )
        }
      }
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      when (selectedTab) {
        0 -> HomeScreen(customerViewModel, onMotherClick, onOpenBasket)
        1 -> OrdersScreen(customerViewModel, onOrderClick)
        2 -> MessagesScreen(customerViewModel, onOpenChat)
        3 -> AccountScreen(authViewModel, onOpenAuth, onOpenChefDashboard)
      }
    }
  }
}
