package com.example.mediadiary.ui.model

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mediadiary.data.StorageHelper
import com.example.mediadiary.ui.state.MediaDiaryState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MediaDiaryViewModel(private val storageHelper: StorageHelper) : ViewModel() {

    //Estado (StateFlow): La "verdad" de la UI
    private val _uiState = MutableStateFlow(MediaDiaryState())
    val uiState = _uiState.asStateFlow()

    //Eventos: El usuario escribe
    fun onNoteChange(newText: String) {
        _uiState.update { it.copy(noteText = newText) }
    }

    //Evento: Resetear mensaje (para que el Toast no salga 2 veces)
    fun onMessageShown() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    //Guardar Privado (File)
    fun savePrivateNote() {
        val text = _uiState.value.noteText
        if (text.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Escribe algo primero") }
            return
        }

        viewModelScope.launch {
            try {
                val path = storageHelper.savePrivateNote("nota_mvvm.txt", text)
                _uiState.update { it.copy(statusMessage = "Guardado en: $path") }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusMessage = "Error: ${e.message}") }
            }
        }
    }

    //Imagen Seleccionada (MediaStore)
    fun onImageSelected(uri: Uri) {
        _uiState.update { it.copy(selectedImageUri = uri) }

        viewModelScope.launch {
            val name = storageHelper.getImageNameFromMediaStore(uri)
            _uiState.update { it.copy(imageName = name) }
        }
    }

    //Exportar (DocumentFile / SAF)
    fun exportNote(uri: Uri) {
        val text = _uiState.value.noteText
        viewModelScope.launch {
            try {
                storageHelper.exportNoteToSaf(uri, text)
                _uiState.update { it.copy(statusMessage = "¡Exportado con éxito!") }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusMessage = "Error al exportar") }
            }
        }
    }
}

// Factoría para poder pasarle argumentos (StorageHelper) al ViewModel
class MediaDiaryViewModelFactory(private val storageHelper: StorageHelper) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MediaDiaryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MediaDiaryViewModel(storageHelper) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}