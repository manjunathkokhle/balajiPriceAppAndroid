package com.balajiceramics.pricesearch

import org.apache.poi.ss.usermodel.WorkbookFactory
import org.junit.Test
import java.io.File
import java.io.FileInputStream

class ExcelDiagnosticTest {
    @Test
    fun printHeaders() {
        val filePath = "C:\\Users\\User\\Desktop\\NRP list.xlsx"
        val file = File(filePath)
        if (!file.exists()) {
            println("File not found: $filePath")
            return
        }
        
        try {
            FileInputStream(file).use { inputStream ->
                val workbook = WorkbookFactory.create(inputStream)
                val sheet = workbook.getSheetAt(0)
                val headerRow = sheet.getRow(0)
                
                if (headerRow == null) {
                    println("First row is null")
                    return
                }
                
                println("--- HEADERS START ---")
                for (i in 0 until headerRow.lastCellNum.toInt()) {
                    val cell = headerRow.getCell(i)
                    println("Column $i: $cell")
                }
                println("--- HEADERS END ---")
                workbook.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
