package com.example.ablafahida.data.repository

import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.model.ChefKitchen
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
 * واجهة المستودع الرئيسية (Repository Interface).
 *
 * تفصل طبقة الـ ViewModel عن مصدر البيانات تماماً.
 * كل العمليات هنا مرتبطة مباشرة بـ [com.example.ablafahida.data.api.ApiService] و DataStore.
 */
interface AblaFahidaRepository {
  val mothers: StateFlow<List<Mother>>
  val dishes: StateFlow<List<Dish>>
  val basket: StateFlow<List<BasketItem>>
  val orders: StateFlow<List<Order>>
  val chatThreads: StateFlow<List<ChatThread>>
  val chefKitchen: StateFlow<ChefKitchen>
  val currentUser: StateFlow<UserSession?>

  // Auth operations (persisted via DataStore)
  suspend fun login(phone: String, password: String): Result<UserSession>
  suspend fun register(name: String, phone: String, password: String, role: UserRole): Result<UserSession>
  suspend fun logout()

  fun getMotherById(motherId: String): Flow<Mother?>
  fun getDishesForMother(motherId: String): Flow<List<Dish>>
  fun getOrderById(orderId: String): Flow<Order?>
  fun getChatThread(motherId: String): Flow<ChatThread?>

  // Basket operations (transient checkout cart before placing an order)
  fun addToBasket(dish: Dish)
  fun updateBasketQuantity(dishId: String, delta: Int)
  fun clearBasket()

  // Order operations
  suspend fun placeOrder(pickupTimeSlot: String, note: String): Order?
  fun advanceOrderStatus(orderId: String)
  fun setOrderStatus(orderId: String, status: OrderStatus)

  // Chat operations
  suspend fun sendMessage(motherId: String, text: String)
  suspend fun refreshChat(motherId: String) {}

  // Chef Mode operations
  fun registerChefKitchen(
    motherName: String,
    kitchenName: String,
    area: String,
    phone: String,
    story: String,
  )

  fun saveChefDish(
    existingDishId: String?,
    name: String,
    description: String,
    priceEgp: Int,
    emoji: String,
    category: FoodCategory,
    servings: String,
    isAvailableToday: Boolean,
  )

  fun toggleDishAvailability(dishId: String)
  fun deleteChefDish(dishId: String)
  fun getDishById(dishId: String): Dish?
}
