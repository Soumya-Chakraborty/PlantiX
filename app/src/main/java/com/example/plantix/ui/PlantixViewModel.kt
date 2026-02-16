package com.example.plantix.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantix.ml.DiseaseClassifier
import com.example.plantix.ml.Prediction
import com.example.plantix.utils.LocalLogger
import com.example.plantix.utils.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlantixViewModel(application: Application) : AndroidViewModel(application) {

    private val classifier = DiseaseClassifier(application)
    private val _uiState = MutableStateFlow(PlantixUiState())
    val uiState: StateFlow<PlantixUiState> = _uiState.asStateFlow()

    fun onImageCaptured(bitmap: Bitmap, imagePath: String? = null) {
        _uiState.value = _uiState.value.copy(
            image = bitmap,
            predictions = emptyList(),
            isLoading = true,
            error = null
        )
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                when (val result = classifier.classify(bitmap)) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(
                            predictions = result.data,
                            isLoading = false,
                            error = null
                        )
                        }
                    }
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                            predictions = emptyList(),
                            isLoading = false,
                            error = result.message ?: "An error occurred while analyzing the image"
                        )
                        }
                    }
                    is Result.Loading -> {
                        // Already in loading state
                    }
                }
            } catch (e: Exception) {
                LocalLogger.e("PlantixViewModel", "Unexpected classification failure", e)
                _uiState.update {
                    it.copy(
                        predictions = emptyList(),
                        isLoading = false,
                        error = "An unexpected error occurred. Please try again."
                    )
                }
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun reset() {
        _uiState.value = _uiState.value.copy(
            image = null,
            predictions = emptyList(),
            isLoading = false,
            error = null
        )
    }

    override fun onCleared() {
        super.onCleared()
        classifier.close()
    }
}

data class PlantixUiState(
    val image: Bitmap? = null,
    val predictions: List<Prediction> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
