package com.example.ablafahida.data.api

import com.google.gson.annotations.SerializedName

// --- Auth DTOs ---

data class RegisterRequest(
  val name: String,
  val phone: String,
  val password: String,
  val role: String, // "customer" or "chef"
)

data class LoginRequest(
  val phone: String,
  val password: String,
)

data class AuthResponse(
  val token: String,
  val user: UserDto,
)

data class UserDto(
  val id: String,
  val name: String,
  val phone: String,
  val role: String,
)

// --- Kitchen & Dish DTOs ---

data class KitchenDto(
  val id: String,
  val name: String,
  @SerializedName("kitchen_name") val kitchenName: String? = null,
  val area: String? = null,
  @SerializedName("distance_text") val distanceText: String? = null,
  @SerializedName("distance_km") val distanceKm: Double? = null,
  @SerializedName("photo_url") val photoUrl: String? = null,
  val story: String? = null,
  val quote: String? = null,
  val rating: Double? = null,
  @SerializedName("orders_completed") val ordersCompleted: Int? = null,
)

data class DishDto(
  val id: String,
  @SerializedName("kitchen_id") val kitchenId: String,
  val name: String,
  val description: String? = null,
  val price: Int,
  @SerializedName("photo_url") val photoUrl: String? = null,
  val category: String? = null,
  val servings: String? = null,
  @SerializedName("is_available_today") val isAvailableToday: Boolean = true,
  @SerializedName("is_popular") val isPopular: Boolean = false,
)

data class CreateDishRequest(
  val name: String,
  val description: String,
  val price: Int,
  @SerializedName("photo_url") val photoUrl: String? = null,
  val category: String,
  val servings: String,
  @SerializedName("is_available_today") val isAvailableToday: Boolean,
)

// --- Order DTOs ---

data class CreateOrderRequest(
  @SerializedName("kitchen_id") val kitchenId: String,
  @SerializedName("pickup_time") val pickupTime: String,
  val note: String = "",
  val items: List<OrderItemRequest>,
)

data class OrderItemRequest(
  @SerializedName("dish_id") val dishId: String,
  val quantity: Int,
)

data class OrderItemDto(
  @SerializedName("dish_id") val dishId: String,
  @SerializedName("dish_name") val dishName: String,
  val price: Int,
  val quantity: Int,
)

data class OrderDto(
  val id: String,
  @SerializedName("pickup_code") val pickupCode: String,
  @SerializedName("kitchen_id") val kitchenId: String,
  @SerializedName("kitchen_name") val kitchenName: String? = null,
  val area: String? = null,
  val items: List<OrderItemDto> = emptyList(),
  val total: Int,
  @SerializedName("pickup_time") val pickupTime: String,
  val note: String? = null,
  val status: String, // pending | accepted | ready | picked_up | rejected | cancelled
  @SerializedName("created_at") val createdAt: String? = null,
)

data class UpdateOrderStatusRequest(
  val status: String,
)

// --- Chat DTOs ---

data class MessageDto(
  val id: String,
  @SerializedName("kitchen_id") val kitchenId: String? = null,
  val text: String,
  @SerializedName("is_from_customer") val isFromCustomer: Boolean,
  @SerializedName("created_at") val createdAt: String? = null,
)

data class SendMessageRequest(
  @SerializedName("kitchen_id") val kitchenId: String,
  val text: String,
)
