package com.sai.mealmind.data.repository

import com.sai.mealmind.data.local.dao.GroceryDao
import com.sai.mealmind.data.local.entity.GroceryItemEntity
import com.sai.mealmind.domain.model.GroceryCategory
import com.sai.mealmind.domain.model.GroceryItem
import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.repository.GroceryRepository
import com.sai.mealmind.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroceryRepositoryImpl @Inject constructor(
    private val groceryDao: GroceryDao
) : GroceryRepository {

    override fun getGroceryItems(): Flow<List<GroceryItem>> {
        return groceryDao.getAllItems().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun generateFromMealPlan(mealPlan: MealPlan): List<GroceryItem> {
        val ingredientMap = mutableMapOf<String, MutableList<Pair<Float, String>>>()

        mealPlan.allIngredients.forEach { ingredient ->
            val key = ingredient.name.lowercase().trim()
            ingredientMap.getOrPut(key) { mutableListOf() }
                .add(ingredient.amount to ingredient.unit)
        }

        return ingredientMap.map { (name, amounts) ->
            val totalAmount = amounts.sumOf { it.first.toDouble() }.toFloat()
            val unit = amounts.first().second
            val category = GroceryCategory.fromIngredientName(name)

            GroceryItem(
                id = UUID.randomUUID().toString(),
                name = name.replaceFirstChar { it.uppercase() },
                amount = totalAmount,
                unit = unit,
                category = category,
                estimatedPrice = estimatePrice(category, totalAmount),
                isChecked = false,
                mealPlanId = mealPlan.id
            )
        }.sortedBy { it.category.ordinal }
    }

    override suspend fun toggleItem(itemId: String) {
        groceryDao.toggleItem(itemId)
    }

    override suspend fun clearCheckedItems() {
        groceryDao.clearCheckedItems()
    }

    override suspend fun clearAll() {
        groceryDao.deleteAll()
    }

    override suspend fun saveGroceryItems(items: List<GroceryItem>) {
        groceryDao.deleteAll()
        groceryDao.insertItems(items.map { it.toEntity() })
    }

    override fun getShareableList(items: List<GroceryItem>): String {
        val grouped = items
            .filter { !it.isChecked }
            .groupBy { it.category }

        return buildString {
            appendLine("Grocery List - MealMind")
            appendLine("=" .repeat(30))
            grouped.forEach { (category, categoryItems) ->
                appendLine()
                appendLine("${category.emoji} ${category.displayName}")
                appendLine("-".repeat(20))
                categoryItems.forEach { item ->
                    val amountStr = if (item.amount % 1 == 0f) {
                        item.amount.toInt().toString()
                    } else {
                        "%.1f".format(item.amount)
                    }
                    appendLine("  [ ] $amountStr ${item.unit} ${item.name}")
                }
            }
            val total = items.filter { !it.isChecked }.sumOf { it.estimatedPrice.toDouble() }
            appendLine()
            appendLine("Estimated Total: ${"$%.2f".format(total)}")
        }
    }

    private fun estimatePrice(category: GroceryCategory, amount: Float): Float {
        val pricePerUnit = when (category) {
            GroceryCategory.PRODUCE -> Constants.PRODUCE_PRICE_PER_UNIT
            GroceryCategory.DAIRY -> Constants.DAIRY_PRICE_PER_UNIT
            GroceryCategory.MEAT -> Constants.MEAT_PRICE_PER_UNIT
            GroceryCategory.PANTRY -> Constants.PANTRY_PRICE_PER_UNIT
            else -> Constants.OTHER_PRICE_PER_UNIT
        }
        return (pricePerUnit * (amount / 2f).coerceAtLeast(1f))
            .let { "%.2f".format(it).toFloat() }
    }

    private fun GroceryItemEntity.toDomain(): GroceryItem = GroceryItem(
        id = id,
        name = name,
        amount = amount,
        unit = unit,
        category = try { GroceryCategory.valueOf(category) } catch (_: Exception) { GroceryCategory.OTHER },
        estimatedPrice = estimatedPrice,
        isChecked = isChecked,
        mealPlanId = mealPlanId
    )

    private fun GroceryItem.toEntity(): GroceryItemEntity = GroceryItemEntity(
        id = id,
        name = name,
        amount = amount,
        unit = unit,
        category = category.name,
        estimatedPrice = estimatedPrice,
        isChecked = isChecked,
        mealPlanId = mealPlanId
    )
}
