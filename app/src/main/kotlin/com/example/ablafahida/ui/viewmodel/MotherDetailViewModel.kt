package com.example.ablafahida.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ablafahida.data.model.BasketItem
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.repository.AblaFahidaRepository
import com.example.ablafahida.di.AppContainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class MotherDetailUiState(
  val mother: Mother? = null,
  val dishes: List<Dish> = emptyList(),
  val basketItems: List<BasketItem> = emptyList(),
  val isFavorite: Boolean = false,
) {
  val basketCount: Int get() = basketItems.sumOf { it.quantity }
  val basketTotalEgp: Int get() = basketItems.sumOf { it.lineTotalEgp }
  val motherShareEgp: Int get() = (basketTotalEgp * 85) / 100
  fun quantityOf(dishId: String): Int = basketItems.find { it.dish.id == dishId }?.quantity ?: 0
}

class MotherDetailViewModel(
  private val repository: AblaFahidaRepository = AppContainer.repository,
) : ViewModel() {

  fun observeMother(motherId: String): Flow<MotherDetailUiState> = combine(
    repository.getMotherById(motherId),
    repository.getDishesForMother(motherId),
    repository.basket,
    repository.favoriteMotherIds,
  ) { mother, dishes, basket, favorites ->
    MotherDetailUiState(
      mother = mother,
      dishes = dishes,
      basketItems = basket.filter { it.dish.motherId == motherId },
      isFavorite = motherId in favorites,
    )
  }

  fun addDish(dish: Dish) = repository.addToBasket(dish)

  fun updateQuantity(dishId: String, delta: Int) = repository.updateBasketQuantity(dishId, delta)

  fun toggleFavorite(motherId: String) = repository.toggleFavoriteMother(motherId)
}
