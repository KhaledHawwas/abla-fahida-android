package com.example.tabkhetbayt.data.repository

import com.example.tabkhetbayt.data.mock.MockData
import com.example.tabkhetbayt.data.model.BasketItem
import com.example.tabkhetbayt.data.model.ChatMessage
import com.example.tabkhetbayt.data.model.ChatThread
import com.example.tabkhetbayt.data.model.Dish
import com.example.tabkhetbayt.data.model.FoodCategory
import com.example.tabkhetbayt.data.model.Mother
import com.example.tabkhetbayt.data.model.Order
import com.example.tabkhetbayt.data.model.OrderStatus
import com.example.tabkhetbayt.data.model.UserRole
import com.example.tabkhetbayt.data.model.UserSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class FakeTabkhetBaytRepository : TabkhetBaytRepository {

  private val _currentUser = MutableStateFlow<UserSession?>(null)
  override val currentUser: StateFlow<UserSession?> = _currentUser.asStateFlow()

  private val _mothers = MutableStateFlow(MockData.mothers)
  override val mothers: StateFlow<List<Mother>> = _mothers.asStateFlow()

  private val _dishes = MutableStateFlow(MockData.dishes)
  override val dishes: StateFlow<List<Dish>> = _dishes.asStateFlow()

  private val _basket = MutableStateFlow<List<BasketItem>>(emptyList())
  override val basket: StateFlow<List<BasketItem>> = _basket.asStateFlow()

  private val _orders = MutableStateFlow(MockData.initialOrders)
  override val orders: StateFlow<List<Order>> = _orders.asStateFlow()

  private val _chatThreads = MutableStateFlow(MockData.initialChatThreads)
  override val chatThreads: StateFlow<List<ChatThread>> = _chatThreads.asStateFlow()

  private val _hasChefKitchen = MutableStateFlow(true)
  override val hasChefKitchen: StateFlow<Boolean> = _hasChefKitchen.asStateFlow()

  private val _chefKitchenId = MutableStateFlow<String?>("m1")
  override val chefKitchenId: StateFlow<String?> = _chefKitchenId.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  override fun clearError() {
    _errorMessage.value = null
  }

  override suspend fun createChefKitchen(name: String, locationText: String, story: String): Boolean {
    _hasChefKitchen.value = true
    return true
  }

  private val demoChefMotherId = "m1"

  override suspend fun refreshAll() {
    delay(350)
  }

  override suspend fun login(phone: String, password: String): Result<UserSession> {
    com.example.tabkhetbayt.data.validation.ApiValidators.validateLogin(phone, password)?.let {
      return Result.failure(IllegalArgumentException(it))
    }
    val session = UserSession("fake_token", "u1", "مستخدم تجريبي", phone.trim(), UserRole.CUSTOMER)
    _currentUser.value = session
    return Result.success(session)
  }

  override suspend fun register(
    name: String,
    phone: String,
    password: String,
    role: UserRole,
  ): Result<UserSession> {
    com.example.tabkhetbayt.data.validation.ApiValidators.validateRegister(name, phone, password)?.let {
      return Result.failure(IllegalArgumentException(it))
    }
    val session = UserSession("fake_token", "u1", name.trim(), phone.trim(), role)
    _currentUser.value = session
    return Result.success(session)
  }

  override suspend fun logout() {
    _currentUser.value = null
  }

  override fun getMotherById(motherId: String): Flow<Mother?> =
    mothers.map { list -> list.find { it.id == motherId } }

  override fun getDishesForMother(motherId: String): Flow<List<Dish>> =
    dishes.map { list -> list.filter { it.motherId == motherId } }

  override fun getOrderById(orderId: String): Flow<Order?> =
    orders.map { list -> list.find { it.id == orderId } }

  override fun getChatThread(motherId: String): Flow<ChatThread?> =
    chatThreads.map { threads ->
      threads.find { it.motherId == motherId } ?: _mothers.value.find { it.id == motherId }?.let {
        ChatThread(it.id, it.name, emptyList())
      }
    }

  override fun getDishById(dishId: String): Dish? = _dishes.value.find { it.id == dishId }

  override fun addToBasket(dish: Dish) {
    if (!dish.isAvailableToday) return
    _basket.update { current ->
      val sameKitchen = if (current.isNotEmpty() && current.first().dish.motherId != dish.motherId) {
        emptyList()
      } else {
        current
      }
      val existing = sameKitchen.find { it.dish.id == dish.id }
      if (existing != null) {
        sameKitchen.map { if (it.dish.id == dish.id) it.copy(quantity = it.quantity + 1) else it }
      } else {
        sameKitchen + BasketItem(dish, 1)
      }
    }
  }

  override fun updateBasketQuantity(dishId: String, delta: Int) {
    _basket.update { current ->
      current.mapNotNull { item ->
        if (item.dish.id == dishId) {
          val next = (item.quantity + delta).coerceAtMost(100)
          if (next > 0) item.copy(quantity = next) else null
        } else {
          item
        }
      }
    }
  }

  override suspend fun placeOrder(pickupTimeSlot: String, note: String): Order? {
    val items = _basket.value
    if (items.isEmpty()) return null
    val mother = _mothers.value.find { it.id == items.first().dish.motherId } ?: return null

    val order = Order(
      id = "ord_${System.currentTimeMillis()}",
      pickupCode = "TB-${Random.nextInt(1000, 9999)}",
      motherId = mother.id,
      motherName = mother.name,
      area = mother.area,
      items = items,
      totalEgp = items.sumOf { it.lineTotalEgp },
      pickupTimeSlot = pickupTimeSlot,
      note = note.trim(),
      status = OrderStatus.PENDING,
    )
    _orders.update { listOf(order) + it }
    _basket.value = emptyList()
    return order
  }

  override fun setOrderStatus(orderId: String, status: OrderStatus) {
    _orders.update { list ->
      list.map { if (it.id == orderId) it.copy(status = status) else it }
    }
  }

  override suspend fun sendMessage(motherId: String, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val mother = _mothers.value.find { it.id == motherId } ?: return

    val msg = ChatMessage("msg_${System.currentTimeMillis()}", trimmed, true, "الآن")
    appendMessage(mother, msg)

    delay(800)
    val reply = ChatMessage("reply_${System.currentTimeMillis()}", "حاضر من عيني.", false, "الآن")
    appendMessage(mother, reply)
  }

  private fun appendMessage(mother: Mother, msg: ChatMessage) {
    _chatThreads.update { threads ->
      val exists = threads.any { it.motherId == mother.id }
      if (exists) {
        threads.map { if (it.motherId == mother.id) it.copy(messages = it.messages + msg) else it }
      } else {
        listOf(ChatThread(mother.id, mother.name, listOf(msg))) + threads
      }
    }
  }

  override fun saveChefDish(
    existingDishId: String?,
    name: String,
    description: String,
    priceEgp: Int,
    category: FoodCategory,
    servings: String,
    isAvailableToday: Boolean,
  ) {
    if (existingDishId != null) {
      _dishes.update { list ->
        list.map {
          if (it.id == existingDishId) {
            it.copy(
              name = name.trim(),
              description = description.trim(),
              priceEgp = priceEgp,
              category = category,
              servings = servings.trim(),
              isAvailableToday = isAvailableToday,
            )
          } else {
            it
          }
        }
      }
    } else {
      val newDish = Dish(
        id = "dish_${System.currentTimeMillis()}",
        motherId = demoChefMotherId,
        name = name.trim(),
        description = description.trim(),
        priceEgp = priceEgp,
        category = category,
        servings = servings.trim().ifBlank { "يكفي فردين" },
        isAvailableToday = isAvailableToday,
      )
      _dishes.update { listOf(newDish) + it }
    }
  }

  override fun toggleDishAvailability(dishId: String) {
    _dishes.update { list ->
      list.map { if (it.id == dishId) it.copy(isAvailableToday = !it.isAvailableToday) else it }
    }
  }

  override fun deleteChefDish(dishId: String) {
    _dishes.update { list -> list.filterNot { it.id == dishId } }
  }
}
