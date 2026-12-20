package com.example.tabkhetbayt.data.repository

import com.example.tabkhetbayt.data.api.ApiClient
import com.example.tabkhetbayt.data.api.ApiErrorParser
import com.example.tabkhetbayt.data.api.ApiService
import com.example.tabkhetbayt.data.api.CreateConversationRequestDto
import com.example.tabkhetbayt.data.api.CreateDishRequestDto
import com.example.tabkhetbayt.data.api.CreateKitchenRequestDto
import com.example.tabkhetbayt.data.api.CreateOrderItemRequestDto
import com.example.tabkhetbayt.data.api.CreateOrderRequestDto
import com.example.tabkhetbayt.data.api.DishDto
import com.example.tabkhetbayt.data.api.KitchenSummaryDto
import com.example.tabkhetbayt.data.api.LoginRequestDto
import com.example.tabkhetbayt.data.api.OrderDto
import com.example.tabkhetbayt.data.api.RegisterRequestDto
import com.example.tabkhetbayt.data.api.SendMessageRequestDto
import com.example.tabkhetbayt.data.api.UpdateOrderStatusRequestDto
import com.example.tabkhetbayt.data.local.SessionStore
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class RemoteTabkhetBaytRepository(
  private val sessionStore: SessionStore?,
  baseUrl: String = ApiClient.DEFAULT_BASE_URL,
) : TabkhetBaytRepository {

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

  private val _hasChefKitchen = MutableStateFlow(false)
  override val hasChefKitchen: StateFlow<Boolean> = _hasChefKitchen.asStateFlow()

  private val _chefKitchenId = MutableStateFlow<String?>(null)
  override val chefKitchenId: StateFlow<String?> = _chefKitchenId.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  override fun clearError() {
    _errorMessage.value = null
  }

  override suspend fun createChefKitchen(name: String, locationText: String, story: String): Boolean {
    return try {
      val res = api.createChefKitchen(
        CreateKitchenRequestDto(
          name = name.trim(),
          locationText = locationText.trim(),
          story = story.trim(),
          isOpen = true,
        ),
      )
      if (res.data != null) {
        _hasChefKitchen.value = true
        _chefKitchenId.value = res.data.id.toString()
        _errorMessage.value = null
        refreshAll()
        true
      } else {
        _errorMessage.value = res.message ?: "تعذّر إنشاء المطبخ"
        false
      }
    } catch (e: Throwable) {
      _errorMessage.value = ApiErrorParser.parse(e)
      false
    }
  }

  private val conversationIdByKitchen = mutableMapOf<Int, Int>()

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

  override suspend fun refreshAll() {
    runCatching {
      val kitchens = api.getKitchens().data.orEmpty()
      _mothers.value = kitchens.map { it.toMother() }

      val allDishes = mutableListOf<Dish>()
      kitchens.forEach { k ->
        runCatching { api.getKitchenDishes(k.id).data.orEmpty() }.getOrNull()?.let { list ->
          allDishes += list.map { it.toDish() }
        }
      }
      _dishes.value = allDishes
    }

    val user = _currentUser.value ?: return
    if (user.role == UserRole.CHEF) {
      val kitchenRes = runCatching { api.getChefKitchen().data }.getOrNull()
      _hasChefKitchen.value = kitchenRes != null
      _chefKitchenId.value = kitchenRes?.id?.toString()
    } else {
      _hasChefKitchen.value = false
      _chefKitchenId.value = null
    }
    runCatching {
      val remoteOrders = if (user.role == UserRole.CHEF) {
        api.getChefOrders().data.orEmpty()
      } else {
        api.getMyOrders().data.orEmpty()
      }
      _orders.value = remoteOrders.map { it.toOrder() }
    }

    runCatching {
      val conversations = api.getConversations().data.orEmpty()
      conversations.forEach { conversationIdByKitchen[it.kitchenId] = it.id }
      _chatThreads.value = conversations.map { conv ->
        val preview = conv.lastMessageBody?.let {
          listOf(ChatMessage("last_${conv.id}", it, false, conv.lastMessageAtUtc.orEmpty()))
        }.orEmpty()
        ChatThread(
          motherId = conv.kitchenId.toString(),
          motherName = conv.kitchenName ?: conv.chefName ?: "مطبخ",
          messages = preview,
        )
      }
    }
  }

  override suspend fun login(phone: String, password: String): Result<UserSession> =
    try {
      val res = api.login(LoginRequestDto(phone.trim(), password))
      val data = res.data ?: throw IllegalStateException(res.message ?: "فشل تسجيل الدخول")
      val session = UserSession(
        token = data.token,
        userId = data.user.id,
        name = data.user.name,
        phone = data.user.phone,
        role = UserRole.fromApi(data.user.role),
      )
      _currentUser.value = session
      _hasChefKitchen.value = data.user.kitchenId != null
      _chefKitchenId.value = data.user.kitchenId?.toString()
      _errorMessage.value = null
      sessionStore?.saveSession(session)
      refreshAll()
      Result.success(session)
    } catch (e: Throwable) {
      Result.failure(Exception(ApiErrorParser.parse(e)))
    }

  override suspend fun register(
    name: String,
    phone: String,
    password: String,
    role: UserRole,
  ): Result<UserSession> =
    try {
      val res = api.register(RegisterRequestDto(name.trim(), phone.trim(), password, role.apiValue))
      val data = res.data ?: throw IllegalStateException(res.message ?: "فشل إنشاء الحساب")
      val session = UserSession(
        token = data.token,
        userId = data.user.id,
        name = data.user.name,
        phone = data.user.phone,
        role = UserRole.fromApi(data.user.role),
      )
      _currentUser.value = session
      _hasChefKitchen.value = data.user.kitchenId != null
      _chefKitchenId.value = data.user.kitchenId?.toString()
      _errorMessage.value = null
      sessionStore?.saveSession(session)
      refreshAll()
      Result.success(session)
    } catch (e: Throwable) {
      Result.failure(Exception(ApiErrorParser.parse(e)))
    }

  override suspend fun logout() {
    _currentUser.value = null
    _hasChefKitchen.value = false
    _chefKitchenId.value = null
    _orders.value = emptyList()
    _chatThreads.value = emptyList()
    conversationIdByKitchen.clear()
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
        ChatThread(it.id, it.name, emptyList())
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
          val next = (item.quantity + delta).coerceAtMost(100)
          if (next > 0) item.copy(quantity = next) else null
        } else item
      }
    }
  }

  override suspend fun placeOrder(pickupTimeSlot: String, note: String): Order? {
    val items = _basket.value
    if (items.isEmpty()) return null
    val kitchenId = items.first().dish.motherId.toIntOrNull() ?: return null

    val pickupUtc = formatUtcAfterMinutes(125)

    return try {
      val res = api.createOrder(
        CreateOrderRequestDto(
          kitchenId = kitchenId,
          items = items.mapNotNull { item ->
            val dId = item.dish.id.toIntOrNull() ?: return@mapNotNull null
            CreateOrderItemRequestDto(dishId = dId, quantity = item.quantity)
          },
          requestedPickupTimeUtc = pickupUtc,
          notes = note.trim().ifBlank { pickupTimeSlot },
        ),
      )
      val created = res.data?.toOrder() ?: run {
        _errorMessage.value = res.message ?: "تعذّر إنشاء الطلب"
        return null
      }
      _errorMessage.value = null
      _orders.update { listOf(created) + it }
      _basket.value = emptyList()
      created
    } catch (e: Throwable) {
      _errorMessage.value = ApiErrorParser.parse(e)
      null
    }
  }

  override fun setOrderStatus(orderId: String, status: OrderStatus) {
    val idInt = orderId.toIntOrNull() ?: return
    scope.launch {
      try {
        val res = api.updateOrderStatus(idInt, UpdateOrderStatusRequestDto(status = status.apiValue))
        val updated = res.data?.toOrder() ?: run {
          _errorMessage.value = res.message ?: "تعذّر تحديث حالة الطلب"
          return@launch
        }
        _errorMessage.value = null
        _orders.update { list -> list.map { if (it.id == orderId) updated else it } }
      } catch (e: Throwable) {
        _errorMessage.value = ApiErrorParser.parse(e)
      }
    }
  }

  private suspend fun getOrCreateConversationId(kitchenId: Int): Int? {
    conversationIdByKitchen[kitchenId]?.let { return it }
    val conv = runCatching {
      api.createConversation(CreateConversationRequestDto(kitchenId)).data
    }.getOrNull() ?: return null
    conversationIdByKitchen[kitchenId] = conv.id
    return conv.id
  }

  override suspend fun refreshChat(motherId: String) {
    val kitchenId = motherId.toIntOrNull() ?: return
    val mother = _mothers.value.find { it.id == motherId }
    val convId = getOrCreateConversationId(kitchenId) ?: return

    runCatching {
      val myUid = _currentUser.value?.userId
      val msgs = api.getMessages(convId).data.orEmpty().map { m ->
        val fromCustomer = if (myUid != null && m.senderId != null) {
          m.senderId == myUid
        } else {
          m.senderRole.equals("customer", ignoreCase = true)
        }
        ChatMessage(
          id = m.id.toString(),
          text = m.body,
          isFromCustomer = fromCustomer,
          timeLabel = m.sentAtUtc.orEmpty(),
        )
      }
      val thread = ChatThread(
        motherId = motherId,
        motherName = mother?.name ?: "مطبخ",
        messages = msgs,
      )
      _chatThreads.update { list -> listOf(thread) + list.filterNot { it.motherId == motherId } }
    }
  }

  override suspend fun sendMessage(motherId: String, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val kitchenId = motherId.toIntOrNull() ?: return
    val convId = getOrCreateConversationId(kitchenId) ?: return

    try {
      api.sendMessage(convId, SendMessageRequestDto(body = trimmed))
      _errorMessage.value = null
      refreshChat(motherId)
    } catch (e: Throwable) {
      _errorMessage.value = ApiErrorParser.parse(e)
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
    scope.launch {
      val req = CreateDishRequestDto(
        name = name.trim(),
        description = description.trim(),
        price = priceEgp.toDouble(),
        imageUrl = null,
        isAvailableToday = isAvailableToday,
      )
      try {
        val existingId = existingDishId?.toIntOrNull()
        val res = if (existingId != null) api.updateDish(existingId, req) else api.createDish(req)
        val saved = res.data?.toDish() ?: run {
          _errorMessage.value = res.message ?: "تعذّر حفظ الطبق"
          return@launch
        }
        _errorMessage.value = null
        _dishes.update { list -> listOf(saved) + list.filterNot { it.id == saved.id } }
      } catch (e: Throwable) {
        _errorMessage.value = ApiErrorParser.parse(e)
      }
    }
  }

  override fun toggleDishAvailability(dishId: String) {
    val dish = _dishes.value.find { it.id == dishId } ?: return
    saveChefDish(dish.id, dish.name, dish.description, dish.priceEgp, dish.category, dish.servings, !dish.isAvailableToday)
  }

  override fun deleteChefDish(dishId: String) {
    val idInt = dishId.toIntOrNull() ?: return
    scope.launch {
      try {
        val res = api.deleteDish(idInt)
        if (!res.isSuccessful) {
          val err = ApiErrorParser.parseErrorBody(res.errorBody()?.string())
          _errorMessage.value = err ?: "تعذّر حذف الطبق (${res.code()})"
          return@launch
        }
        _errorMessage.value = null
        _dishes.update { list -> list.filterNot { it.id == dishId } }
      } catch (e: Throwable) {
        _errorMessage.value = ApiErrorParser.parse(e)
      }
    }
  }

  private fun formatUtcAfterMinutes(minutes: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(System.currentTimeMillis() + minutes * 60_000L))
  }
}

