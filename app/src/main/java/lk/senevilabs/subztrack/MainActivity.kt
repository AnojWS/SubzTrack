package lk.senevilabs.subztrack

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import lk.senevilabs.subztrack.navigation.AppScaffold
import lk.senevilabs.subztrack.reminders.Reminders
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var reminders: Reminders

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is light-only, so pin the system bars to dark icons. The default
        // (SystemBarStyle.auto) follows the system theme and renders light icons on our
        // off-white surface when the device is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        lifecycleScope.launch { reminders.resume() }
        setContent {
            SubzTrackTheme {
                AppScaffold()
            }
        }
    }
}
