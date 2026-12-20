package com.example.ablafahida.data.mock

import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.ChatMessage
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.model.OrderStatus
import com.example.ablafahida.data.model.Review

object MockData {

  val mothers: List<Mother> = listOf(
    Mother(
      id = "m1",
      name = "أبلة فهيدة",
      kitchenName = "مطبخ أبلة فهيدة",
      area = "مصر الجديدة",
      distanceKm = 1.2,
      avatarEmoji = "👵🏽",
      story = "بطبخ لأهلي وجيراني من 25 سنة. بدأت أبيع أكل بيتي عشان أساعد بنتي في مصاريف الجامعة من غير ما أسيب البيت. كل حلة بتتعمل بسمن بلدي وخضار طازة من السوق الصبح بدري.",
      quote = "الطبخ عندي مش شغل.. دي بركة بتلف بيوت الناس.",
      rating = 4.9,
      ordersCompleted = 312,
      responseTimeLabel = "ترد خلال 5 دقايق",
      specialties = listOf("محاشي", "طواجن", "بط محشي"),
      reviews = listOf(
        Review("r1", "أحمد محمود", 5, "ورق العنب طعمه زي أكل ستي بالظبط والكمية مشبعة جداً!", "من يومين"),
        Review("r2", "سلمى طارق", 5, "نضافة رهيبة وتغليف ممتاز، والأكل وصل سخن ومظبوط.", "من 5 أيام"),
      ),
    ),
    Mother(
      id = "m2",
      name = "أم كريم",
      kitchenName = "حلة أم كريم",
      area = "المعادي",
      distanceKm = 2.4,
      avatarEmoji = "👩🏽‍🍳",
      story = "أم لولدين في ابتدائي. الطبخ من البيت خلاني أبقى جنب ولادي وقت المذاكرة وفي نفس الوقت أفتح مصدر دخل محترم للأسرة.",
      quote = "85% من الطلب بيوصلني، ده فرق في حياتنا ومصاريف الولاد جداً.",
      rating = 4.8,
      ordersCompleted = 198,
      responseTimeLabel = "ترد خلال 10 دقايق",
      specialties = listOf("ملوخية", "مكرونة بشاميل", "كفتة"),
      reviews = listOf(
        Review("r3", "يوسف عادل", 5, "صينية البشاميل تحفة والملوخية بالطشة حكاية.", "من 3 أيام"),
        Review("r4", "ندى حسن", 4, "الأكل طعمه بيتي 100% ومش مزيت خالص.", "من أسبوع"),
      ),
    ),
    Mother(
      id = "m3",
      name = "ماما سعاد",
      kitchenName = "سفرة ماما سعاد",
      area = "الدقي",
      distanceKm = 3.1,
      avatarEmoji = "🧕🏽",
      story = "متخصصة في الفطير المشلتت الفلاحي والطواجن الصعيدي. بعجن الفطير بإيدي كل يوم الصبح بسمن بلدي صافي.",
      quote = "كل فطيرة بتطلع من الفرن بدعوة حلوة للي هياكلها.",
      rating = 4.9,
      ordersCompleted = 264,
      responseTimeLabel = "ترد خلال 8 دقايق",
      specialties = listOf("فطير مشلتت", "طاجن عكاوي", "أم علي"),
      reviews = listOf(
        Review("r5", "كريم سامي", 5, "أحلى فطير مشلتت أكلته في القاهرة، مورّق وخفيف.", "أمس"),
      ),
    ),
    Mother(
      id = "m4",
      name = "أم يوسف",
      kitchenName = "مطبخ الخير - أم يوسف",
      area = "مدينة نصر",
      distanceKm = 4.0,
      avatarEmoji = "👩🏻‍🍳",
      story = "بحب أطبخ أكل صحي وقليل الدسم للموظفين والطلبة المغتربين اللي نفسهم في أكل بيت نضيف بدل الفاست فود.",
      quote = "الطلبة اللي بيطلبوا مني بقوا زي ولادي بالظبط.",
      rating = 4.7,
      ordersCompleted = 145,
      responseTimeLabel = "ترد خلال 15 دقيقة",
      specialties = listOf("مشويات", "أكل صحي", "حلويات بيتي"),
      reviews = listOf(
        Review("r6", "مريم خالد", 5, "الشيش طاووق والأرز البسمتي ممتازين وخفاف جداً.", "من 4 أيام"),
      ),
    ),
  )

