package com.jluqgon214.gamesphere.api.service

import com.jluqgon214.gamesphere.api.IgdbCover
import com.jluqgon214.gamesphere.api.IgdbGame
import com.jluqgon214.gamesphere.api.IgdbGenre
import com.jluqgon214.gamesphere.api.IgdbPlatform
import com.jluqgon214.gamesphere.api.TwitchAuthResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface IgdbApiService {

    // --- Endpoint para obtener el Token de Acceso de Twitch ---
    @FormUrlEncoded // Indica que los parámetros irán en el cuerpo como x-www-form-urlencoded
    @POST("https://id.twitch.tv/oauth2/token") // URL completa porque es un dominio diferente
    suspend fun getAuthToken(
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("grant_type") grantType: String = "client_credentials" // Valor fijo
    ): Response<TwitchAuthResponse> // Respuesta envuelta en Response para verificar el éxito


    // --- Endpoints para la API de IGDB (todos usan POST con cuerpo APICalypse) ---
    // El baseUrl de Retrofit se encargará de "https://api.igdb.com/v4/"

    @POST("games")
    suspend fun getGames(
        @Body body: String // La consulta APICalypse como una cadena
    ): Response<List<IgdbGame>> // Esperamos una lista de juegos

    @POST("genres")
    suspend fun getGenres(
        @Body body: String
    ): Response<List<IgdbGenre>>

    @POST("platforms")
    suspend fun getPlatforms(
        @Body body: String
    ): Response<List<IgdbPlatform>>

    @POST("covers")
    suspend fun getCovers(
        @Body body: String
    ): Response<List<IgdbCover>>

    // Puedes añadir más endpoints según necesites, por ejemplo, para buscar:
    // @POST("games") // Sigue siendo el endpoint "games" para búsquedas
    // suspend fun searchGames(@Body body: String): Response<List<IgdbGame>>
    // La diferencia estará en la cadena APICalypse que envíes.
}