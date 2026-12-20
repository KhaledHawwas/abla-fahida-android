package com.example.ablafahida

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// مفاتيح التنقل بين الشاشات (Type-Safe Navigation Keys)
@Serializable data object AuthKey : NavKey
@Serializable data object MainTabsKey : NavKey
@Serializable data class MotherDetailKey(val motherId: String) : NavKey
@Serializable data object BasketKey : NavKey
@Serializable data class OrderDetailKey(val orderId: String) : NavKey
@Serializable data class ChatKey(val motherId: String) : NavKey
@Serializable data object ChefDashboardKey : NavKey
@Serializable data class ChefDishKey(val dishId: String? = null) : NavKey
