package app.freewheel.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.freewheel.data.Screen
import app.freewheel.data.UiState

@Composable
fun DoneScreen(vm: FreewheelViewModel) {
    val ui = vm.ui
    var confirmRestore by remember { mutableStateOf(false) }

    ManualScaffold(
        step = Screen.DONE,
        title = "You're",
        accent = "free.",
        subtitle = "Whatever you installed is on the bike. These switches are yours to set, with or without apps.",
        connected = ui.connected,
        status = statusText(ui),
        onBack = vm::back,
        nextLabel = "Back to apps",
        nextEnabled = true,
        busy = false,
        onNext = { vm.go(Screen.APPS) }
    ) {
        Panel {
            SectionLabel("On the bike now", Moss)
            Spacer(Modifier.height(7.dp))
            val installed = ui.catalog.filter { it.app.id in ui.selected }
            if (installed.isEmpty()) {
                Text(
                    "No apps from this session. You can add them any time from the Apps screen — the switches below work either way.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                installed.forEach { resolved ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            resolved.app.name,
                            style = MaterialTheme.typography.bodyLarge.copy(color = Ink)
                        )
                        Text(
                            resolved.version,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = "Open OpenRide on the bike",
            onClick = vm::launchOpenRide,
            modifier = Modifier.fillMaxWidth()
        )
        if (ui.launchMessage != null) {
            Spacer(Modifier.height(6.dp))
            Text(ui.launchMessage, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(26.dp))
        HorizontalDivider(color = Line)
        Spacer(Modifier.height(20.dp))

        Text("Keep it yours.", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "Two things stand between you and a bike that runs your apps: Peloton's own app, which holds the sensors and the screen, and its update services, which can replace what you just installed. Both are optional, reversible, and touch only the packages below.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))

        val core = ui.bikeInfo?.corePresent.orEmpty()
        val updaters = ui.bikeInfo?.updatersPresent.orEmpty()
        // Any launcher other than Peloton's app is fine here, not just OpenRide.
        val homeReady = ui.bikeInfo?.hasOtherHome == true

        if (core.isNotEmpty()) {
            Panel(
                borderColor = if (homeReady) Orange.copy(alpha = 0.45f) else Line,
                background = if (homeReady) Color(0xFFFBF1DF) else Paper2
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("For live numbers", Orange)
                    Spacer(Modifier.weight(1f))
                    Pill(if (homeReady) "Do this one" else "Locked", if (homeReady) Orange else Muted)
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    if (homeReady) {
                        "Peloton's app keeps the sensor stream to itself on most bikes, so OpenRide and Grupetto sit at zero while it runs. Turning it off is what releases the numbers."
                    } else {
                        "Peloton's app keeps the sensor stream to itself, so this is what releases the numbers — but it is also what the bike boots into right now, so Freewheel will not turn it off yet. Hand Home to another launcher below, and this unlocks."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!homeReady) {
                    Spacer(Modifier.height(10.dp))
                    SectionLabel("Hand Home over", Moss)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Freewheel can switch Home to any launcher Android already lists. OpenRide keeps its launcher hidden until you turn it on inside the app.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(4.dp))
                    ui.homeChoices.forEach { choice ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !ui.homeLoading) { vm.setHome(choice) }
                                .padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                choice.label,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge.copy(color = Ink)
                            )
                            Text(
                                "SET AS HOME →",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Ink,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    PrimaryButton(
                        text = if (ui.homeChoices.isEmpty()) "Look for launchers" else "Refresh list",
                        onClick = vm::loadHomeChoices,
                        enabled = !ui.homeLoading,
                        busy = ui.homeLoading,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (ui.homeMessage != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            ui.homeMessage,
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSoft)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "By hand: Android Settings → Apps → Default apps → Home app, or OpenRide → Profile → Device → Home screen.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Muted)
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Spacer(Modifier.height(8.dp))
                core.forEach { app ->
                    CheckRow(
                        checked = app.packageId in ui.coreChoice,
                        onToggle = { vm.toggleCore(app.packageId) },
                        enabled = homeReady,
                        title = app.label,
                        subtitle = app.packageId,
                        trailing = if (ui.coreDone) "OFF" else null
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (updaters.isNotEmpty()) {
            Panel {
                updaters.forEach { updater ->
                    CheckRow(
                        checked = updater.packageId in ui.protectChoice,
                        onToggle = { vm.toggleProtect(updater.packageId) },
                        title = updater.label,
                        subtitle = updater.packageId,
                        trailing = if (ui.protectionDone) "OFF" else null
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (core.isEmpty() && updaters.isEmpty()) {
            Panel {
                Text(
                    "No known Peloton packages were found. There is nothing to turn off on this bike.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            val chosen = ui.coreChoice.size + ui.protectChoice.size
            PrimaryButton(
                text = if (ui.protectionDone) {
                    "Changes applied"
                } else {
                    "Turn off $chosen selected"
                },
                onClick = vm::protect,
                enabled = chosen > 0 &&
                    !ui.protectionDone &&
                    !ui.restoring &&
                    (ui.coreChoice.isEmpty() || homeReady),
                busy = ui.busy == "Protecting",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "Paused updaters can also stop firmware updates. A disabled Peloton app comes back the moment you restore.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (ui.protectionMessage != null) {
            Spacer(Modifier.height(8.dp))
            MessageBanner(ui.protectionMessage, false)
        }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = Line)
        Spacer(Modifier.height(20.dp))

        Text("A way back.", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "Restore re-enables Peloton's app and every update service Freewheel turned off, and uninstalls every app Freewheel installed. Your settings and Peloton's own software are left in place.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { confirmRestore = true },
            enabled = !ui.restoring,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(2.dp),
            border = BorderStroke(1.dp, if (ui.restoring) Line else Danger.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
        ) {
            Text(
                "RESTORE THE BIKE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        if (ui.restoreMessage != null) {
            Spacer(Modifier.height(8.dp))
            MessageBanner(ui.restoreMessage, !ui.restored)
        }

        Spacer(Modifier.height(24.dp))
        Panel(borderColor = Line) {
            SectionLabel("Straight answer")
            Spacer(Modifier.height(5.dp))
            Text(
                "Freewheel is an independent tool. It is not made by or endorsed by Peloton. You are changing a device you own; a future Peloton update could undo these changes or stop the apps from working.",
                style = MaterialTheme.typography.bodyMedium.copy(color = InkSoft)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Made for the bike in your home, not a data center.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = Muted,
                fontWeight = FontWeight.Normal
            )
        )
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            containerColor = Paper2,
            titleContentColor = Ink,
            textContentColor = InkSoft,
            title = {
                Text("Restore the bike?", style = MaterialTheme.typography.headlineMedium)
            },
            text = {
                Text(
                    "Freewheel will turn every paused update service back on and uninstall the apps it installed. This cannot be undone from the phone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmRestore = false
                        vm.restore()
                    }
                ) {
                    Text(
                        "RESTORE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Danger,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRestore = false }) {
                    Text("CANCEL", style = MaterialTheme.typography.labelSmall)
                }
            }
        )
    }
}
