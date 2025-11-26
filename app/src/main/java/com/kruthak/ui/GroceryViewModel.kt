package com.kruthak.smartgrocery.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kruthak.smartgrocery.ocr.OcrProcessor
import com.kruthak.smartgrocery.recipes.RecipeGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class Ingredient(val name:String, val quantity:Double?, val unit:String?)
data class Recipe(val title:String, val ingredients:List<String>)

data class UiState(
    val rawText:String = "",
    val ingredients:List<Ingredient> = emptyList(),
    val recipes:List<Recipe> = emptyList()
)

class GroceryViewModel(private val ctx: Context): ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val ocr = OcrProcessor(ctx)
    private val recipeGen = RecipeGenerator()

    fun processBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            val text = ocr.processBitmap(bitmap)
            _uiState.value = _uiState.value.copy(rawText = text)
            parseAndGenerate(text)
        }
    }

    fun updateRawText(text:String) {
        _uiState.value = _uiState.value.copy(rawText = text)
        parseAndGenerate(text)
    }

    fun useSampleText() {
        val sample = "Tomato - 1kg, Onion - 500g, Rice - 2kg, Potato 1kg, Paneer 250g"
        _uiState.value = _uiState.value.copy(rawText = sample)
        parseAndGenerate(sample)
    }

    private fun parseAndGenerate(text:String) {
        viewModelScope.launch {
            val ingredients = parseTextToIngredients(text)
            val recipes = recipeGen.generateRecipes(ingredients)
            _uiState.value = _uiState.value.copy(ingredients = ingredients, recipes = recipes)
        }
    }

    private fun parseTextToIngredients(text:String): List<Ingredient> {
        // simple parser: split by comma, extract number+unit
        val parts = text.split(',','\n').map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<Ingredient>()
        val regex = Regex("(\\d+\\.?\\d*)\s*(kg|g|gm|ltr|l|ml)?", RegexOption.IGNORE_CASE)
        for (p in parts) {
            val m = regex.find(p)
            val qty = m?.groups?.get(1)?.value?.toDoubleOrNull()
            val unit = m?.groups?.get(2)?.value
            // name = remove matched qty text
            val name = p.replace(regex, "").replace('-', ' ').trim()
            result.add(Ingredient(name = name, quantity = qty, unit = unit))
        }
        return result
    }
}
