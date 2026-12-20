-----------# أبلة فهيدة 🍲 (Android)

تطبيق أندرويد باللغة العربية بالكامل (**Native Android — Jetpack Compose + MVVM**)، يربط أمهات مصر اللي بيطبخوا من بيوتهم بناس بتحب أكل البيت.
الهدف الأساسي: **زيادة دخل الأمهات** من موهبتهن في الطبخ، من غير ما يسيبوا ولادهم.

## الفكرة

- **الأم الشيف** تسجّل مطبخها، تضيف أكلها وأسعارها، وتحدّد إتاحة كل طبق يوم بيوم.
- **العميل** يتصفح المطابخ، يحجز الأكل، ويختار وقت استلام في نفس اليوم (أقرب موعد بعد ساعتين).
- **المحادثة** بين العميل والأم مباشرة للسؤال عن المكونات أو طلب تعديل.
- **الأثر** معروض للعميل في كل مكان: 85% من كل طلب يروح للأم، وقصص الأمهات بكلامهم، وأثر العميل الشخصي.

## الشاشات (12 شاشة)

| الشاشة | الملف |
| --- | --- |
| الترحيب (3 شرائح متحركة) | `app/src/main/kotlin/com/example/ablafahida/ui/screens/onboarding/OnboardingScreen.kt` |
| الرئيسية: بحث، تصنيفات، الأكثر طلباً، الأمهات القريبة | `app/src/main/kotlin/com/example/ablafahida/ui/screens/home/HomeScreen.kt` |
| طلباتي (الحالية / السابقة) | `app/src/main/kotlin/com/example/ablafahida/ui/screens/orders/OrdersScreen.kt` |
| الرسائل | `app/src/main/kotlin/com/example/ablafahida/ui/screens/messages/MessagesScreen.kt` |
| حسابي + الدخول لوضع الأم الشيف | `app/src/main/kotlin/com/example/ablafahida/ui/screens/account/AccountScreen.kt` |
| صفحة الأم: القصة، القائمة، الآراء، شريط السلة | `app/src/main/kotlin/com/example/ablafahida/ui/screens/mother/MotherDetailScreen.kt` |
| تأكيد الحجز واختيار وقت الاستلام | `app/src/main/kotlin/com/example/ablafahida/ui/screens/basket/BasketScreen.kt` |
| تفاصيل الطلب وكود الاستلام وتتبع الحالة | `app/src/main/kotlin/com/example/ablafahida/ui/screens/orders/OrderDetailScreen.kt` |
| المحادثة مع الأم | `app/src/main/kotlin/com/example/ablafahida/ui/screens/chat/ChatScreen.kt` |
| تسجيل مطبخ الأم | `app/src/main/kotlin/com/example/ablafahida/ui/screens/chef/ChefRegisterScreen.kt` |
| لوحة الأم: الأرباح، الطلبات الواردة، إدارة الأكل | `app/src/main/kotlin/com/example/ablafahida/ui/screens/chef/ChefDashboardScreen.kt` |
| إضافة / تعديل طبق | `app/src/main/kotlin/com/example/ablafahida/ui/screens/chef/ChefDishScreen.kt` |

## المعمارية والتقنيات (MVVM + Fake Repository)

- **Kotlin** + **Jetpack Compose** + **Material 3** (Android Only — `minSdk 24`).
- **Navigation 3** (`NavDisplay` + `@Serializable NavKey`) للتنقل بين الشاشات مع شريط تنقل سفلي (4 تبويبات).
- **MVVM** باستخدام **ViewModel** و **StateFlow** (`HomeViewModel`, `MotherDetailViewModel`, `BasketViewModel`, `OrdersViewModel`, `MessagesViewModel`, `ChefViewModel`).
- **Repository Pattern (Fake + Firebase Ready)**:
  - الواجهة: `data/repository/AblaFahidaRepository.kt`
  - التنفيذ التجريبي: `data/repository/FakeAblaFahidaRepository.kt` (يعمل بدون إنترنت عبر `data/mock/MockData.kt`).
  - التنفيذ الحقيقي بـ Firebase: `data/repository/FirebaseAblaFahidaRepository.kt` (Cloud Firestore + Firebase Auth).
  - التبديل التلقائي في `di/AppContainer.kt`: بمجرد إضافة `app/google-services.json` ينتقل التطبيق تلقائياً إلى **Firebase** ويقوم بملء البيانات الأولية في Firestore عند أول تشغيل.

## ربط Firebase (خطوات سريعة)

1. أنشئ مشروعاً جديداً في [Firebase Console](https://console.firebase.google.com).
2. أضف تطبيق Android بـ Package Name: `com.example.ablafahida`.
3. حمّل ملف `google-services.json` وضعه داخل مجلد `app/` (بجانب `app/build.gradle.kts`).
4. من Firebase Console فعّل:
   - **Firestore Database** (Create database → Test mode للتجربة).
   - **Authentication → Sign-in method → Anonymous** (ويمكنك تفعيل Phone لاحقاً).
5. اعمل **Gradle Sync** وشغّل التطبيق — سيعمل تلقائياً على **Firebase Cloud Firestore**!
- **دعم RTL كامل** مفروض على التطبيق عبر `android:supportsRtl="true"` و `LayoutDirection.Rtl` داخل `AblaFahidaTheme`.

## التشغيل

1. افتح المشروع في **Android Studio**.
2. انتظر حتى ينتهي **Gradle Sync**.
3. شغّل التطبيق على محاكي (**Android Emulator**) أو موبايل أندرويد حقيقي.

أو عبر سطر الأوامر (Windows PowerShell):

```powershell
.\gradlew.bat installDebug
```

## الفحوصات

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
.\gradlew.bat lint
```

## الخطوات القادمة (اقتراحات)

- ربط سيرفر حقيقي عبر تنفيذ `AblaFahidaRepository` باستخدام **Retrofit** أو **Firebase Firestore + Auth**.
- تحميل صور حقيقية للأطباق والأمهات باستخدام **Coil** بدل الرموز التعبيرية.
- إشعارات عبر **Firebase Cloud Messaging (FCM)** عند تغيّر حالة الطلب أو وصول رسالة.
- إضافة الدفع الإلكتروني إلى جانب الدفع عند الاستلام.
