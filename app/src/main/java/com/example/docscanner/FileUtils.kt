package com.example.docscanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun getSavedFiles(context: Context): List<File> {
    val storageDir = context.getExternalFilesDir(null) ?: return emptyList()
    return storageDir.listFiles()
        ?.filter { it.isFile && (it.extension.lowercase() == "jpg" || it.extension.lowercase() == "pdf") }
        ?.sortedByDescending { it.lastModified() }
        ?: emptyList()
}

fun createAppImageFile(context: Context, prefix: String = "Documento"): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val safePrefix = prefix.replace(" ", "_").ifEmpty { "Documento" }
    val imageFileName = "${safePrefix}_$timeStamp"
    val storageDir = context.getExternalFilesDir(null)
    return File.createTempFile(imageFileName, ".jpg", storageDir)
}

fun createAppPdfFile(context: Context, prefix: String = "Documento"): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val safePrefix = prefix.replace(" ", "_").ifEmpty { "Documento" }
    val pdfFileName = "${safePrefix}_$timeStamp.pdf"
    val storageDir = context.getExternalFilesDir(null)
    return File(storageDir, pdfFileName)
}

// Gera o PDF otimizado em escala padrão A4 para não travar o leitor nem o WhatsApp
fun generatePdfFromJpegs(context: Context, imageFiles: List<File>, pdfFile: File) {
    val pdfDocument = PdfDocument()

    // Tamanho padrão A4 em pontos (595 x 842 pt)
    val pageWidth = 595
    val pageHeight = 842

    try {
        for ((index, imageFile) in imageFiles.withIndex()) {
            val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath) ?: continue

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            // Calcula o ajuste proporcional da imagem dentro da página A4
            val scale = Math.min(
                pageWidth.toFloat() / bitmap.width.toFloat(),
                pageHeight.toFloat() / bitmap.height.toFloat()
            )
            val dx = (pageWidth - bitmap.width * scale) / 2f
            val dy = (pageHeight - bitmap.height * scale) / 2f

            val destRect = RectF(
                dx,
                dy,
                dx + bitmap.width * scale,
                dy + bitmap.height * scale
            )

            canvas.drawBitmap(bitmap, null, destRect, null)
            pdfDocument.finishPage(page)
            bitmap.recycle()
        }

        val outputStream = FileOutputStream(pdfFile)
        pdfDocument.writeTo(outputStream)
        outputStream.flush()
        outputStream.close()
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        pdfDocument.close()
    }
}