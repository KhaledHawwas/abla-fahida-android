# أبلة فهيدة 🍲 — Backend REST API Specification

This document contains everything the backend developer needs to build a REST API (Node.js/Express, ASP.NET Core, Spring Boot, Laravel, FastAPI, etc.) that plugs directly into the Android app's `AblaFahidaRepository` interface with **zero UI changes**.

---

## 1. General Conventions

- **Base URL**: `https://<your-domain>/api` (or `http://10.0.2.2:<port>/api` for Android Emulator)
- **Format**: `Content-Type: application/json; charset=utf-8` (must support Arabic UTF-8 text)
- **Auth**: `Authorization: Bearer <jwt_token>` (for a college MVP, a simple `X-User-Id` header or basic JWT login works great)
- **Error format**:
  ```json
  {
    "error": "Dish is not available today",
    "code": "DISH_UNAVAILABLE"
  }
  ```
- **Business Rule (85% / 15% split)**:
  - `motherShareEgp = floor(totalEgp * 0.85)`
  - `platformShareEgp = totalEgp - motherShareEgp`
  - Always calculate `totalEgp` and `motherShareEgp` on the backend from the dish prices in the database.

---

## 2. Enums (Use Exact Strings)

### `FoodCategory`
- `ALL`
- `MAHSHI`
- `TAGINES`
- `MOLOKHIA`
- `GRILLS`
- `BAKING`
- `DESSERTS`

### `OrderStatus`
- `CONFIRMED`
- `COOKING`
- `READY_FOR_PICKUP`
- `COMPLETED`

---

## 3. Recommended Database Tables (SQL / ERD)

1. **`users`**: `id`, `name`, `phone`, `password_hash`, `area`, `role` (`CUSTOMER` | `CHEF`), `created_at`
2. **`mothers`**: `id`, `user_id` (FK), `name`, `kitchen_name`, `area`, `distance_km`, `avatar_emoji`, `story`, `quote`, `rating`, `orders_completed`, `response_time_label`, `is_verified`, `specialties` (JSON array or join table)
3. **`dishes`**: `id`, `mother_id` (FK), `name`, `description`, `price_egp`, `emoji`, `category`, `servings`, `prep_time_minutes`, `is_available_today`, `is_popular`
4. **`reviews`**: `id`, `mother_id` (FK), `author_name`, `rating`, `comment`, `created_at`
5. **`orders`**: `id`, `pickup_code` (e.g. `AF-4821`), `customer_id` (FK), `mother_id` (FK), `total_egp`, `mother_share_egp`, `pickup_time_slot`, `note`, `status`, `created_at`
6. **`order_items`**: `id`, `order_id` (FK), `dish_id` (FK), `dish_name`, `unit_price_egp`, `quantity`
7. **`chat_messages`**: `id`, `customer_id` (FK), `mother_id` (FK), `text`, `is_from_customer`, `is_read`, `created_at`
8. **`favorites`**: `customer_id` (FK), `mother_id` (FK)

---

## 4. REST API Endpoints

