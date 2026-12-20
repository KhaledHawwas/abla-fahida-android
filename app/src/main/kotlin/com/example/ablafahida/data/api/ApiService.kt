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
 * Retrofit API Service matching http://tabkht-bayt.doasp.net/swagger/v1/swagger.json
 */
interface ApiService {

  // --- Auth ---
  @POST("api/auth/register")
  suspend fun register(@Body request: RegisterRequestDto): ApiResponse<AuthResponseDto>

  @POST("api/auth/login")
  suspend fun login(@Body request: LoginRequestDto): ApiResponse<AuthResponseDto>

  @GET("api/auth/me")
  suspend fun getMe(): ApiResponse<UserProfileDto>

  // --- Kitchens & Dishes ---
  @GET("api/kitchens")
  suspend fun getKitchens(@Query("search") search: String? = null): ApiResponse<List<KitchenSummaryDto>>

  @GET("api/kitchens/{id}")
  suspend fun getKitchenById(@Path("id") id: Int): ApiResponse<KitchenDetailDto>

  @GET("api/kitchens/{id}/dishes")
  suspend fun getKitchenDishes(@Path("id") kitchenId: Int): ApiResponse<List<DishDto>>

  @POST("api/dishes")
  suspend fun createDish(@Body request: CreateDishRequestDto): ApiResponse<DishDto>

  @PUT("api/dishes/{id}")
  suspend fun updateDish(@Path("id") dishId: Int, @Body request: CreateDishRequestDto): ApiResponse<DishDto>

  @DELETE("api/dishes/{id}")
  suspend fun deleteDish(@Path("id") dishId: Int): Response<Unit>

  // --- Chef ---
  @GET("api/chef/dashboard")
  suspend fun getChefDashboard(): ApiResponse<ChefDashboardDto>

  @GET("api/chef/kitchen")
  suspend fun getChefKitchen(): ApiResponse<KitchenDetailDto>

  @POST("api/chef/kitchen")
  suspend fun createChefKitchen(@Body request: CreateKitchenRequestDto): ApiResponse<KitchenDetailDto>

  @PUT("api/chef/kitchen")
  suspend fun updateChefKitchen(@Body request: CreateKitchenRequestDto): ApiResponse<KitchenDetailDto>

  // --- Orders ---
  @POST("api/orders")
  suspend fun createOrder(@Body request: CreateOrderRequestDto): ApiResponse<OrderDto>

  @GET("api/orders/my")
  suspend fun getMyOrders(): ApiResponse<List<OrderDto>>

  @GET("api/orders/chef")
  suspend fun getChefOrders(): ApiResponse<List<OrderDto>>

  @GET("api/orders/{id}")
  suspend fun getOrderById(@Path("id") orderId: Int): ApiResponse<OrderDto>

  @PATCH("api/orders/{id}/status")
  suspend fun updateOrderStatus(
    @Path("id") orderId: Int,
    @Body request: UpdateOrderStatusRequestDto,
  ): ApiResponse<OrderDto>

  // --- Chats ---
  @GET("api/chats")
  suspend fun getConversations(): ApiResponse<List<ConversationDto>>

  @POST("api/chats")
  suspend fun createConversation(@Body request: CreateConversationRequestDto): ApiResponse<ConversationDto>

  @GET("api/chats/{conversationId}/messages")
  suspend fun getMessages(
    @Path("conversationId") conversationId: Int,
    @Query("afterMessageId") afterMessageId: Int? = null,
  ): ApiResponse<List<MessageDto>>

  @POST("api/chats/{conversationId}/messages")
  suspend fun sendMessage(
    @Path("conversationId") conversationId: Int,
    @Body request: SendMessageRequestDto,
  ): ApiResponse<MessageDto>
}
