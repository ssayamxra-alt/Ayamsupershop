package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.model.AppLang
import com.example.data.model.CartLineItem
import com.example.data.model.InventoryItemEntity
import com.example.data.model.LowStockDraftEntry
import com.example.data.model.LowStockReportHelper
import com.example.data.model.PrintPageSize
import com.example.data.model.PrintSettings
import com.example.data.model.TransactionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfPrintShareHelper {

    fun resolveMediaSize(pageSize: PrintPageSize): PrintAttributes.MediaSize = when (pageSize) {
        PrintPageSize.PAPER_A4 -> PrintAttributes.MediaSize.ISO_A4
        PrintPageSize.PAPER_A5 -> PrintAttributes.MediaSize.ISO_A5
        PrintPageSize.PAPER_A6 -> PrintAttributes.MediaSize.ISO_A6
        PrintPageSize.PAPER_B5 -> PrintAttributes.MediaSize.ISO_B5
        PrintPageSize.PAPER_A3 -> PrintAttributes.MediaSize.ISO_A3
        PrintPageSize.PAPER_LETTER -> PrintAttributes.MediaSize.NA_LETTER
        PrintPageSize.PAPER_LEGAL -> PrintAttributes.MediaSize.NA_LEGAL
        else -> PrintAttributes.MediaSize(
            pageSize.name,
            pageSize.labelEn,
            pageSize.widthMils,
            pageSize.heightMils
        )
    }

    fun buildPrintAttributes(pageSize: PrintPageSize): PrintAttributes =
        PrintAttributes.Builder()
            .setMediaSize(resolveMediaSize(pageSize))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

    fun buildInvoiceShareText(tx: TransactionEntity, gstNumber: String, lang: AppLang): String {
        val items = tx.items
        val isGst = tx.isGstInvoice
        val storeGstin = tx.resolvedStoreGstin(gstNumber)
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(tx.createdAtMillis))
        return buildString {
            appendLine("*${S.businessName(lang)}*")
            appendLine("${S.businessAddress(lang)} | Mob: ${S.BUSINESS_MOBILE}")
            if (isGst) {
                appendLine("*${S.t(lang, "TAX INVOICE (With GSTN & GST)", "GST टैक्स इनवॉइस")}*")
                if (storeGstin.isNotBlank()) appendLine("Store GSTIN: $storeGstin")
            } else {
                appendLine("*${S.t(lang, "RETAIL BILL (Without GSTN & GST)", "खुदरा बिल (बिना GST)")}*")
            }
            appendLine("--------------------------------")
            appendLine("${S.t(lang, "Invoice No", "बिल क्र.")}: ${tx.invoiceNo}")
            appendLine("${S.t(lang, "Date", "दिनांक")}: $dateStr")
            appendLine("${S.t(lang, "Party", "पार्टी")}: ${tx.partyName} (${tx.partyId})")
            appendLine("${S.t(lang, "Mobile", "मोबाइल")}: ${tx.partyMobile}")
            if (isGst && tx.partyGstin.isNotBlank()) {
                appendLine("${S.t(lang, "Party GSTIN", "पार्टी GSTIN")}: ${tx.partyGstin}")
            }
            appendLine("--------------------------------")
            items.forEachIndexed { idx, item ->
                appendLine("${idx + 1}. ${item.itemName} (${item.quantity} ${item.unit.code}) x ₹${"%.2f".format(item.rate)} = ₹${"%.2f".format(item.lineTotal)}")
            }
            appendLine("--------------------------------")
            if (isGst) {
                val halfRate = tx.gstRatePercent / 2.0
                appendLine("${S.t(lang, "Taxable Subtotal", "कर-योग्य उप-योग")}: ₹${"%.2f".format(tx.subtotal)}")
                appendLine("CGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%): ₹${"%.2f".format(tx.cgstAmount)}")
                appendLine("SGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%): ₹${"%.2f".format(tx.sgstAmount)}")
                appendLine("${S.t(lang, "Total GST (${tx.gstRatePercent}%)", "कुल GST (${tx.gstRatePercent}%)")}: ₹${"%.2f".format(tx.gstAmount)}")
            }
            appendLine("*${S.t(lang, "Grand Total", "कुल राशि")}: ₹${"%.2f".format(tx.totalAmount)}*")
            appendLine("${S.t(lang, "Payment Mode", "भुगतान माध्यम")}: ${S.payment(lang, tx.paymentMode)}")
            appendLine("${S.t(lang, "Handled By", "बिलिंग कर्ता")}: ${tx.handledByName} (${tx.handledById})")
            appendLine(S.t(lang, "Thank you for visiting!", "पधारने के लिए धन्यवाद!"))
        }
    }

    fun generateInvoicePdfFile(
        context: Context,
        tx: TransactionEntity,
        gstNumber: String,
        lang: AppLang,
        settings: PrintSettings = PrintSettings()
    ): File {
        val doc = buildInvoicePdfDocument(tx, gstNumber, lang, settings)
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val file = File(dir, "${tx.invoiceNo}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    fun shareInvoicePdf(
        context: Context,
        tx: TransactionEntity,
        gstNumber: String,
        lang: AppLang,
        settings: PrintSettings = PrintSettings()
    ) {
        val file = generateInvoicePdfFile(context, tx, gstNumber, lang, settings)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Invoice ${tx.invoiceNo} - ${S.BUSINESS_NAME_EN}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(intent, S.t(lang, "Save / Share Invoice PDF", "बिल PDF सेव / शेयर करें"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun printBillReceipt(
        context: Context,
        tx: TransactionEntity,
        gstNumber: String,
        lang: AppLang,
        settings: PrintSettings = PrintSettings()
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val pageSize = settings.billPageSize
        val jobSuffix = settings.billPrinterName.takeIf { it.isNotBlank() }
            ?.replace(Regex("[^A-Za-z0-9_-]"), "_")
            ?.take(20)
        val jobName = if (jobSuffix != null) {
            "AYAM_BILL_${tx.invoiceNo}_$jobSuffix"
        } else {
            "AYAM_BILL_${tx.invoiceNo}"
        }
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("${tx.invoiceNo}_${pageSize.name}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = buildInvoicePdfDocument(tx, gstNumber, lang, settings)
                try {
                    FileOutputStream(destination.fileDescriptor).use { out -> doc.writeTo(out) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    doc.close()
                }
            }
        }
        printManager.print(jobName, adapter, buildPrintAttributes(pageSize))
    }

    fun printBarcodeLabels(
        context: Context,
        items: List<CartLineItem>,
        inventory: List<InventoryItemEntity>,
        settings: PrintSettings = PrintSettings()
    ) {
        if (items.isEmpty()) return
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val pageSize = settings.barcodePageSize
        val jobSuffix = settings.barcodePrinterName.takeIf { it.isNotBlank() }
            ?.replace(Regex("[^A-Za-z0-9_-]"), "_")
            ?.take(20)
        val jobName = if (jobSuffix != null) {
            "AYAM_BARCODE_${pageSize.name}_$jobSuffix"
        } else {
            "AYAM_BARCODE_${pageSize.name}"
        }
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("AYAM_BARCODE_LABELS_${pageSize.name}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = buildBarcodePdfDocument(items, inventory, pageSize)
                try {
                    FileOutputStream(destination.fileDescriptor).use { out -> doc.writeTo(out) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    doc.close()
                }
            }
        }
        printManager.print(jobName, adapter, buildPrintAttributes(pageSize))
    }

    fun buildBarcodePdfDocument(
        items: List<CartLineItem>,
        inventory: List<InventoryItemEntity>,
        pageSize: PrintPageSize
    ): PdfDocument {
        val doc = PdfDocument()
        val pageWidth = pageSize.widthPt
        val pageHeight = pageSize.heightPt
        val titlePaint = Paint().apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
        }
        val barPaint = Paint().apply { color = Color.BLACK }
        val borderPaint = Paint().apply {
            color = Color.DKGRAY
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }

        fun drawSingleLabel(
            canvas: Canvas,
            left: Float,
            top: Float,
            width: Float,
            height: Float,
            line: CartLineItem,
            barcode: String
        ) {
            val pad = (minOf(width, height) * 0.06f).coerceIn(3f, 10f)
            val headerSize = (height * 0.14f).coerceIn(5.5f, 11f)
            val itemSize = (height * 0.14f).coerceIn(5.5f, 11f)
            val codeSize = (height * 0.12f).coerceIn(5f, 9.5f)
            titlePaint.textSize = headerSize
            subPaint.textSize = itemSize

            canvas.drawRect(left, top, left + width, top + height, borderPaint)

            var cy = top + pad + headerSize
            val shopTitle = if (width < 150f) "AYAM SUPER SHOP" else "AYAM SUPER SHOP - MAHULI CHAUK"
            canvas.drawText(shopTitle, left + pad, cy, titlePaint)
            cy += itemSize + 2f

            val maxChars = ((width - 2f * pad) / (itemSize * 0.52f)).toInt().coerceIn(10, 34)
            val lineLabel = "${line.itemName.take(maxChars)} | ₹${"%.2f".format(line.rate)}/${line.unit.code}"
            canvas.drawText(lineLabel.take(maxChars + 10), left + pad, cy, titlePaint)

            val barsTop = (cy + 3f).coerceAtMost(top + height - pad - codeSize - 8f)
            val barsBottom = (top + height - pad - codeSize - 3f).coerceAtLeast(barsTop + 8f)
            val availBarWidth = (width - 2f * pad).coerceAtLeast(30f)
            val unitStep = (availBarWidth / (barcode.length.coerceAtLeast(1) * 4.5f)).coerceIn(0.8f, 2.2f)
            var bx = left + pad
            for (ch in barcode) {
                val barW = if (ch.digitToIntOrNull()?.rem(2) == 0) unitStep * 1.5f else unitStep
                if (bx + barW > left + width - pad) break
                canvas.drawRect(bx, barsTop, bx + barW, barsBottom, barPaint)
                bx += barW + unitStep * 1.15f
            }

            subPaint.textSize = codeSize
            canvas.drawText("$barcode (${line.itemId})", left + pad, top + height - pad, subPaint)
        }

        if (pageSize.isSingleLabelPerPage) {
            items.forEachIndexed { idx, line ->
                val inv = inventory.find { it.itemId == line.itemId }
                val barcode = inv?.barcode?.ifBlank { "890000${idx + 100}" } ?: "890000${idx + 100}"
                val page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, idx + 1).create())
                drawSingleLabel(
                    canvas = page.canvas,
                    left = 2f,
                    top = 2f,
                    width = (pageWidth - 4).toFloat(),
                    height = (pageHeight - 4).toFloat(),
                    line = line,
                    barcode = barcode
                )
                doc.finishPage(page)
            }
        } else {
            val margin = if (pageWidth <= 240) 8f else 18f
            val gap = if (pageWidth <= 240) 8f else 12f
            val usableWidth = (pageWidth - 2f * margin).coerceAtLeast(80f)
            val cols = if (pageWidth <= 240) 1 else (usableWidth / 170f).toInt().coerceIn(1, 4)
            val labelW = ((usableWidth - gap * (cols - 1)) / cols).coerceAtLeast(80f)
            val labelH = if (pageWidth <= 240) 76f else 96f

            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas
            var col = 0
            var x = margin
            var y = margin

            items.forEachIndexed { idx, line ->
                if (y + labelH > pageHeight - margin) {
                    doc.finishPage(page)
                    pageNum += 1
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    col = 0
                    x = margin
                    y = margin
                }
                val inv = inventory.find { it.itemId == line.itemId }
                val barcode = inv?.barcode?.ifBlank { "890000${idx + 100}" } ?: "890000${idx + 100}"
                drawSingleLabel(canvas, x, y, labelW, labelH, line, barcode)
                col += 1
                if (col >= cols) {
                    col = 0
                    x = margin
                    y += labelH + gap
                } else {
                    x += labelW + gap
                }
            }
            doc.finishPage(page)
        }
        return doc
    }

    fun buildInvoicePdfDocument(
        tx: TransactionEntity,
        gstNumber: String,
        lang: AppLang,
        settings: PrintSettings = PrintSettings()
    ): PdfDocument {
        val pageSize = settings.billPageSize
        val pageWidth = pageSize.widthPt
        val pageHeight = pageSize.heightPt
        return if (pageWidth <= 250) {
            buildCompactThermalInvoicePdf(tx, gstNumber, lang, settings, pageWidth, pageHeight)
        } else {
            buildSheetInvoicePdf(tx, gstNumber, lang, settings, pageWidth, pageHeight)
        }
    }

    private fun buildCompactThermalInvoicePdf(
        tx: TransactionEntity,
        gstNumber: String,
        lang: AppLang,
        settings: PrintSettings,
        pageWidth: Int,
        pageHeight: Int
    ): PdfDocument {
        val doc = PdfDocument()
        val margin = 8f
        val usableW = (pageWidth - 2f * margin).coerceAtLeast(80f)
        val scale = (usableW / 180f).coerceIn(0.68f, 1.1f)

        val boldPaint = Paint().apply {
            color = Color.BLACK
            textSize = 9.5f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subBold = Paint().apply {
            color = Color.BLACK
            textSize = 8f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 7.5f * scale
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.DKGRAY
            strokeWidth = 0.8f
        }

        val effectivePageH = if (pageSizeIsShort(pageHeight)) {
            maxOf(pageHeight, 220 + tx.items.size * 26)
        } else {
            pageHeight
        }
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, effectivePageH, pageNum).create())
        var canvas = page.canvas
        var y = margin + 12f
        val step = 11f * scale
        val maxChars = (usableW / (4.3f * scale)).toInt().coerceIn(18, 44)

        fun ensureSpace(needed: Float) {
            if (y + needed > effectivePageH - margin) {
                doc.finishPage(page)
                pageNum += 1
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, effectivePageH, pageNum).create())
                canvas = page.canvas
                y = margin + 12f
            }
        }

        val isGst = tx.isGstInvoice
        val storeGstin = tx.resolvedStoreGstin(gstNumber)
        val dateStr = SimpleDateFormat("dd MMM yy, hh:mm a", Locale.getDefault()).format(Date(tx.createdAtMillis))

        canvas.drawText(S.businessName(lang).take(maxChars), margin, y, boldPaint)
        y += step
        canvas.drawText("${S.businessAddress(lang)} | ${S.BUSINESS_MOBILE}".take(maxChars + 4), margin, y, textPaint)
        y += step
        canvas.drawText(
            if (isGst) S.t(lang, "TAX INVOICE (GST)", "GST टैक्स इनवॉइस") else S.t(lang, "RETAIL BILL", "खुदरा बिल"),
            margin,
            y,
            subBold
        )
        y += step
        if (isGst && storeGstin.isNotBlank()) {
            canvas.drawText("GSTIN: $storeGstin".take(maxChars), margin, y, textPaint)
            y += step
        }
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += step

        canvas.drawText("${tx.invoiceNo} | $dateStr".take(maxChars + 4), margin, y, subBold)
        y += step
        canvas.drawText("${S.t(lang, "Party", "पार्टी")}: ${tx.partyName} (${tx.partyMobile})".take(maxChars + 4), margin, y, textPaint)
        y += step
        canvas.drawText("${S.t(lang, "Pay", "भुगतान")}: ${S.payment(lang, tx.paymentMode)}".take(maxChars), margin, y, textPaint)
        y += step * 0.8f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += step

        tx.items.forEachIndexed { idx, item ->
            ensureSpace(step * 2.4f)
            canvas.drawText("${idx + 1}. ${item.itemName}".take(maxChars), margin, y, subBold)
            y += step * 0.9f
            val amtLine = "${"%.2f".format(item.quantity)} ${item.unit.code} x ₹${"%.2f".format(item.rate)} = ₹${"%.2f".format(item.lineTotal)}"
            canvas.drawText(amtLine.take(maxChars + 4), margin + 6f, y, textPaint)
            y += step
        }

        ensureSpace(step * 6f)
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += step
        if (isGst) {
            val halfRate = tx.gstRatePercent / 2.0
            canvas.drawText("${S.t(lang, "Subtotal", "उप-योग")}: ₹${"%.2f".format(tx.subtotal)}", margin, y, textPaint)
            y += step
            canvas.drawText("CGST ${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%: ₹${"%.2f".format(tx.cgstAmount)}", margin, y, textPaint)
            y += step
            canvas.drawText("SGST ${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%: ₹${"%.2f".format(tx.sgstAmount)}", margin, y, textPaint)
            y += step
        }
        canvas.drawText("${S.t(lang, "TOTAL", "कुल राशि")}: ₹${"%.2f".format(tx.totalAmount)}", margin, y, boldPaint)
        y += step * 1.2f
        canvas.drawText("${S.t(lang, "By", "कर्ता")}: ${tx.handledByName}".take(maxChars), margin, y, textPaint)
        if (settings.billPrinterName.isNotBlank()) {
            y += step
            canvas.drawText("${S.t(lang, "Printer", "प्रिंटर")}: ${settings.billPrinterName}".take(maxChars), margin, y, textPaint)
        }
        doc.finishPage(page)
        return doc
    }

    private fun pageSizeIsShort(pageHeight: Int): Boolean = pageHeight < 300

    private fun buildSheetInvoicePdf(
        tx: TransactionEntity,
        gstNumber: String,
        lang: AppLang,
        settings: PrintSettings,
        pageWidth: Int,
        pageHeight: Int
    ): PdfDocument {
        val doc = PdfDocument()
        val scale = (pageWidth / 595f).coerceIn(0.62f, 1.35f)
        val margin = (36f * scale).coerceIn(18f, 44f)
        val rightEdge = pageWidth - margin
        val usableW = rightEdge - margin

        val boldPaint = Paint().apply {
            color = Color.rgb(11, 93, 71)
            textSize = 15.5f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10.5f * scale
            isAntiAlias = true
        }
        val subBold = Paint().apply {
            color = Color.BLACK
            textSize = 11.5f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val colNo = margin
        val colItem = margin + usableW * 0.055f
        val colQty = margin + usableW * 0.49f
        val colRate = margin + usableW * 0.69f
        val colTotal = margin + usableW * 0.85f
        val summaryX = margin + usableW * 0.56f
        val rowStep = 17f * scale

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = margin + 10f

        fun drawItemsHeader() {
            canvas.drawText("#", colNo, y, subBold)
            canvas.drawText(S.t(lang, "Item", "वस्तु"), colItem, y, subBold)
            canvas.drawText(S.t(lang, "Qty / Unit", "मात्रा / इकाई"), colQty, y, subBold)
            canvas.drawText(S.t(lang, "Rate", "दर"), colRate, y, subBold)
            canvas.drawText(S.t(lang, "Total", "राशि"), colTotal, y, subBold)
            y += 8f * scale
            canvas.drawLine(margin, y, rightEdge, y, linePaint)
            y += rowStep
        }

        fun ensureSpace(needed: Float, includeTableHeader: Boolean = false) {
            if (y + needed > pageHeight - margin) {
                doc.finishPage(page)
                pageNum += 1
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin + 10f
                if (includeTableHeader) {
                    drawItemsHeader()
                }
            }
        }

        val isGst = tx.isGstInvoice
        val storeGstin = tx.resolvedStoreGstin(gstNumber)

        canvas.drawText(S.businessName(lang), margin, y, boldPaint)
        y += rowStep
        canvas.drawText("${S.businessAddress(lang)} | Mob: ${S.BUSINESS_MOBILE}", margin, y, textPaint)
        y += rowStep * 0.9f
        if (isGst) {
            canvas.drawText(S.t(lang, "TAX INVOICE (With GSTN & GST Tax)", "GST टैक्स इनवॉइस"), margin, y, subBold)
            y += rowStep * 0.9f
            if (storeGstin.isNotBlank()) {
                canvas.drawText("Store GSTIN: $storeGstin", margin, y, textPaint)
                y += rowStep * 0.9f
            }
        } else {
            canvas.drawText(S.t(lang, "RETAIL BILL (Without GSTN & GST)", "खुदरा बिल (बिना GST)"), margin, y, subBold)
            y += rowStep * 0.9f
        }
        canvas.drawLine(margin, y, rightEdge, y, linePaint)
        y += rowStep * 1.1f

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(tx.createdAtMillis))
        canvas.drawText("${S.t(lang, "Invoice No", "बिल क्र.")}: ${tx.invoiceNo}", margin, y, subBold)
        canvas.drawText("${S.t(lang, "Type", "प्रकार")}: ${S.txType(lang, tx.type)}", summaryX, y, textPaint)
        y += rowStep * 0.9f
        canvas.drawText("${S.t(lang, "Date", "दिनांक")}: $dateStr", margin, y, textPaint)
        canvas.drawText("${S.t(lang, "Payment", "भुगतान")}: ${S.payment(lang, tx.paymentMode)}", summaryX, y, textPaint)
        y += rowStep
        canvas.drawText("${S.t(lang, "Party", "पार्टी")}: ${tx.partyName} (${tx.partyId}) | ${tx.partyMobile}", margin, y, textPaint)
        y += rowStep * 0.85f
        if (isGst && tx.partyGstin.isNotBlank()) {
            canvas.drawText("${S.t(lang, "Party GSTIN", "पार्टी GSTIN")}: ${tx.partyGstin}", margin, y, textPaint)
            y += rowStep * 0.85f
        }
        canvas.drawText("${S.t(lang, "Address", "पता")}: ${tx.partyAddress}".take(72), margin, y, textPaint)
        y += rowStep * 0.9f
        canvas.drawLine(margin, y, rightEdge, y, linePaint)
        y += rowStep
        drawItemsHeader()

        tx.items.forEachIndexed { idx, item ->
            ensureSpace(rowStep * 1.5f, includeTableHeader = true)
            canvas.drawText("${idx + 1}", colNo, y, textPaint)
            canvas.drawText(item.itemName.take(30), colItem, y, textPaint)
            canvas.drawText("${"%.2f".format(item.quantity)} ${item.unit.code}", colQty, y, textPaint)
            canvas.drawText("₹${"%.2f".format(item.rate)}", colRate, y, textPaint)
            canvas.drawText("₹${"%.2f".format(item.lineTotal)}", colTotal, y, textPaint)
            y += rowStep
        }

        ensureSpace(rowStep * 7f)
        y += 6f * scale
        canvas.drawLine(margin, y, rightEdge, y, linePaint)
        y += rowStep
        if (isGst) {
            val halfRate = tx.gstRatePercent / 2.0
            canvas.drawText("${S.t(lang, "Taxable Subtotal", "कर-योग्य उप-योग")}: ₹${"%.2f".format(tx.subtotal)}", summaryX, y, textPaint)
            y += rowStep * 0.9f
            canvas.drawText("CGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%): ₹${"%.2f".format(tx.cgstAmount)}", summaryX, y, textPaint)
            y += rowStep * 0.9f
            canvas.drawText("SGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%): ₹${"%.2f".format(tx.sgstAmount)}", summaryX, y, textPaint)
            y += rowStep * 0.9f
            canvas.drawText("${S.t(lang, "Total GST (${tx.gstRatePercent}%)", "कुल GST (${tx.gstRatePercent}%)")}: ₹${"%.2f".format(tx.gstAmount)}", summaryX, y, subBold)
            y += rowStep * 1.1f
        }
        canvas.drawText("${S.t(lang, "GRAND TOTAL", "कुल देय राशि")}: ₹${"%.2f".format(tx.totalAmount)}", summaryX, y, boldPaint)
        y += rowStep * 1.4f
        canvas.drawText("${S.t(lang, "Handled By", "बिलिंग कर्ता")}: ${tx.handledByName} (${tx.handledById})", margin, y, textPaint)
        if (settings.billPrinterName.isNotBlank()) {
            y += rowStep * 0.9f
            canvas.drawText("${S.t(lang, "Print Machine", "प्रिंट मशीन")}: ${settings.billPrinterName} (${settings.billPageSize.widthMm}×${settings.billPageSize.heightMm} mm)", margin, y, textPaint)
        }
        if (tx.notes.isNotBlank()) {
            y += rowStep * 0.9f
            canvas.drawText("${S.t(lang, "Notes", "विवरण")}: ${tx.notes.take(75)}", margin, y, textPaint)
        }
        doc.finishPage(page)
        return doc
    }

    fun openWhatsApp(context: Context, mobile: String, message: String) {
        val clean = mobile.filter { it.isDigit() }.let {
            if (it.length == 10) "91$it" else it
        }
        val url = "https://wa.me/$clean?text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, "Send Message").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openSms(context: Context, mobile: String, message: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$mobile")).apply {
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun dialPhone(context: Context, mobile: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$mobile")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun sendEmail(context: Context, email: String, subject: String, body: String = "") {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun buildLowStockPdfDocument(
        entries: List<LowStockDraftEntry>,
        lang: AppLang,
        settings: PrintSettings = PrintSettings()
    ): PdfDocument {
        val pageSize = settings.billPageSize
        val pageWidth = pageSize.widthPt.coerceAtLeast(220)
        val pageHeight = pageSize.heightPt.coerceAtLeast(360)
        val scale = (pageWidth / 595f).coerceIn(0.6f, 1.3f)
        val margin = (32f * scale).coerceIn(14f, 40f)
        val rightEdge = pageWidth - margin
        val usableW = rightEdge - margin

        val doc = PdfDocument()
        val boldHeader = Paint().apply {
            color = Color.rgb(11, 93, 71)
            textSize = 15.5f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 76, 129)
            textSize = 12f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subBold = Paint().apply {
            color = Color.BLACK
            textSize = 10.5f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f * scale
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val colId = margin
        val colName = margin + usableW * 0.13f
        val colQty = margin + usableW * 0.50f
        val colUnit = margin + usableW * 0.61f
        val colRate = margin + usableW * 0.73f
        val colTotal = margin + usableW * 0.87f
        val rowStep = 16f * scale

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = margin + 10f

        fun drawTableHeader() {
            canvas.drawText("ID", colId, y, subBold)
            canvas.drawText(S.t(lang, "Item Name", "आइटम नाम"), colName, y, subBold)
            canvas.drawText(S.t(lang, "Qty", "मात्रा"), colQty, y, subBold)
            canvas.drawText(S.t(lang, "Unit", "इकाई"), colUnit, y, subBold)
            canvas.drawText(S.t(lang, "Rate", "दर"), colRate, y, subBold)
            canvas.drawText(S.t(lang, "Total", "कुल"), colTotal, y, subBold)
            y += 8f * scale
            canvas.drawLine(margin, y, rightEdge, y, linePaint)
            y += rowStep
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageHeight - margin) {
                doc.finishPage(page)
                pageNum += 1
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin + 10f
                drawTableHeader()
            }
        }

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText(S.businessName(lang), margin, y, boldHeader)
        y += rowStep * 1.1f
        canvas.drawText(
            S.t(lang, "LOW STOCK REORDER LIST (Category-Wise)", "कम स्टॉक री-ऑर्डर सूची (श्रेणी अनुसार)"),
            margin,
            y,
            subBold
        )
        y += rowStep * 0.9f
        canvas.drawText("${S.t(lang, "Generated", "तिथि")}: $dateStr", margin, y, textPaint)
        y += rowStep * 0.85f
        canvas.drawLine(margin, y, rightEdge, y, linePaint)
        y += rowStep * 1.1f
        drawTableHeader()

        val grouped = LowStockReportHelper.groupByCategory(entries)
        grouped.forEach { (category, catEntries) ->
            ensureSpace(rowStep * 3.5f)
            canvas.drawText("${S.category(lang, category)} (${catEntries.size})", margin, y, sectionPaint)
            y += rowStep
            catEntries.forEach { entry ->
                ensureSpace(rowStep * 1.4f)
                val displayName = if (lang == AppLang.HI && entry.itemNameHi.isNotBlank()) entry.itemNameHi else entry.itemName
                canvas.drawText(entry.itemId.take(10), colId, y, textPaint)
                canvas.drawText(displayName.take(28), colName, y, textPaint)
                canvas.drawText("${"%.2f".format(entry.qty)}", colQty, y, textPaint)
                canvas.drawText(entry.selectedUnit.code, colUnit, y, textPaint)
                canvas.drawText("₹${"%.2f".format(entry.unitRate)}", colRate, y, textPaint)
                canvas.drawText("₹${"%.2f".format(entry.lineTotal)}", colTotal, y, textPaint)
                y += rowStep
            }
            ensureSpace(rowStep * 1.6f)
            canvas.drawText(
                "${S.t(lang, "Category Subtotal", "श्रेणी योग")}: ₹${"%.2f".format(LowStockReportHelper.categorySubtotal(catEntries))}",
                colUnit,
                y,
                subBold
            )
            y += rowStep * 1.1f
        }

        ensureSpace(rowStep * 2.5f)
        canvas.drawLine(margin, y, rightEdge, y, linePaint)
        y += rowStep * 1.2f
        canvas.drawText(
            "${S.t(lang, "GRAND TOTAL", "कुल अनुमानित राशि")}: ₹${"%.2f".format(LowStockReportHelper.grandTotal(entries))}",
            colQty,
            y,
            boldHeader
        )
        doc.finishPage(page)
        return doc
    }

    fun printLowStockReport(
        context: Context,
        entries: List<LowStockDraftEntry>,
        lang: AppLang,
        settings: PrintSettings = PrintSettings()
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val pageSize = settings.billPageSize
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("AYAM_LOW_STOCK_ALERT_${pageSize.name}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = buildLowStockPdfDocument(entries, lang, settings)
                try {
                    FileOutputStream(destination.fileDescriptor).use { out -> doc.writeTo(out) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    doc.close()
                }
            }
        }
        printManager.print("AYAM_LOW_STOCK_ALERT_${pageSize.name}", adapter, buildPrintAttributes(pageSize))
    }

    fun shareLowStockPdf(
        context: Context,
        entries: List<LowStockDraftEntry>,
        lang: AppLang,
        settings: PrintSettings = PrintSettings()
    ) {
        val doc = buildLowStockPdfDocument(entries, lang, settings)
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val file = File(dir, "AYAM_LOW_STOCK_ALERT.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Low Stock Alert List - ${S.BUSINESS_NAME_EN}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(intent, S.t(lang, "Save / Share Low Stock PDF", "कम स्टॉक PDF सेव / शेयर करें"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
