
package com.jluqgon214.gamesphere.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jluqgon214.gamesphere.api.IgdbGame
import com.jluqgon214.gamesphere.api.client.IgdbApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameListViewModel : ViewModel() {

    // Flujo de estado para mantener la lista de juegos
    private val _games = MutableStateFlow<List<IgdbGame>>(emptyList())
    val games: StateFlow<List<IgdbGame>> = _games.asStateFlow()

    // Flujo de estado para controlar el estado de carga
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Inicialmente, cargamos los juegos
    init {
        fetchGames()
    }

    // Función para obtener los juegos de la API
    fun fetchGames() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Creamos el cuerpo de la petición para obtener juegos con IDs del 100 al 200
                val gameIds = (100..200).joinToString(",")
                val query = "fields name, cover.image_id; where id = ($gameIds); limit 100;"
                
                val result = IgdbApiClient.getGames(query) // Llamada corregida
                _games.value = result
            } catch (e: Exception) {
                // Manejar el error apropiadamente
                println("Error fetching games: ${e.message}")
                _games.value = emptyList() // Limpiar la lista en caso de error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
