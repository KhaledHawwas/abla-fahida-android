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
import com.example.ablafahida.ui.screens.chef.ChefRegisterScreen
import com.example.ablafahida.ui.screens.home.HomeScreen
import com.example.ablafahida.ui.screens.messages.MessagesScreen
import com.example.ablafahida.ui.screens.mother.MotherDetailScreen
import com.example.ablafahida.ui.screens.onboarding.OnboardingScreen
import com.example.ablafahida.ui.screens.orders.OrderDetailScreen
import com.example.ablafahida.ui.screens.orders.OrdersScreen
import com.example.ablafahida.ui.viewmodel.AuthViewModel
import com.example.ablafahida.ui.viewmodel.BasketViewModel
import com.example.ablafahida.ui.viewmodel.ChefViewModel
import com.example.ablafahida.ui.viewmodel.HomeViewModel
import com.example.ablafahida.ui.viewmodel.MessagesViewModel
import com.example.ablafahida.ui.viewmodel.MotherDetailViewModel
import com.example.ablafahida.ui.viewmodel.OrdersViewModel

private data class BottomTab(
  val label: String,
  val icon: ImageVector,
)

private val bottomTabs = listOf(
  BottomTab("الرئيسية", Icons.Filled.Home),
  BottomTab("طلباتي", Icons.AutoMirrored.Filled.ReceiptLong),
  BottomTab("الرسائل", Icons.AutoMirrored.Filled.Chat),
  BottomTab("حسابي", Icons.Filled.Person),
)

/** Replaces the entire backstack without ever letting it become empty (prevents NavDisplay crash). */
private fun MutableList<NavKey>.replaceAllWith(vararg keys: NavKey) {
  if (keys.isEmpty()) return
  add(keys.first())
  while (size > 1) removeAt(0)
  for (i in 1 until keys.size) add(keys[i])
}

/** Replaces the top destination atomically without emptying the backstack. */
private fun MutableList<NavKey>.replaceTopWith(key: NavKey) {
  if (isEmpty()) add(key) else this[lastIndex] = key
}

/** Safely pops the top destination only if there is a previous entry. */
private fun MutableList<NavKey>.popSafely() {
  if (size > 1) removeAt(lastIndex)
}

@Composable
fun MainNavigation() {
  val authViewModel: AuthViewModel = viewModel()
  val homeViewModel: HomeViewModel = viewModel()
  val motherDetailViewModel: MotherDetailViewModel = viewModel()
  val basketViewModel: BasketViewModel = viewModel()
  val ordersViewModel: OrdersViewModel = viewModel()
  val messagesViewModel: MessagesViewModel = viewModel()
  val chefViewModel: ChefViewModel = viewModel()

  val backStack = rememberNavBackStack(OnboardingKey)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.popSafely() },
    entryProvider = entryProvider {
      entry<OnboardingKey> {
        OnboardingScreen(
          onFinish = { backStack.replaceAllWith(AuthKey) },
        )
      }

      entry<AuthKey> {
        AuthScreen(
          viewModel = authViewModel,
          onAuthenticated = { role ->
            if (role == UserRole.CHEF) {
              backStack.replaceAllWith(MainTabsKey, ChefRegisterKey)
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
          homeViewModel = homeViewModel,
          ordersViewModel = ordersViewModel,
          messagesViewModel = messagesViewModel,
          chefViewModel = chefViewModel,
          onMotherClick = { motherId -> backStack.add(MotherDetailKey(motherId)) },
          onOpenBasket = { backStack.add(BasketKey) },
          onOrderClick = { orderId -> backStack.add(OrderDetailKey(orderId)) },
          onOpenChat = { motherId -> backStack.add(ChatKey(motherId)) },
          onOpenAuth = { backStack.add(AuthKey) },
          onEnterChefMode = { isRegistered ->
            if (isRegistered) {
              backStack.add(ChefDashboardKey)
            } else {
              backStack.add(ChefRegisterKey)
            }
          },
        )
      }

      entry<MotherDetailKey> { key ->
        MotherDetailScreen(
          motherId = key.motherId,
          viewModel = motherDetailViewModel,
          onBack = { backStack.popSafely() },
          onOpenChat = { motherId -> backStack.add(ChatKey(motherId)) },
          onOpenBasket = { backStack.add(BasketKey) },
        )
      }

      entry<BasketKey> {
        BasketScreen(
          viewModel = basketViewModel,
          onBack = { backStack.popSafely() },
          onOrderConfirmed = { orderId -> backStack.replaceTopWith(OrderDetailKey(orderId)) },
        )
      }

      entry<OrderDetailKey> { key ->
        OrderDetailScreen(
          orderId = key.orderId,
          viewModel = ordersViewModel,
          onBack = { backStack.popSafely() },
          onOpenChat = { motherId -> backStack.add(ChatKey(motherId)) },
        )
      }

      entry<ChatKey> { key ->
        ChatScreen(
          motherId = key.motherId,
          viewModel = messagesViewModel,
          onBack = { backStack.popSafely() },
        )
      }

      entry<ChefRegisterKey> {
        ChefRegisterScreen(
          viewModel = chefViewModel,
          onBack = { backStack.popSafely() },
          onRegistered = { backStack.replaceTopWith(ChefDashboardKey) },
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
  homeViewModel: HomeViewModel,
  ordersViewModel: OrdersViewModel,
  messagesViewModel: MessagesViewModel,
  chefViewModel: ChefViewModel,
  onMotherClick: (String) -> Unit,
  onOpenBasket: () -> Unit,
  onOrderClick: (String) -> Unit,
  onOpenChat: (String) -> Unit,
  onOpenAuth: () -> Unit,
  onEnterChefMode: (Boolean) -> Unit,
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
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      when (selectedTab) {
        0 -> HomeScreen(
          viewModel = homeViewModel,
          onMotherClick = onMotherClick,
          onOpenBasket = onOpenBasket,
        )
        1 -> OrdersScreen(
          viewModel = ordersViewModel,
          onOrderClick = onOrderClick,
        )
        2 -> MessagesScreen(
          viewModel = messagesViewModel,
          onOpenChat = onOpenChat,
        )
        3 -> AccountScreen(
          authViewModel = authViewModel,
          chefViewModel = chefViewModel,
          onOpenAuth = onOpenAuth,
          onEnterChefMode = onEnterChefMode,
        )
      }
    }
  }
}
