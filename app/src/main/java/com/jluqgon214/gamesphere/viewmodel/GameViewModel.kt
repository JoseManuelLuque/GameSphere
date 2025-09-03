package com.jluqgon214.gamesphere.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jluqgon214.gamesphere.api.IgdbGame
import com.jluqgon214.gamesphere.api.client.IgdbApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull // Importación añadida
import okhttp3.RequestBody.Companion.toRequestBody // Importación añadida

class GameViewModel : ViewModel() {

    private val _gameDetails = MutableStateFlow<IgdbGame?>(null)
    val gameDetails: StateFlow<IgdbGame?> = _gameDetails.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun fetchGameDetails(gameId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                IgdbApiClient.ensureValidToken() // Asegurar que el token es válido

                val query = "fields name, summary, cover.image_id, first_release_date, rating, total_rating_count, genres.name, platforms.abbreviation; where id = $gameId; limit 1;"
                Log.d("GameViewModel", "Querying IGDB: $query")

                // Convertir la cadena de consulta a RequestBody
                val requestBody = query.toRequestBody("text/plain".toMediaTypeOrNull())
                
                // Llamar al servicio con RequestBody
                val response = IgdbApiClient.igdbService.getGames(requestBody)

                if (response.isSuccessful && response.body() != null) {
                    val gamesList = response.body()
                    if (gamesList != null && gamesList.isNotEmpty()) {
                        _gameDetails.value = gamesList[0]
                        Log.i("GameViewModel", "Game details fetched: ${gamesList[0].name}")
                    } else {
                        Log.w("GameViewModel", "No game found with ID $gameId or empty list returned.")
                        _error.value = "No game found with ID $gameId."
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("GameViewModel", "Error fetching game details: ${response.code()} - $errorBody")
                    _error.value = "Error fetching game details: ${response.code()} - $errorBody"
                }
            } catch (e: Exception) {
                Log.e("GameViewModel", "Exception fetching game details: ${e.message}", e)
                _error.value = "Exception: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
