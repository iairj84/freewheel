package app.freewheel.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import app.freewheel.data.Screen

@Composable
fun FreewheelApp(vm: FreewheelViewModel = viewModel()) {
    FreewheelTheme {
        when (vm.ui.screen) {
            Screen.WELCOME -> WelcomeScreen(vm)
            Screen.PREPARE -> PrepareScreen(vm)
            Screen.CONNECT -> ConnectScreen(vm)
            Screen.APPS -> AppsScreen(vm)
            Screen.INSTALL -> InstallScreen(vm)
            Screen.DONE -> DoneScreen(vm)
        }
    }
}
