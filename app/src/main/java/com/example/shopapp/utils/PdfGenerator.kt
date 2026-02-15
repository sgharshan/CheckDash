package com.example.shopapp.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.example.shopapp.data.ShiftReport
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import android.content.Intent
import androidx.core.content.FileProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfGenerator(private val context: Context) {

    private val titlePaint = Paint().apply {
        textSize = 20f
        isFakeBoldText = true
        color = Color.BLACK
        isAntiAlias = true
    }

    private val headerPaint = Paint().apply {
        textSize = 10f // Smaller for compact header
        isFakeBoldText = true
        color = Color.DKGRAY
        isAntiAlias = true
    }

    private val tableHeaderPaint = Paint().apply {
        textSize = 10f
        isFakeBoldText = true
        color = Color.BLACK
        isAntiAlias = true
    }

    private val textPaint = Paint().apply {
        textSize = 10f
        color = Color.BLACK
        isAntiAlias = true
    }

    private val highlightPaint = Paint().apply {
        color = Color.parseColor("#E0E0E0") // Light Gray for highlighting
        style = Paint.Style.FILL
    }

    private val linePaint = Paint().apply {
        color = Color.LTGRAY
        strokeWidth = 0.5f
    }
    
    private val pageWidth = 595
    private val pageHeight = 842
    private val margin = 30f // Reduced margin

    fun generatePdf(report: ShiftReport, shopName: String) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        var yPosition = margin

        // --- Header ---
        yPosition = drawHeader(canvas, shopName, yPosition)
        
        // --- Staff Section ---
        yPosition += 10f
        yPosition = drawSectionTitle(canvas, "Staff Information", yPosition)
        
        val staffHeaders = listOf("Name", "Start", "End", "Duration")
        // Filter out empty staff entries (no name AND no time)
        // And remove the "Staff ${it.id}" fallback
        val staffData = report.staff
            .filter { it.name.isNotEmpty() || it.shiftStart.isNotEmpty() }
            .map { 
                listOf(it.name, it.shiftStart, it.shiftEnd, it.duration())
            }
            
        if (staffData.isEmpty()) {
             canvas.drawText("No staff information recorded.", margin + 5f, yPosition + 12f, textPaint)
             yPosition += 30f
        } else {
            val staffColWidths = floatArrayOf(150f, 80f, 80f, 80f)
            yPosition = drawTable(canvas, staffHeaders, staffData, staffColWidths, yPosition, highlightLastCol = true)
        }

        // --- Temperatures Section ---
        yPosition += 15f
        yPosition = drawSectionTitle(canvas, "Temperature Log", yPosition)
        // Full headers as requested
        val tempHeaders = listOf("Time", "Freezer 1", "Freezer 2", "Chiller", "Fridge 1", "Fridge 2")
        // Increased widths to accommodate full words
        val tempColWidths = floatArrayOf(60f, 75f, 75f, 60f, 75f, 75f) 
        val tempData = listOf(
            listOf("Morning", report.temperatures.am.freezer1, report.temperatures.am.freezer2, report.temperatures.am.chiller, report.temperatures.am.fridge1, report.temperatures.am.fridge2),
            listOf("Noon", report.temperatures.noon.freezer1, report.temperatures.noon.freezer2, report.temperatures.noon.chiller, report.temperatures.noon.fridge1, report.temperatures.noon.fridge2),
            listOf("Evening", report.temperatures.evening.freezer1, report.temperatures.evening.freezer2, report.temperatures.evening.chiller, report.temperatures.evening.fridge1, report.temperatures.evening.fridge2)
        )
        yPosition = drawTable(canvas, tempHeaders, tempData, tempColWidths, yPosition)

        // --- Scratch Cards Section ---
        // Check for page break - though we want one page, if it overflows we must handle it.
        // 20 cards * ~18f per row = 360f. + headers/space. If y > 400 it might be tight.
        if (yPosition > 500) {
            pdfDocument.finishPage(page)
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            yPosition = margin
        } else {
             yPosition += 15f
        }

        yPosition = drawSectionTitle(canvas, "Scratch Card Sales", yPosition)
        val cardHeaders = listOf("No.", "Price", "Open", "Close", "Status", "Sold", "Value")
        val cardColWidths = floatArrayOf(30f, 40f, 50f, 50f, 80f, 40f, 50f)
        
        // Prepare data for ALL 20 cards
        var totalSalesValue = 0
        val cardData = report.scratchCards.map { card ->
             totalSalesValue += card.total
             val status = when {
                 card.isRestocked -> "Restocked"
                 card.isPackFinished -> "Empty"
                 else -> "-"
             }
             listOf(
                 "${card.index}",
                 "£${card.price}",
                 card.opening?.toString() ?: "-",
                 card.closing?.toString() ?: "-",
                 status,
                 "${card.sold}",
                 "£${card.total}"
             )
        }

        // Draw Table with all data
        yPosition = drawTable(canvas, cardHeaders, cardData, cardColWidths, yPosition)
        
        // Draw Grand Total Highlight
        val totalRowY = yPosition + 5f
        val rowHeight = 25f
        canvas.drawRect(margin, totalRowY, pageWidth - margin, totalRowY + rowHeight, highlightPaint) // Highlight background
        
        val totalLabelPaint = Paint(tableHeaderPaint).apply { textSize = 12f }
        canvas.drawText("TOTAL SALES REVENUE", margin + 10f, totalRowY + 18f, totalLabelPaint)
        
        // Align total value to right
        val totalValueText = "£$totalSalesValue"
        val totalValueWidth = totalLabelPaint.measureText(totalValueText)
        canvas.drawText(totalValueText, pageWidth - margin - totalValueWidth - 10f, totalRowY + 18f, totalLabelPaint)

        pdfDocument.finishPage(page)
        saveAndSharePdf(pdfDocument)
    }

    private fun drawHeader(canvas: Canvas, shopName: String, startY: Float): Float {
        var y = startY
        titlePaint.textAlign = Paint.Align.LEFT
        canvas.drawText(shopName, margin, y + 10f, titlePaint)
        
        val dateParams = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date())
        headerPaint.textSize = 10f
        headerPaint.color = Color.DKGRAY
        canvas.drawText(dateParams, margin, y + 30f, headerPaint)

        // Right aligned Title
        val reportTitle = "SHIFT REPORT"
        val titleWidth = titlePaint.measureText(reportTitle)
        canvas.drawText(reportTitle, pageWidth - margin - titleWidth, y + 10f, titlePaint)
        
        y += 40f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        return y
    }

    private fun drawSectionTitle(canvas: Canvas, title: String, startY: Float): Float {
        canvas.drawText(title, margin, startY + 10f, tableHeaderPaint.apply { textSize = 12f })
        return startY + 20f
    }

    private fun drawTable(
        canvas: Canvas, 
        headers: List<String>, 
        data: List<List<String>>, 
        colWidths: FloatArray, 
        startY: Float,
        highlightLastCol: Boolean = false
    ): Float {
        var y = startY
        
        // Draw Header
        val rowHeight = 18f
        // Header background
        canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, highlightPaint)
        
        var x = margin + 5f
        headers.forEachIndexed { index, text ->
             canvas.drawText(text, x, y + 12f, tableHeaderPaint.apply { textSize = 10f; color = Color.BLACK })
             x += colWidths.getOrElse(index) { 60f }
        }
        y += rowHeight

        // Data Rows
        val rowTextPaint = Paint(textPaint)
        data.forEachIndexed { i, row ->
            x = margin + 5f
            
            // Zebra striping (optional, subtle)
            // if (i % 2 == 1) { 
            //     canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, veryLightPaint) 
            // }

            row.forEachIndexed { index, text ->
                if (highlightLastCol && index == row.size - 1 && text.isNotEmpty() && text != "Invalid") {
                     // specific bolding for duration or key columns
                     rowTextPaint.isFakeBoldText = true
                } else {
                     rowTextPaint.isFakeBoldText = false
                }
                
                // Dim zeros or dashes
                if (text == "-" || text == "0") {
                    rowTextPaint.color = Color.GRAY
                } else {
                    rowTextPaint.color = Color.BLACK
                }

                canvas.drawText(text, x, y + 12f, rowTextPaint)
                x += colWidths.getOrElse(index) { 60f }
            }
            // Horizontal line
            y += rowHeight
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        }
        return y
    }

    private fun saveAndSharePdf(pdfDocument: PdfDocument) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
        val dateStr = dateFormat.format(Date(System.currentTimeMillis()))
        val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ShiftReport_$dateStr.pdf")

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(context, "PDF saved to Downloads", Toast.LENGTH_LONG).show()
            sharePdf(file)
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(context, "Error saving PDF: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun sharePdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Share Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error sharing PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