### A. Auth (Optional for MVP, recommended)

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/auth/register` | Register a user (`name`, `phone`, `password`, `area`) |
| `POST` | `/auth/login` | Login and return `{ "token": "...", "user": { ... } }` |

---

### B. Mothers & Dishes (Home + Mother Detail)

#### 1. List Mothers
- **`GET /mothers?query=&category=`**
- Response `200 OK`:
```json
[
  {
    "id": "m1",
    "name": "أبلة فهيدة",
    "kitchenName": "مطبخ أبلة فهيدة",
    "area": "مصر الجديدة",
    "distanceKm": 1.2,
    "avatarEmoji": "👵🏽",
    "story": "بطبخ لأهلي وجيراني من 25 سنة...",
    "quote": "الطبخ عندي مش شغل.. دي بركة بتلف بيوت الناس.",
    "rating": 4.9,
    "ordersCompleted": 312,
    "responseTimeLabel": "ترد خلال 5 دقايق",
    "isVerified": true,
    "specialties": ["محاشي", "طواجن", "بط محشي"],
    "reviews": [
      {
        "id": "r1",
        "authorName": "أحمد محمود",
        "rating": 5,
        "comment": "ورق العنب طعمه زي أكل ستي بالظبط!",
        "dateLabel": "من يومين"
      }
    ]
  }
]
```

#### 2. Get Mother Details
- **`GET /mothers/{motherId}`**
- Response `200 OK`: Same `Mother` object above.

#### 3. List Dishes
- **`GET /dishes?motherId=&category=&popular=`**
- Response `200 OK`:
```json
[
  {
    "id": "d1",
    "motherId": "m1",
    "name": "حلة محشي ورق عنب بدبس الرمان",
    "description": "ورق عنب بناتي طازة ملفوف بإيد أبلة فهيدة...",
    "priceEgp": 165,
    "emoji": "🫑",
    "category": "MAHSHI",
    "servings": "يكفي 2 - 3 أفراد",
    "prepTimeMinutes": 120,
    "isAvailableToday": true,
    "isPopular": true
  }
]
```

#### 4. Favorites
- **`GET /favorites`** → returns `["m1", "m2"]`
- **`POST /favorites/{motherId}`** → adds mother to favorites (`200 OK`)
- **`DELETE /favorites/{motherId}`** → removes mother from favorites (`200 OK`)

---

### C. Orders (Basket + Orders List + Order Tracking)

#### 1. Place Order
- **`POST /orders`**
- Request Body:
```json
{
  "motherId": "m1",
  "pickupTimeSlot": "اليوم • 5:30 مساءً",
  "note": "لو سمحتي ليمون زيادة",
  "items": [
    { "dishId": "d1", "quantity": 2 }
  ]
}
```
- Response `201 Created`:
```json
{
  "id": "ord_101",
  "pickupCode": "AF-4821",
  "motherId": "m1",
  "motherName": "أبلة فهيدة",
  "motherEmoji": "👵🏽",
  "area": "مصر الجديدة",
  "items": [
    {
      "dish": {
        "id": "d1",
        "motherId": "m1",
        "name": "حلة محشي ورق عنب بدبس الرمان",
        "description": "...",
        "priceEgp": 165,
        "emoji": "🫑",
        "category": "MAHSHI",
        "servings": "يكفي 2 - 3 أفراد",
        "prepTimeMinutes": 120,
        "isAvailableToday": true,
        "isPopular": true
      },
      "quantity": 2
    }
  ],
  "totalEgp": 330,
  "motherShareEgp": 280,
  "pickupTimeSlot": "اليوم • 5:30 مساءً",
  "note": "لو سمحتي ليمون زيادة",
  "status": "CONFIRMED",
  "createdAtLabel": "الآن"
}
```

#### 2. Get My Orders
- **`GET /orders`** → returns array of `Order` objects (newest first).

#### 3. Get Single Order
- **`GET /orders/{orderId}`** → returns single `Order` object.

#### 4. Update Order Status
- **`PATCH /orders/{orderId}/status`**
- Request Body:
```json
{
  "status": "COOKING"
}
```
- Response `200 OK`: Updated `Order` object.

---

### D. Chat / Messages

#### 1. List Chat Threads
- **`GET /chats`**
- Response `200 OK`:
```json
[
  {
    "motherId": "m1",
    "motherName": "أبلة فهيدة",
    "motherEmoji": "👵🏽",
    "kitchenName": "مطبخ أبلة فهيدة",
    "unreadCount": 1,
    "isMotherTyping": false,
    "messages": [
      {
        "id": "msg1",
        "text": "السلام عليكم يا أبلة، هل ورق العنب فيه شطة؟",
        "isFromCustomer": true,
        "timeLabel": "2:10 م"
      }
    ]
  }
]
```

#### 2. Get Messages for a Mother
- **`GET /chats/{motherId}`** → returns single `ChatThread` object.

#### 3. Send Message
- **`POST /chats/{motherId}/messages`**
- Request Body:
```json
{
  "text": "ممكن أقلل الملح؟"
}
```
- Response `201 Created`: Created `ChatMessage` object.

#### 4. Mark Thread as Read
- **`PATCH /chats/{motherId}/read`** → Response `200 OK`.

---

### E. Chef Mode (Mother Kitchen & Menu Management)

#### 1. Register Mother's Kitchen
- **`POST /chef/kitchen`**
- Request Body:
```json
{
  "motherName": "أم عمر",
  "kitchenName": "مطبخ أم عمر",
  "area": "مدينة نصر",
  "phone": "01000000000",
  "story": "بطبخ أكل بيتي طازة كل يوم"
}
```
- Response `201 Created`:
```json
{
  "isRegistered": true,
  "motherId": "m_chef_1",
  "motherName": "أم عمر",
  "kitchenName": "مطبخ أم عمر",
  "area": "مدينة نصر",
  "phone": "01000000000",
  "story": "بطبخ أكل بيتي طازة كل يوم",
  "avatarEmoji": "👩‍🍳"
}
```

#### 2. Get Chef Dashboard Data
- **`GET /chef/kitchen`** → returns `ChefKitchen` object (or `{ "isRegistered": false }` if not registered yet).
- **`GET /chef/orders`** → returns incoming `Order[]` for this chef's kitchen.

#### 3. Add Dish
- **`POST /chef/dishes`**
- Request Body:
```json
{
  "name": "محشي مشكل",
  "description": "كوسة وباذنجان وفلفل",
  "priceEgp": 150,
  "emoji": "🫑",
  "category": "MAHSHI",
  "servings": "يكفي 3 أفراد",
  "isAvailableToday": true
}
```
- Response `201 Created`: Created `Dish` object.

#### 4. Edit Dish
- **`PUT /chef/dishes/{dishId}`**
- Request Body: Same as Add Dish → Response `200 OK` with updated `Dish`.

#### 5. Toggle Daily Availability
- **`PATCH /chef/dishes/{dishId}/availability`**
- Request Body:
```json
{
  "isAvailableToday": false
}
```
- Response `200 OK`: Updated `Dish`.

#### 6. Delete Dish
- **`DELETE /chef/dishes/{dishId}`** → Response `204 No Content`.

---

## 5. How Android Will Connect to This Backend

Once your friend deploys or runs the API locally:
1. We add **Retrofit** + **Kotlinx Serialization** to the Android app.
2. We create one class `RemoteAblaFahidaRepository : AblaFahidaRepository` calling these exact endpoints.
3. We switch 1 line in `di/AppContainer.kt` — **no screens or ViewModels need to change**.
