package com.example.cursova.viewModel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cursova.FileManager
import com.example.cursova.FixedAsset.FixedAssetRepository
import com.example.cursova.WriteOffDocument.WriteOffDocument
import com.example.cursova.WriteOffDocument.WriteOffDocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class WriteOffDocumentViewModel @Inject constructor(
    private val repository: WriteOffDocumentRepository,
    private val fixedAssetRepository: FixedAssetRepository,
    @ApplicationContext private val context: Context // Добавляем контекст приложения
) : ViewModel() {

    private val fileManager = FileManager(context)

    val writeOffDocuments = repository.getAllWriteOffDocuments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Временное хранилище для URI выбранного фото
    private var _selectedPhotoUri = mutableStateOf<Uri?>(null)
    val selectedPhotoUri: State<Uri?> = _selectedPhotoUri

    fun setSelectedPhotoUri(uri: Uri?) {
        _selectedPhotoUri.value = uri
    }

    fun addWriteOffDocument(writeOffDocument: WriteOffDocument) {
        viewModelScope.launch {
            try {
                // Копируем фото во внутреннее хранилище, если URI задан
                val photoPath = if (selectedPhotoUri.value != null) {
                    fileManager.copyImageToInternalStorage(selectedPhotoUri.value!!)
                } else {
                    writeOffDocument.photoPath // Сохраняем существующий путь, если фото не менялось
                }

                // Создаём новый объект с обновлённым путём к фото
                val documentWithPhoto = writeOffDocument.copy(photoPath = photoPath)

                repository.insertWriteOffDocument(documentWithPhoto)
                fixedAssetRepository.updateFixedAssetStatus(
                    documentWithPhoto.fixedAssetId,
                    "списано"
                )

                // Очищаем временный URI после успешного сохранения
                _selectedPhotoUri.value = null
            } catch (e: Exception) {
                // Обработка ошибок
                e.printStackTrace()
            }
        }
    }

    fun deleteWriteOffDocument(writeOffDocument: WriteOffDocument) {
        viewModelScope.launch {
            repository.deleteWriteOffDocument(writeOffDocument)
        }
    }

    fun deleteAllWriteOffDocuments() {
        viewModelScope.launch {
            repository.deleteAllWriteOffDocuments()
        }
    }

    suspend fun generateDocumentNumber(): String {
        val maxId = repository.getMaxDocumentId() ?: 0
        return "СП-${maxId + 1}-${SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())}"
    }
}