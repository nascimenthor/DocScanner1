package com.example.docscanner

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddDocumentScreen(
    onOpenCamera: (DocFormat) -> Unit
) {
    var format by remember { mutableStateOf(DocFormat.JPG) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Adicionar Documento", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = format == DocFormat.JPG, onClick = { format = DocFormat.JPG })
            Text("Salvar como imagem (JPG)")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = format == DocFormat.PDF, onClick = { format = DocFormat.PDF })
            Text("Salvar como PDF")
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onOpenCamera(format) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Abrir Câmera")
        }
    }
}