  val dishes: List<Dish> = listOf(
    Dish(
      id = "d1",
      motherId = "m1",
      name = "حلة محشي ورق عنب بدبس الرمان",
      description = "ورق عنب بناتي طازة ملفوف بإيد أبلة فهيدة، متسوي بشوربة لحمة بلدي ولمسة دبس رمان.",
      priceEgp = 165,
      emoji = "🫑",
      category = FoodCategory.MAHSHI,
      servings = "يكفي 2 - 3 أفراد",
      isAvailableToday = true,
      isPopular = true,
    ),
    Dish(
      id = "d2",
      motherId = "m1",
      name = "طاجن بامية باللحمة الضاني",
      description = "بامية زيرو في صلصة طماطم فريش مع قطع لحمة ضاني دايبة وطشة توم وكزبرة.",
      priceEgp = 230,
      emoji = "🍲",
      category = FoodCategory.TAGINES,
      servings = "يكفي فردين + أرز بالشعرية",
      isAvailableToday = true,
      isPopular = true,
    ),
    Dish(
      id = "d3",
      motherId = "m1",
      name = "محشي كرنب بيتي سخن",
      description = "كرنب بلدي بخلطة الخضرة والطماطم المتسبكة، خفيف وطعمه أصلي.",
      priceEgp = 135,
      emoji = "🥬",
      category = FoodCategory.MAHSHI,
      servings = "يكفي 2 - 3 أفراد",
      isAvailableToday = false,
      isPopular = false,
    ),
    Dish(
      id = "d4",
      motherId = "m2",
      name = "صينية مكرونة بشاميل باللحمة البلدي",
      description = "بشاميل كريمي خفيف وعصاج لحمة بلدي صافي ووش متحمر دهبي.",
      priceEgp = 185,
      emoji = "🍝",
      category = FoodCategory.TAGINES,
      servings = "تكفي 3 أفراد",
      isAvailableToday = true,
      isPopular = true,
    ),
    Dish(
      id = "d5",
      motherId = "m2",
      name = "ملوخية بالطشة + نص فرخة بلدي",
      description = "ملوخية خضراء مخرطة بالمخرطة مع أرز بالشعرية ونص فرخة محمرة بالسمن البلدي.",
      priceEgp = 195,
      emoji = "🥣",
      category = FoodCategory.MOLOKHIA,
      servings = "وجبة مشبعة لفردين",
      isAvailableToday = true,
      isPopular = true,
    ),
    Dish(
      id = "d6",
      motherId = "m3",
      name = "فطير مشلتت فلاحي بالسمن البلدي",
      description = "فطيرة كبيرة مورّقة مع عسل أسود وطحينة وجبنة قديمة.",
      priceEgp = 140,
      emoji = "🫓",
      category = FoodCategory.BAKING,
      servings = "تكفي 3 - 4 أفراد",
      isAvailableToday = true,
      isPopular = true,
    ),
    Dish(
      id = "d7",
      motherId = "m3",
      name = "طاجن أم علي بالمكسرات والقشطة",
      description = "رقاق بيتي محمص بلبن كامل الدسم ومكسرات محمصة ووش قشطة بلدي.",
      priceEgp = 95,
      emoji = "🍮",
      category = FoodCategory.DESSERTS,
      servings = "يكفي فردين",
      isAvailableToday = true,
      isPopular = false,
    ),
    Dish(
      id = "d8",
      motherId = "m4",
      name = "شيش طاووق مشوي + أرز بسمتي",
      description = "قطع فراخ متبلة بزبادي وتوابل بيتي مشوية على الجريل مع أرز بسمتي وسلطة طحينة.",
      priceEgp = 175,
      emoji = "🍗",
      category = FoodCategory.GRILLS,
      servings = "يكفي فردين",
      isAvailableToday = true,
      isPopular = false,
    ),
    Dish(
      id = "d9",
      motherId = "m4",
      name = "أرز بلبن فرن بالمستكة",
      description = "أرز بلبن كريمي بلمسة مستكة وفانيليا طبيعية، قليل السكر.",
      priceEgp = 65,
      emoji = "🍨",
      category = FoodCategory.DESSERTS,
      servings = "علبتين",
      isAvailableToday = true,
      isPopular = false,
    ),
  )

