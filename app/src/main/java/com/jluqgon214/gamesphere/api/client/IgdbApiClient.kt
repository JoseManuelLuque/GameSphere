package com.jluqgon214.gamesphere.api.client

import android.util.Log
import com.jluqgon214.gamesphere.BuildConfig
import com.jluqgon214.gamesphere.api.IgdbGame
import com.jluqgon214.gamesphere.api.service.IgdbApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object IgdbApiClient {

    private const val IGDB_BASE_URL = "https://api.igdb.com/v4/"
    private const val TWITCH_AUTH_BASE_URL = "https://id.twitch.tv/"

    private const val TWITCH_CLIENT_ID = BuildConfig.TWITCH_CLIENT_ID
    private const val TWITCH_CLIENT_SECRET = BuildConfig.TWITCH_CLIENT_SECRET

    private var appAccessToken: String? = null
    private var tokenExpiryTimeMillis: Long = 0L

    private val authHeaderInterceptor = { chain: okhttp3.Interceptor.Chain ->
        val requestBuilder = chain.request().newBuilder()
        requestBuilder.addHeader("Client-ID", TWITCH_CLIENT_ID)
        appAccessToken?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("OkHttpIGDB", message)
    }.apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private val igdbOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authHeaderInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val twitchAuthOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val igdbRetrofit = Retrofit.Builder()
        .baseUrl(IGDB_BASE_URL)
        .client(igdbOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val twitchAuthRetrofit = Retrofit.Builder()
        .baseUrl(TWITCH_AUTH_BASE_URL)
        .client(twitchAuthOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val igdbService: IgdbApiService = igdbRetrofit.create(IgdbApiService::class.java)
    private val twitchAuthService: IgdbApiService = twitchAuthRetrofit.create(IgdbApiService::class.java)

    suspend fun ensureValidToken() {
        if (appAccessToken == null || System.currentTimeMillis() >= (tokenExpiryTimeMillis - (5 * 60 * 1000L))) {
            Log.d("IgdbApiClient", "Token nulo o expirado. Obteniendo nuevo token...")
            try {
                val response = twitchAuthService.getAuthToken(
                    clientId = TWITCH_CLIENT_ID,
                    clientSecret = TWITCH_CLIENT_SECRET
                )

                if (response.isSuccessful && response.body() != null) {
                    val authData = response.body()!!
                    appAccessToken = authData.accessToken
                    tokenExpiryTimeMillis = System.currentTimeMillis() + (authData.expiresIn * 1000L)
                    Log.i("IgdbApiClient", "Nuevo token de Twitch obtenido. Expira en: ${authData.expiresIn / 60} minutos.")
                } else {
                    appAccessToken = null
                    val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                    Log.e("IgdbApiClient", "Error al obtener token de Twitch: ${response.code()} - $errorBody")
                    throw Exception("Error al obtener token de Twitch: ${response.code()} - $errorBody")
                }
            } catch (e: Exception) {
                appAccessToken = null
                Log.e("IgdbApiClient", "Excepción al obtener token de Twitch: ${e.message}", e)
                throw e
            }
        }
    }

    suspend fun getGames(query: String): List<IgdbGame> {
        ensureValidToken()

        val requestBody = query.toRequestBody("text/plain".toMediaTypeOrNull())

        try {
            val response = igdbService.getGames(requestBody)

            if (response.isSuccessful && response.body() != null) {
                return response.body()!!
            } else {
                Log.e("IgdbApiClient", "Error al obtener juegos: ${response.code()} - ${response.errorBody()?.string()}")
                return emptyList()
            }
        } catch (e: Exception) {
            Log.e("IgdbApiClient", "Excepción al obtener juegos: ${e.message}", e)
            return emptyList()
        }
    }

    fun getDebugCurrentToken(): String? = appAccessToken
}
