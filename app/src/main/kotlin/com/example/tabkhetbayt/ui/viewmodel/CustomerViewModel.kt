package com.example.tabkhetbayt.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tabkhetbayt.data.mock.MockData
import com.example.tabkhetbayt.data.model.BasketItem
import com.example.tabkhetbayt.data.model.ChatThread
import com.example.tabkhetbayt.data.model.Dish
import com.example.tabkhetbayt.data.model.FoodCategory
import com.example.tabkhetbayt.data.model.Mother
import com.example.tabkhetbayt.data.model.Order
import com.example.tabkhetbayt.data.repository.TabkhetBaytRepository
import com.example.tabkhetbayt.di.AppContainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeState(
  val searchQuery: String = "",
  val selectedCategory: FoodCategory = FoodCategory.ALL,
  val mothers: List<Mother> = emptyList(),
  val basketCount: Int = 0,
  val basketTotalEgp: Int = 0,
)

data class BasketState(
  val items: List<BasketItem> = emptyList(),
  val motherName: String = "",
  val area: String = "",
  val pickupSlots: List<String> = MockData.pickupTimeSlots,
  val selectedSlot: String = MockData.pickupTimeSlots.first(),
  val note: String = "",
) {
  val totalEgp: Int get() = items.sumOf { it.lineTotalEgp }
}

class CustomerViewModel(
  private val repository: TabkhetBaytRepository = AppContainer.repository,
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedCategory = MutableStateFlow(FoodCategory.ALL)
  private val selectedSlot = MutableStateFlow(MockData.pickupTimeSlots.first())
  private val orderNote = MutableStateFlow("")

  private val _isRefreshing = MutableStateFlow(false)
  val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

  fun refresh() {
    if (_isRefreshing.value) return
    viewModelScope.launch {
      _isRefreshing.value = true
      repository.refreshAll()
      _isRefreshing.value = false
    }
  }

  val homeState: StateFlow<HomeState> = combine(
    searchQuery,
    selectedCategory,
    repository.mothers,
    repository.dishes,
    repository.basket,
  ) { query, category, mothers, dishes, basket ->
    val q = query.trim()
    val matchingDishMotherIds = dishes
      .filter { (category == FoodCategory.ALL || it.category == category) && (q.isEmpty() || it.name.contains(q, true)) }
      .map { it.motherId }
      .toSet()

    val filtered = mothers.filter { m ->
      val textOk = q.isEmpty() || m.name.contains(q, true) || m.kitchenName.contains(q, true) || m.area.contains(q, true) || m.id in matchingDishMotherIds
      val catOk = category == FoodCategory.ALL || m.id in matchingDishMotherIds
      textOk && catOk
    }.sortedBy { it.distanceKm }

    HomeState(
      searchQuery = query,
      selectedCategory = category,
      mothers = filtered,
      basketCount = basket.sumOf { it.quantity },
      basketTotalEgp = basket.sumOf { it.lineTotalEgp },
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

  val basketState: StateFlow<BasketState> = combine(
    repository.basket,
    repository.mothers,
    selectedSlot,
    orderNote,
  ) { items, mothers, slot, note ->
    val mother = mothers.find { it.id == items.firstOrNull()?.dish?.motherId }
    BasketState(
      items = items,
      motherName = mother?.kitchenName.orEmpty(),
      area = mother?.area.orEmpty(),
      selectedSlot = slot,
      note = note,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BasketState())

  val orders: StateFlow<List<Order>> = repository.orders
  val chatThreads: StateFlow<List<ChatThread>> = repository.chatThreads
  val basket: StateFlow<List<BasketItem>> = repository.basket
  val errorMessage: StateFlow<String?> = repository.errorMessage

  fun clearError() = repository.clearError()

  fun onSearchChange(q: String) { searchQuery.value = q }
  fun onCategoryChange(cat: FoodCategory) { selectedCategory.value = cat }

  fun observeMother(motherId: String): Flow<Mother?> = repository.getMotherById(motherId)
  fun observeDishes(motherId: String): Flow<List<Dish>> = repository.getDishesForMother(motherId)
  fun observeOrder(orderId: String): Flow<Order?> = repository.getOrderById(orderId)
  fun observeChat(motherId: String): Flow<ChatThread?> = repository.getChatThread(motherId)

  fun addDish(dish: Dish) = repository.addToBasket(dish)
  fun updateQuantity(dishId: String, delta: Int) = repository.updateBasketQuantity(dishId, delta)
  fun selectSlot(slot: String) { selectedSlot.value = slot }
  fun onNoteChange(text: String) { orderNote.value = text }

  fun confirmOrder(onCreated: (Order) -> Unit) {
    viewModelScope.launch {
      val created = repository.placeOrder(selectedSlot.value, orderNote.value)
      if (created != null) {
        orderNote.value = ""
        onCreated(created)
      }
    }
  }

  fun sendMessage(motherId: String, text: String) {
    viewModelScope.launch { repository.sendMessage(motherId, text) }
  }

  suspend fun refreshChat(motherId: String) = repository.refreshChat(motherId)
}
