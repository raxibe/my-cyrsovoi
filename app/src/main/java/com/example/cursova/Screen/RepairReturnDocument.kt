package com.example.cursova.Screen

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.cursova.R
import com.example.cursova.RepairDocoment.RepairDocument
import com.example.cursova.RepairReturnDocument.RepairReturnDocument
import com.example.cursova.viewModel.FixedAssetViewModel
import com.example.cursova.viewModel.RepairDocumentViewModel
import com.example.cursova.viewModel.RepairReturnDocumentViewModel
import com.example.cursova.viewModel.RepairViewModel
import com.example.cursova.viewModel.ServiceCenterViewModel
import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepairReturnDocument(
    navController: NavController,
    repairReturnDocumentViewModel: RepairReturnDocumentViewModel = hiltViewModel(),
    repairDocumentViewModel: RepairDocumentViewModel = hiltViewModel(),
    fixedAssetViewModel: FixedAssetViewModel = hiltViewModel(),
    serviceCenterViewModel: ServiceCenterViewModel = hiltViewModel(),
    repairViewModel: RepairViewModel = hiltViewModel(),
            context: Context = LocalContext.current
) {
    val repairReturnDocuments by repairReturnDocumentViewModel.repairReturnDocuments.collectAsStateWithLifecycle()
    val repairDocuments by repairDocumentViewModel.repairDocuments.collectAsStateWithLifecycle()
    val fixedAssets by fixedAssetViewModel.fixedAssets.collectAsStateWithLifecycle()
    val serviceCenters by serviceCenterViewModel.serviceCenters.collectAsStateWithLifecycle()
    val repairTypes by repairViewModel.repair.collectAsStateWithLifecycle()

    // Сортируем документы возврата с ремонта по дате создания в обратном порядке
    val sortedRepairReturnDocuments = remember(repairReturnDocuments) {
        repairReturnDocuments.sortedByDescending { it.creationDate }
    }


    fun exportRepairReturnDocumentsToExcel(): File {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Документы возврата с ремонта")

        // Создаём стили для заголовков и данных
        val headerStyle = workbook.createCellStyle().apply {
           // fillForegroundColor = IndexedColors.LIGHT_BLUE.getIndex()
            fillPattern = FillPatternType.SOLID_FOREGROUND
            setBorderBottom(BorderStyle.THIN)
            setBorderLeft(BorderStyle.THIN)
            setBorderRight(BorderStyle.THIN)
            setBorderTop(BorderStyle.THIN)
        }

        val dataStyle = workbook.createCellStyle().apply {
            setBorderBottom(BorderStyle.THIN)
            setBorderLeft(BorderStyle.THIN)
            setBorderRight(BorderStyle.THIN)
            setBorderTop(BorderStyle.THIN)
        }

        // Заголовки столбцов
        val headers = listOf(
            "Номер документа",
            "Дата создания",
            "Основное средство",
            "Инвентарный номер",
            "Сервисный центр",
            "Тип ремонта",
            "Стоимость ремонта (руб)",
            "Срок ремонта (дней)",
            "Состояние оборудования",
            "Статус"
        )

        // Первая строка — заголовки
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }

        // Заполняем данными
        sortedRepairReturnDocuments.forEachIndexed { rowIndex, document ->
            val row = sheet.createRow(rowIndex + 1) // +1 для смещения после заголовков

            // Находим связанные данные
            val repairDocument = repairDocuments.find { it.id == document.repairDocumentId }
            val fixedAsset = fixedAssets.find { it.id == repairDocument?.fixedAssetId }
            val serviceCenter = serviceCenters.find { it.id == repairDocument?.serviceCenterId }
            val repairType = repairTypes.find { it.id == repairDocument?.repairTypeId }

            // Заполняем ячейки
            row.createCell(0).apply {
                setCellValue(document.documentNumber)
                cellStyle = dataStyle
            }
            row.createCell(1).apply {
                val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                setCellValue(dateFormat.format(Date(document.creationDate)))
                cellStyle = dataStyle
            }
            row.createCell(2).apply {
                setCellValue(fixedAsset?.name ?: "Неизвестно")
                cellStyle = dataStyle
            }
            row.createCell(3).apply {
                setCellValue(fixedAsset?.inventoryNumber ?: "Неизвестен")
                cellStyle = dataStyle
            }
            row.createCell(4).apply {
                setCellValue(serviceCenter?.name ?: "Неизвестен")
                cellStyle = dataStyle
            }
            row.createCell(5).apply {
                setCellValue(repairType?.name ?: "Неизвестен")
                cellStyle = dataStyle
            }
            row.createCell(6).apply {
                setCellValue(repairDocument?.repairCost ?: 0.0)
                cellStyle = dataStyle
            }
            row.createCell(7).apply {
                setCellValue((repairDocument?.repairDuration ?: 0).toDouble())
                cellStyle = dataStyle
            }
            row.createCell(8).apply {
                setCellValue(document.condition)
                cellStyle = dataStyle
            }
            row.createCell(9).apply {
                setCellValue(document.status)
                cellStyle = dataStyle
            }
        }

        // Ручная установка ширины столбцов (в единицах 1/256 ширины символа)
        sheet.setColumnWidth(0, 20 * 256) // Номер документа
        sheet.setColumnWidth(1, 30 * 256) // Дата создания
        sheet.setColumnWidth(2, 40 * 256) // Основное средство
        sheet.setColumnWidth(3, 25 * 256) // Инвентарный номер
        sheet.setColumnWidth(4, 35 * 256) // Сервисный центр
        sheet.setColumnWidth(5, 30 * 256) // Тип ремонта
        sheet.setColumnWidth(6, 20 * 256) // Стоимость ремонта
        sheet.setColumnWidth(7, 25 * 256) // Срок ремонта
        sheet.setColumnWidth(8, 40 * 256) // Состояние оборудования
        sheet.setColumnWidth(9, 20 * 256) // Статус

        // Сохраняем файл
        val excelFile = File(
            context.getExternalFilesDir(null),
            "repair_return_documents_${System.currentTimeMillis()}.xlsx"
        )
        try {
            FileOutputStream(excelFile).use { outputStream ->
                workbook.write(outputStream)
            }
            workbook.close()
            return excelFile
        } catch (e: Exception) {
            Log.e("ExcelExport", "Ошибка при сохранении файла", e)
            throw e // Передаём ошибку дальше для обработки UI
        }
    }

    // Функция для отправки файла
    fun shareExcelFile(file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Отправить файл"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Документы возврата с ремонта") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val excelFile = exportRepairReturnDocumentsToExcel()
                        shareExcelFile(excelFile)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export to Excel")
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
            if (sortedRepairReturnDocuments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет документов возврата с ремонта")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sortedRepairReturnDocuments) { document ->
                        val repairDocument = repairDocuments.find { it.id == document.repairDocumentId }
                        val fixedAsset = fixedAssets.find { it.id == repairDocument?.fixedAssetId }
                        val serviceCenter = serviceCenters.find { it.id == repairDocument?.serviceCenterId }
                        val repairType = repairTypes.find { it.id == repairDocument?.repairTypeId }

                        RepairReturnDocumentCard(
                            repairReturnDocument = document,
                            repairDocument = repairDocument,
                            fixedAssetName = fixedAsset?.name ?: "",
                            inventoryNumber = fixedAsset?.inventoryNumber ?: "",
                            serviceCenterName = serviceCenter?.name ?: "",
                            repairTypeName = repairType?.name ?: "",
                            onDeleteClick = { repairReturnDocumentViewModel.deleteRepairReturnDocument(document) }
                        )
                    }
                }
            }
        }
    }
}




@Composable
fun RepairReturnDocumentCard(

    repairReturnDocument: RepairReturnDocument,
    repairDocument: RepairDocument?,
    fixedAssetName: String,
    inventoryNumber: String,
    serviceCenterName: String,
    repairTypeName: String,
    onDeleteClick: () -> Unit
) {
    val formattedDate = remember(repairReturnDocument.creationDate) {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(repairReturnDocument.creationDate))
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
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Text(
                        text = "Документ возврата №${repairReturnDocument.documentNumber}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Дата: $formattedDate",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Основное средство: $fixedAssetName ($inventoryNumber)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Сервисный центр: $serviceCenterName",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Тип ремонта: $repairTypeName",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Стоимость ремонта: ${repairDocument?.repairCost ?: ""} руб.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Срок ремонта: ${repairDocument?.repairDuration ?: ""} дней",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Состояние оборудования: ${repairReturnDocument.condition}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

            }
        }
    }
}

