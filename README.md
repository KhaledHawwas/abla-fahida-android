# طبخة بيت (Tabkhet Bayt — Android)

تطبيق أندرويد باللغة العربية بالكامل (**Native Android — Jetpack Compose + MVVM**)، يربط أمهات مصر (دمياط ودمياط الجديدة) اللي بيطبخوا من بيوتهم بناس بتحب أكل البيت.

## الشاشات

| الشاشة | الملف |
| --- | --- |
| تسجيل الدخول / إنشاء حساب | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/auth/AuthScreen.kt` |
| الرئيسية (بحث، تصنيفات، المطابخ) | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/home/HomeScreen.kt` |
| صفحة المطبخ والأطباق | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/mother/MotherDetailScreen.kt` |
| السلة ووقت الاستلام | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/basket/BasketScreen.kt` |
| طلباتي (حالية / سابقة) | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/orders/OrdersScreen.kt` |
| تفاصيل الطلب وكود الاستلام | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/orders/OrderDetailScreen.kt` |
| الرسائل | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/messages/MessagesScreen.kt` |
| المحادثة مع المطبخ | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/chat/ChatScreen.kt` |
| حسابي | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/account/AccountScreen.kt` |
| لوحة الشيف (إنشاء المطبخ، الطلبات، الأطباق) | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/chef/ChefDashboardScreen.kt` |
| إضافة / تعديل طبق | `app/src/main/kotlin/com/example/tabkhetbayt/ui/screens/chef/ChefDishScreen.kt` |

## التقنيات والمعمارية

- **Kotlin** + **Jetpack Compose** + **Material 3** (`minSdk 24`).
- **MVVM** باستخدام 3 ViewModels (`AuthViewModel`, `CustomerViewModel`, `ChefViewModel`) مع `StateFlow`.
- **Retrofit + Gson + OkHttp** مع **DataStore** لحفظ التوكن والدور.
- **Repository Pattern**:
  - `TabkhetBaytRepository` (الواجهة)
  - `FakeTabkhetBaytRepository` (بيانات تجريبية محلية)
  - `RemoteTabkhetBaytRepository` (متصل بـ `https://tabkht-bayt.doasp.net/`)
  - التبديل عبر ثابت واحد `USE_REAL_API` في `di/AppContainer.kt`.

## التشغيل والفحوصات

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```
