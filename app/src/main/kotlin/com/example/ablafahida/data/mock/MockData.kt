package com.example.ablafahida.data.mock

import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.ChatMessage
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.model.OrderStatus

/** بيانات تجريبية في دمياط ودمياط الجديدة */
object MockData {

  val mothers: List<Mother> = listOf(
    Mother(
      id = "m1",
      name = "أبلة فهيدة",
      kitchenName = "مطبخ أبلة فهيدة",
      area = "دمياط الجديدة - الحي الأول",
      distanceKm = 1.2,
      story = "أكل بيتي طازج يومياً.",
      rating = 4.9,
    ),
    Mother(
      id = "m2",
      name = "أم كريم",
      kitchenName = "مطبخ أم كريم",
      area = "دمياط الجديدة - المركزية",
      distanceKm = 2.0,
      story = "طواجن ومكرونات بيتي.",
      rating = 4.8,
    ),
    Mother(
      id = "m3",
      name = "ماما سعاد",
      kitchenName = "مطبخ ماما سعاد",
      area = "دمياط - الأعصر",
      distanceKm = 3.5,
      story = "فطير وحلويات بيتي.",
      rating = 4.9,
    ),
    Mother(
      id = "m4",
      name = "أم يوسف",
      kitchenName = "مطبخ أم يوسف",
      area = "دمياط - كورنيش النيل",
      distanceKm = 4.2,
      story = "مشويات وأكل بيتي خفيف.",
      rating = 4.7,
    ),
  )

  val dishes: List<Dish> = listOf(
    Dish("d1", "m1", "محشي ورق عنب", "ورق عنب بيتي طازج.", 165, FoodCategory.MAHSHI, "فردين", true),
    Dish("d2", "m1", "طاجن بامية باللحمة", "بامية باللحمة مع أرز.", 230, FoodCategory.TAGINES, "فردين", true),
    Dish("d3", "m1", "محشي كرنب", "محشي كرنب بيتي.", 135, FoodCategory.MAHSHI, "فردين", false),
    Dish("d4", "m2", "مكرونة بشاميل", "صينية مكرونة بشاميل باللحمة.", 185, FoodCategory.TAGINES, "3 أفراد", true),
    Dish("d5", "m2", "ملوخية ونص فرخة", "ملوخية مع أرز ونص فرخة.", 195, FoodCategory.MOLOKHIA, "فردين", true),
    Dish("d6", "m3", "فطير مشلتت", "فطير فلاحي بالسمن البلدي.", 140, FoodCategory.BAKING, "3 أفراد", true),
    Dish("d7", "m3", "طاجن أم علي", "أم علي بالمكسرات والقشطة.", 95, FoodCategory.DESSERTS, "فردين", true),
    Dish("d8", "m4", "شيش طاووق وأرز", "شيش طاووق مشوي مع أرز بسمتي.", 175, FoodCategory.GRILLS, "فردين", true),
  )

  val initialOrders: List<Order> = listOf(
    Order(
      id = "ord_101",
      pickupCode = "AF-4821",
      motherId = "m1",
      motherName = "أبلة فهيدة",
      area = "دمياط الجديدة - الحي الأول",
      items = listOf(BasketItem(dishes[0], 1)),
      totalEgp = 165,
      pickupTimeSlot = "اليوم - 5:30 م",
      note = "بدون شطة",
      status = OrderStatus.PENDING,
    ),
    Order(
      id = "ord_100",
      pickupCode = "AF-3190",
      motherId = "m2",
      motherName = "أم كريم",
      area = "دمياط الجديدة - المركزية",
      items = listOf(BasketItem(dishes[3], 1)),
      totalEgp = 185,
      pickupTimeSlot = "أمس - 6:00 م",
      note = "",
      status = OrderStatus.PICKED_UP,
    ),
  )

  val initialChatThreads: List<ChatThread> = listOf(
    ChatThread(
      motherId = "m1",
      motherName = "أبلة فهيدة",
      messages = listOf(
        ChatMessage("msg1", "السلام عليكم، هل ورق العنب فيه شطة؟", true, "2:10 م"),
        ChatMessage("msg2", "وعليكم السلام، لا بدون شطة.", false, "2:12 م"),
      ),
    ),
  )

  val pickupTimeSlots: List<String> = listOf(
    "اليوم - بعد ساعتين",
    "اليوم - 5:30 م",
    "اليوم - 7:00 م",
    "اليوم - 8:30 م",
  )
}
