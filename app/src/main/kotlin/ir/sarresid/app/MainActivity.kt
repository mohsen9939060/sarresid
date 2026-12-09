package ir.sarresid.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import ir.sarresid.app.ui.AppRoot
import ir.sarresid.app.ui.DueViewModel
import ir.sarresid.app.ui.DueViewModelFactory
import ir.sarresid.app.ui.theme.SarresidTheme

class MainActivity : ComponentActivity() {

    private val viewModel: DueViewModel by viewModels {
        val app = application as SarresidApp
        DueViewModelFactory(app.repository, app.settings)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SarresidTheme {
                AppRoot(viewModel)
            }
        }
    }
}
