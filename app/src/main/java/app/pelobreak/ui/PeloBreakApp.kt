package app.pelobreak.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import app.pelobreak.data.Screen

@Composable
fun PeloBreakApp(vm: PeloBreakViewModel = viewModel()) {
    PeloBreakTheme {
        // The cable step and the health check sit outside the five screens: they are
        // detours, not stages.
        if (vm.ui.usb.open) {
            UsbScreen(vm)
        } else if (vm.ui.healthOpen) {
            HealthScreen(vm)
        } else {
            when (vm.ui.screen) {
                Screen.WELCOME -> WelcomeScreen(vm)
                Screen.CONNECT -> ConnectScreen(vm)
                Screen.APPS -> AppsScreen(vm)
                Screen.INSTALL -> InstallScreen(vm)
                Screen.DONE -> DoneScreen(vm)
            }
        }
    }
}
