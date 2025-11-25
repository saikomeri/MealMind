package com.sai.mealmind.domain.usecase.scanner

import android.graphics.Bitmap
import com.sai.mealmind.domain.repository.IngredientScannerRepository
import javax.inject.Inject

class ScanIngredientsUseCase @Inject constructor(
    private val scannerRepository: IngredientScannerRepository
) {
    suspend operator fun invoke(bitmap: Bitmap): Result<List<String>> {
        return scannerRepository.scanImage(bitmap)
    }
}
