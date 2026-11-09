package com.example.docscanner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenCamera: (DocFormat, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "DocScanner",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("📷", fontSize = 20.sp) },
                    label = { Text("Escanear") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("📁", fontSize = 20.sp) },
                    label = { Text("Galeria") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (selectedTab == 0) {
                ScanTabContent(onOpenCamera = onOpenCamera)
            } else {
                SavedFilesTabContent()
            }
        }
    }
}

@Composable
private fun ScanTabContent(onOpenCamera: (DocFormat, String) -> Unit) {
    var format by remember { mutableStateOf(DocFormat.JPG) }
    var fileName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Adicionar Documento",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = fileName,
            onValueChange = { fileName = it },
            label = { Text("Nome do documento (opcional)") },
            placeholder = { Text("Ex: Comprovante_Luz") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { format = DocFormat.JPG }
                ) {
                    RadioButton(selected = format == DocFormat.JPG, onClick = { format = DocFormat.JPG })
                    Text("Salvar como imagem (JPG)", modifier = Modifier.padding(start = 8.dp))
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { format = DocFormat.PDF }
                ) {
                    RadioButton(selected = format == DocFormat.PDF, onClick = { format = DocFormat.PDF })
                    Text("Salvar como PDF", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val finalName = fileName.trim().ifEmpty { "Documento" }
                onOpenCamera(format, finalName)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("📷", fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Text("Abrir Câmera", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SavedFilesTabContent() {
    val context = LocalContext.current
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var selectedFileForMenu by remember { mutableStateOf<File?>(null) }
    var fileToDelete by remember { mutableStateOf<File?>(null) }
    var extractedTextResult by remember { mutableStateOf<String?>(null) }

    fun refreshFiles() {
        files = getSavedFiles(context)
    }

    LaunchedEffect(Unit) {
        refreshFiles()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Documentos Salvos",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (files.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Nenhum documento salvo ainda.")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(files) { file ->
                    val isPdf = file.extension.lowercase() == "pdf"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clickable { selectedFileForMenu = file },
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (isPdf) {
                                val pdfBitmap = remember(file) { renderPdfFirstPage(file) }
                                if (pdfBitmap != null) {
                                    Image(
                                        bitmap = pdfBitmap.asImageBitmap(),
                                        contentDescription = file.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFFF5F5F5)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📄 PDF", fontSize = 32.sp)
                                    }
                                }
                            } else {
                                AsyncImage(
                                    model = file,
                                    contentDescription = file.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = file.name,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isPdf) Color(0xFFE53935) else Color(0xFF1E88E5))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = file.extension.uppercase(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal de Opções do Documento
    selectedFileForMenu?.let { file ->
        AlertDialog(
            onDismissRequest = { selectedFileForMenu = null },
            title = { Text(file.name, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = {
                            selectedFileForMenu = null
                            openFile(context, file)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("👁️ Visualizar Documento", fontSize = 16.sp)
                    }
                    TextButton(
                        onClick = {
                            selectedFileForMenu = null
                            extractTextFromDoc(context, file) { text ->
                                extractedTextResult = text
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📝 Extrair Texto (OCR)", fontSize = 16.sp)
                    }
                    TextButton(
                        onClick = {
                            selectedFileForMenu = null
                            shareFile(context, file)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📤 Compartilhar (WhatsApp)", fontSize = 16.sp)
                    }
                    TextButton(
                        onClick = {
                            selectedFileForMenu = null
                            fileToDelete = file
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🗑️ Excluir", color = Color.Red, fontSize = 16.sp)
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Modal de Texto Extraído (OCR)
    extractedTextResult?.let { text ->
        AlertDialog(
            onDismissRequest = { extractedTextResult = null },
            title = { Text("Texto Extraído") },
            text = {
                Box(
                    modifier = Modifier
                        .heightIn(max = 250.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(if (text.isBlank()) "Nenhum texto identificado neste documento." else text)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Texto Escaneado", text)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Texto copiado!", Toast.LENGTH_SHORT).show()
                        extractedTextResult = null
                    }
                ) {
                    Text("Copiar Texto")
                }
            },
            dismissButton = {
                TextButton(onClick = { extractedTextResult = null }) {
                    Text("Fechar")
                }
            }
        )
    }

    // Modal de Confirmação de Exclusão
    fileToDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { fileToDelete = null },
            title = { Text("Excluir Documento") },
            text = { Text("Tem certeza que deseja apagar '${file.name}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (file.exists() && file.delete()) {
                            Toast.makeText(context, "Arquivo excluído", Toast.LENGTH_SHORT).show()
                            refreshFiles()
                        }
                        fileToDelete = null
                    }
                ) {
                    Text("Excluir", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// Funções Utilitárias fora dos Composables

private fun extractTextFromDoc(context: Context, file: File, onResult: (String) -> Unit) {
    try {
        val bitmap: Bitmap? = if (file.extension.lowercase() == "pdf") {
            renderPdfFirstPage(file)
        } else {
            android.graphics.BitmapFactory.decodeFile(file.absolutePath)
        }

        if (bitmap == null) {
            onResult("Não foi possível ler a imagem.")
            return
        }

        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                onResult(visionText.text)
            }
            .addOnFailureListener {
                onResult("Erro ao extrair texto do documento.")
            }
    } catch (e: Exception) {
        onResult("Erro na leitura do arquivo.")
    }
}

private fun renderPdfFirstPage(file: File): Bitmap? {
    return try {
        val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(fileDescriptor)
        val page = pdfRenderer.openPage(0)

        val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

        page.close()
        pdfRenderer.close()
        fileDescriptor.close()

        bitmap
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun openFile(context: Context, file: File) {
    try {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mimeType = if (file.extension.lowercase() == "pdf") "application/pdf" else "image/jpeg"

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, "Abrir documento com")
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "Erro ao abrir o arquivo", Toast.LENGTH_SHORT).show()
    }
}

private fun shareFile(context: Context, file: File) {
    try {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mimeType = if (file.extension.lowercase() == "pdf") "application/pdf" else "image/jpeg"

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, "Compartilhar documento via")

        val resInfoList = context.packageManager.queryIntentActivities(chooser, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        for (resolveInfo in resInfoList) {
            val packageName = resolveInfo.activityInfo.packageName
            context.grantUriPermission(packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "Erro ao compartilhar", Toast.LENGTH_SHORT).show()
    }
}