package com.jluqgon214.gamesphere.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jluqgon214.gamesphere.components.GameRow
import com.jluqgon214.gamesphere.viewmodels.GameListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameListScreen(gameListViewModel: GameListViewModel = viewModel()) {
    // Observamos el estado del ViewModel
    val games by gameListViewModel.games.collectAsState()
    val isLoading by gameListViewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lista de Juegos") })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                // Muestra un indicador de carga si los datos se están obteniendo
                CircularProgressIndicator()
            } else {
                // Muestra la lista de juegos cuando los datos están listos
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(games) { game ->
                        GameRow(game = game)
                    }
                }
            }
        }
    }
}