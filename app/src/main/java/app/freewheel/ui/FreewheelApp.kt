package app.freewheel.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import app.freewheel.data.Screen

@Composable
fun FreewheelApp(vm: FreewheelViewModel = viewModel()) {
    FreewheelTheme {
        // The cable step sits outside the six screens: it is a detour, not a stage.
        if (vm.ui.usb.open) {
            UsbScreen(vm)
        } else {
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
}
