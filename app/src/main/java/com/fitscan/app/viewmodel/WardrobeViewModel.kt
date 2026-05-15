package com.fitscan.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitscan.app.data.model.GarmentCategory
import com.fitscan.app.data.model.GeminiScanResult
import com.fitscan.app.data.model.WardrobeItem
import com.fitscan.app.data.remote.GeminiService
import com.fitscan.app.data.repository.WardrobeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

sealed class WardrobeUiState {
    object Idle : WardrobeUiState()
    object Loading : WardrobeUiState()
    object Saved : WardrobeUiState()
    data class Error(val message: String) : WardrobeUiState()
}

sealed class ScanUiState {
    object Idle : ScanUiState()
    object Analysing : ScanUiState()
    data class Result(val result: GeminiScanResult, val imageBytes: ByteArray) : ScanUiState()
    data class Error(val message: String) : ScanUiState()
}

class WardrobeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WardrobeRepository(application)
    private val geminiService = GeminiService()

    // ─── Closet state ─────────────────────────────────────────────────────────

    private val _selectedCategory = MutableStateFlow(GarmentCategory.ALL)
    val selectedCategory: StateFlow<GarmentCategory> = _selectedCategory.asStateFlow()

    val wardrobeItems: StateFlow<List<WardrobeItem>> = _selectedCategory
        .flatMapLatest { cat ->
            if (cat == GarmentCategory.ALL) repository.observeWardrobe()
            else repository.observeWardrobeByTypes(cat.types)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<WardrobeUiState>(WardrobeUiState.Idle)
    val uiState: StateFlow<WardrobeUiState> = _uiState.asStateFlow()

    // ─── Scan state ───────────────────────────────────────────────────────────

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    // ─── Category filter ──────────────────────────────────────────────────────

    fun selectCategory(category: GarmentCategory) {
        _selectedCategory.value = category
    }

    // ─── Sync from Firestore ──────────────────────────────────────────────────

    fun syncWardrobe() {
        viewModelScope.launch {
            try { repository.syncFromFirestore() }
            catch (_: Exception) { /* offline — Room cache still works */ }
        }
    }

    // ─── Analyse photo with Gemini ────────────────────────────────────────────

    fun analysePhoto(bitmap: Bitmap) {
        viewModelScope.launch {
            _scanState.value = ScanUiState.Analysing
            val bytes = bitmap.toJpegBytes()
            val result = geminiService.analyzeClothing(bytes)
            _scanState.value = ScanUiState.Result(result, bytes)
        }
    }

    // ─── Save confirmed item ──────────────────────────────────────────────────

    fun saveItem(imageBytes: ByteArray, item: WardrobeItem) {
        viewModelScope.launch {
            _uiState.value = WardrobeUiState.Loading
            try {
                // Free-tier cap: max 20 items
                val count = repository.countItems()
                if (count >= 20) {
                    _uiState.value = WardrobeUiState.Error("FREE_LIMIT_REACHED")
                    return@launch
                }
                repository.addItem(imageBytes, item)
                _uiState.value = WardrobeUiState.Saved
            } catch (e: Exception) {
                _uiState.value = WardrobeUiState.Error(e.message ?: "Failed to save item")
            }
        }
    }

    // ─── Delete item ──────────────────────────────────────────────────────────

    fun deleteItem(itemId: String) {
        viewModelScope.launch {
            try { repository.deleteItem(itemId) }
            catch (e: Exception) {
                _uiState.value = WardrobeUiState.Error(e.message ?: "Delete failed")
            }
        }
    }

    // ─── Log wear ─────────────────────────────────────────────────────────────

    fun logWear(itemId: String) {
        viewModelScope.launch {
            try { repository.logWear(itemId) }
            catch (_: Exception) {}
        }
    }

    fun resetScanState() { _scanState.value = ScanUiState.Idle }
    fun resetUiState() { _uiState.value = WardrobeUiState.Idle }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private fun Bitmap.toJpegBytes(): ByteArray {
        val out = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 85, out)
        return out.toByteArray()
    }
}
