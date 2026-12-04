package edu.lemoyne.orchestrate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import edu.lemoyne.orchestrate.ui.navigation.AppNavigation
import edu.lemoyne.orchestrate.ui.theme.OrchestrateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrchestrateTheme {
                AppNavigation()
            }
        }
    }
}
