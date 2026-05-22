package com.example.cursova.Screen

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.cursova.R
import com.example.cursova.RepairReturnDocument.RepairReturnDocument
import com.example.cursova.viewModel.FixedAssetViewModel
import com.example.cursova.viewModel.RepairDocumentViewModel
import com.example.cursova.viewModel.RepairReturnDocumentViewModel
import com.example.cursova.viewModel.RepairViewModel
import com.example.cursova.viewModel.ServiceCenterViewModel
import kotlinx.coroutines.launch

@SuppressLint("RememberReturnType")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRepairReturnDocument(
    navController: NavController,
    repairDocumentId: Int,
    repairReturnDocumentViewModel: RepairReturnDocumentViewModel = hiltViewModel(),
    repairDocumentViewModel: RepairDocumentViewModel = hiltViewModel(),
    fixedAssetViewModel: FixedAssetViewModel = hiltViewModel(),
    serviceCenterViewModel: ServiceCenterViewModel = hiltViewModel(),
    repairViewModel: RepairViewModel = hiltViewModel()
) {
    var condition by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val fixedAssets by fixedAssetViewModel.fixedAssets.collectAsStateWithLifecycle()
    val serviceCenters by serviceCenterViewModel.serviceCenters.collectAsStateWithLifecycle()
    val repairTypes by repairViewModel.repair.collectAsStateWithLifecycle()

    val repairDocuments by repairDocumentViewModel.repairDocuments.collectAsStateWithLifecycle()
    val repairDocument = remember(repairDocumentId, repairDocuments) {
        repairDocuments.find { it.id == repairDocumentId }
    }
    val fixedAsset = remember(repairDocument, fixedAssets) {
        if (repairDocument != null) fixedAssets.find { it.id == repairDocument.fixedAssetId } else null
    }
    val serviceCenter = remember(repairDocument, serviceCenters) {
        if (repairDocument != null) serviceCenters.find { it.id == repairDocument.serviceCenterId } else null
    }
    val repairType = remember(repairDocument, repairTypes) {
        if (repairDocument != null) repairTypes.find { it.id == repairDocument.repairTypeId } else null
    }

    val coroutineScope = rememberCoroutineScope()
    val gradient2 = Brush.linearGradient(
        colors = listOf(Color(0xFFB64EC5), Color(0xFFA21AB9))
    )

    LaunchedEffect(repairDocumentId) {
        repairDocumentViewModel.getRepairDocumentById(repairDocumentId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.фонпервогоэкрана))
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    colorResource(id = R.color.фонпервогоэкрана),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(colorResource(id = R.color.фонпервогоэкрана))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.usercheck),
                            contentDescription = "Возврат с ремонта",
                            modifier = Modifier
                                .size(48.dp)
                                .background(gradient2, shape = RoundedCornerShape(7.dp))
                                .padding(7.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Добавление документа возврата с ремонта",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Создание нового документа возврата с ремонта",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.7f)
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp)


                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Информация о документе ремонта
                        Text(
                            text = "Документ ремонта №${repairDocument?.documentNumber ?: ""}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Основное средство: ${fixedAsset?.name ?: ""} (${fixedAsset?.inventoryNumber ?: ""})",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Сервисный центр: ${serviceCenter?.name ?: ""}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Тип ремонта: ${repairType?.name ?: ""}",
                            style = MaterialTheme.typography.bodyMedium
                        )




                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Стоимость ремонта: ${repairDocument?.repairCost ?: ""} руб.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Срок ремонта: ${repairDocument?.repairDuration ?: ""} дней",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Поле для состояния оборудования
                        Text(
                            text = "Состояние оборудования",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedTextField(
                            value = condition,
                            onValueChange = { condition = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            label = { Text("Опишите состояние оборудования") }
                        )

                        if (errorMessage.isNotEmpty()) {
                            Text(
                                text = errorMessage,
                                color = Color.Red,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }

            }





        }

        Spacer(modifier = Modifier.weight(1f))

        val gradient5 = Brush.linearGradient(
            colors = listOf(Color(0xD500FF07), Color(0xDF009306))
        )
        val gradient6 = Brush.linearGradient(
            colors = listOf(Color(0xFFFA5555), Color(0xFFFF0000))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                ),
                onClick = {
                    if (condition.isEmpty()) {
                        errorMessage = "Укажите состояние оборудования"
                    } else {
                        coroutineScope.launch {
                            try {
                                val documentNumber = repairReturnDocumentViewModel.generateDocumentNumber()
                                val creationDate = System.currentTimeMillis()

                                val repairReturnDocument = RepairReturnDocument(
                                    documentNumber = documentNumber,
                                    creationDate = creationDate,
                                    repairDocumentId = repairDocumentId,
                                    condition = condition
                                )

                                repairReturnDocumentViewModel.addRepairReturnDocument(repairReturnDocument)
                                navController.popBackStack()
                            } catch (e: Exception) {
                                errorMessage = "Ошибка при создании документа: ${e.message}"
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(gradient5, shape = RoundedCornerShape(50.dp))
            ) {
                Text("Создать")
            }
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                ),
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .background(gradient6, shape = RoundedCornerShape(50.dp))
            ) {
                Text("Отмена")
            }
        }
    }
}


