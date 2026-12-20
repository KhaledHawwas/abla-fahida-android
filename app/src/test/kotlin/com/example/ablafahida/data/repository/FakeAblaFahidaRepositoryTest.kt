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
  fun placeOrder_calculates85PercentMotherShare_andClearsBasket() = runTest {
    val repo = FakeAblaFahidaRepository()
    val dish = repo.dishes.value.first { it.isAvailableToday }

    repo.addToBasket(dish)
    repo.updateBasketQuantity(dish.id, 1) // quantity = 2
    assertEquals(2, repo.basket.value.first().quantity)

    val order = repo.placeOrder("اليوم • 5:30 مساءً", "بدون شطة")
    assertNotNull(order)
    order!!

    val expectedTotal = dish.priceEgp * 2
    assertEquals(expectedTotal, order.totalEgp)
    assertEquals((expectedTotal * 85) / 100, order.motherShareEgp)
    assertEquals(OrderStatus.PENDING, order.status)
    assertTrue(repo.basket.value.isEmpty())

    repo.advanceOrderStatus(order.id)
    val updated = repo.orders.value.first { it.id == order.id }
    assertEquals(OrderStatus.ACCEPTED, updated.status)
  }

  @Test
  fun chefFlow_registersKitchen_andManagesDishAvailability() {
    val repo = FakeAblaFahidaRepository()

    repo.registerChefKitchen(
      motherName = "أم عمر",
      kitchenName = "مطبخ أم عمر",
      area = "المعادي",
      phone = "01000000000",
      story = "أكل بيتي أصيل",
    )
    assertTrue(repo.chefKitchen.value.isRegistered)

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

    val addedDish = repo.dishes.value.first { it.motherId == repo.chefKitchen.value.motherId }
    assertTrue(addedDish.isAvailableToday)

    repo.toggleDishAvailability(addedDish.id)
    val toggled = repo.getDishById(addedDish.id)
    assertEquals(false, toggled?.isAvailableToday)
  }
}
