package com.jluqgon214.gamesphere.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning // <-- Cambiamos a un icono garantizado
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.jluqgon214.gamesphere.api.IgdbGame

@Composable
fun GameRow(game: IgdbGame) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(game.cover?.getImageUrl("cover_small"))
                    .crossfade(true)
                    .build(),
                contentDescription = "Portada de ${game.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp),
                loading = {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                },
                error = {
                    Icon(
                        imageVector = Icons.Filled.Warning, // <-- Icono cambiado
                        contentDescription = "Error de imagen",
                    )
                }
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = game.name ?: "Nombre no disponible",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
