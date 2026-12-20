package com.example.ablafahida.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ablafahida.data.model.Dish
import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.Mother
import com.example.ablafahida.data.repository.AblaFahidaRepository
import com.example.ablafahida.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
  val searchQuery: String = "",
  val selectedCategory: FoodCategory = FoodCategory.ALL,
  val popularDishes: List<Dish> = emptyList(),
  val nearbyMothers: List<Mother> = emptyList(),
  val favoriteMotherIds: Set<String> = emptySet(),
  val basketCount: Int = 0,
  val basketTotalEgp: Int = 0,
  val unreadMessagesCount: Int = 0,
)

class HomeViewModel(
  private val repository: AblaFahidaRepository = AppContainer.repository,
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedCategory = MutableStateFlow(FoodCategory.ALL)

  val onboardingCompleted: StateFlow<Boolean> = repository.onboardingCompleted

  val uiState: StateFlow<HomeUiState> = combine(
    searchQuery,
    selectedCategory,
    repository.mothers,
    repository.dishes,
    repository.favoriteMotherIds,
    repository.basket,
    repository.chatThreads,
  ) { values ->
    val query = values[0] as String
    val category = values[1] as FoodCategory
    @Suppress("UNCHECKED_CAST")
    val mothers = values[2] as List<Mother>
    @Suppress("UNCHECKED_CAST")
    val dishes = values[3] as List<Dish>
    @Suppress("UNCHECKED_CAST")
    val favorites = values[4] as Set<String>
    @Suppress("UNCHECKED_CAST")
    val basket = values[5] as List<com.example.ablafahida.data.model.BasketItem>
    @Suppress("UNCHECKED_CAST")
    val threads = values[6] as List<com.example.ablafahida.data.model.ChatThread>

    val normalizedQuery = query.trim()

    val matchingDishes = dishes.filter { dish ->
      val catMatch = category == FoodCategory.ALL || dish.category == category
      val queryMatch = normalizedQuery.isEmpty() ||
        dish.name.contains(normalizedQuery, ignoreCase = true) ||
        dish.description.contains(normalizedQuery, ignoreCase = true)
      catMatch && queryMatch
    }

    val matchingMotherIds = matchingDishes.map { it.motherId }.toSet()

    val filteredMothers = mothers.filter { mother ->
      val queryMatch = normalizedQuery.isEmpty() ||
        mother.name.contains(normalizedQuery, ignoreCase = true) ||
        mother.kitchenName.contains(normalizedQuery, ignoreCase = true) ||
        mother.area.contains(normalizedQuery, ignoreCase = true) ||
        mother.id in matchingMotherIds
      val catMatch = category == FoodCategory.ALL || mother.id in matchingMotherIds
      queryMatch && catMatch
    }.sortedBy { it.distanceKm }

    val popular = matchingDishes.filter { it.isPopular && it.isAvailableToday }
      .ifEmpty { matchingDishes.filter { it.isAvailableToday }.take(4) }

    HomeUiState(
      searchQuery = query,
      selectedCategory = category,
      popularDishes = popular,
      nearbyMothers = filteredMothers,
      favoriteMotherIds = favorites,
      basketCount = basket.sumOf { it.quantity },
      basketTotalEgp = basket.sumOf { it.lineTotalEgp },
      unreadMessagesCount = threads.sumOf { it.unreadCount },
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = HomeUiState(),
  )

  fun onSearchQueryChange(newQuery: String) {
    searchQuery.value = newQuery
  }

  fun onCategorySelected(category: FoodCategory) {
    selectedCategory.value = category
  }

  fun toggleFavorite(motherId: String) {
    repository.toggleFavoriteMother(motherId)
  }

  fun quickAddDish(dish: Dish) {
    repository.addToBasket(dish)
  }

  fun completeOnboarding() {
    repository.completeOnboarding()
  }
}
