package com.sai.mealmind.domain.model

enum class GroceryCategory(val displayName: String, val emoji: String) {
    PRODUCE("Produce", "🥬"),
    DAIRY("Dairy & Eggs", "🥛"),
    MEAT("Meat & Seafood", "🥩"),
    BAKERY("Bakery", "🍞"),
    PANTRY("Pantry", "🥫"),
    FROZEN("Frozen", "🧊"),
    BEVERAGES("Beverages", "🥤"),
    CONDIMENTS("Condiments & Sauces", "🧂"),
    SPICES("Spices & Herbs", "🌿"),
    SNACKS("Snacks", "🍿"),
    GRAINS("Grains & Pasta", "🍝"),
    OILS("Oils & Vinegars", "🫒"),
    CANNED("Canned Goods", "🥫"),
    OTHER("Other", "🛒");

    companion object {
        fun fromIngredientName(name: String): GroceryCategory {
            val lowerName = name.lowercase()
            return when {
                lowerName.containsAny("lettuce", "tomato", "onion", "garlic", "pepper",
                    "carrot", "broccoli", "spinach", "kale", "cucumber", "avocado",
                    "potato", "sweet potato", "mushroom", "zucchini", "celery",
                    "corn", "peas", "bean sprout", "cabbage", "cauliflower", "eggplant",
                    "apple", "banana", "orange", "lemon", "lime", "berry", "berries",
                    "grape", "mango", "pineapple", "peach", "pear", "melon",
                    "ginger", "jalapeño", "bell pepper", "green onion", "scallion",
                    "cilantro", "parsley", "basil", "mint") -> PRODUCE
                lowerName.containsAny("milk", "cheese", "yogurt", "cream", "butter",
                    "egg", "sour cream", "cottage cheese", "mozzarella", "cheddar",
                    "parmesan", "ricotta", "cream cheese", "whipped cream") -> DAIRY
                lowerName.containsAny("chicken", "beef", "pork", "turkey", "lamb",
                    "salmon", "tuna", "shrimp", "fish", "bacon", "sausage",
                    "ground beef", "steak", "ham", "prosciutto", "tilapia",
                    "cod", "crab", "lobster", "scallop") -> MEAT
                lowerName.containsAny("bread", "bun", "roll", "tortilla", "pita",
                    "bagel", "croissant", "muffin", "baguette", "naan") -> BAKERY
                lowerName.containsAny("rice", "pasta", "noodle", "quinoa", "oat",
                    "flour", "couscous", "barley", "farro", "spaghetti",
                    "penne", "macaroni", "linguine") -> GRAINS
                lowerName.containsAny("olive oil", "vegetable oil", "coconut oil",
                    "sesame oil", "vinegar", "canola oil", "avocado oil") -> OILS
                lowerName.containsAny("salt", "pepper", "cumin", "paprika", "oregano",
                    "thyme", "rosemary", "cinnamon", "nutmeg", "chili powder",
                    "turmeric", "cayenne", "bay leaf", "cloves", "coriander",
                    "dill", "fennel", "cardamom", "allspice") -> SPICES
                lowerName.containsAny("ketchup", "mustard", "mayonnaise", "soy sauce",
                    "hot sauce", "bbq sauce", "worcestershire", "salsa",
                    "ranch", "honey", "maple syrup", "jam", "peanut butter",
                    "sriracha", "teriyaki", "hoisin") -> CONDIMENTS
                lowerName.containsAny("canned tomato", "tomato paste", "tomato sauce",
                    "beans", "chickpeas", "coconut milk", "broth", "stock",
                    "canned corn", "canned tuna") -> CANNED
                lowerName.containsAny("frozen", "ice cream") -> FROZEN
                lowerName.containsAny("juice", "soda", "water", "coffee", "tea",
                    "wine", "beer") -> BEVERAGES
                lowerName.containsAny("chips", "crackers", "nuts", "dried fruit",
                    "granola", "popcorn", "trail mix") -> SNACKS
                lowerName.containsAny("sugar", "brown sugar", "baking powder",
                    "baking soda", "vanilla extract", "cocoa", "chocolate",
                    "cornstarch", "yeast") -> PANTRY
                else -> OTHER
            }
        }

        private fun String.containsAny(vararg keywords: String): Boolean =
            keywords.any { this.contains(it) }
    }
}
