package com.example.ablafahida.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API Service matching the exact backend contract:
 * - POST /auth/register, POST /auth/login
 * - GET /kitchens?search=, GET /kitchens/{id}, GET /kitchens/{id}/dishes
 * - POST /dishes, PUT /dishes/{id}, DELETE /dishes/{id}
 * - POST /orders, GET /orders/my, GET /orders/chef, PATCH /orders/{id}/status
 * - GET /chats/{kitchenId}, POST /messages
 */
interface ApiService {

  // Auth
  @POST("auth/register")
  suspend fun register(@Body request: RegisterRequest): AuthResponse

  @POST("auth/login")
  suspend fun login(@Body request: LoginRequest): AuthResponse

  // Kitchens & Dishes
  @GET("kitchens")
  suspend fun getKitchens(@Query("search") search: String? = null): List<KitchenDto>

  @GET("kitchens/{id}")
  suspend fun getKitchenById(@Path("id") id: String): KitchenDto

  @GET("kitchens/{id}/dishes")
  suspend fun getKitchenDishes(@Path("id") kitchenId: String): List<DishDto>

  @POST("dishes")
  suspend fun createDish(@Body request: CreateDishRequest): DishDto

  @PUT("dishes/{id}")
  suspend fun updateDish(@Path("id") dishId: String, @Body request: CreateDishRequest): DishDto

  @DELETE("dishes/{id}")
  suspend fun deleteDish(@Path("id") dishId: String): Response<Unit>

  // Orders
  @POST("orders")
  suspend fun createOrder(@Body request: CreateOrderRequest): OrderDto

  @GET("orders/my")
  suspend fun getMyOrders(): List<OrderDto>

  @GET("orders/chef")
  suspend fun getChefOrders(): List<OrderDto>

  @PATCH("orders/{id}/status")
  suspend fun updateOrderStatus(
    @Path("id") orderId: String,
    @Body request: UpdateOrderStatusRequest,
  ): OrderDto

  // Chat
  @GET("chats/{kitchenId}")
  suspend fun getChatMessages(@Path("kitchenId") kitchenId: String): List<MessageDto>

  @POST("messages")
  suspend fun sendMessage(@Body request: SendMessageRequest): MessageDto
}
