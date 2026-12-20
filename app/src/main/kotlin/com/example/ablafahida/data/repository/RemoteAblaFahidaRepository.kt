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
import com.example.ablafahida.data.model.ChefKitchen
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.ImpactSummary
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
 * مستودع حقيقي يتصل بسيرفر REST API عبر Retrofit + Gson،
 * ويحفظ التوكن والدور في DataStore عبر [SessionStore].
 */
class RemoteAblaFahidaRepository(
  private val sessionStore: SessionStore?,
  baseUrl: String = ApiClient.DEFAULT_BASE_URL,
) : AblaFahidaRepository {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _onboardingCompleted = MutableStateFlow(false)
  override val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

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

  private val _chefKitchen = MutableStateFlow(ChefKitchen())
  override val chefKitchen: StateFlow<ChefKitchen> = _chefKitchen.asStateFlow()

  private val _favoriteMotherIds = MutableStateFlow<Set<String>>(emptySet())
  override val favoriteMotherIds: StateFlow<Set<String>> = _favoriteMotherIds.asStateFlow()

  private val api: ApiService = ApiClient.create(
    baseUrl = baseUrl,
    tokenProvider = { _currentUser.value?.token },
  )

  init {
    scope.launch {
      sessionStore?.sessionFlow?.collect { saved ->
        _currentUser.value = saved
        if (saved != null) {
          refreshInitialData()
        }
      }
    }
    scope.launch { refreshInitialData() }
  }

  private suspend fun refreshInitialData() {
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
    refreshOrders()
  }

  private suspend fun refreshOrders() {
    val role = _currentUser.value?.role ?: UserRole.CUSTOMER
    runCatching {
      val remoteOrders = if (role == UserRole.CHEF) api.getChefOrders() else api.getMyOrders()
      _orders.value = remoteOrders.map { it.toOrder() }
    }
  }

  override fun completeOnboarding() {
    _onboardingCompleted.value = true
  }

  override suspend fun login(phone: String, password: String): Result<UserSession> = runCatching {
    val res = api.login(LoginRequest(phone = phone.trim(), password = password))
    val session = UserSession(
      token = res.token,
      userId = res.user.id,
      name = res.user.name,
      phone = res.user.phone,
      role = UserRole.fromApi(res.user.role),
    )
    _currentUser.value = session
    sessionStore?.saveSession(session)
    refreshInitialData()
    session
  }

  override suspend fun register(
    name: String,
    phone: String,
    password: String,
    role: UserRole,
  ): Result<UserSession> = runCatching {
    val res = api.register(
      RegisterRequest(
        name = name.trim(),
        phone = phone.trim(),
        password = password,
        role = role.apiValue,
      ),
    )
    val session = UserSession(
      token = res.token,
      userId = res.user.id,
      name = res.user.name,
      phone = res.user.phone,
      role = UserRole.fromApi(res.user.role),
    )
    _currentUser.value = session
    sessionStore?.saveSession(session)
    refreshInitialData()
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
        ChatThread(
          motherId = it.id,
          motherName = it.name,
          motherEmoji = it.avatarEmoji,
          kitchenName = it.kitchenName,
          messages = emptyList(),
        )
      }
    }

  override fun getImpactSummary(): Flow<ImpactSummary> = orders.map { list ->
    val spent = list.sumOf { it.totalEgp }
    val toMothers = list.sumOf { it.motherShareEgp }
    ImpactSummary(list.size, spent, toMothers, list.map { it.motherId }.toSet().size, 4820 + list.size, 742_500 + toMothers)
  }

  override fun toggleFavoriteMother(motherId: String) {
    _favoriteMotherIds.update { if (motherId in it) it - motherId else it + motherId }
  }

  override fun addToBasket(dish: Dish) {
    if (!dish.isAvailableToday) return
    _basket.update { current ->
      val filtered = if (current.isNotEmpty() && current.first().dish.motherId != dish.motherId) emptyList() else current
      val existing = filtered.find { it.dish.id == dish.id }
      if (existing != null) {
        filtered.map { if (it.dish.id == dish.id) it.copy(quantity = it.quantity + 1) else it }
      } else {
        filtered + BasketItem(dish, 1)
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

  override fun clearBasket() {
    _basket.value = emptyList()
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

  override fun advanceOrderStatus(orderId: String) {
    val order = _orders.value.find { it.id == orderId } ?: return
    val next = when (order.status) {
      OrderStatus.PENDING -> OrderStatus.ACCEPTED
      OrderStatus.ACCEPTED -> OrderStatus.READY
      OrderStatus.READY -> OrderStatus.PICKED_UP
      OrderStatus.PICKED_UP, OrderStatus.REJECTED, OrderStatus.CANCELLED -> return
    }
    setOrderStatus(orderId, next)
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
        ChatMessage(
          id = it.id,
          text = it.text,
          isFromCustomer = it.isFromCustomer,
          timeLabel = it.createdAt ?: "الآن",
        )
      }
      val thread = ChatThread(
        motherId = mother.id,
        motherName = mother.name,
        motherEmoji = mother.avatarEmoji,
        kitchenName = mother.kitchenName,
        messages = msgs,
      )
      _chatThreads.update { list ->
        val others = list.filterNot { it.motherId == motherId }
        listOf(thread) + others
      }
    }
  }

  override suspend fun sendMessage(motherId: String, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    runCatching {
      api.sendMessage(SendMessageRequest(kitchenId = motherId, text = trimmed))
      refreshChat(motherId)
    }
  }

  override fun markThreadAsRead(motherId: String) {
    _chatThreads.update { list ->
      list.map { if (it.motherId == motherId) it.copy(unreadCount = 0) else it }
    }
  }

  override fun registerChefKitchen(
    motherName: String,
    kitchenName: String,
    area: String,
    phone: String,
    story: String,
  ) {
    _chefKitchen.value = ChefKitchen(
      isRegistered = true,
      motherId = _currentUser.value?.userId ?: "chef_me",
      motherName = motherName.trim(),
      kitchenName = kitchenName.trim(),
      area = area.trim(),
      phone = phone.trim(),
      story = story.trim(),
    )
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
      val req = CreateDishRequest(
        name = name.trim(),
        description = description.trim(),
        price = priceEgp,
        category = category.name,
        servings = servings.trim(),
        isAvailableToday = isAvailableToday,
      )
      runCatching {
        val saved = if (existingDishId != null) {
          api.updateDish(existingDishId, req).toDish()
        } else {
          api.createDish(req).toDish()
        }
        _dishes.update { list ->
          val others = list.filterNot { it.id == saved.id }
          listOf(saved) + others
        }
      }
    }
  }

  override fun toggleDishAvailability(dishId: String) {
    val dish = _dishes.value.find { it.id == dishId } ?: return
    saveChefDish(
      existingDishId = dish.id,
      name = dish.name,
      description = dish.description,
      priceEgp = dish.priceEgp,
      emoji = dish.emoji,
      category = dish.category,
      servings = dish.servings,
      isAvailableToday = !dish.isAvailableToday,
    )
  }

  override fun deleteChefDish(dishId: String) {
    scope.launch {
      runCatching {
        api.deleteDish(dishId)
        _dishes.update { list -> list.filterNot { it.id == dishId } }
      }
    }
  }

  override fun getDishById(dishId: String): Dish? = _dishes.value.find { it.id == dishId }
}

