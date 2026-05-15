package com.fitscan.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitscan.app.data.model.OutfitSuggestion
import com.fitscan.app.data.model.WeatherInfo
import com.fitscan.app.data.model.WardrobeItem
import com.fitscan.app.data.remote.SmartOutfitService
import com.fitscan.app.data.remote.WeatherService
import com.fitscan.app.data.repository.WardrobeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class OutfitUiState {
    object Idle : OutfitUiState()
    object Generating : OutfitUiState()
    data class Success(val outfit: OutfitSuggestion, val weather: WeatherInfo, val scoreDetails: String) : OutfitUiState()
    data class NotEnoughItems(val count: Int) : OutfitUiState()
    data class Error(val message: String) : OutfitUiState()
}

class OutfitViewModel(application: Application) : AndroidViewModel(application) {

    private val wardrobeRepo = WardrobeRepository(application)
    private val weatherService = WeatherService()
    private val outfitService = SmartOutfitService()

    private val _uiState = MutableStateFlow<OutfitUiState>(OutfitUiState.Idle)
    val uiState: StateFlow<OutfitUiState> = _uiState.asStateFlow()

    private val _weather = MutableStateFlow<WeatherInfo?>(null)
    val weather: StateFlow<WeatherInfo?> = _weather.asStateFlow()

    private val _selectedOccasion = MutableStateFlow("Casual")
    val selectedOccasion: StateFlow<String> = _selectedOccasion.asStateFlow()

    private val _items = MutableStateFlow<List<WardrobeItem>>(emptyList())

    init {
        viewModelScope.launch {
            wardrobeRepo.observeWardrobe().collect { _items.value = it }
        }
        loadWeather("Mumbai")
    }

    fun loadWeather(city: String) {
        viewModelScope.launch {
            try { _weather.value = weatherService.getWeather(city) } catch (_: Exception) {}
        }
    }

    /** FIX: Switching occasion resets to Idle so the button always reappears */
    fun selectOccasion(occasion: String) {
        if (_selectedOccasion.value != occasion) {
            _selectedOccasion.value = occasion
            // Only reset if we already have a result — keep Idle/Error as-is
            if (_uiState.value is OutfitUiState.Success) {
                _uiState.value = OutfitUiState.Idle
            }
        }
    }

    fun generateOutfit() {
        if (_uiState.value is OutfitUiState.Generating) return
        viewModelScope.launch {
            val items     = _items.value
            val occasion  = _selectedOccasion.value
            val weather   = _weather.value
            val tempC     = weather?.temperatureC ?: 28
            val condition = weather?.condition ?: "Clear"

            _uiState.value = OutfitUiState.Generating

            val scored = outfitService.buildAndScoreCandidates(items, occasion, tempC, condition)

            if (scored.isEmpty()) {
                _uiState.value = OutfitUiState.NotEnoughItems(items.size)
                return@launch
            }

            try {
                val weatherDesc = weather?.let { "${it.temperatureC}°C, ${it.condition}" } ?: "28°C, Clear"
                val (best, tip) = outfitService.rankWithGemini(scored, occasion, weatherDesc)

                val outfitItems = listOfNotNull(best.top, best.bottom, best.shoes)
                val suggestion = OutfitSuggestion(
                    id         = System.currentTimeMillis().toString(),
                    itemIds    = outfitItems.map { it.id },
                    occasion   = occasion,
                    matchScore = best.totalScore,
                    styleTip   = tip,
                    items      = outfitItems
                )
                _uiState.value = OutfitUiState.Success(
                    outfit       = suggestion,
                    weather      = weather ?: WeatherInfo("Mumbai", 28, "Clear", "01d", "☀️"),
                    scoreDetails = best.breakdown.toString()
                )
            } catch (e: Exception) {
                _uiState.value = OutfitUiState.Error(e.message ?: "Generation failed")
            }
        }
    }

    /** Allows explicit reset from UI (e.g. "Try Again" button) */
    fun reset() { _uiState.value = OutfitUiState.Idle }
}
