package com.example.ablafahida.data.repository

import android.util.Log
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
import com.example.ablafahida.data.model.Review
import com.example.ablafahida.data.model.UserRole
import com.example.ablafahida.data.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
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
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * تنفيذ حقيقي لـ [AblaFahidaRepository] باستخدام Firebase Cloud Firestore + Firebase Auth.
 *
 * المجموعات (Collections) في Firestore:
 * - `mothers`: بيانات الأمهات والمطابخ
 * - `dishes`: الأطباق المتاحة وإتاحتها اليومية
 * - `orders`: الطلبات وكود الاستلام وتحديث الحالة لحظياً
 * - `chats`: المحادثات بين العميل والأمهات
 */
class FirebaseAblaFahidaRepository(
  private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
  private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : AblaFahidaRepository {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _onboardingCompleted = MutableStateFlow(false)
  override val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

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

  private val _currentUser = MutableStateFlow<UserSession?>(null)
  override val currentUser: StateFlow<UserSession?> = _currentUser.asStateFlow()

  private val currentUid: String
    get() = auth.currentUser?.uid ?: "guest_user"

  init {
    ensureSignedInAndStartListeners()
  }

  private fun ensureSignedInAndStartListeners() {
    scope.launch {
      try {
        if (auth.currentUser == null) {
          auth.signInAnonymously().await()
        }
        seedInitialDataIfEmpty()
      } catch (e: Exception) {
        Log.w(TAG, "Firebase init/seed warning: ${e.message}")
      }
      listenToMothers()
      listenToDishes()
      listenToOrders()
      listenToChats()
    }
  }

  private suspend fun seedInitialDataIfEmpty() {
    val existingMothers = firestore.collection(COL_MOTHERS).limit(1).get().await()
    if (!existingMothers.isEmpty) return

    val batch = firestore.batch()
    MockData.mothers.forEach { mother ->
      batch.set(firestore.collection(COL_MOTHERS).document(mother.id), mother.toMap())
    }
    MockData.dishes.forEach { dish ->
      batch.set(firestore.collection(COL_DISHES).document(dish.id), dish.toMap())
    }
    batch.commit().await()
  }

  private fun listenToMothers() {
    firestore.collection(COL_MOTHERS).addSnapshotListener { snapshot, error ->
      if (error != null || snapshot == null) return@addSnapshotListener
      _mothers.value = snapshot.documents.mapNotNull { doc ->
        runCatching { doc.toMother() }.getOrNull()
      }
    }
  }

  private fun listenToDishes() {
    firestore.collection(COL_DISHES).addSnapshotListener { snapshot, error ->
      if (error != null || snapshot == null) return@addSnapshotListener
      _dishes.value = snapshot.documents.mapNotNull { doc ->
        runCatching { doc.toDish() }.getOrNull()
      }
    }
  }

  private fun listenToOrders() {
    firestore.collection(COL_ORDERS)
      .orderBy("createdAtMs", Query.Direction.DESCENDING)
      .addSnapshotListener { snapshot, error ->
        if (error != null || snapshot == null) return@addSnapshotListener
        _orders.value = snapshot.documents.mapNotNull { doc ->
          runCatching { doc.toOrder() }.getOrNull()
        }
      }
  }

  private fun listenToChats() {
    firestore.collection(COL_CHATS).addSnapshotListener { snapshot, error ->
      if (error != null || snapshot == null) return@addSnapshotListener
      _chatThreads.value = snapshot.documents.mapNotNull { doc ->
        runCatching { doc.toChatThread() }.getOrNull()
      }
    }
  }

  override fun completeOnboarding() {
    _onboardingCompleted.value = true
  }

  override suspend fun login(phone: String, password: String): Result<UserSession> {
    val session = UserSession(
      token = currentUid,
      userId = currentUid,
      name = "مستخدم طبخة بيت",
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
    val session = UserSession(
      token = currentUid,
      userId = currentUid,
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
      val filtered = if (current.isNotEmpty() && current.first().dish.motherId != dish.motherId) {
        emptyList()
      } else {
        current
      }
      val existing = filtered.find { it.dish.id == dish.id }
      if (existing != null) {
        filtered.map { if (it.dish.id == dish.id) it.copy(quantity = it.quantity + 1) else it }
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

    val orderId = "ord_${System.currentTimeMillis()}"
    val newOrder = Order(
      id = orderId,
      pickupCode = "AF-${Random.nextInt(1000, 9999)}",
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

    firestore.collection(COL_ORDERS)
      .document(orderId)
      .set(newOrder.toMap(currentUid))
      .await()

    _basket.value = emptyList()
    return newOrder
  }

  override fun advanceOrderStatus(orderId: String) {
    val order = _orders.value.find { it.id == orderId } ?: return
    val nextStatus = when (order.status) {
      OrderStatus.PENDING -> OrderStatus.ACCEPTED
      OrderStatus.ACCEPTED -> OrderStatus.READY
      OrderStatus.READY -> OrderStatus.PICKED_UP
      OrderStatus.PICKED_UP, OrderStatus.REJECTED, OrderStatus.CANCELLED -> order.status
    }
    setOrderStatus(orderId, nextStatus)
  }

  override fun setOrderStatus(orderId: String, status: OrderStatus) {
    firestore.collection(COL_ORDERS)
      .document(orderId)
      .update("status", status.apiValue)
  }

  override suspend fun sendMessage(motherId: String, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val mother = _mothers.value.find { it.id == motherId } ?: return

    val existing = _chatThreads.value.find { it.motherId == motherId }
    val newMsg = ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      text = trimmed,
      isFromCustomer = true,
      timeLabel = "الآن",
    )
    val updatedThread = (existing ?: ChatThread(
      motherId = mother.id,
      motherName = mother.name,
      motherEmoji = mother.avatarEmoji,
      kitchenName = mother.kitchenName,
      messages = emptyList(),
    )).copy(
      messages = (existing?.messages.orEmpty()) + newMsg,
      unreadCount = 0,
    )

    firestore.collection(COL_CHATS)
      .document(motherId)
      .set(updatedThread.toMap())
      .await()
  }

  override fun markThreadAsRead(motherId: String) {
    firestore.collection(COL_CHATS)
      .document(motherId)
      .update("unreadCount", 0)
  }

  override fun registerChefKitchen(
    motherName: String,
    kitchenName: String,
    area: String,
    phone: String,
    story: String,
  ) {
    val motherId = "chef_$currentUid"
    val registered = ChefKitchen(
      isRegistered = true,
      motherId = motherId,
      motherName = motherName.trim(),
      kitchenName = kitchenName.trim(),
      area = area.trim(),
      phone = phone.trim(),
      story = story.trim(),
      avatarEmoji = "👩‍🍳",
    )
    _chefKitchen.value = registered

    val chefAsMother = Mother(
      id = motherId,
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
    firestore.collection(COL_MOTHERS).document(motherId).set(chefAsMother.toMap())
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
    val dishId = existingDishId ?: "dish_${System.currentTimeMillis()}"
    val dish = Dish(
      id = dishId,
      motherId = _chefKitchen.value.motherId,
      name = name.trim(),
      description = description.trim(),
      priceEgp = priceEgp,
      emoji = emoji,
      category = category,
      servings = servings.trim().ifBlank { "يكفي فردين" },
      isAvailableToday = isAvailableToday,
      isPopular = false,
    )
    firestore.collection(COL_DISHES).document(dishId).set(dish.toMap())
  }

  override fun toggleDishAvailability(dishId: String) {
    val current = _dishes.value.find { it.id == dishId } ?: return
    firestore.collection(COL_DISHES)
      .document(dishId)
      .update("isAvailableToday", !current.isAvailableToday)
  }

  override fun deleteChefDish(dishId: String) {
    firestore.collection(COL_DISHES).document(dishId).delete()
  }

  override fun getDishById(dishId: String): Dish? = _dishes.value.find { it.id == dishId }

  companion object {
    private const val TAG = "FirebaseRepo"
    private const val COL_MOTHERS = "mothers"
    private const val COL_DISHES = "dishes"
    private const val COL_ORDERS = "orders"
    private const val COL_CHATS = "chats"
  }
}

// --- Firestore serialization helpers ---

private fun Mother.toMap(): Map<String, Any> = mapOf(
  "id" to id,
  "name" to name,
  "kitchenName" to kitchenName,
  "area" to area,
  "distanceKm" to distanceKm,
  "avatarEmoji" to avatarEmoji,
  "story" to story,
  "quote" to quote,
  "rating" to rating,
  "ordersCompleted" to ordersCompleted,
  "responseTimeLabel" to responseTimeLabel,
  "isVerified" to isVerified,
  "specialties" to specialties,
  "reviews" to reviews.map {
    mapOf(
      "id" to it.id,
      "authorName" to it.authorName,
      "rating" to it.rating,
      "comment" to it.comment,
      "dateLabel" to it.dateLabel,
    )
  },
)

private fun com.google.firebase.firestore.DocumentSnapshot.toMother(): Mother {
  @Suppress("UNCHECKED_CAST")
  val rawReviews = (get("reviews") as? List<Map<String, Any>>).orEmpty()
  @Suppress("UNCHECKED_CAST")
  val rawSpecialties = (get("specialties") as? List<String>).orEmpty()
  return Mother(
    id = getString("id") ?: id,
    name = getString("name").orEmpty(),
    kitchenName = getString("kitchenName").orEmpty(),
    area = getString("area").orEmpty(),
    distanceKm = getDouble("distanceKm") ?: 1.0,
    avatarEmoji = getString("avatarEmoji") ?: "👩‍🍳",
    story = getString("story").orEmpty(),
    quote = getString("quote").orEmpty(),
    rating = getDouble("rating") ?: 5.0,
    ordersCompleted = (getLong("ordersCompleted") ?: 0L).toInt(),
    responseTimeLabel = getString("responseTimeLabel") ?: "ترد سريعاً",
    isVerified = getBoolean("isVerified") ?: true,
    specialties = rawSpecialties,
    reviews = rawReviews.map { r ->
      Review(
        id = r["id"] as? String ?: "",
        authorName = r["authorName"] as? String ?: "",
        rating = (r["rating"] as? Number)?.toInt() ?: 5,
        comment = r["comment"] as? String ?: "",
        dateLabel = r["dateLabel"] as? String ?: "",
      )
    },
  )
}

private fun Dish.toMap(): Map<String, Any> = mapOf(
  "id" to id,
  "motherId" to motherId,
  "name" to name,
  "description" to description,
  "priceEgp" to priceEgp,
  "emoji" to emoji,
  "category" to category.name,
  "servings" to servings,
  "prepTimeMinutes" to prepTimeMinutes,
  "isAvailableToday" to isAvailableToday,
  "isPopular" to isPopular,
)

private fun com.google.firebase.firestore.DocumentSnapshot.toDish(): Dish = Dish(
  id = getString("id") ?: id,
  motherId = getString("motherId").orEmpty(),
  name = getString("name").orEmpty(),
  description = getString("description").orEmpty(),
  priceEgp = (getLong("priceEgp") ?: 0L).toInt(),
  emoji = getString("emoji") ?: "🍲",
  category = runCatching { FoodCategory.valueOf(getString("category") ?: "TAGINES") }
    .getOrDefault(FoodCategory.TAGINES),
  servings = getString("servings") ?: "يكفي فردين",
  prepTimeMinutes = (getLong("prepTimeMinutes") ?: 120L).toInt(),
  isAvailableToday = getBoolean("isAvailableToday") ?: true,
  isPopular = getBoolean("isPopular") ?: false,
)

private fun Order.toMap(customerUid: String): Map<String, Any> = mapOf(
  "id" to id,
  "customerUid" to customerUid,
  "pickupCode" to pickupCode,
  "motherId" to motherId,
  "motherName" to motherName,
  "motherEmoji" to motherEmoji,
  "area" to area,
  "totalEgp" to totalEgp,
  "motherShareEgp" to motherShareEgp,
  "pickupTimeSlot" to pickupTimeSlot,
  "note" to note,
  "status" to status.name,
  "createdAtLabel" to createdAtLabel,
  "createdAtMs" to System.currentTimeMillis(),
  "items" to items.map {
    mapOf(
      "dishId" to it.dish.id,
      "dishName" to it.dish.name,
      "dishPriceEgp" to it.dish.priceEgp,
      "dishEmoji" to it.dish.emoji,
      "quantity" to it.quantity,
    )
  },
)

private fun com.google.firebase.firestore.DocumentSnapshot.toOrder(): Order {
  @Suppress("UNCHECKED_CAST")
  val rawItems = (get("items") as? List<Map<String, Any>>).orEmpty()
  val motherId = getString("motherId").orEmpty()
  val items = rawItems.map { item ->
    BasketItem(
      dish = Dish(
        id = item["dishId"] as? String ?: "",
        motherId = motherId,
        name = item["dishName"] as? String ?: "",
        description = "",
        priceEgp = (item["dishPriceEgp"] as? Number)?.toInt() ?: 0,
        emoji = item["dishEmoji"] as? String ?: "🍲",
        category = FoodCategory.TAGINES,
        servings = "",
      ),
      quantity = (item["quantity"] as? Number)?.toInt() ?: 1,
    )
  }
  return Order(
    id = getString("id") ?: id,
    pickupCode = getString("pickupCode").orEmpty(),
    motherId = motherId,
    motherName = getString("motherName").orEmpty(),
    motherEmoji = getString("motherEmoji") ?: "👩‍🍳",
    area = getString("area").orEmpty(),
    items = items,
    totalEgp = (getLong("totalEgp") ?: 0L).toInt(),
    pickupTimeSlot = getString("pickupTimeSlot").orEmpty(),
    note = getString("note").orEmpty(),
    status = OrderStatus.fromApi(getString("status")),
    createdAtLabel = getString("createdAtLabel") ?: "الآن",
  )
}

private fun ChatThread.toMap(): Map<String, Any> = mapOf(
  "motherId" to motherId,
  "motherName" to motherName,
  "motherEmoji" to motherEmoji,
  "kitchenName" to kitchenName,
  "unreadCount" to unreadCount,
  "messages" to messages.map {
    mapOf(
      "id" to it.id,
      "text" to it.text,
      "isFromCustomer" to it.isFromCustomer,
      "timeLabel" to it.timeLabel,
    )
  },
)

private fun com.google.firebase.firestore.DocumentSnapshot.toChatThread(): ChatThread {
  @Suppress("UNCHECKED_CAST")
  val rawMsgs = (get("messages") as? List<Map<String, Any>>).orEmpty()
  return ChatThread(
    motherId = getString("motherId") ?: id,
    motherName = getString("motherName").orEmpty(),
    motherEmoji = getString("motherEmoji") ?: "👩‍🍳",
    kitchenName = getString("kitchenName").orEmpty(),
    unreadCount = (getLong("unreadCount") ?: 0L).toInt(),
    messages = rawMsgs.map { m ->
      ChatMessage(
        id = m["id"] as? String ?: "",
        text = m["text"] as? String ?: "",
        isFromCustomer = m["isFromCustomer"] as? Boolean ?: true,
        timeLabel = m["timeLabel"] as? String ?: "",
      )
    },
  )
}
