package com.jluqgon214.gamesphere.api // O el paquete que prefieras para tus modelos de API

import com.google.gson.annotations.SerializedName

// --- Modelos para IGDB ---

data class IgdbGame(
    val id: Int,
    val name: String?,
    val summary: String?,
    @SerializedName("first_release_date")
    val firstReleaseDate: Long?, // Unix timestamp (segundos)
    val rating: Double?,
    @SerializedName("total_rating_count")
    val totalRatingCount: Int?,
    val cover: IgdbCover?, // Objeto anidado
    val screenshots: List<IgdbImage>?, // Lista de objetos anidados
    val genres: List<IgdbGenre>?,
    val platforms: List<IgdbPlatform>?
    // Añade más campos según necesites de la documentación de IGDB: https://api-docs.igdb.com/#game
)

data class IgdbCover(
    val id: Int,
    @SerializedName("image_id")
    val imageId: String?
    // Puedes añadir más campos del endpoint /covers si los necesitas
) {
    // Helper para construir la URL completa de la imagen de la portada
    // Tamaños comunes: cover_small, cover_big, logo_med, thumb, micro, 720p, 1080p
    // Ver: https://api-docs.igdb.com/#images
    fun getImageUrl(size: String = "cover_big"): String? {
        return imageId?.let { "https://images.igdb.com/igdb/image/upload/t_$size/$it.jpg" }
    }
}

data class IgdbImage( // Para screenshots, artwork, etc.
    val id: Int,
    @SerializedName("image_id")
    val imageId: String?
) {
    // Helper para construir la URL completa de la imagen
    // Tamaños comunes para screenshots: screenshot_med, screenshot_big, screenshot_huge
    fun getImageUrl(size: String = "screenshot_med"): String? {
        return imageId?.let { "https://images.igdb.com/igdb/image/upload/t_$size/$it.jpg" }
    }
}

data class IgdbGenre(
    val id: Int,
    val name: String?
)

data class IgdbPlatform(
    val id: Int,
    val abbreviation: String?,
    val name: String?
)

// --- Modelo para la respuesta de Autenticación de Twitch ---

data class TwitchAuthResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("expires_in")
    val expiresIn: Int, // Duración en segundos
    @SerializedName("token_type")
    val tokenType: String // Debería ser "bearer"
)
