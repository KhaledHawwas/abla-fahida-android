package com.example.ablafahida.data.repository

import com.example.ablafahida.data.mock.MockData
import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.ChatMessage
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.model.ChefKitchen
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.ImpactSummary
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.data.model.UserRole
import com.example.ablafahida.data.model.UserSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.random.Random

/**
 * مستودع تجريبي (Fake Repository) يحفظ البيانات في الذاكرة ويحاكي ردود الأم وحالة الطلبات.
 *
 * مناسب لمشروع الكلية وللتطوير السريع بدون سيرفر، ويمكن استبداله لاحقاً بـ RealRepository
 * يعتمد على Retrofit/Room أو Firebase بدون تعديل أي ViewModel أو شاشة.
 */
class FakeAblaFahidaRepository : AblaFahidaRepository {

  private val _onboardingCompleted = MutableStateFlow(false)
  override val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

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

  private val _chefKitchen = MutableStateFlow(ChefKitchen())
  override val chefKitchen: StateFlow<ChefKitchen> = _chefKitchen.asStateFlow()

  private val _favoriteMotherIds = MutableStateFlow(setOf("m1"))
  override val favoriteMotherIds: StateFlow<Set<String>> = _favoriteMotherIds.asStateFlow()

  private val _currentUser = MutableStateFlow<UserSession?>(null)
  override val currentUser: StateFlow<UserSession?> = _currentUser.asStateFlow()

  private var replyCounter = 0

  override fun completeOnboarding() {
    _onboardingCompleted.value = true
  }

  override suspend fun login(phone: String, password: String): Result<UserSession> {
    delay(250)
    if (phone.isBlank() || password.length < 4) {
      return Result.failure(IllegalArgumentException("تأكد من رقم الموبايل وكلمة المرور (4 أحرف على الأقل)"))
    }
    val session = UserSession(
      token = "fake_token_${System.currentTimeMillis()}",
      userId = "u_${phone.takeLast(4)}",
      name = "محمود سمير",
      phone = phone.trim(),
      role = UserRole.CUSTOMER,
    )
    _currentUser.value = session
    return Result.success(session)
  }

  override suspend fun register(
    name: String,
    phone: String,
    password: String,
    role: UserRole,
  ): Result<UserSession> {
    delay(250)
    if (name.isBlank() || phone.isBlank() || password.length < 4) {
      return Result.failure(IllegalArgumentException("من فضلك أكمل كل البيانات بشكل صحيح"))
    }
    val session = UserSession(
      token = "fake_token_${System.currentTimeMillis()}",
      userId = "u_${System.currentTimeMillis()}",
      name = name.trim(),
      phone = phone.trim(),
      role = role,
    )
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
      threads.find { it.motherId == motherId } ?: run {
        val mother = _mothers.value.find { it.id == motherId }
        mother?.let {
          ChatThread(
            motherId = it.id,
            motherName = it.name,
            motherEmoji = it.avatarEmoji,
            kitchenName = it.kitchenName,
            messages = emptyList(),
          )
        }
      }
    }

  override fun getImpactSummary(): Flow<ImpactSummary> =
    orders.map { orderList ->
      val totalSpent = orderList.sumOf { it.totalEgp }
      val totalToMothers = orderList.sumOf { it.motherShareEgp }
      val uniqueMothers = orderList.map { it.motherId }.toSet().size
      ImpactSummary(
        userOrdersCount = orderList.size,
        userSpentEgp = totalSpent,
        userToMothersEgp = totalToMothers,
        mothersSupportedCount = uniqueMothers,
        communityMealsCount = 4820 + orderList.size,
        communityIncomeEgp = 742_500 + totalToMothers,
      )
    }

  override fun toggleFavoriteMother(motherId: String) {
    _favoriteMotherIds.update { current ->
      if (motherId in current) current - motherId else current + motherId
    }
  }

  override fun addToBasket(dish: Dish) {
    if (!dish.isAvailableToday) return
    _basket.update { current ->
      // Keep basket scoped to one mother's kitchen at a time for pickup simplicity
      val filtered = if (current.isNotEmpty() && current.first().dish.motherId != dish.motherId) {
        emptyList()
      } else {
        current
      }
      val existing = filtered.find { it.dish.id == dish.id }
      if (existing != null) {
        filtered.map {
          if (it.dish.id == dish.id) it.copy(quantity = it.quantity + 1) else it
        }
      } else {
        filtered + BasketItem(dish = dish, quantity = 1)
      }
    }
  }

  override fun updateBasketQuantity(dishId: String, delta: Int) {
    _basket.update { current ->
      current.mapNotNull { item ->
        if (item.dish.id == dishId) {
          val nextQty = item.quantity + delta
          if (nextQty > 0) item.copy(quantity = nextQty) else null
        } else {
          item
        }
      }
    }
  }

  override fun clearBasket() {
    _basket.value = emptyList()
  }

  override suspend fun placeOrder(pickupTimeSlot: String, note: String): Order? {
    val currentItems = _basket.value
    if (currentItems.isEmpty()) return null
    val motherId = currentItems.first().dish.motherId
    val mother = _mothers.value.find { it.id == motherId } ?: return null

    delay(350) // Simulate lightweight network latency

    val code = "AF-${Random.nextInt(1000, 9999)}"
    val newOrder = Order(
      id = "ord_${System.currentTimeMillis()}",
      pickupCode = code,
      motherId = mother.id,
      motherName = mother.name,
      motherEmoji = mother.avatarEmoji,
      area = mother.area,
      items = currentItems,
      totalEgp = currentItems.sumOf { it.lineTotalEgp },
      pickupTimeSlot = pickupTimeSlot,
      note = note.trim(),
      status = OrderStatus.PENDING,
      createdAtLabel = "الآن",
    )

    _orders.update { listOf(newOrder) + it }
    _basket.value = emptyList()
    return newOrder
  }

