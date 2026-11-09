package com.example.docscanner

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

enum class DocFormat { JPG, PDF }

@Composable
fun CameraCaptureScreen(
    format: DocFormat,
    fileNamePrefix: String = "Documento",
    onSaved: (File) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scanningResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            scanningResult?.let { docResult ->

                if (format == DocFormat.PDF) {
                    // 1. Tenta pegar o PDF gerado diretamente pelo scanner do Google
                    val pdfResult = docResult.pdf
                    if (pdfResult != null) {
                        val finalPdfFile = createAppPdfFile(context, fileNamePrefix)
                        copyUriToFile(context, pdfResult.uri, finalPdfFile)
                        onSaved(finalPdfFile)
                        return@rememberLauncherForActivityResult
                    }

                    // 2. Se não veio o PDF pronto, pega todas as páginas capturadas e gera o PDF
                    val pages = docResult.pages
                    if (!pages.isNullOrEmpty()) {
                        val imageFiles = pages.mapNotNull { page ->
                            val tempImg = createAppImageFile(context, fileNamePrefix)
                            copyUriToFile(context, page.imageUri, tempImg)
                            tempImg
                        }
                        val finalPdfFile = createAppPdfFile(context, fileNamePrefix)
                        generatePdfFromJpegs(context, imageFiles, finalPdfFile)
                        imageFiles.forEach { it.delete() }
                        onSaved(finalPdfFile)
                    } else {
                        onBack()
                    }
                } else {
                    // Para JPG, salva a primeira página recortada
                    val pages = docResult.pages
                    if (!pages.isNullOrEmpty()) {
                        val firstPageUri = pages[0].imageUri
                        val finalJpgFile = createAppImageFile(context, fileNamePrefix)
                        copyUriToFile(context, firstPageUri, finalJpgFile)
                        onSaved(finalJpgFile)
                    } else {
                        onBack()
                    }
                }
            } ?: onBack()
        } else {
            onBack()
        }
    }

    LaunchedEffect(Unit) {
        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(10)
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG,
                GmsDocumentScannerOptions.RESULT_FORMAT_PDF
            )
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()

        val client = GmsDocumentScanning.getClient(options)
        if (activity != null) {
            client.getStartScanIntent(activity)
                .addOnSuccessListener { intentSender ->
                    scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Erro ao abrir o scanner: ${e.message}", Toast.LENGTH_SHORT).show()
                    onBack()
                }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

private fun copyUriToFile(context: Context, uri: Uri, destFile: File) {
    try {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val outputStream = FileOutputStream(destFile)
        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}