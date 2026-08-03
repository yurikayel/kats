package kayel.app.kats.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kayel.app.kats.di.createAppComponent
import kayel.app.kats.ui.KatsApp

fun main() = application {
    val appComponent = createAppComponent()
    Window(
        onCloseRequest = {
            appComponent.katsViewModel.onCleared()
            exitApplication()
        },
        title = "Kats",
    ) {
        KatsApp(viewModel = appComponent.katsViewModel)
    }
}
