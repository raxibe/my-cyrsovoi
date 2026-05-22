package com.example.cursova.Screen

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.cursova.R
import com.example.cursova.purchase.PurchaseDocument
import com.example.cursova.viewModel.PurchaseDocumentViewModel
import com.opencsv.CSVWriter
import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.util.RegionUtil.setBorderBottom
import org.apache.poi.ss.util.RegionUtil.setBorderLeft
import org.apache.poi.ss.util.RegionUtil.setBorderRight
import org.apache.poi.ss.util.RegionUtil.setBorderTop
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseDocuments(
    navController: NavController,
    viewModel: PurchaseDocumentViewModel = hiltViewModel(),
    context: Context = LocalContext.current
) {
    val purchaseDocuments by viewModel.purchaseDocuments.collectAsStateWithLifecycle()

    // Сортируем документы по дате создания в обратном порядке
    val sortedPurchaseDocuments = remember(purchaseDocuments) {
        purchaseDocuments.sortedByDescending { it.creationDate }
    }



    // Функция для экспорта документов в CSV
    // Функция для экспорта документов в Excel
    fun exportPurchaseDocumentsToExcel(): File {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Документы закупки")

        // Стили (оставляем как было)
        val headerStyle = workbook.createCellStyle().apply {
            //fillForegroundColor = IndexedColors.LIGHT_BLUE.getIndex()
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

        // Заголовки
        val headers = listOf(
            "Номер документа",
            "Дата создания",
            "Поставщик",
            "Товары",
            "Сумма к оплате"
        )

        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }

        // Данные
        sortedPurchaseDocuments.forEachIndexed { rowIndex, document ->
            val row = sheet.createRow(rowIndex + 1)

            val documentSum = document.items.lines().sumOf { line ->
                val parts = line.split(", ")
                val quantity = parts.find { it.startsWith("Количество:") }?.split(": ")?.get(1)?.toIntOrNull() ?: 0
                val price = parts.find { it.startsWith("Цена:") }?.split(": ")?.get(1)?.toDoubleOrNull() ?: 0.0
                quantity * price
            }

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
                setCellValue(document.supplierName)
                cellStyle = dataStyle
            }
            row.createCell(3).apply {
                setCellValue(document.items.replace("\n", " | "))
                cellStyle = dataStyle
            }
            row.createCell(4).apply {
                setCellValue(documentSum)
                cellStyle = dataStyle
            }
        }

        // Вместо autoSizeColumn — ручная установка ширины
        sheet.setColumnWidth(0, 20 * 256)
        sheet.setColumnWidth(1, 30 * 256)
        sheet.setColumnWidth(2, 40 * 256)
        sheet.setColumnWidth(3, 60 * 256)
        sheet.setColumnWidth(4, 20 * 256)

        // Сохраняем файл
        val excelFile = File(context.getExternalFilesDir(null), "purchase_documents_${System.currentTimeMillis()}.xlsx")
        FileOutputStream(excelFile).use { outputStream ->
            workbook.write(outputStream)
        }
        workbook.close()

        return excelFile
    }

    // Функция для отправки файла (остаётся без изменений)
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
                title = { Text("Документы закупки") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val excelFile = exportPurchaseDocumentsToExcel()
                        shareExcelFile(excelFile)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export to Excel")
                    }
                    IconButton(onClick = { navController.navigate(Screens.AddPurchaseDocuments.route) }) {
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
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(sortedPurchaseDocuments) { document ->
                        // Рассчитываем сумму для каждого документа
                        val documentSum = document.items.lines().sumOf { line ->
                            val parts = line.split(", ")
                            val quantity = parts.find { it.startsWith("Количество:") }?.split(": ")?.get(1)?.toIntOrNull() ?: 0
                            val price = parts.find { it.startsWith("Цена:") }?.split(": ")?.get(1)?.toDoubleOrNull() ?: 0.0
                            quantity * price
                        }
                        PurchaseDocumentCard(
                            purchaseDocument = document,
                            onDeleteClick = { viewModel.deletePurchaseDocument(document) },
                            totalSum = documentSum
                        )
                    }
                }

            }
        }
    }
}

@Composable
fun PurchaseDocumentCard(
    purchaseDocument: PurchaseDocument,
    onDeleteClick: () -> Unit,
    totalSum: Double // Добавляем параметр для суммы документа
) {
    val formattedDate = remember(purchaseDocument.creationDate) {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(purchaseDocument.creationDate))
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
                        text = "Документ закупки №${purchaseDocument.documentNumber}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Дата: $formattedDate",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Поставщик: ${purchaseDocument.supplierName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Товары:${purchaseDocument.items}",
                        style = MaterialTheme.typography.bodyMedium,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                    Text(
                        text = "Сумма к оплате: $totalSum руб.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Blue
                    )
                }

            }
        }
    }
}