private fun KitchenSummaryDto.toMother() = Mother(
  id = id.toString(),
  name = chefName ?: name,
  kitchenName = name,
  area = locationText ?: "دمياط الجديدة",
  distanceKm = 1.5,
  story = "أكل بيتي طازج.",
  rating = rating ?: 4.9,
)

private fun DishDto.toDish() = Dish(
  id = id.toString(),
  motherId = kitchenId.toString(),
  name = name,
  description = description.orEmpty(),
  priceEgp = price.toInt(),
  category = FoodCategory.TAGINES,
  servings = "فردين",
  isAvailableToday = isAvailableToday,
)

private fun OrderDto.toOrder() = Order(
  id = id.toString(),
  pickupCode = pickupCode,
  motherId = kitchenId.toString(),
  motherName = kitchenName ?: "مطبخ",
  area = kitchenLocationText ?: "دمياط الجديدة",
  items = items.map {
    BasketItem(
      dish = Dish(
        id = (it.dishId ?: it.id).toString(),
        motherId = kitchenId.toString(),
        name = it.dishName ?: "طبق",
        description = "",
        priceEgp = it.unitPrice.toInt(),
        category = FoodCategory.TAGINES,
        servings = "",
      ),
      quantity = it.quantity,
    )
  },
  totalEgp = totalAmount.toInt(),
  pickupTimeSlot = requestedPickupTimeUtc ?: "اليوم",
  note = notes.orEmpty(),
  status = OrderStatus.fromApi(status),
)
