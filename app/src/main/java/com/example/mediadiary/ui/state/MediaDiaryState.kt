package com.example.mediadiary.ui.state

import android.net.Uri

data class MediaDiaryState(
    val noteText: String = "",
    val selectedImageUri: Uri? = null,
    val imageName: String = "Ninguna imagen seleccionada",
    val statusMessage: String? = null // Para mostrar Toasts/Snackbars
)