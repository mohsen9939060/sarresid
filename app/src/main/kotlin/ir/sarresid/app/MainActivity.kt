package ir.sarresid.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ir.sarresid.app.ui.AppRoot
import ir.sarresid.app.ui.DueViewModel
import ir.sarresid.app.ui.DueViewModelFactory
import ir.sarresid.app.ui.theme.SarresidTheme

class MainActivity : ComponentActivity() {

    /** با هر بازگشت به اپ یکی زیاد می‌شود تا رابط وضعیت اجازه‌ها را دوباره بخواند. */
    private var resumeTick by mutableStateOf(0)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            resumeTick += 1
            (application as SarresidApp).refreshAlerts(catchUp = true)
        }

    private val viewModel: DueViewModel by viewModels {
        val app = application as SarresidApp
        DueViewModelFactory(app.repository, app.settings) { app.refreshAlerts() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SarresidApp
        setContent {
            SarresidTheme {
                AppRoot(
                    viewModel = viewModel,
                    settings = app.settings,
                    resumeTick = resumeTick,
                    onRequestNotificationPermission = { requestNotificationPermission() },
                    onRefreshAlerts = { app.refreshAlerts() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick += 1
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