  val initialOrders: List<Order> = listOf(
    Order(
      id = "ord_101",
      pickupCode = "AF-4821",
      motherId = "m1",
      motherName = "أبلة فهيدة",
      motherEmoji = "👵🏽",
      area = "مصر الجديدة",
      items = listOf(BasketItem(dishes[0], 1)),
      totalEgp = 165,
      pickupTimeSlot = "اليوم • 5:30 مساءً",
      note = "لو سمحتي ليمون زيادة مع ورق العنب",
      status = OrderStatus.ACCEPTED,
      createdAtLabel = "اليوم 2:15 م",
    ),
    Order(
      id = "ord_100",
      pickupCode = "AF-3190",
      motherId = "m2",
      motherName = "أم كريم",
      motherEmoji = "👩🏽‍🍳",
      area = "المعادي",
      items = listOf(BasketItem(dishes[3], 1)),
      totalEgp = 185,
      pickupTimeSlot = "الخميس • 6:00 مساءً",
      note = "",
      status = OrderStatus.PICKED_UP,
      createdAtLabel = "الخميس الماضي",
    ),
  )

  val initialChatThreads: List<ChatThread> = listOf(
    ChatThread(
      motherId = "m1",
      motherName = "أبلة فهيدة",
      motherEmoji = "👵🏽",
      kitchenName = "مطبخ أبلة فهيدة",
      unreadCount = 1,
      messages = listOf(
        ChatMessage("msg1", "السلام عليكم يا أبلة، هل ورق العنب فيه شطة؟", true, "2:10 م"),
        ChatMessage("msg2", "وعليكم السلام يا حبيبي، لا من غير شطة خالص، وبعملك ليمون زيادة على جنب 🍋", false, "2:12 م"),
      ),
    ),
    ChatThread(
      motherId = "m2",
      motherName = "أم كريم",
      motherEmoji = "👩🏽‍🍳",
      kitchenName = "حلة أم كريم",
      unreadCount = 0,
      messages = listOf(
        ChatMessage("msg3", "تسلم إيدك يا أم كريم البشاميل كان تحفة!", true, "الخميس"),
        ChatMessage("msg4", "ألف هنا وشفا على قلبك يا ابني، نورت مطبخي ❤️", false, "الخميس"),
      ),
    ),
  )

  val pickupTimeSlots: List<String> = listOf(
    "اليوم • بعد ساعتين (4:00 م)",
    "اليوم • 5:30 مساءً",
    "اليوم • 7:00 مساءً",
    "اليوم • 8:30 مساءً",
  )

  val autoReplies: List<String> = listOf(
    "أهلاً بيك يا حبيبي! حاضر من عيني هظبطهولك زي ما تحب 🍲",
    "تسلملي يا رب، الأكل بيتعمل طازة النهارده وهيكون سخن وقت الاستلام ❤️",
    "مفيش أي مشكلة خالص، هكتب الملاحظة عندي وهقلل الملح زي ما طلبت.",
    "نورت مطبخي! مستنياك في ميعاد الاستلام وبألف هنا مقدماً ✨",
  )
}
