package com.example.ablafahida.data.repository

import com.example.ablafahida.data.model.FoodCategory
import com.example.ablafahida.data.model.OrderStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAblaFahidaRepositoryTest {

  @Test
  fun placeOrder_andUpdateStatus_worksCorrectly() = runTest {
    val repo = FakeAblaFahidaRepository()
    val dish = repo.dishes.value.first { it.isAvailableToday }

    repo.addToBasket(dish)
    repo.updateBasketQuantity(dish.id, 1) // quantity = 2
    assertEquals(2, repo.basket.value.first().quantity)

    val order = repo.placeOrder("اليوم • 5:30 مساءً", "بدون شطة")
    assertNotNull(order)
    order!!

    assertEquals(dish.priceEgp * 2, order.totalEgp)
    assertEquals(OrderStatus.PENDING, order.status)
    assertTrue(repo.basket.value.isEmpty())

    repo.setOrderStatus(order.id, OrderStatus.ACCEPTED)
    val updated = repo.orders.value.first { it.id == order.id }
    assertEquals(OrderStatus.ACCEPTED, updated.status)
  }

  @Test
  fun chefFlow_addsAndTogglesDishAvailability() {
    val repo = FakeAblaFahidaRepository()

    repo.saveChefDish(
      existingDishId = null,
      name = "محشي مشكل",
      description = "كوسة وباذنجان وفلفل",
      priceEgp = 150,
      emoji = "🫑",
      category = FoodCategory.MAHSHI,
      servings = "يكفي 3 أفراد",
      isAvailableToday = true,
    )

    val added = repo.dishes.value.first { it.name == "محشي مشكل" }
    assertTrue(added.isAvailableToday)

    repo.toggleDishAvailability(added.id)
    assertEquals(false, repo.getDishById(added.id)?.isAvailableToday)
  }
}
