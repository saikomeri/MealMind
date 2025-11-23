package com.sai.mealmind.domain.usecase.grocery

import com.sai.mealmind.domain.model.GroceryItem
import com.sai.mealmind.domain.repository.GroceryRepository
import javax.inject.Inject

class ShareGroceryListUseCase @Inject constructor(
    private val groceryRepository: GroceryRepository
) {
    operator fun invoke(items: List<GroceryItem>): String {
        return groceryRepository.getShareableList(items)
    }
}
