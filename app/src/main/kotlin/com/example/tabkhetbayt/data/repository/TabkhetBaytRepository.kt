package com.example.tabkhetbayt.data.repository

import com.example.tabkhetbayt.data.model.BasketItem
import com.example.tabkhetbayt.data.model.ChatThread
import com.example.tabkhetbayt.data.model.Dish
import com.example.tabkhetbayt.data.model.FoodCategory
import com.example.tabkhetbayt.data.model.Mother
import com.example.tabkhetbayt.data.model.Order
import com.example.tabkhetbayt.data.model.OrderStatus
import com.example.tabkhetbayt.data.model.UserRole
import com.example.tabkhetbayt.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface TabkhetBaytRepository {
  val currentUser: StateFlow<UserSession?>
  val mothers: StateFlow<List<Mother>>
  val dishes: StateFlow<List<Dish>>
  val basket: StateFlow<List<BasketItem>>
  val orders: StateFlow<List<Order>>
  val chatThreads: StateFlow<List<ChatThread>>
  val hasChefKitchen: StateFlow<Boolean>
  val chefKitchenId: StateFlow<String?>
  val errorMessage: StateFlow<String?>

  fun clearError()
  suspend fun createChefKitchen(name: String, locationText: String, story: String): Boolean

  suspend fun refreshAll() {}

  suspend fun login(phone: String, password: String): Result<UserSession>
  suspend fun register(name: String, phone: String, password: String, role: UserRole): Result<UserSession>
  suspend fun logout()

  fun getMotherById(motherId: String): Flow<Mother?>
  fun getDishesForMother(motherId: String): Flow<List<Dish>>
  fun getOrderById(orderId: String): Flow<Order?>
  fun getChatThread(motherId: String): Flow<ChatThread?>
  fun getDishById(dishId: String): Dish?

  fun addToBasket(dish: Dish)
  fun updateBasketQuantity(dishId: String, delta: Int)

  suspend fun placeOrder(pickupTimeSlot: String, note: String): Order?
  fun setOrderStatus(orderId: String, status: OrderStatus)

  suspend fun sendMessage(motherId: String, text: String)
  suspend fun refreshChat(motherId: String) {}

  fun saveChefDish(
    existingDishId: String?,
    name: String,
    description: String,
    priceEgp: Int,
    category: FoodCategory,
    servings: String,
    isAvailableToday: Boolean,
  )

  fun toggleDishAvailability(dishId: String)
  fun deleteChefDish(dishId: String)
}
