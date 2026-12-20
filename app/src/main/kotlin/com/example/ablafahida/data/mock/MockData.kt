package com.example.ablafahida.data.mock

import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.ChatMessage
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.model.OrderStatus

/** بيانات تجريبية بسيطة لتشغيل التطبيق بدون سيرفر */
object MockData {

  val mothers: List<Mother> = listOf(
    Mother(
      id = "m1",
      name = "أبلة فهيدة",
      kitchenName = "مطبخ أبلة فهيدة",
      area = "مصر الجديدة",
      distanceKm = 1.2,
      avatarEmoji = "👵🏽",
      story = "بطبخ أكل بيتي بسمن بلدي وخضار طازة يوم بيوم من 25 سنة.",
      rating = 4.9,
    ),
    Mother(
      id = "m2",
      name = "أم كريم",
      kitchenName = "حلة أم كريم",
      area = "المعادي",
      distanceKm = 2.4,
      avatarEmoji = "👩🏽‍🍳",
      story = "بطبخ من البيت عشان أكون جنب ولادي وأقدم أكل بيتي نضيف.",
      rating = 4.8,
    ),
    Mother(
      id = "m3",
      name = "ماما سعاد",
      kitchenName = "سفرة ماما سعاد",
      area = "الدقي",
      distanceKm = 3.1,
      avatarEmoji = "🧕🏽",
      story = "متخصصة في الفطير المشلتت الفلاحي والطواجن والحلويات البيتي.",
      rating = 4.9,
    ),
    Mother(
      id = "m4",
      name = "أم يوسف",
      kitchenName = "مطبخ الخير - أم يوسف",
      area = "مدينة نصر",
      distanceKm = 4.0,
      avatarEmoji = "👩🏻‍🍳",
      story = "أكل بيتي صحي وخفيف للطلبة والموظفين.",
      rating = 4.7,
    ),
  )

  val dishes: List<Dish> = listOf(
    Dish("d1", "m1", "محشي ورق عنب بدبس الرمان", "ورق عنب طازة متسوي بشوربة لحمة بلدي.", 165, "🫑", FoodCategory.MAHSHI, "يكفي 2-3 أفراد", true),
    Dish("d2", "m1", "طاجن بامية باللحمة الضاني", "بامية في صلصة طماطم طازة مع أرز بالشعرية.", 230, "🍲", FoodCategory.TAGINES, "يكفي فردين", true),
    Dish("d3", "m1", "محشي كرنب بيتي", "كرنب بلدي بخلطة الخضرة والطماطم.", 135, "🥬", FoodCategory.MAHSHI, "يكفي 2-3 أفراد", false),
    Dish("d4", "m2", "صينية مكرونة بشاميل", "بشاميل كريمي خفيف ولحمة بلدي صافي.", 185, "🍝", FoodCategory.TAGINES, "تكفي 3 أفراد", true),
    Dish("d5", "m2", "ملوخية بالطشة + نص فرخة", "ملوخية خضراء مع أرز بالشعرية ونص فرخة محمرة.", 195, "🥣", FoodCategory.MOLOKHIA, "يكفي فردين", true),
    Dish("d6", "m3", "فطير مشلتت بالسمن البلدي", "فطيرة كبيرة مورّقة مع عسل وطحينة.", 140, "🫓", FoodCategory.BAKING, "تكفي 3 أفراد", true),
    Dish("d7", "m3", "طاجن أم علي بالمكسرات", "رقاق محمص بلبن ومكسرات وقشطة بلدي.", 95, "🍮", FoodCategory.DESSERTS, "يكفي فردين", true),
    Dish("d8", "m4", "شيش طاووق + أرز بسمتي", "فراخ مشوية متبلة بزبادي مع أرز بسمتي.", 175, "🍗", FoodCategory.GRILLS, "يكفي فردين", true),
  )

  val initialOrders: List<Order> = listOf(
    Order(
      id = "ord_101",
      pickupCode = "AF-4821",
      motherId = "m1",
      motherName = "أبلة فهيدة",
      area = "مصر الجديدة",
      items = listOf(BasketItem(dishes[0], 1)),
      totalEgp = 165,
      pickupTimeSlot = "اليوم • 5:30 مساءً",
      note = "ليمون زيادة لو سمحتي",
      status = OrderStatus.PENDING,
    ),
    Order(
      id = "ord_100",
      pickupCode = "AF-3190",
      motherId = "m2",
      motherName = "أم كريم",
      area = "المعادي",
      items = listOf(BasketItem(dishes[3], 1)),
      totalEgp = 185,
      pickupTimeSlot = "الخميس • 6:00 مساءً",
      note = "",
      status = OrderStatus.PICKED_UP,
    ),
  )

  val initialChatThreads: List<ChatThread> = listOf(
    ChatThread(
      motherId = "m1",
      motherName = "أبلة فهيدة",
      motherEmoji = "👵🏽",
      messages = listOf(
        ChatMessage("msg1", "السلام عليكم، هل ورق العنب فيه شطة؟", true, "2:10 م"),
        ChatMessage("msg2", "وعليكم السلام، لا من غير شطة خالص 🍋", false, "2:12 م"),
      ),
    ),
  )

  val pickupTimeSlots: List<String> = listOf(
    "اليوم • بعد ساعتين (4:00 م)",
    "اليوم • 5:30 مساءً",
    "اليوم • 7:00 مساءً",
    "اليوم • 8:30 مساءً",
  )
}
