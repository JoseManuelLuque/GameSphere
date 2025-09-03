package com.jluqgon214.gamesphere.api.service

import com.jluqgon214.gamesphere.api.IgdbCover
import com.jluqgon214.gamesphere.api.IgdbGame
import com.jluqgon214.gamesphere.api.IgdbGenre
import com.jluqgon214.gamesphere.api.IgdbPlatform
import com.jluqgon214.gamesphere.api.TwitchAuthResponse
import okhttp3.RequestBody // Importación añadida
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface IgdbApiService {

    // --- Endpoint para obtener el Token de Acceso de Twitch ---
    @FormUrlEncoded
    @POST("https://id.twitch.tv/oauth2/token")
    suspend fun getAuthToken(
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("grant_type") grantType: String = "client_credentials"
    ): Response<TwitchAuthResponse>


    // --- Endpoints para la API de IGDB (todos usan POST con cuerpo APICalypse) ---

    @POST("games")
    suspend fun getGames(
        @Body body: RequestBody // Modificado de String a RequestBody
    ): Response<List<IgdbGame>>

    @POST("genres")
    suspend fun getGenres(
        @Body body: RequestBody // Modificado de String a RequestBody
    ): Response<List<IgdbGenre>>

    @POST("platforms")
    suspend fun getPlatforms(
        @Body body: RequestBody // Modificado de String a RequestBody
    ): Response<List<IgdbPlatform>>

    @POST("covers")
    suspend fun getCovers(
        @Body body: RequestBody // Modificado de String a RequestBody
    ): Response<List<IgdbCover>>

    // Ejemplo para búsquedas si lo necesitas en el futuro:
    // @POST("games")
    // suspend fun searchGames(@Body body: RequestBody): Response<List<IgdbGame>>
}