package com.example.tabkhetbayt.data.api

data class ApiResponse<T>(
  val success: Boolean = false,
  val message: String? = null,
  val data: T? = null,
)

data class RegisterRequestDto(
  val name: String,
  val phone: String,
  val password: String,
  val role: String,
)

data class LoginRequestDto(
  val phone: String,
  val password: String,
)

data class UserProfileDto(
  val id: String,
  val name: String,
  val phone: String,
  val role: String,
  val kitchenId: Int? = null,
  val createdAtUtc: String? = null,
)

data class AuthResponseDto(
  val token: String,
  val expiresAtUtc: String? = null,
  val user: UserProfileDto,
)

data class KitchenSummaryDto(
  val id: Int,
  val chefId: String? = null,
  val chefName: String? = null,
  val name: String,
  val photoUrl: String? = null,
  val locationText: String? = null,
  val rating: Double? = null,
  val totalReviews: Int? = null,
  val isOpen: Boolean = true,
  val openingTime: String? = null,
  val closingTime: String? = null,
  val availableDishesCount: Int = 0,
)

data class KitchenDetailDto(
  val id: Int,
  val chefId: String? = null,
  val chefName: String? = null,
  val name: String,
  val story: String? = null,
  val photoUrl: String? = null,
  val locationText: String? = null,
  val rating: Double? = null,
  val totalReviews: Int? = null,
  val isOpen: Boolean = true,
  val openingTime: String? = null,
  val closingTime: String? = null,
  val dishes: List<DishDto> = emptyList(),
)

data class CreateKitchenRequestDto(
  val name: String,
  val story: String? = null,
  val photoUrl: String? = null,
  val locationText: String? = null,
  val isOpen: Boolean = true,
  val openingTime: String? = "09:00",
  val closingTime: String? = "22:00",
)

data class DishDto(
  val id: Int,
  val kitchenId: Int,
  val name: String,
  val description: String? = null,
  val price: Double,
  val imageUrl: String? = null,
  val isAvailableToday: Boolean = true,
  val createdAtUtc: String? = null,
  val updatedAtUtc: String? = null,
)

data class CreateDishRequestDto(
  val name: String,
  val description: String? = null,
  val price: Double,
  val imageUrl: String? = null,
  val isAvailableToday: Boolean = true,
)

data class CreateOrderItemRequestDto(
  val dishId: Int,
  val quantity: Int,
)

data class CreateOrderRequestDto(
  val kitchenId: Int,
  val items: List<CreateOrderItemRequestDto>,
  val requestedPickupTimeUtc: String,
  val notes: String? = null,
)

data class OrderItemDto(
  val id: Int = 0,
  val dishId: Int? = null,
  val dishName: String? = null,
  val unitPrice: Double = 0.0,
  val quantity: Int = 1,
  val lineTotal: Double = 0.0,
)

data class OrderDto(
  val id: Int,
  val pickupCode: String,
  val kitchenId: Int,
  val kitchenName: String? = null,
  val kitchenLocationText: String? = null,
  val customerId: String? = null,
  val customerName: String? = null,
  val customerPhone: String? = null,
  val status: String,
  val paymentMethod: String? = null,
  val totalAmount: Double,
  val requestedPickupTimeUtc: String? = null,
  val notes: String? = null,
  val rejectionReason: String? = null,
  val createdAtUtc: String? = null,
  val items: List<OrderItemDto> = emptyList(),
)

data class UpdateOrderStatusRequestDto(
  val status: String,
  val reason: String? = null,
)

data class ChefDashboardDto(
  val kitchenId: Int,
  val kitchenName: String,
  val dateUtc: String? = null,
  val todayEarnings: Double = 0.0,
  val todayConfirmedEarnings: Double = 0.0,
  val totalOrdersToday: Int = 0,
  val incomingOrders: List<OrderDto> = emptyList(),
)

data class ConversationDto(
  val id: Int,
  val kitchenId: Int,
  val kitchenName: String? = null,
  val kitchenPhotoUrl: String? = null,
  val chefId: String? = null,
  val chefName: String? = null,
  val customerId: String? = null,
  val customerName: String? = null,
  val lastMessageBody: String? = null,
  val lastMessageAtUtc: String? = null,
)

data class CreateConversationRequestDto(
  val kitchenId: Int,
)

data class MessageDto(
  val id: Int,
  val conversationId: Int,
  val senderId: String? = null,
  val senderName: String? = null,
  val senderRole: String? = null,
  val body: String,
  val sentAtUtc: String? = null,
)

data class SendMessageRequestDto(
  val body: String,
)
