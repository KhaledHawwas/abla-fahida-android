package com.example.ablafahida.data.repository

import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.data.model.UserRole
import com.example.ablafahida.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * واجهة المستودع (Repository Interface).
 * تفصل الشاشات والـ ViewModel عن مصدر البيانات (Fake أو Real API).
 */
interface AblaFahidaRepository {
  val currentUser: StateFlow<UserSession?>
  val mothers: StateFlow<List<Mother>>
  val dishes: StateFlow<List<Dish>>
  val basket: StateFlow<List<BasketItem>>
  val orders: StateFlow<List<Order>>
  val chatThreads: StateFlow<List<ChatThread>>
  val errorMessage: StateFlow<String?>

  fun clearError()

  // Refresh
  suspend fun refreshAll() {}

  // Auth
  suspend fun login(phone: String, password: String): Result<UserSession>
  suspend fun register(name: String, phone: String, password: String, role: UserRole): Result<UserSession>
  suspend fun logout()

  // Queries
  fun getMotherById(motherId: String): Flow<Mother?>
  fun getDishesForMother(motherId: String): Flow<List<Dish>>
  fun getOrderById(orderId: String): Flow<Order?>
  fun getChatThread(motherId: String): Flow<ChatThread?>
  fun getDishById(dishId: String): Dish?

  // Basket
  fun addToBasket(dish: Dish)
  fun updateBasketQuantity(dishId: String, delta: Int)

  // Orders
  suspend fun placeOrder(pickupTimeSlot: String, note: String): Order?
  fun setOrderStatus(orderId: String, status: OrderStatus)

  // Chat
  suspend fun sendMessage(motherId: String, text: String)
  suspend fun refreshChat(motherId: String) {}

  // Chef Dish CRUD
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
