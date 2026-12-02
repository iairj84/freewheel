package app.freewheel.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.freewheel.data.EventLevel
import app.freewheel.data.HomeApp
import app.freewheel.data.Screen
import app.freewheel.data.UiState
import kotlin.math.roundToInt

@Composable
fun InstallScreen(vm: FreewheelViewModel) {
    val ui = vm.ui
    val install = ui.install
    val running = install.running
    val failed = install.error != null
    val done = install.done

    ManualScaffold(
        step = Screen.INSTALL,
        title = when {
            done -> "All done."
            failed -> "That stopped"
            running -> "Handing it"
            else -> "Ready when"
        },
        accent = when {
            done -> "Ride soon."
            failed -> "early."
            running -> "over."
            else -> "you are."
        },
        subtitle = when {
            done -> "The apps are on the bike. Nothing else changed unless you choose it on the next screen."
            failed -> "The bike is still usable. Fix the problem below, then try the same batch again."
            running -> "Keep Freewheel open and the bike awake. This usually takes a couple of minutes."
            else -> null
        },
        connected = ui.connected,
        status = statusText(ui),
        onBack = if (running) null else vm::back,
        nextLabel = when {
            done -> "Finish setup"
            failed && install.ownApk -> "Back to the apps"
            failed -> "Try again"
            else -> "Installing…"
        },
        nextEnabled = done || failed,
        busy = running,
        onNext = {
            when {
                done -> vm.go(Screen.DONE)
                install.ownApk -> vm.go(Screen.APPS)
                failed -> vm.startInstall()
                else -> vm.go(Screen.DONE)
            }
        }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(Ink)
                .padding(horizontal = 16.dp, vertical = 15.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    if (install.progress > 0f || done) {
                        "${(install.progress * 100f).roundToInt()}%"
                    } else {
                        "00%"
                    },
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = Paper2,
                        fontSize = 52.sp,
                        fontStyle = FontStyle.Italic
                    )
                )
                Spacer(Modifier.weight(1f))
                Text(
                    if (running) "WORKING" else if (done) "COMPLETE" else "PAUSED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (done) Paper2 else Orange,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { install.progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = if (failed) Danger else Orange,
            trackColor = Line
        )
        Spacer(Modifier.height(8.dp))
        Text(
            install.stage.ifBlank { "Waiting to start" },
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                color = Ink
            )
        )

        Spacer(Modifier.height(16.dp))
        SectionLabel("Transfer log")
        Spacer(Modifier.height(6.dp))
        InstallLog(ui)
        ShareLogButton(vm, Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))

        if (failed) {
            MessageBanner(install.error ?: "The install stopped.", true)
            Spacer(Modifier.height(10.dp))

            val offer = install.replaceWith
            if (offer != null) {
                Panel(
                    borderColor = Amber.copy(alpha = 0.55f),
                    background = Color(0xFFFBF1DF)
                ) {
                    SectionLabel("A different copy is on the bike", Amber)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "${offer.name} is already installed from another source. Android will not replace an app signed by another key, so the old copy has to go first — and its own settings, profiles and history on the bike go with it. Everything else on the bike is untouched.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        text = "Remove it and install the new one",
                        onClick = vm::replaceIncompatible,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (install.skipped.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "${install.skipped.joinToString(" and ")} did not go on. Everything else did, and this last screen will show exactly what is on the bike.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    text = "Finish without ${install.skipped.joinToString(" and ")}",
                    onClick = vm::continueAfterSkips,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(
                "Apps already installed stay on the bike. Freewheel will skip finished downloads and resend the rest.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else if (done) {
            Panel {
                SectionLabel(
                    if (ui.installedApps.isEmpty()) {
                        "Everything is in place"
                    } else {
                        "${ui.installedApps.joinToString(" and ")} installed"
                    },
                    Moss
                )
                if (ui.installedApps.contains("OpenRide")) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        if (ui.homeSetTo != null || ui.bikeInfo?.homePackage == HomeApp.PACKAGE) {
                            "${HomeApp.LABEL} is the bike's home screen now: the time, and a tile for every app on it. Press Home on the bike to see it."
                        } else {
                            "The bike keeps the home screen it already had. ${HomeApp.LABEL} — the time and a tile for every app — can be added from the apps screen whenever you want it."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            Text(
                "Do not lock the bike or let it sleep. If the screen goes dark, wake it and keep this phone on the same Wi-Fi.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun InstallLog(ui: UiState) {
    val scroll = rememberScrollState()
    val events = ui.install.events

    LaunchedEffect(events.size) {
        if (events.isNotEmpty()) {
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(MossDeep)
            .heightIn(min = 180.dp, max = 280.dp)
            .verticalScroll(scroll)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        if (events.isEmpty()) {
            Text(
                "freewheel@phone:~$ waiting for the bike",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    color = Paper2.copy(alpha = 0.55f),
                    fontSize = 11.sp
                )
            )
        } else {
            events.forEach { event ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text(
                        when (event.level) {
                            EventLevel.OK -> "✓"
                            EventLevel.ERROR -> "!"
                            EventLevel.INFO -> "›"
                        },
                        modifier = Modifier.width(16.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = when (event.level) {
                                EventLevel.OK -> Color(0xFF9BD3AE)
                                EventLevel.ERROR -> Color(0xFFF09A82)
                                EventLevel.INFO -> Paper2.copy(alpha = 0.55f)
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        event.message,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            color = if (event.level == EventLevel.ERROR) {
                                Color(0xFFF09A82)
                            } else {
                                Paper2
                            },
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "freewheel@phone:~$ ${if (ui.install.running) "…" else "_"}",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                color = Paper2.copy(alpha = 0.4f),
                fontSize = 11.sp
            )
        )
    }
}
