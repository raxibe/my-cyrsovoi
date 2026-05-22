package com.example.cursova.Screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.cursova.FixedAsset.FixedAsset
import com.example.cursova.Inventory.InventoryDocument
import com.example.cursova.R

import com.example.cursova.viewModel.FixedAssetViewModel
import com.example.cursova.viewModel.InventoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryDocumentDetailsScreen(
    navController: NavController,
    documentId: Int,
    inventoryViewModel: InventoryViewModel = hiltViewModel(),
    fixedAssetViewModel: FixedAssetViewModel = hiltViewModel()
) {

    data class InventoryDocumentWithAssets(
        val document: InventoryDocument?,
        val assetsWithStatus: List<Pair<FixedAsset, Boolean>>
    )

    var documentWithAssets by remember {
        mutableStateOf(InventoryDocumentWithAssets(null, emptyList()))
    }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(documentId) {
        isLoading = true
        val (doc, assets) = inventoryViewModel.getInventoryDocumentWithAllAssets(documentId)
        documentWithAssets = InventoryDocumentWithAssets(doc, assets)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали документа") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(id = R.color.фонпервогоэкрана)
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.фонпервогоэкрана))
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val inventoryDocument = documentWithAssets.document
                val assetsWithStatus = documentWithAssets.assetsWithStatus

                // Фильтруем активы на присутствующие и отсутствующие
                val presentAssets = assetsWithStatus.filter { it.second }
                val absentAssets = assetsWithStatus.filter { !it.second }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Карточка с информацией о документе
                    if (inventoryDocument != null) {
                        val formattedDate = remember(inventoryDocument.creationDate) {
                            SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                                .format(Date(inventoryDocument.creationDate))
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(20.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Документ инвентаризации №${inventoryDocument.documentNumber}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Дата: $formattedDate",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Раздел «Присутствующее оборудование»
                    Text(
                        text = "Присутствующее оборудование (${presentAssets.size}):",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    if (presentAssets.isEmpty()) {
                        Text("Нет присутствующего оборудования")
                    } else {
                        LazyColumn(  // Исправлено: было AnyColumn
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(presentAssets) { (asset, _) ->
                                InventoryItemCard(
                                    fixedAssetName = asset.name,
                                    inventoryNumber = asset.inventoryNumber,
                                    isPresent = true
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Раздел «Отсутствующее оборудование»
                    Text(
                        text = "Отсутствующее оборудование (${absentAssets.size}):",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    if (absentAssets.isEmpty()) {
                        Text("Всё оборудование присутствует")
                    } else {
                        LazyColumn(  // Исправлено: было AnyColumn
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(absentAssets) { (asset, _) ->
                                InventoryItemCard(
                                    fixedAssetName = asset.name,
                                    inventoryNumber = asset.inventoryNumber,
                                    isPresent = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun InventoryItemCard(
    fixedAssetName: String,
    inventoryNumber: String,
    isPresent: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = fixedAssetName,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Инвентарный номер: $inventoryNumber",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(
                    imageVector = if (isPresent) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = if (isPresent) "Присутствует" else "Отсутствует",
                    tint = if (isPresent) Color.Green else Color.Gray
                )
            }
        }
    }
}
