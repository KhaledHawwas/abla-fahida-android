package com.example.tabkhetbayt.data.validation

object ApiValidators {

  private val PHONE_REGEX = Regex("^\\+?[0-9]{10,15}$")

  const val NAME_MIN = 2
  const val NAME_MAX = 120
  const val PASSWORD_MIN = 6
  const val PASSWORD_MAX = 100

  const val DISH_NAME_MIN = 2
  const val DISH_NAME_MAX = 150
  const val DISH_DESC_MAX = 1000
  const val DISH_PRICE_MIN = 1
  const val DISH_PRICE_MAX = 100_000

  const val ORDER_QTY_MIN = 1
  const val ORDER_QTY_MAX = 100
  const val ORDER_NOTES_MAX = 500

  const val MESSAGE_MAX = 2000

  fun validateLogin(phone: String, password: String): String? {
    if (phone.isBlank()) return "أدخل رقم الموبايل"
    if (password.isBlank()) return "أدخل كلمة المرور"
    return null
  }

  fun validateRegister(name: String, phone: String, password: String): String? {
    val n = name.trim()
    val p = phone.trim()
    return when {
      n.length < NAME_MIN || n.length > NAME_MAX -> "الاسم يجب أن يكون بين $NAME_MIN و $NAME_MAX حرف"
      !PHONE_REGEX.matches(p) -> "رقم الموبايل يجب أن يكون من 10 إلى 15 رقم"
      password.length < PASSWORD_MIN || password.length > PASSWORD_MAX -> "كلمة المرور يجب أن تكون 6 أحرف على الأقل"
      !password.any { it.isLowerCase() } -> "كلمة المرور يجب أن تحتوي على حرف إنجليزي صغير (a-z)"
      !password.any { it.isDigit() } -> "كلمة المرور يجب أن تحتوي على رقم (0-9)"
      else -> null
    }
  }

  fun validateDish(name: String, description: String, priceEgp: Int): String? {
    val n = name.trim()
    return when {
      n.length < DISH_NAME_MIN || n.length > DISH_NAME_MAX -> "اسم الطبق يجب أن يكون بين $DISH_NAME_MIN و $DISH_NAME_MAX حرف"
      description.length > DISH_DESC_MAX -> "الوصف لا يزيد عن $DISH_DESC_MAX حرف"
      priceEgp < DISH_PRICE_MIN || priceEgp > DISH_PRICE_MAX -> "السعر يجب أن يكون بين $DISH_PRICE_MIN و $DISH_PRICE_MAX ج.م"
      else -> null
    }
  }

  fun validateOrderNote(note: String): String? =
    if (note.length > ORDER_NOTES_MAX) "الملاحظة لا تزيد عن $ORDER_NOTES_MAX حرف" else null

  fun validateMessage(body: String): String? {
    val trimmed = body.trim()
    return when {
      trimmed.isEmpty() -> "اكتب رسالة أولاً"
      trimmed.length > MESSAGE_MAX -> "الرسالة لا تزيد عن $MESSAGE_MAX حرف"
      else -> null
    }
  }
}
