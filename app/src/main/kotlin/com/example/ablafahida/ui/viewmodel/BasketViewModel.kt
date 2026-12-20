package com.example.ablafahida.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ablafahida.data.mock.MockData
import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.model.Order
import com.example.ablafahida.data.repository.AblaFahidaRepository
import com.example.ablafahida.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BasketUiState(
  val items: List<BasketItem> = emptyList(),
  val mother: Mother? = null,
  val pickupSlots: List<String> = MockData.pickupTimeSlots,
  val selectedSlot: String = MockData.pickupTimeSlots.first(),
  val note: String = "",
  val isSubmitting: Boolean = false,
) {
  val totalEgp: Int get() = items.sumOf { it.lineTotalEgp }
  val motherShareEgp: Int get() = (totalEgp * 85) / 100
  val platformShareEgp: Int get() = totalEgp - motherShareEgp
}

class BasketViewModel(
  private val repository: AblaFahidaRepository = AppContainer.repository,
) : ViewModel() {

  private val selectedSlot = MutableStateFlow(MockData.pickupTimeSlots.first())
  private val note = MutableStateFlow("")
  private val isSubmitting = MutableStateFlow(false)

  val uiState: StateFlow<BasketUiState> = combine(
    repository.basket,
    repository.mothers,
    selectedSlot,
    note,
    isSubmitting,
  ) { items, mothers, slot, currentNote, submitting ->
    val motherId = items.firstOrNull()?.dish?.motherId
    BasketUiState(
      items = items,
      mother = mothers.find { it.id == motherId },
      selectedSlot = slot,
      note = currentNote,
      isSubmitting = submitting,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = BasketUiState(),
  )

  fun selectSlot(slot: String) {
    selectedSlot.value = slot
  }

  fun onNoteChange(newNote: String) {
    note.value = newNote
  }

  fun updateQuantity(dishId: String, delta: Int) {
    repository.updateBasketQuantity(dishId, delta)
  }

  fun confirmOrder(onOrderCreated: (Order) -> Unit) {
    if (isSubmitting.value) return
    viewModelScope.launch {
      isSubmitting.value = true
      val created = repository.placeOrder(
        pickupTimeSlot = selectedSlot.value,
        note = note.value,
      )
      isSubmitting.value = false
      if (created != null) {
        note.value = ""
        onOrderCreated(created)
      }
    }
  }
}
