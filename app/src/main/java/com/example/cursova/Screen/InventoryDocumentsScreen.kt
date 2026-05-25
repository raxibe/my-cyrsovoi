package com.example.cursova.Screen

import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.motion.widget.MotionScene.Transition.TransitionOnClick
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.cursova.Inventory.InventoryDocument
import com.example.cursova.R
import com.example.cursova.viewModel.InventoryViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryDocumentsScreen(
    navController: NavController,
    inventoryViewModel: InventoryViewModel = hiltViewModel(),
    context: Context = LocalContext.current
) {
    val inventoryDocuments by inventoryViewModel.inventoryDocuments.collectAsStateWithLifecycle()

    // Сортируем документы по дате создания в обратном порядке
    val sortedInventoryDocuments = remember(inventoryDocuments) {
        inventoryDocuments.sortedByDescending { it.creationDate }
    }


    fun exportInventoryDocumentsToExcel(): File {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Инвентаризация")

        // Создаём стили
        val headerStyle = workbook.createCellStyle().apply {
            // стили для заголовков
        }

        val dataStyle = workbook.createCellStyle().apply {
            // стили для данных
        }

        val dateFormat = workbook.createDataFormat()
        val dateCellStyle = workbook.createCellStyle().apply {
            dataFormat = dateFormat.getFormat("dd.MM.yyyy HH:mm")
        }

        // Заголовки таблицы
        val headers = listOf(
            "Номер документа",
            "Дата создания",
            "Статус",
            "Наименование актива",
            "Инвентарный номер",
            "Статус присутствия"
        )

        // Создаем первую строку с заголовками
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }

        var currentRow = 1 // текущая строка для записи

        sortedInventoryDocuments.forEach { document ->
            // Получаем подробности документа
            val (doc, assetsWithStatus) = runBlocking {
                inventoryViewModel.getInventoryDocumentWithAllAssets(document.id)
            }

            // Создаем первую строку для документа
            val docRow = sheet.createRow(currentRow)
            docRow.createCell(0).apply {
                setCellValue(document.documentNumber)
                cellStyle = dataStyle
            }
            val dateCell = docRow.createCell(1)
            dateCell.setCellValue(Date(document.creationDate))
            dateCell.cellStyle = dateCellStyle // применяем стиль с форматом даты
            docRow.createCell(2).apply {
                setCellValue(document.status)
                cellStyle = dataStyle
            }

            // Объединяем ячейки для документа
//            sheet.addMergedRegion(
//                CellRangeAddress(
//                    currentRow,
//                    currentRow + assetsWithStatus.size - 1,
//                    0,
//                    2
//                )
//            )

            currentRow++

            // Заполняем активы
            assetsWithStatus.forEach { (asset, isPresent) ->
                val assetRow = sheet.createRow(currentRow)

                assetRow.createCell(3).apply {
                    setCellValue(asset.name)
                    cellStyle = dataStyle
                }

                assetRow.createCell(4).apply {
                    setCellValue(asset.inventoryNumber)
                    cellStyle = dataStyle
                }

                assetRow.createCell(5).apply {
                    setCellValue(if (isPresent) "Присутствует" else "Отсутствует")
                    cellStyle = dataStyle
                }

                currentRow++
            }
        }

        // Настройка ширины столбцов
        sheet.setColumnWidth(0, 25 * 256) // Номер документа
        sheet.setColumnWidth(1, 30 * 256) // Дата создания
        sheet.setColumnWidth(2, 20 * 256) // Статус
        sheet.setColumnWidth(3, 40 * 256) // Наименование
        sheet.setColumnWidth(4, 25 * 256) // Инвентарный номер
        sheet.setColumnWidth(5, 20 * 256) // Статус присутствия

        // Сохранение файла
        val excelFile = File(
            context.getExternalFilesDir(null),
            "inventory_documents_${System.currentTimeMillis()}.xlsx"
        )

        try {
            FileOutputStream(excelFile).use { outputStream ->
                workbook.write(outputStream)
            }
            workbook.close()
            return excelFile
        } catch (e: Exception) {
            Log.e("ExcelExport", "Ошибка при сохранении файла", e)
            throw e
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

    // Функции экспорта и отправки (вставлены выше)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Документы инвентаризации") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val excelFile = exportInventoryDocumentsToExcel()
                        shareExcelFile(excelFile)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export to Excel")
                    }
                    IconButton(onClick = { navController.navigate(Screens.AddInventoryDocumentScreen.route) }) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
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
            if (sortedInventoryDocuments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет документов инвентаризации")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sortedInventoryDocuments) { document ->
                        val formattedDate = remember(document.creationDate) {
                            SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                                .format(Date(document.creationDate))
                        }
                        InventoryDocumentCard(
                            document = document,
                            formattedDate = formattedDate,
                            onClick = {
                                navController.navigate(
                                    Screens.InventoryDocumentDetails.createRoute(document.id)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryDocumentCard(
    document: InventoryDocument,
    formattedDate: String,
    onClick: () -> Unit


) {
    Card(
        onClick = onClick,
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
                        text = "Документ инвентаризации №${document.documentNumber}",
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
}



