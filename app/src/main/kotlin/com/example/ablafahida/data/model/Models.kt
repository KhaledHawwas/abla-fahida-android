package com.example.ablafahida.data.model

// نوع المستخدم: عميل أو أم شيف
enum class UserRole(val apiValue: String, val arabicLabel: String) {
  CUSTOMER("customer", "عميل"),
  CHEF("chef", "أم شيف");

  companion object {
    fun fromApi(value: String?): UserRole =
      entries.find { it.apiValue.equals(value, ignoreCase = true) } ?: CUSTOMER
  }
}

// بيانات الجلسة المحفوظة في DataStore بعد تسجيل الدخول
data class UserSession(
  val token: String,
  val userId: String,
  val name: String,
  val phone: String,
  val role: UserRole,
)

// تصنيفات الأكل
enum class FoodCategory(val label: String, val emoji: String) {
  ALL("الكل", "🍽️"),
  MAHSHI("محاشي", "🫑"),
  TAGINES("طواجن", "🍲"),
  MOLOKHIA("ملوخية وأرز", "🥬"),
  GRILLS("مشويات", "🍗"),
  BAKING("مخبوزات", "🫓"),
  DESSERTS("حلويات", "🍮"),
}

// نموذج الطبق
data class Dish(
  val id: String,
  val motherId: String,
  val name: String,
  val description: String,
  val priceEgp: Int,
  val emoji: String,
  val category: FoodCategory,
  val servings: String,
  val isAvailableToday: Boolean = true,
)

// نموذج المطبخ (الأم الشيف)
data class Mother(
  val id: String,
  val name: String,
  val kitchenName: String,
  val area: String,
  val distanceKm: Double,
  val avatarEmoji: String,
  val story: String,
  val rating: Double,
)

// عنصر داخل سلة المشتريات
data class BasketItem(
  val dish: Dish,
  val quantity: Int,
) {
  val lineTotalEgp: Int get() = dish.priceEgp * quantity
}

// حالات الطلب المطابقة للباك إند: pending -> accepted -> ready -> picked_up
enum class OrderStatus(val apiValue: String, val label: String, val stepIndex: Int) {
  PENDING("pending", "في انتظار القبول", 0),
  ACCEPTED("accepted", "تم القبول وجاري التحضير", 1),
  READY("ready", "جاهز للاستلام", 2),
  PICKED_UP("picked_up", "تم الاستلام", 3),
  REJECTED("rejected", "مرفوض", -1),
  CANCELLED("cancelled", "ملغي", -1);

  companion object {
    fun fromApi(value: String?): OrderStatus =
      entries.find {
        it.apiValue.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
      } ?: PENDING
  }
}

// نموذج الطلب
data class Order(
  val id: String,
  val pickupCode: String,
  val motherId: String,
  val motherName: String,
  val area: String,
  val items: List<BasketItem>,
  val totalEgp: Int,
  val pickupTimeSlot: String,
  val note: String,
  val status: OrderStatus,
) {
  val isActive: Boolean
    get() = status == OrderStatus.PENDING || status == OrderStatus.ACCEPTED || status == OrderStatus.READY
}

// رسالة محادثة
data class ChatMessage(
  val id: String,
  val text: String,
  val isFromCustomer: Boolean,
  val timeLabel: String,
)

// محادثة مع مطبخ معين
data class ChatThread(
  val motherId: String,
  val motherName: String,
  val motherEmoji: String,
  val messages: List<ChatMessage>,
) {
  val lastMessage: String get() = messages.lastOrNull()?.text.orEmpty()
}
