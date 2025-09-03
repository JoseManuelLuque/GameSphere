package com.jluqgon214.gamesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.compose.AppTheme
import com.jluqgon214.gamesphere.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Fetch game details for a specific game (e.g., The Witcher 3, ID 1942)
        gameViewModel.fetchGameDetails(1942)

        setContent {
            AppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GameInfoScreen(
                        gameViewModel = gameViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun GameInfoScreen(gameViewModel: GameViewModel, modifier: Modifier = Modifier) {
    val game by gameViewModel.gameDetails.collectAsState()
    val isLoading by gameViewModel.isLoading.collectAsState()
    val error by gameViewModel.error.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator()
            }

            error != null -> {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error
                )
            }

            game != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = game?.name ?: "No name available",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = game?.summary ?: "No summary available.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    // Example of how to show cover image ID
                    // game?.cover?.imageId?.let {
                    //     Text("Cover Image ID: $it")
                    // }
                    // To display the image itself, you'd use an image loading library like Coil:
                    // implementation("io.coil-kt:coil-compose:2.6.0") // Check latest version
                    // game?.cover?.getImageUrl()?.let { imageUrl ->
                    //    AsyncImage(model = imageUrl, contentDescription = "Game Cover")
                    // }
                }
            }

            else -> {
                Text(text = "No game data loaded. Make sure you have an internet connection and the game ID is correct.")
            }
        }
    }
}