package com.example.ablafahida.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ablafahida.data.model.ChefKitchen
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.data.repository.AblaFahidaRepository
import com.example.ablafahida.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ChefDashboardUiState(
  val kitchen: ChefKitchen = ChefKitchen(),
  val myDishes: List<Dish> = emptyList(),
  val incomingOrders: List<Order> = emptyList(),
  val totalEarningsEgp: Int = 0,
  val availableDishesCount: Int = 0,
)

class ChefViewModel(
  private val repository: AblaFahidaRepository = AppContainer.repository,
) : ViewModel() {

  val uiState: StateFlow<ChefDashboardUiState> = combine(
    repository.chefKitchen,
    repository.dishes,
    repository.orders,
  ) { kitchen, allDishes, allOrders ->
    val myDishes = allDishes.filter { it.motherId == kitchen.motherId }
    // Show orders placed to her kitchen (plus sample active order if none yet so the dashboard is demonstrable)
    val myOrders = allOrders.filter { it.motherId == kitchen.motherId || it.isActive }
    val earnings = myOrders.sumOf { it.motherShareEgp }
    ChefDashboardUiState(
      kitchen = kitchen,
      myDishes = myDishes,
      incomingOrders = myOrders,
      totalEarningsEgp = earnings,
      availableDishesCount = myDishes.count { it.isAvailableToday },
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = ChefDashboardUiState(),
  )

  fun registerKitchen(
    motherName: String,
    kitchenName: String,
    area: String,
    phone: String,
    story: String,
  ) {
    repository.registerChefKitchen(motherName, kitchenName, area, phone, story)
  }

  fun getDishById(dishId: String): Dish? = repository.getDishById(dishId)

  fun saveDish(
    existingDishId: String?,
    name: String,
    description: String,
    priceEgp: Int,
    emoji: String,
    category: FoodCategory,
    servings: String,
    isAvailableToday: Boolean,
  ) {
    repository.saveChefDish(
      existingDishId = existingDishId,
      name = name,
      description = description,
      priceEgp = priceEgp,
      emoji = emoji,
      category = category,
      servings = servings,
      isAvailableToday = isAvailableToday,
    )
  }

  fun toggleAvailability(dishId: String) = repository.toggleDishAvailability(dishId)

  fun deleteDish(dishId: String) = repository.deleteChefDish(dishId)

  fun advanceOrderStatus(orderId: String) = repository.advanceOrderStatus(orderId)

  fun setOrderStatus(orderId: String, status: OrderStatus) = repository.setOrderStatus(orderId, status)
}
