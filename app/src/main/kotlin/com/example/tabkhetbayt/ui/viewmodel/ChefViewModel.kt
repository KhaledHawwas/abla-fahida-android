package com.example.tabkhetbayt.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tabkhetbayt.data.model.Dish
import com.example.tabkhetbayt.data.model.FoodCategory
import com.example.tabkhetbayt.data.model.Order
import com.example.tabkhetbayt.data.model.OrderStatus
import com.example.tabkhetbayt.data.repository.TabkhetBaytRepository
import com.example.tabkhetbayt.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChefState(
  val myDishes: List<Dish> = emptyList(),
  val incomingOrders: List<Order> = emptyList(),
  val totalEarningsEgp: Int = 0,
  val hasKitchen: Boolean = true,
)

class ChefViewModel(
  private val repository: TabkhetBaytRepository = AppContainer.repository,
) : ViewModel() {

  val uiState: StateFlow<ChefState> = combine(
    repository.dishes,
    repository.orders,
    repository.hasChefKitchen,
    repository.chefKitchenId,
  ) { allDishes, allOrders, hasKitchen, kitchenId ->
    val chefDishes = if (kitchenId != null) {
      allDishes.filter { it.motherId == kitchenId }
    } else {
      emptyList()
    }
    val chefOrders = if (kitchenId != null) {
      allOrders.filter { it.motherId == kitchenId }
    } else {
      emptyList()
    }
    ChefState(
      myDishes = chefDishes,
      incomingOrders = chefOrders,
      totalEarningsEgp = chefOrders
        .filter { it.status == OrderStatus.PICKED_UP || it.isActive }
        .sumOf { it.totalEgp },
      hasKitchen = hasKitchen,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChefState())

  private val _isRefreshing = MutableStateFlow(false)
  val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

  val errorMessage: StateFlow<String?> = repository.errorMessage

  fun clearError() = repository.clearError()

  fun createKitchen(name: String, locationText: String, story: String) {
    viewModelScope.launch {
      repository.createChefKitchen(name, locationText, story)
    }
  }

  fun refresh() {
    if (_isRefreshing.value) return
    viewModelScope.launch {
      _isRefreshing.value = true
      repository.refreshAll()
      _isRefreshing.value = false
    }
  }

  fun getDishById(dishId: String): Dish? = repository.getDishById(dishId)

  fun saveDish(
    existingDishId: String?,
    name: String,
    description: String,
    priceEgp: Int,
    category: FoodCategory,
    servings: String,
    isAvailableToday: Boolean,
  ) {
    repository.saveChefDish(existingDishId, name, description, priceEgp, category, servings, isAvailableToday)
  }

  fun toggleAvailability(dishId: String) = repository.toggleDishAvailability(dishId)
  fun deleteDish(dishId: String) = repository.deleteChefDish(dishId)
  fun setOrderStatus(orderId: String, status: OrderStatus) = repository.setOrderStatus(orderId, status)
}
