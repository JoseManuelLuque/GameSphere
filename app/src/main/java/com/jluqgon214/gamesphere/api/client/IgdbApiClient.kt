package com.jluqgon214.gamesphere.api.client // O el paquete que prefieras

import android.util.Log
import com.jluqgon214.gamesphere.BuildConfig // Asumiendo que guardas las credenciales en BuildConfig
import com.jluqgon214.gamesphere.api.service.IgdbApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object IgdbApiClient {

    private const val IGDB_BASE_URL = "https://api.igdb.com/v4/"
    private const val TWITCH_AUTH_BASE_URL = "https://id.twitch.tv/"

    // --- ¡REEMPLAZA ESTO O MEJOR, LEE DESDE UN LUGAR SEGURO! ---
    // Ejemplo si las tienes en build.gradle -> buildTypes.debug/release -> buildConfigField
    // private val TWITCH_CLIENT_ID: String = BuildConfig.TWITCH_CLIENT_ID
    // private val TWITCH_CLIENT_SECRET: String = BuildConfig.TWITCH_CLIENT_SECRET
    private const val TWITCH_CLIENT_ID = BuildConfig.TWITCH_CLIENT_ID
    private const val TWITCH_CLIENT_SECRET = BuildConfig.TWITCH_CLIENT_SECRET


    // Almacenamiento simple del token en memoria.
    // Para producción, considera SharedPreferences encriptadas o Android Keystore.
    private var appAccessToken: String? = null
    private var tokenExpiryTimeMillis: Long = 0L // Tiempo de expiración en milisegundos

    // --- Interceptor para añadir Client-ID y Authorization header dinámicamente ---
    private val authHeaderInterceptor = { chain: okhttp3.Interceptor.Chain ->
        val requestBuilder = chain.request().newBuilder()
        requestBuilder.addHeader("Client-ID", TWITCH_CLIENT_ID)

        appAccessToken?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        // else { Log.w("IgdbApiClient", "Token no disponible para añadir a la cabecera Authorization") }


        chain.proceed(requestBuilder.build())
    }

    // --- Interceptor para logging (muy útil durante el desarrollo) ---
    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("OkHttpIGDB", message) // Etiqueta para filtrar en Logcat
    }.apply {
        level = if (com.jluqgon214.gamesphere.BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE // Adapta com.jluqgon214.gamesphere al nombre de tu paquete si es diferente
    }

    // --- Cliente OkHttp para las llamadas a la API de IGDB ---
    private val igdbOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authHeaderInterceptor) // Primero el de autenticación
        .addInterceptor(loggingInterceptor)    // Luego el de logging
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // --- Cliente OkHttp separado para la llamada de autenticación de Twitch (no necesita los headers de IGDB) ---
    private val twitchAuthOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor) // Opcional, pero útil para depurar la llamada de auth
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()


    // --- Instancia de Retrofit para la API de IGDB ---
    private val igdbRetrofit = Retrofit.Builder()
        .baseUrl(IGDB_BASE_URL)
        .client(igdbOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // --- Instancia de Retrofit para la Autenticación de Twitch ---
    private val twitchAuthRetrofit = Retrofit.Builder()
        .baseUrl(TWITCH_AUTH_BASE_URL) // Base URL diferente para la autenticación
        .client(twitchAuthOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()


    // --- Servicio público para acceder a los endpoints ---
    val igdbService: IgdbApiService = igdbRetrofit.create(IgdbApiService::class.java)
    private val twitchAuthService: IgdbApiService = twitchAuthRetrofit.create(IgdbApiService::class.java)


    // --- Lógica para obtener y gestionar el token ---
    suspend fun ensureValidToken() {
        // Si el token no existe o ha expirado (con un margen de 5 minutos)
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
                    // Calcula el tiempo de expiración absoluto en milisegundos
                    tokenExpiryTimeMillis = System.currentTimeMillis() + (authData.expiresIn * 1000L)
                    Log.i("IgdbApiClient", "Nuevo token de Twitch obtenido. Expira en: ${authData.expiresIn / 60} minutos.")
                } else {
                    appAccessToken = null // Asegurar que el token viejo no se use
                    val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                    Log.e("IgdbApiClient", "Error al obtener token de Twitch: ${response.code()} - $errorBody")
                    throw Exception("Error al obtener token de Twitch: ${response.code()} - $errorBody")
                }
            } catch (e: Exception) {
                appAccessToken = null
                Log.e("IgdbApiClient", "Excepción al obtener token de Twitch: ${e.message}", e)
                throw e // Relanzar para que el llamador sepa que falló
            }
        } else {
            // Log.d("IgdbApiClient", "Token existente es válido.")
        }
    }

    // Método para depuración para ver el token actual (opcional)
    fun getDebugCurrentToken(): String? = appAccessToken
}
