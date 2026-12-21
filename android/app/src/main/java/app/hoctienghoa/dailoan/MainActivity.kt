package app.hoctienghoa.dailoan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.screens.MainScreen
import app.hoctienghoa.dailoan.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val rev by Store.rev.collectAsState()
            AppTheme(mode = Store.s.settings.theme.also { rev }) { MainScreen() }
        }
    }

    override fun onStop() {
        super.onStop()
        Store.saveNow()
    }
}
