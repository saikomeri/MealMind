package com.sai.mealmind.domain.usecase.grocery

import com.sai.mealmind.domain.repository.GroceryRepository
import javax.inject.Inject

class ToggleGroceryItemUseCase @Inject constructor(
    private val groceryRepository: GroceryRepository
) {
    suspend operator fun invoke(itemId: String) {
        groceryRepository.toggleItem(itemId)
    }
}
