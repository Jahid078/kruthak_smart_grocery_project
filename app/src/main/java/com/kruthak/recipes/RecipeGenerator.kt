package com.kruthak.smartgrocery.recipes

import com.kruthak.smartgrocery.ui.Ingredient
import com.kruthak.smartgrocery.ui.Recipe

class RecipeGenerator {

    // Small rule-based matching of common items to recipes (local)
    fun generateRecipes(ingredients: List<Ingredient>): List<Recipe> {
        val names = ingredients.map { it.name.lowercase() }
        val recipes = mutableListOf<Recipe>()

        if (names.any { it.contains("rice") } && names.any { it.contains("tomato") }) {
            recipes.add(Recipe("Tomato Rice", listOf("Rice","Tomato","Salt","Spices")))
        }
        if (names.any { it.contains("potato") } && names.any { it.contains("onion") }) {
            recipes.add(Recipe("Aloo Bhaji", listOf("Potato","Onion","Turmeric","Salt")))
        }
        if (names.any { it.contains("paneer") && names.size>0 }) {
            recipes.add(Recipe("Paneer Stir Fry", listOf("Paneer","Onion","Tomato","Spices")))
        }
        if (recipes.isEmpty()) {
            // fallback: suggest simple salads or mixed vegetable
            val available = names.filter { it.isNotBlank() }.map { it.replace(Regex("[^a-z ]"), "").trim().capitalize() }
            recipes.add(Recipe("Quick Mixed Salad", available.take(5)))
        }
        return recipes
    }
}
