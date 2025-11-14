package com.sai.mealmind.domain.model

enum class DietaryPreference(val displayName: String) {
    NONE("No Restriction"),
    VEGETARIAN("Vegetarian"),
    VEGAN("Vegan"),
    KETO("Keto"),
    PALEO("Paleo"),
    GLUTEN_FREE("Gluten-Free")
}
