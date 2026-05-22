package com.example.cursova.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cursova.FixedAsset.FixedAsset
import com.example.cursova.FixedAsset.FixedAssetRepository
import com.example.cursova.Inventory.InventoryDocument
import com.example.cursova.Inventory.InventoryDocumentDao
import com.example.cursova.Inventory.InventoryDocumentRepository
import com.example.cursova.Inventory.InventoryItem
import com.example.cursova.Inventory.InventoryItemDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val inventoryDocumentRepository: InventoryDocumentRepository,
    private val fixedAssetRepository: FixedAssetRepository,
    private val inventoryDocumentDao: InventoryDocumentDao,
    private val inventoryItemDao: InventoryItemDao
) : ViewModel() {

    val inventoryDocuments = inventoryDocumentRepository.getAllInventoryDocuments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val fixedAssets: Flow<List<FixedAsset>> = fixedAssetRepository.getAllFixedAssets()

    // Функция для добавления документа и связанных элементов инвентаризации
    suspend fun addInventoryDocumentWithItems(
        inventoryDocument: InventoryDocument,
        inventoryItems: List<InventoryItem>
    ): Long {
        return withContext(Dispatchers.IO) {
            // Сначала сохраняем документ и получаем его ID
            val documentId = inventoryDocumentRepository.insertInventoryDocument(inventoryDocument)

            // Затем сохраняем все элементы инвентаризации, связывая их с документом
            inventoryItems.forEach { item ->
                inventoryDocumentRepository.insertInventoryItem(item.copy(inventoryDocumentId = documentId.toInt()))
            }

            documentId
        }
    }

    fun addInventoryDocument(inventoryDocument: InventoryDocument) {
        viewModelScope.launch {
            inventoryDocumentRepository.insertInventoryDocument(inventoryDocument)
        }
    }

    fun addInventoryItems(inventoryItems: List<InventoryItem>) {
        viewModelScope.launch {
            inventoryItems.forEach { inventoryItem ->
                inventoryDocumentRepository.insertInventoryItem(inventoryItem)
            }
        }
    }

    fun updateInventoryItem(inventoryItem: InventoryItem) {
        viewModelScope.launch {
            inventoryDocumentRepository.updateInventoryItem(inventoryItem)
        }
    }

    fun deleteInventoryDocument(inventoryDocument: InventoryDocument) {
        viewModelScope.launch {
            inventoryDocumentRepository.deleteInventoryDocument(inventoryDocument)
        }
    }

    suspend fun generateDocumentNumber(): String {
        val maxId = inventoryDocumentRepository.getMaxDocumentId() ?: 0
        return "ИН-${maxId + 1}-${SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())}"
    }

    suspend fun getFixedAssets(): List<FixedAsset> {
        return inventoryDocumentRepository.getFixedAssets()
    }

    suspend fun getMaxDocumentId(): Int? {
        return inventoryDocumentRepository.getMaxDocumentId()
    }

    suspend fun getInventoryDocumentById(id: Int): InventoryDocument? {
        return withContext(Dispatchers.IO) {
            inventoryDocumentDao.getInventoryDocumentById(id)
        }
    }

    fun getInventoryItemsByDocumentId(documentId: Int): Flow<List<InventoryItem>> {
        return inventoryItemDao.getInventoryItemsByDocumentId(documentId)
    }


    suspend fun getInventoryDocumentWithAllAssets(documentId: Int): Pair<InventoryDocument?, List<Pair<FixedAsset, Boolean>>> {
        return withContext(Dispatchers.IO) {
            // Получаем документ
            val document = inventoryDocumentDao.getInventoryDocumentById(documentId)

            // Получаем все активы
            val allAssets = fixedAssetRepository.getAllFixedAssetsList()

            // Получаем элементы инвентаризации для этого документа
            val inventoryItems = inventoryItemDao.getInventoryItemsByDocumentId(documentId).first()

            // Создаём список пар (актив, присутствует ли он)
            val assetsWithStatus = allAssets.map { asset ->
                val isPresent = inventoryItems.any { it.fixedAssetId == asset.id }
                asset to isPresent
            }

            document to assetsWithStatus
        }
    }


}