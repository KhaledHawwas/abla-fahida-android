package com.example.ablafahida.data.model

enum class UserRole(val apiValue: String, val arabicLabel: String) {
  CUSTOMER("customer", "عميل"),
  CHEF("chef", "أم شيف");

  companion object {
    fun fromApi(value: String?): UserRole =
      entries.find { it.apiValue.equals(value, ignoreCase = true) } ?: CUSTOMER
  }
}

data class UserSession(
  val token: String,
  val userId: String,
  val name: String,
  val phone: String,
  val role: UserRole,
)

enum class FoodCategory(val label: String, val emoji: String) {
  ALL("الكل", "🍽️"),
  MAHSHI("محاشي", "🫑"),
  TAGINES("طواجن", "🍲"),
  MOLOKHIA("ملوخية وأرز", "🥬"),
  GRILLS("مشويات", "🍗"),
  BAKING("مخبوزات", "🫓"),
  DESSERTS("حلويات", "🍮"),
}

data class Dish(
  val id: String,
  val motherId: String,
  val name: String,
  val description: String,
  val priceEgp: Int,
  val emoji: String,
  val category: FoodCategory,
  val servings: String,
  val prepTimeMinutes: Int = 120,
  val isAvailableToday: Boolean = true,
  val isPopular: Boolean = false,
)

data class Review(
  val id: String,
  val authorName: String,
  val rating: Int,
  val comment: String,
  val dateLabel: String,
)

data class Mother(
  val id: String,
  val name: String,
  val kitchenName: String,
  val area: String,
  val distanceKm: Double,
  val avatarEmoji: String,
  val story: String,
  val quote: String,
  val rating: Double,
  val ordersCompleted: Int,
  val responseTimeLabel: String,
  val isVerified: Boolean = true,
  val specialties: List<String>,
  val reviews: List<Review>,
)

data class BasketItem(
  val dish: Dish,
  val quantity: Int,
) {
  val lineTotalEgp: Int get() = dish.priceEgp * quantity
}

enum class OrderStatus(
  val apiValue: String,
  val label: String,
  val description: String,
  val stepIndex: Int,
) {
  PENDING("pending", "في انتظار القبول", "تم إرسال الطلب وفي انتظار موافقة الأم", 0),
  ACCEPTED("accepted", "تم القبول وجاري التحضير", "الأم قبلت طلبك والأكل بيتطبخ دلوقتي بحب", 1),
  READY("ready", "جاهز للاستلام", "الطلب متغلف وسخن، ورّي الأم كود الاستلام", 2),
  PICKED_UP("picked_up", "تم الاستلام", "ألف هنا وشفا! دعمت أم مصرية النهارده", 3),
  REJECTED("rejected", "مرفوض", "نعتذر، المطبخ لم يتمكن من قبول هذا الطلب", -1),
  CANCELLED("cancelled", "ملغي", "تم إلغاء الطلب", -1);

  companion object {
    fun fromApi(value: String?): OrderStatus =
      entries.find {
        it.apiValue.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
      } ?: PENDING
  }
}

data class Order(
  val id: String,
  val pickupCode: String,
  val motherId: String,
  val motherName: String,
  val motherEmoji: String,
  val area: String,
  val items: List<BasketItem>,
  val totalEgp: Int,
  val pickupTimeSlot: String,
  val note: String,
  val status: OrderStatus,
  val createdAtLabel: String,
) {
  val motherShareEgp: Int get() = (totalEgp * 85) / 100
  val platformShareEgp: Int get() = totalEgp - motherShareEgp
  val isActive: Boolean
    get() = status == OrderStatus.PENDING || status == OrderStatus.ACCEPTED || status == OrderStatus.READY
}

data class ChatMessage(
  val id: String,
  val text: String,
  val isFromCustomer: Boolean,
  val timeLabel: String,
)

data class ChatThread(
  val motherId: String,
  val motherName: String,
  val motherEmoji: String,
  val kitchenName: String,
  val messages: List<ChatMessage>,
  val unreadCount: Int = 0,
  val isMotherTyping: Boolean = false,
) {
  val lastMessage: String get() = messages.lastOrNull()?.text.orEmpty()
  val lastTime: String get() = messages.lastOrNull()?.timeLabel.orEmpty()
}

data class ChefKitchen(
  val isRegistered: Boolean = false,
  val motherId: String = "chef_me",
  val motherName: String = "",
  val kitchenName: String = "",
  val area: String = "",
  val phone: String = "",
  val story: String = "",
  val avatarEmoji: String = "👩‍🍳",
)

data class ImpactSummary(
  val userOrdersCount: Int,
  val userSpentEgp: Int,
  val userToMothersEgp: Int,
  val mothersSupportedCount: Int,
  val communityMealsCount: Int,
  val communityIncomeEgp: Int,
)