// --- DTO to Domain Mappers ---

private fun KitchenDto.toMother(): Mother = Mother(
  id = id,
  name = name,
  kitchenName = kitchenName ?: name,
  area = area ?: "القاهرة",
  distanceKm = distanceKm ?: 1.5,
  avatarEmoji = "👩‍🍳",
  story = story ?: "أكل بيتي طازة يوم بيوم.",
  quote = quote ?: "أكل البيت معمول بحب ونضافة.",
  rating = rating ?: 4.9,
  ordersCompleted = ordersCompleted ?: 10,
  responseTimeLabel = "ترد سريعاً",
  specialties = listOf("أكل بيتي"),
  reviews = emptyList(),
)

private fun DishDto.toDish(): Dish = Dish(
  id = id,
  motherId = kitchenId,
  name = name,
  description = description.orEmpty(),
  priceEgp = price,
  emoji = "🍲",
  category = runCatching { FoodCategory.valueOf(category ?: "TAGINES") }.getOrDefault(FoodCategory.TAGINES),
  servings = servings ?: "يكفي فردين",
  isAvailableToday = isAvailableToday,
  isPopular = isPopular,
)

private fun OrderDto.toOrder(): Order = Order(
  id = id,
  pickupCode = pickupCode,
  motherId = kitchenId,
  motherName = kitchenName ?: "مطبخ",
  motherEmoji = "👩‍🍳",
  area = area ?: "القاهرة",
  items = items.map {
    BasketItem(
      dish = Dish(
        id = it.dishId,
        motherId = kitchenId,
        name = it.dishName,
        description = "",
        priceEgp = it.price,
        emoji = "🍲",
        category = FoodCategory.TAGINES,
        servings = "",
      ),
      quantity = it.quantity,
    )
  },
  totalEgp = total,
  pickupTimeSlot = pickupTime,
  note = note.orEmpty(),
  status = OrderStatus.fromApi(status),
  createdAtLabel = createdAt ?: "الآن",
)
