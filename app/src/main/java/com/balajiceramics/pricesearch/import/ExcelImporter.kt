package com.balajiceramics.pricesearch.import

import android.content.Context
import android.net.Uri
import android.util.Log
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import org.apache.poi.openxml4j.opc.OPCPackage
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable
import org.apache.poi.xssf.eventusermodel.XSSFReader
import org.apache.poi.xssf.model.StylesTable
import org.xml.sax.Attributes
import org.xml.sax.ContentHandler
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler
import java.io.File
import java.io.FileOutputStream
import javax.xml.parsers.SAXParserFactory

data class ImportResult(
    val products: List<ProductEntity>,
    val invalidRows: Int,
    val duplicateRows: Int,
    val totalRows: Int
)

class ExcelImporter(private val context: Context) {

    suspend fun importFromUri(uri: Uri, onBatchParsed: suspend (List<ProductEntity>) -> Unit): ImportResult {
        var invalidRows = 0
        var duplicateRows = 0
        var totalRows = 0
        val tempFile = File(context.cacheDir, "temp_import.xlsx")

        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            val pkg = OPCPackage.open(tempFile)
            val reader = XSSFReader(pkg)
            val sharedStrings = ReadOnlySharedStringsTable(pkg)
            val styles = reader.stylesTable
            val iter = reader.sheetsData as XSSFReader.SheetIterator
            
            if (iter.hasNext()) {
                val sheetInputStream = iter.next()
                val handler = SheetHandler(sharedStrings, styles) { batch ->
                    onBatchParsed(batch)
                }
                processSheet(sheetInputStream, handler)
                sheetInputStream.close()
                
                invalidRows = handler.invalidCount
                duplicateRows = handler.duplicateCount
                totalRows = handler.totalCount
            }
            pkg.close()
        } catch (e: Exception) {
            Log.e("ExcelImporter", "Import failed", e)
            throw e
        } finally {
            if (tempFile.exists()) {
                tempFile.delete()
            }
        }

        return ImportResult(emptyList(), invalidRows, duplicateRows, totalRows)
    }

    private fun processSheet(sheetInputStream: java.io.InputStream, handler: ContentHandler) {
        val parser = SAXParserFactory.newInstance().newSAXParser()
        val xmlReader = parser.xmlReader
        xmlReader.contentHandler = handler
        xmlReader.parse(InputSource(sheetInputStream))
    }

    private class SheetHandler(
        private val sharedStrings: ReadOnlySharedStringsTable,
        private val styles: StylesTable?,
        private val onBatchReady: suspend (List<ProductEntity>) -> Unit
    ) : DefaultHandler() {

        private var currentContents = StringBuilder()
        private var isCellValue = false
        private var cellType: String? = null
        private var cellRef: String? = null
        private val rowData = mutableMapOf<Int, String>()
        private val batch = mutableListOf<ProductEntity>()
        private var columnMap = mutableMapOf<String, Int>()
        private var isHeaderRow = true
        
        var invalidCount = 0
        var duplicateCount = 0
        var totalCount = 0
        private val seenItemCodes = mutableSetOf<String>()

        override fun startElement(uri: String?, localName: String?, qName: String?, attributes: Attributes?) {
            if (qName == "c") {
                cellRef = attributes?.getValue("r")
                cellType = attributes?.getValue("t")
                isCellValue = true
            } else if (qName == "row") {
                rowData.clear()
            }
            currentContents.setLength(0)
        }

        override fun endElement(uri: String?, localName: String?, qName: String?) {
            if (qName == "v") {
                val value = if (cellType == "s") {
                    val idx = currentContents.toString().toInt()
                    sharedStrings.getItemAt(idx).toString()
                } else {
                    currentContents.toString()
                }
                val colIndex = getColumnIndex(cellRef ?: "")
                rowData[colIndex] = value
                isCellValue = false
            } else if (qName == "row") {
                if (isHeaderRow) {
                    processHeader()
                    isHeaderRow = false
                } else {
                    processRow()
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (isCellValue) {
                currentContents.append(ch, start, length)
            }
        }

        private fun processHeader() {
            for ((idx, value) in rowData) {
                // Normalize header: lowercase, remove non-alphanumeric (removes spaces and * symbols)
                val header = value.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
                if (header.isNotBlank()) {
                    columnMap[header] = idx
                }
            }
            // Fallback for Type if missing
            if (!columnMap.containsKey("type") && !columnMap.containsKey("categorycode")) {
                if (rowData.containsKey(2)) {
                    columnMap["typefallback"] = 2
                }
            }
        }

        private fun processRow() {
            totalCount++
            val itemCode = getVal("itemcode", "code", "model", "article")
            val description = getVal("itemdescription", "description", "name", "product")
            
            if (itemCode == null || description == null || itemCode.isBlank()) {
                invalidCount++
                return
            }

            if (seenItemCodes.contains(itemCode)) {
                duplicateCount++
                return
            }
            seenItemCodes.add(itemCode)

            val type = getVal("type", "categorycode", "cat", "typefallback")
            val sdp = getPrice("sdp", "specialprice", "specialrate", "dealerprice")
            val nrp = getPrice("nrp", "netrate", "netprice", "nrpstar")
            val mrp = getPrice("mrp", "maxretailprice", "retailprice", "retailrate")

            batch.add(ProductEntity(
                itemCode = itemCode,
                description = description,
                type = type,
                sdp = sdp,
                nrp = nrp,
                mrp = mrp,
                lastUpdated = System.currentTimeMillis().toString()
            ))

            if (batch.size >= 1000) {
                kotlinx.coroutines.runBlocking {
                    onBatchReady(batch.toList())
                }
                batch.clear()
            }
        }

        override fun endDocument() {
            if (batch.isNotEmpty()) {
                kotlinx.coroutines.runBlocking {
                    onBatchReady(batch.toList())
                }
            }
        }

        private fun getVal(vararg keys: String): String? {
            for (key in keys) {
                columnMap[key]?.let { idx ->
                    return rowData[idx]
                }
            }
            return null
        }

        private fun getPrice(vararg keys: String): Long? {
            val s = getVal(*keys) ?: return null
            val clean = s.replace(",", "").replace("₹", "").trim()
            val d = clean.toDoubleOrNull() ?: 0.0
            return (d * 100).toLong()
        }

        private fun getColumnIndex(ref: String): Int {
            var res = 0
            for (c in ref) {
                if (c in 'A'..'Z') {
                    res = res * 26 + (c - 'A' + 1)
                } else if (c in '0'..'9') {
                    break
                }
            }
            return res - 1
        }
    }
}
