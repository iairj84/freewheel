package app.pelobreak.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import app.pelobreak.data.HomeApp
import app.pelobreak.data.Screen

/**
 * The result page, not a control panel. After a setup the rider needs to know three
 * things — what went on, whether Peloton's app is out of the way, and how to undo it —
 * so those are the whole screen. Switches and package lists are gone; the apps screen is
 * still one tap away for anyone who wants to choose more.
 */
@Composable
fun DoneScreen(vm: PeloBreakViewModel) {
    val ui = vm.ui
    var confirmUndo by remember { mutableStateOf(false) }
    val info = ui.bikeInfo
    // Read from what the bike reports, not from this session's memory: a setup made by
    // another phone (or before this one was wiped) reads the same way here.
    val updatersPresent = info?.updatersPresent.orEmpty()
    val updatersOff = info?.updatersOff.orEmpty()
    val updatesPaused = ui.protectionDone ||
        (updatersPresent.isEmpty() && updatersOff.isNotEmpty())
    val appOff = ui.coreDone ||
        (info != null && info.corePresent.isEmpty() && info.coreOff.isNotEmpty())
    val homeName = ui.homeSetTo
        ?: info?.takeIf { HomeApp.isOurs(it.homePackage) }?.let { HomeApp.LABEL }

    ManualScaffold(
        step = Screen.DONE,
        title = "You're",
        accent = "free.",
        subtitle = if (appOff) {
            "The bike is set up and Peloton's own app is out of the way. This is the page to come back to."
        } else {
            "The apps are on the bike. Anything PeloBreak did can be undone from here."
        },
        connected = ui.connected,
        status = statusText(ui),
        onBack = vm::back,
        nextLabel = "Open OpenRide",
        nextEnabled = true,
        busy = false,
        onNext = vm::launchOpenRide
    ) {
        val installed = ui.installedApps.ifEmpty {
            buildList {
                if (info?.has("dev.digitalducktape.openride.real") == true) add("OpenRide")
                if (info?.has("com.spop.poverlay") == true) add("Grupetto")
            }
        }

        Panel {
            SectionLabel("What changed", Moss)
            Spacer(Modifier.height(8.dp))
            if (installed.isEmpty()) {
                Text(
                    "No apps were installed in this session.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            installed.forEach { name ->
                ResultRow(name, "installed", true)
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = Line)
            ResultRow(
                "Update services",
                when {
                    updatesPaused -> "paused"
                    updatersPresent.isEmpty() -> "none found"
                    else -> "still on"
                },
                updatesPaused || updatersPresent.isEmpty()
            )
            ResultRow(
                "Peloton's app",
                if (appOff) "off" else "still on",
                appOff
            )
            homeName?.let { home ->
                ResultRow("Home screen", home, true)
            }
        }

        if (homeName != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                "The bike now starts on its own home screen: a clock and one tile per app, so there is nothing to swipe for. Tap a tile to open that app.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Both surprises the Bluetooth bridge causes, said once, at the point a rider
        // would otherwise go looking for an app called Grupetto in a pairing list.
        if (info?.has("com.spop.poverlay") == true) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Grupetto's Bluetooth name is the bike's own — PLTN-RB1VQ — not “Grupetto”, " +
                    "and the bike cannot pair with the bridge running on itself. Pair from your " +
                    "phone, Zwift, a Garmin or a Wahoo instead.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (ui.launchMessage != null) {
            Spacer(Modifier.height(10.dp))
            MessageBanner(ui.launchMessage, false)
        }

        if (!appOff && info != null) {
            Spacer(Modifier.height(14.dp))
            Panel(
                borderColor = Amber.copy(alpha = 0.55f),
                background = Color(0xFFFBF1DF)
            ) {
                SectionLabel("One optional step", Amber)
                Spacer(Modifier.height(5.dp))
                Text(
                    if (info.hasOtherHome) {
                        "Peloton's app is still on. Turning it off is what lets the numbers reach OpenRide and Grupetto, and it is safe now — the bike already starts somewhere else."
                    } else {
                        "Peloton's app is still on, because the bike starts into it: turning it off now would leave a blank screen. Open OpenRide → Profile → Device → Home screen and switch that on, then come back and tap the button."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = "Turn Peloton's app off",
                    onClick = vm::finishLastStep,
                    enabled = ui.busy == null && !ui.restoring,
                    busy = ui.busy == "Protecting",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (ui.protectionMessage != null) {
            Spacer(Modifier.height(10.dp))
            MessageBanner(ui.protectionMessage, false)
        }

        Spacer(Modifier.height(22.dp))
        SectionLabel("Undo")
        Spacer(Modifier.height(6.dp))
        Text(
            "One button puts Peloton's app and its update services back on, and hands the bike's " +
                "home screen back if PeloBreak changed it. The apps stay where they are, so the " +
                "bike is still yours to ride. It works from the bike's own state, so it still " +
                "undoes a setup made from another phone — or from this one before its data was " +
                "cleared. It also switches the plain debugging port off again, so the bike stops " +
                "answering on 5555. The bike's sensor bridge — the package its cadence and resistance come " +
                "through — is never switched off, by this or anything else here.",
            style = MaterialTheme.typography.bodyLarge
        )
        // Undo removes nothing by itself. This is the only way something leaves the bike,
        // and it is the rider's tick, one app at a time.
        val removable = vm.removableApps()
        if (removable.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                "Take any of these off with it:",
                style = MaterialTheme.typography.bodyMedium
            )
            removable.forEach { (packageId, name) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = packageId in ui.undoRemove,
                        onCheckedChange = { vm.toggleRemove(packageId) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Ink,
                            uncheckedColor = Line,
                            checkmarkColor = Paper2
                        )
                    )
                    Text(name, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { confirmUndo = true },
            enabled = !ui.restoring,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(2.dp),
            border = BorderStroke(1.dp, Danger.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
        ) {
            Text(
                if (ui.restoring) "RESTORING…" else "UNDO EVERYTHING",
                // Without this the label style's grey wins over the button's danger colour.
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.Unspecified,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        if (ui.restoreMessage != null) {
            Spacer(Modifier.height(10.dp))
            MessageBanner(ui.restoreMessage, !ui.restored)
        }

        Spacer(Modifier.height(14.dp))
        TextButton(onClick = { vm.go(Screen.APPS) }) {
            Text(
                "INSTALL MORE APPS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Ink,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(Modifier.height(4.dp))
        ShareLogButton(vm, Modifier.fillMaxWidth())

        Spacer(Modifier.height(18.dp))
        Text(
            "PeloBreak is an independent tool, not made by or endorsed by Peloton. A future Peloton update could undo any of this.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
    }

    if (confirmUndo) {
        AlertDialog(
            onDismissRequest = { confirmUndo = false },
            containerColor = Paper2,
            titleContentColor = Ink,
            textContentColor = InkSoft,
            title = { Text("Undo everything?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                val removing = vm.removableApps().filter { it.first in ui.undoRemove }
                Text(
                    "Peloton's app and its update services come back on, the bike's home " +
                        "screen goes back if PeloBreak changed it, and the plain debugging port " +
                        "goes off. " +
                        (if (removing.isEmpty()) {
                            "Nothing is removed from the bike."
                        } else {
                            "Also taken off, with their data on the bike: " +
                                removing.joinToString { it.second } + "."
                        }) +
                        " This is read from the bike, so it also undoes a setup another phone made.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmUndo = false
                        vm.restore()
                    }
                ) {
                    Text(
                        "UNDO IT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Danger,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmUndo = false }) {
                    Text("KEEP IT", style = MaterialTheme.typography.labelSmall)
                }
            }
        )
    }
}

@Composable
private fun ResultRow(label: String, value: String, good: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(7.dp)
                    .background(if (good) Moss else Amber, CircleShape)
            )
            Spacer(Modifier.width(9.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge.copy(color = Ink)
            )
        }
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (good) Moss else Amber,
                fontWeight = FontWeight.Medium
            )
        )
    }
}
