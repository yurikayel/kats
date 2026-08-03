package kayel.app.kats

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kayel.app.kats.di.createAppComponent
import kayel.app.kats.ui.KatsApp

class MainActivity : ComponentActivity() {
    private val appComponent by lazy { createAppComponent() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KatsApp(viewModel = appComponent.katsViewModel)
        }
    }

    override fun onDestroy() {
        appComponent.katsViewModel.onCleared()
        super.onDestroy()
    }
}
