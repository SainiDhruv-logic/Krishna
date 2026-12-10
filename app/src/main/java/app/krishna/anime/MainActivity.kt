package app.krishna.anime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.krishna.anime.ui.KrishnaApp
import app.krishna.anime.ui.theme.KrishnaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KrishnaTheme { KrishnaApp() } }
    }
}