  override fun advanceOrderStatus(orderId: String) {
    _orders.update { list ->
      list.map { order ->
        if (order.id == orderId) {
          val nextStatus = when (order.status) {
            OrderStatus.PENDING -> OrderStatus.ACCEPTED
            OrderStatus.ACCEPTED -> OrderStatus.READY
            OrderStatus.READY -> OrderStatus.PICKED_UP
            OrderStatus.PICKED_UP, OrderStatus.REJECTED, OrderStatus.CANCELLED -> order.status
          }
          order.copy(status = nextStatus)
        } else {
          order
        }
      }
    }
  }

  override fun setOrderStatus(orderId: String, status: OrderStatus) {
    _orders.update { list ->
      list.map { order -> if (order.id == orderId) order.copy(status = status) else order }
    }
  }

  override suspend fun sendMessage(motherId: String, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val mother = _mothers.value.find { it.id == motherId } ?: return

    val customerMsg = ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      text = trimmed,
      isFromCustomer = true,
      timeLabel = "الآن",
    )

    // Append customer message & show typing indicator
    _chatThreads.update { threads ->
      val exists = threads.any { it.motherId == motherId }
      if (exists) {
        threads.map { thread ->
          if (thread.motherId == motherId) {
            thread.copy(
              messages = thread.messages + customerMsg,
              unreadCount = 0,
              isMotherTyping = true,
            )
          } else {
            thread
          }
        }
      } else {
        listOf(
          ChatThread(
            motherId = mother.id,
            motherName = mother.name,
            motherEmoji = mother.avatarEmoji,
            kitchenName = mother.kitchenName,
            messages = listOf(customerMsg),
            unreadCount = 0,
            isMotherTyping = true,
          ),
        ) + threads
      }
    }

    // Simulate mother typing & replying locally
    delay(1100)
    val replyText = MockData.autoReplies[replyCounter % MockData.autoReplies.size]
    replyCounter++
    val motherReply = ChatMessage(
      id = "msg_reply_${System.currentTimeMillis()}",
      text = replyText,
      isFromCustomer = false,
      timeLabel = "الآن",
    )

    _chatThreads.update { threads ->
      threads.map { thread ->
        if (thread.motherId == motherId) {
          thread.copy(
            messages = thread.messages + motherReply,
            isMotherTyping = false,
          )
        } else {
          thread
        }
      }
    }
  }

  override fun markThreadAsRead(motherId: String) {
    _chatThreads.update { threads ->
      threads.map { if (it.motherId == motherId) it.copy(unreadCount = 0) else it }
    }
  }

  override fun registerChefKitchen(
    motherName: String,
    kitchenName: String,
    area: String,
    phone: String,
    story: String,
  ) {
    val registered = ChefKitchen(
      isRegistered = true,
      motherId = "chef_me",
      motherName = motherName.trim(),
      kitchenName = kitchenName.trim(),
      area = area.trim(),
      phone = phone.trim(),
      story = story.trim(),
      avatarEmoji = "👩‍🍳",
    )
    _chefKitchen.value = registered

    // Also add or update her kitchen in the public mothers list so she appears on Home!
    val chefAsMother = Mother(
      id = registered.motherId,
      name = registered.motherName,
      kitchenName = registered.kitchenName,
      area = registered.area,
      distanceKm = 0.5,
      avatarEmoji = registered.avatarEmoji,
      story = registered.story.ifBlank { "مطبخ بيتي جديد بأكل طازة يوم بيوم." },
      quote = "أكل البيت معمول بحب ونضافة.",
      rating = 5.0,
      ordersCompleted = 1,
      responseTimeLabel = "ترد فوراً",
      specialties = listOf("أكل بيتي", "طازة يومياً"),
      reviews = emptyList(),
    )
    _mothers.update { list ->
      val filtered = list.filterNot { it.id == registered.motherId }
      listOf(chefAsMother) + filtered
    }
  }

  override fun saveChefDish(
    existingDishId: String?,
    name: String,
    description: String,
    priceEgp: Int,
    emoji: String,
    category: FoodCategory,
    servings: String,
    isAvailableToday: Boolean,
  ) {
    val motherId = _chefKitchen.value.motherId
    if (existingDishId != null) {
      _dishes.update { list ->
        list.map { dish ->
          if (dish.id == existingDishId) {
            dish.copy(
              name = name.trim(),
              description = description.trim(),
              priceEgp = priceEgp,
              emoji = emoji,
              category = category,
              servings = servings.trim(),
              isAvailableToday = isAvailableToday,
            )
          } else {
            dish
          }
        }
      }
    } else {
      val newDish = Dish(
        id = "dish_${System.currentTimeMillis()}",
        motherId = motherId,
        name = name.trim(),
        description = description.trim(),
        priceEgp = priceEgp,
        emoji = emoji,
        category = category,
        servings = servings.trim().ifBlank { "يكفي فردين" },
        isAvailableToday = isAvailableToday,
        isPopular = false,
      )
      _dishes.update { listOf(newDish) + it }
    }
  }

  override fun toggleDishAvailability(dishId: String) {
    _dishes.update { list ->
      list.map { dish ->
        if (dish.id == dishId) dish.copy(isAvailableToday = !dish.isAvailableToday) else dish
      }
    }
  }

  override fun deleteChefDish(dishId: String) {
    _dishes.update { list -> list.filterNot { it.id == dishId } }
  }

  override fun getDishById(dishId: String): Dish? = _dishes.value.find { it.id == dishId }
}
