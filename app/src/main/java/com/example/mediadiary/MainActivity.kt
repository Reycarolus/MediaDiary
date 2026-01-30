package com.example.mediadiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mediadiary.data.StorageHelper
import com.example.mediadiary.ui.model.MediaDiaryViewModel
import com.example.mediadiary.ui.model.MediaDiaryViewModelFactory
import com.example.mediadiary.ui.screen.MediaDiaryScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializamos dependencias
        val storageHelper = StorageHelper(applicationContext)
        val viewModelFactory = MediaDiaryViewModelFactory(storageHelper)

        setContent {
            // Inyectamos el ViewModel con la factoría
            val viewModel: MediaDiaryViewModel = viewModel(factory = viewModelFactory)
            MediaDiaryScreen(viewModel)
        }
    }
}

