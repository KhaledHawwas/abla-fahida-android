package com.example.ablafahida.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.repository.AblaFahidaRepository
import com.example.ablafahida.di.AppContainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class OrdersUiState(
  val activeOrders: List<Order> = emptyList(),
  val pastOrders: List<Order> = emptyList(),
)

class OrdersViewModel(
  private val repository: AblaFahidaRepository = AppContainer.repository,
) : ViewModel() {

  val uiState: StateFlow<OrdersUiState> = repository.orders.map { list ->
    OrdersUiState(
      activeOrders = list.filter { it.isActive },
      pastOrders = list.filterNot { it.isActive },
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = OrdersUiState(),
  )

  fun observeOrder(orderId: String): Flow<Order?> = repository.getOrderById(orderId)

  fun advanceStatus(orderId: String) {
    repository.advanceOrderStatus(orderId)
  }
}
