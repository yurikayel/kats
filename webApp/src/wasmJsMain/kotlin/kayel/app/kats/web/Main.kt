package kayel.app.kats.web

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import kayel.app.kats.di.createAppComponent
import kayel.app.kats.ui.KatsApp

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val appComponent = createAppComponent()
    CanvasBasedWindow(canvasElementId = "ComposeTarget", title = "Kats") {
        KatsApp(viewModel = appComponent.katsViewModel)
    }
}
