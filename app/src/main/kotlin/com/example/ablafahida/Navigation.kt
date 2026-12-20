package com.example.ablafahida

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
    onBack = {
      if (backStack.size > 1) {
        backStack.removeLastOrNull()
      }
    },
    entryProvider = entryProvider {
      entry<OnboardingKey> {
        OnboardingScreen(
          onFinish = {
            homeViewModel.completeOnboarding()
            backStack.clear()
            backStack.add(AuthKey)
          },
        )
      }

      entry<AuthKey> {
        AuthScreen(
          viewModel = authViewModel,
          onAuthenticated = { role ->
            backStack.clear()
            backStack.add(MainTabsKey)
            if (role == UserRole.CHEF) {
              backStack.add(ChefRegisterKey)
            }
          },
          onContinueAsGuest = {
            backStack.clear()
            backStack.add(MainTabsKey)
          },
        )
      }

      entry<MainTabsKey> {
        MainTabsShell(
          homeViewModel = homeViewModel,
          ordersViewModel = ordersViewModel,
          messagesViewModel = messagesViewModel,
          chefViewModel = chefViewModel,
          onMotherClick = { motherId -> backStack.add(MotherDetailKey(motherId)) },
          onOpenBasket = { backStack.add(BasketKey) },
          onOrderClick = { orderId -> backStack.add(OrderDetailKey(orderId)) },
          onOpenChat = { motherId -> backStack.add(ChatKey(motherId)) },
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
          onBack = { backStack.removeLastOrNull() },
          onOpenChat = { motherId -> backStack.add(ChatKey(motherId)) },
          onOpenBasket = { backStack.add(BasketKey) },
        )
      }

      entry<BasketKey> {
        BasketScreen(
          viewModel = basketViewModel,
          onBack = { backStack.removeLastOrNull() },
          onOrderConfirmed = { orderId ->
            backStack.removeLastOrNull()
            backStack.add(OrderDetailKey(orderId))
          },
        )
      }

      entry<OrderDetailKey> { key ->
        OrderDetailScreen(
          orderId = key.orderId,
          viewModel = ordersViewModel,
          onBack = { backStack.removeLastOrNull() },
          onOpenChat = { motherId -> backStack.add(ChatKey(motherId)) },
        )
      }

      entry<ChatKey> { key ->
        ChatScreen(
          motherId = key.motherId,
          viewModel = messagesViewModel,
          onBack = { backStack.removeLastOrNull() },
        )
      }

      entry<ChefRegisterKey> {
        ChefRegisterScreen(
          viewModel = chefViewModel,
          onBack = { backStack.removeLastOrNull() },
          onRegistered = {
            backStack.removeLastOrNull()
            backStack.add(ChefDashboardKey)
          },
        )
      }

      entry<ChefDashboardKey> {
        ChefDashboardScreen(
          viewModel = chefViewModel,
          onBack = { backStack.removeLastOrNull() },
          onAddDish = { backStack.add(ChefDishKey(null)) },
          onEditDish = { dishId -> backStack.add(ChefDishKey(dishId)) },
        )
      }

      entry<ChefDishKey> { key ->
        ChefDishScreen(
          dishId = key.dishId,
          viewModel = chefViewModel,
          onBack = { backStack.removeLastOrNull() },
        )
      }
    },
  )
}

@Composable
private fun MainTabsShell(
  homeViewModel: HomeViewModel,
  ordersViewModel: OrdersViewModel,
  messagesViewModel: MessagesViewModel,
  chefViewModel: ChefViewModel,
  onMotherClick: (String) -> Unit,
  onOpenBasket: () -> Unit,
  onOrderClick: (String) -> Unit,
  onOpenChat: (String) -> Unit,
  onEnterChefMode: (Boolean) -> Unit,
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    bottomBar = {
      NavigationBar {
        bottomTabs.forEachIndexed { index, tab ->
          NavigationBarItem(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            icon = {
              if (index == 2 && homeState.unreadMessagesCount > 0) {
                BadgedBox(
                  badge = { Badge { Text("${homeState.unreadMessagesCount}") } },
                ) {
                  Icon(tab.icon, contentDescription = tab.label)
                }
              } else {
                Icon(tab.icon, contentDescription = tab.label)
              }
            },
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
          homeViewModel = homeViewModel,
          chefViewModel = chefViewModel,
          onEnterChefMode = onEnterChefMode,
        )
      }
    }
  }
}
