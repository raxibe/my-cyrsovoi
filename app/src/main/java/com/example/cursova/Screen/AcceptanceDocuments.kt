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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.cursova.AcceptanceDocument.AcceptanceDocument
import com.example.cursova.R
import com.example.cursova.viewModel.AcceptanceDocumentViewModel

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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcceptanceDocuments(
    navController: NavController,
    viewModel: AcceptanceDocumentViewModel = hiltViewModel(),
            context: Context = LocalContext.current
) {
    val acceptanceDocuments by viewModel.acceptanceDocuments.collectAsStateWithLifecycle()


    // Сортируем документы по дате создания в обратном порядке
    val sortedAcceptanceDocuments = remember(acceptanceDocuments) {
        acceptanceDocuments.sortedByDescending { it.creationDate }
    }

    // Функция для экспорта документов в Excel
    fun exportAcceptanceDocumentsToExcel(): File {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Документы принятия к учёту")


        // Создаём стили для заголовков и данных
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

        // Заголовки столбцов
        val headers = listOf(
            "Номер документа",
            "Дата создания",
            "Передающее лицо",
            "Материально‑ответственное лицо",
            "Оборудование"
        )

        // Первая строка — заголовки
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }

        // Заполняем данными
        sortedAcceptanceDocuments.forEachIndexed { rowIndex, document ->
            val row = sheet.createRow(rowIndex + 1) // +1 для смещения после заголовков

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
                setCellValue(document.transferPerson)
                cellStyle = dataStyle
            }
            row.createCell(3).apply {
                setCellValue(document.responsibleId)
                cellStyle = dataStyle
            }
            row.createCell(4).apply {
                // Заменяем переносы строк для удобства отображения
                setCellValue(document.items.replace("\n", " | "))
                cellStyle = dataStyle
            }
        }

        // Ручная установка ширины столбцов (в единицах 1/256 ширины символа)
        sheet.setColumnWidth(0, 20 * 256) // Номер документа
        sheet.setColumnWidth(1, 20  * 256) // Дата создания
        sheet.setColumnWidth(2, 30 * 256) // Передающее лицо
        sheet.setColumnWidth(3, 35 * 256) // Материально‑ответственное лицо
        sheet.setColumnWidth(4, 20 * 256) // Оборудование

        // Сохраняем файл
        val excelFile = File(context.getExternalFilesDir(null), "acceptance_documents_${System.currentTimeMillis()}.xlsx")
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
                title = { Text("Документы принятия к учету") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val excelFile = exportAcceptanceDocumentsToExcel()
                        shareExcelFile(excelFile)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export to Excel")
                    }
                    IconButton(onClick = { navController.navigate("acceptance-document-add") }) {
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
            if (sortedAcceptanceDocuments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет документов принятия к учету")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sortedAcceptanceDocuments) { document ->
                        AcceptanceDocumentCard(
                            acceptanceDocument = document,
                            onDeleteClick = { viewModel.deleteAcceptanceDocument(document) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AcceptanceDocumentCard(
    acceptanceDocument: AcceptanceDocument,
    onDeleteClick: () -> Unit
) {
    val formattedDate = remember(acceptanceDocument.creationDate) {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(acceptanceDocument.creationDate))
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
                        text = "Документ №${acceptanceDocument.documentNumber}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Дата: $formattedDate",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Передающее лицо: ${acceptanceDocument.transferPerson}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Оборудование:${acceptanceDocument.items}",
                        style = MaterialTheme.typography.bodyMedium,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                }

            }
        }
    }
}