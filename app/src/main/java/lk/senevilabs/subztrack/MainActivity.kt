package lk.senevilabs.subztrack

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import lk.senevilabs.subztrack.data.SettingsRepository
import lk.senevilabs.subztrack.data.model.ThemeMode
import lk.senevilabs.subztrack.navigation.AppScaffold
import lk.senevilabs.subztrack.reminders.Reminders
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var reminders: Reminders
    @Inject lateinit var settings: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch { reminders.resume() }
        setContent {
            // Null for the moment it takes to read, so the wrong theme never flashes.
            val theme by settings.theme.collectAsStateWithLifecycle(initialValue = null)
            val dark = when (theme ?: return@setContent) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // The bar icons follow the app's theme, which can differ from the phone's.
            LaunchedEffect(dark) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            SubzTrackTheme(dark) {
                AppScaffold()
            }
        }
    }
}
