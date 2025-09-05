package com.jluqgon214.gamesphere

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
// collectAsState y getValue ya no se usan aquí directamente para currentUser
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.compose.AppTheme
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
// FirebaseUser ya no se importa ni se usa aquí directamente
import com.jluqgon214.gamesphere.viewmodel.AuthViewModel
import com.jluqgon214.gamesphere.viewmodel.GameViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    private val webClientId = "828327591762-q2c3s3anlfv7uipn373g265940ecqdl5.apps.googleusercontent.com"
    private val tag = "MainActivityGoogleSignIn"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account: GoogleSignInAccount? = task.getResult(ApiException::class.java)
                if (account != null && account.idToken != null) {
                    Log.d(tag, "Google Sign In successful, got ID Token: ${account.idToken?.take(10)}...")
                    authViewModel.signInWithGoogleCredential(account.idToken!!)
                } else {
                    Log.w(tag, "Google Sign In failed: account or ID Token is null")
                    authViewModel.setError("Google Sign-In failed: No account data received.")
                }
            } catch (e: ApiException) {
                Log.e(tag, "Google Sign In failed with ApiException: ${e.statusCode}", e)
                authViewModel.setError("Google Sign-In failed: ${e.localizedMessage} (Code: ${e.statusCode})")
            }
        }

        lifecycleScope.launch {
            authViewModel.triggerGoogleSignIn.collect { shouldLaunch ->
                if (shouldLaunch) {
                    launchGoogleSignInFlow()
                    authViewModel.onGoogleSignInLaunched()
                }
            }
        }

        setContent {
            AppTheme {
                val navController = rememberNavController()
                // MainActivity ahora solo llama a AppNavigation y le pasa las dependencias necesarias.
                // AppNavigation se encargará de la lógica de startDestination.
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        navController = navController,
                        authViewModel = authViewModel,
                        gameViewModel = gameViewModel,
                        modifier = Modifier.padding(innerPadding)
                        // startDestination ya no se pasa desde aquí
                    )
                }
            }
        }
    }

    private fun launchGoogleSignInFlow() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
        Log.d(tag, "Launching Google Sign-In flow...")
    }
}

// MainContentScreen y GameInfoScreen (pueden quedarse aquí si AppNavigation los necesita directamente
// o moverse a sus propios archivos y ser importados en AppNavigation.kt)
@Composable
fun MainContentScreen(
    gameViewModel: GameViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        GameInfoScreen(gameViewModel = gameViewModel, modifier = Modifier.weight(1.0f))
        Button(
            onClick = {
                authViewModel.logout()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Logout")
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
                }
            }
            else -> {
                Text(text = "Game data will load here or no data available.")
            }
        }
    }
}
