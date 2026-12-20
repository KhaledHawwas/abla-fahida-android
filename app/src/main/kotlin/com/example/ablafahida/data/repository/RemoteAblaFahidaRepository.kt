package com.example.ablafahida.data.repository

import com.example.ablafahida.data.api.ApiClient
import com.example.ablafahida.data.api.ApiService
import com.example.ablafahida.data.api.CreateDishRequest
import com.example.ablafahida.data.api.CreateOrderRequest
import com.example.ablafahida.data.api.DishDto
import com.example.ablafahida.data.api.KitchenDto
import com.example.ablafahida.data.api.LoginRequest
import com.example.ablafahida.data.api.OrderDto
import com.example.ablafahida.data.api.OrderItemRequest
import com.example.ablafahida.data.api.RegisterRequest
import com.example.ablafahida.data.api.SendMessageRequest
import com.example.ablafahida.data.api.UpdateOrderStatusRequest
import com.example.ablafahida.data.local.SessionStore
import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.ChatMessage
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.data.model.UserRole
import com.example.ablafahida.data.model.UserSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * مستودع يتصل بالباك إند الحقيقي عبر Retrofit + Gson،
 * ويحفظ التوكن والدور في DataStore عبر [SessionStore].
 */
class RemoteAblaFahidaRepository(
  private val sessionStore: SessionStore?,
  baseUrl: String = ApiClient.DEFAULT_BASE_URL,
) : AblaFahidaRepository {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _currentUser = MutableStateFlow<UserSession?>(null)
  override val currentUser: StateFlow<UserSession?> = _currentUser.asStateFlow()

  private val _mothers = MutableStateFlow<List<Mother>>(emptyList())
  override val mothers: StateFlow<List<Mother>> = _mothers.asStateFlow()

  private val _dishes = MutableStateFlow<List<Dish>>(emptyList())
  override val dishes: StateFlow<List<Dish>> = _dishes.asStateFlow()

  private val _basket = MutableStateFlow<List<BasketItem>>(emptyList())
  override val basket: StateFlow<List<BasketItem>> = _basket.asStateFlow()

  private val _orders = MutableStateFlow<List<Order>>(emptyList())
  override val orders: StateFlow<List<Order>> = _orders.asStateFlow()

  private val _chatThreads = MutableStateFlow<List<ChatThread>>(emptyList())
  override val chatThreads: StateFlow<List<ChatThread>> = _chatThreads.asStateFlow()

  private val api: ApiService = ApiClient.create(
    baseUrl = baseUrl,
    tokenProvider = { _currentUser.value?.token },
  )

  init {
    scope.launch {
      sessionStore?.sessionFlow?.collect { saved ->
        _currentUser.value = saved
        if (saved != null) refreshAll()
      }
    }
    scope.launch { refreshAll() }
  }

  private suspend fun refreshAll() {
    runCatching {
      val kitchens = api.getKitchens()
      _mothers.value = kitchens.map { it.toMother() }
      val allDishes = mutableListOf<Dish>()
      kitchens.forEach { k ->
        runCatching { api.getKitchenDishes(k.id) }.getOrNull()?.let { list ->
          allDishes += list.map { it.toDish() }
        }
      }
      _dishes.value = allDishes
    }
    val role = _currentUser.value?.role ?: UserRole.CUSTOMER
    runCatching {
      val remoteOrders = if (role == UserRole.CHEF) api.getChefOrders() else api.getMyOrders()
      _orders.value = remoteOrders.map { it.toOrder() }
    }
  }

  override suspend fun login(phone: String, password: String): Result<UserSession> = runCatching {
    val res = api.login(LoginRequest(phone.trim(), password))
    val session = UserSession(res.token, res.user.id, res.user.name, res.user.phone, UserRole.fromApi(res.user.role))
    _currentUser.value = session
    sessionStore?.saveSession(session)
    refreshAll()
    session
  }

  override suspend fun register(name: String, phone: String, password: String, role: UserRole): Result<UserSession> = runCatching {
    val res = api.register(RegisterRequest(name.trim(), phone.trim(), password, role.apiValue))
    val session = UserSession(res.token, res.user.id, res.user.name, res.user.phone, UserRole.fromApi(res.user.role))
    _currentUser.value = session
    sessionStore?.saveSession(session)
    refreshAll()
    session
  }

  override suspend fun logout() {
    _currentUser.value = null
    sessionStore?.clearSession()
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
        ChatThread(it.id, it.name, it.avatarEmoji, emptyList())
      }
    }

  override fun getDishById(dishId: String): Dish? = _dishes.value.find { it.id == dishId }

  override fun addToBasket(dish: Dish) {
    if (!dish.isAvailableToday) return
    _basket.update { current ->
      val sameKitchen = if (current.isNotEmpty() && current.first().dish.motherId != dish.motherId) emptyList() else current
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
          val next = item.quantity + delta
          if (next > 0) item.copy(quantity = next) else null
        } else item
      }
    }
  }

  override suspend fun placeOrder(pickupTimeSlot: String, note: String): Order? {
    val items = _basket.value
    if (items.isEmpty()) return null
    val kitchenId = items.first().dish.motherId
    return runCatching {
      val created = api.createOrder(
        CreateOrderRequest(
          kitchenId = kitchenId,
          pickupTime = pickupTimeSlot,
          note = note.trim(),
          items = items.map { OrderItemRequest(it.dish.id, it.quantity) },
        ),
      ).toOrder()
      _orders.update { listOf(created) + it }
      _basket.value = emptyList()
      created
    }.getOrNull()
  }

  override fun setOrderStatus(orderId: String, status: OrderStatus) {
    scope.launch {
      runCatching {
        val updated = api.updateOrderStatus(orderId, UpdateOrderStatusRequest(status.apiValue)).toOrder()
        _orders.update { list -> list.map { if (it.id == orderId) updated else it } }
      }
    }
  }

  override suspend fun refreshChat(motherId: String) {
    val mother = _mothers.value.find { it.id == motherId } ?: return
    runCatching {
      val msgs = api.getChatMessages(motherId).map {
        ChatMessage(it.id, it.text, it.isFromCustomer, it.createdAt ?: "الآن")
      }
      val thread = ChatThread(mother.id, mother.name, mother.avatarEmoji, msgs)
      _chatThreads.update { list -> listOf(thread) + list.filterNot { it.motherId == motherId } }
    }
  }

  override suspend fun sendMessage(motherId: String, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    runCatching {
      api.sendMessage(SendMessageRequest(motherId, trimmed))
      refreshChat(motherId)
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
    scope.launch {
      val req = CreateDishRequest(name.trim(), description.trim(), priceEgp, null, category.name, servings.trim(), isAvailableToday)
      runCatching {
        val saved = if (existingDishId != null) api.updateDish(existingDishId, req).toDish() else api.createDish(req).toDish()
        _dishes.update { list -> listOf(saved) + list.filterNot { it.id == saved.id } }
      }
    }
  }

  override fun toggleDishAvailability(dishId: String) {
    val dish = _dishes.value.find { it.id == dishId } ?: return
    saveChefDish(dish.id, dish.name, dish.description, dish.priceEgp, dish.emoji, dish.category, dish.servings, !dish.isAvailableToday)
  }

  override fun deleteChefDish(dishId: String) {
    scope.launch {
      runCatching {
        api.deleteDish(dishId)
        _dishes.update { list -> list.filterNot { it.id == dishId } }
      }
    }
  }
}

