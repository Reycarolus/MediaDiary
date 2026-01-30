package com.example.mediadiary.ui.screen

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mediadiary.ui.model.MediaDiaryViewModel

@Composable
fun MediaDiaryScreen(viewModel: MediaDiaryViewModel) {

    //Observamos el Estado
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    //Efecto secundario para mostrar Toasts
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.onMessageShown() // Reseteamos el mensaje
        }
    }

    //Launchers (Estos deben estar en la UI porque requieren Activity context para iniciar Intents)

    // Galería
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.onImageSelected(uri) // Pasamos el evento al ViewModel
            }
        }
    }

    // Exportar
    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.exportNote(uri) // Pasamos el evento al ViewModel
            }
        }
    }

    //UI Layout
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Media Diary (MVVM)", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = state.noteText,
            onValueChange = { viewModel.onNoteChange(it) }, // Evento
            label = { Text("Escribe tu nota") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.savePrivateNote() }, // Evento
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("1. Guardar Privado (File)")
        }

        HorizontalDivider()

        AsyncImage(
            model = state.selectedImageUri,
            contentDescription = null,
            modifier = Modifier.size(150.dp)
        )
        Text(text = state.imageName)

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                galleryLauncher.launch(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("2. Seleccionar Foto")
        }

        HorizontalDivider()

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TITLE, "Backup_MVVM.txt")
                }
                createDocLauncher.launch(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("3. Exportar (SAF)")
        }
    }
}