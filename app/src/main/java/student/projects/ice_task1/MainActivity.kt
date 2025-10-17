package student.projects.ice_task1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth
import student.projects.ice_task1.ui.screens.AuthScreen
import student.projects.ice_task1.ui.screens.GameScreen
import student.projects.ice_task1.ui.screens.LeaderboardScreen
import student.projects.ice_task1.ui.theme.Ice_task1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ice_task1Theme {
                SnakeIceApp()
            }
        }
    }
}

@Composable
fun SnakeIceApp() {
    // Firebase user check
    val auth = FirebaseAuth.getInstance()
    var currentScreen by remember { mutableStateOf(if (auth.currentUser != null) "game" else "auth") }

    Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
        when (currentScreen) {
            "auth" -> AuthScreen(onLoginSuccess = { currentScreen = "game" })
            "game" -> GameScreen(onGameOver = { currentScreen = "leaderboard" })
            "leaderboard" -> LeaderboardScreen(onBack = { currentScreen = "game" })
        }
    }
}