private fun KitchenDto.toMother() = Mother(
  id = id,
  name = name,
  kitchenName = kitchenName ?: name,
  area = area ?: "القاهرة",
  distanceKm = distanceKm ?: 1.5,
  avatarEmoji = "👩‍🍳",
  story = story ?: "أكل بيتي طازة يوم بيوم.",
  rating = rating ?: 4.9,
)

private fun DishDto.toDish() = Dish(
  id = id,
  motherId = kitchenId,
  name = name,
  description = description.orEmpty(),
  priceEgp = price,
  emoji = "🍲",
  category = runCatching { FoodCategory.valueOf(category ?: "TAGINES") }.getOrDefault(FoodCategory.TAGINES),
  servings = servings ?: "يكفي فردين",
  isAvailableToday = isAvailableToday,
)

private fun OrderDto.toOrder() = Order(
  id = id,
  pickupCode = pickupCode,
  motherId = kitchenId,
  motherName = kitchenName ?: "مطبخ",
  area = area ?: "القاهرة",
  items = items.map {
    BasketItem(
      dish = Dish(it.dishId, kitchenId, it.dishName, "", it.price, "🍲", FoodCategory.TAGINES, ""),
      quantity = it.quantity,
    )
  },
  totalEgp = total,
  pickupTimeSlot = pickupTime,
  note = note.orEmpty(),
  status = OrderStatus.fromApi(status),
)
