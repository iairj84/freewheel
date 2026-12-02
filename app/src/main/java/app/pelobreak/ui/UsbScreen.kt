package app.pelobreak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.pelobreak.data.UsbStage
import app.pelobreak.data.UsbUi

/**
 * The one-time cable step, with the computer route kept underneath it for the phone
 * that cannot host USB, the cable that turns out to be charge-only, or a rider who
 * would simply rather use the laptop.
 */
@Composable
fun UsbScreen(vm: PeloBreakViewModel) {
    val usb = vm.ui.usb

    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "PELOBREAK",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = Ink
                )
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = vm::closeUsbBootstrap) {
                Text("CLOSE", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
        }
        HorizontalDivider(color = Line)
        Spacer(Modifier.height(20.dp))

        Text("The one-time", style = MaterialTheme.typography.displayLarge)
        Text(
            "cable step.",
            style = MaterialTheme.typography.displayLarge.copy(color = Orange, fontStyle = FontStyle.Italic)
        )

        Spacer(Modifier.height(14.dp))
        Text(
            "The original Bike and Bike+ have no wireless-debugging pairing screen, so Wi-Fi debugging can only be switched on through the USB port. Plug this phone into the bike and PeloBreak does it — no computer.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(18.dp))
        StatusPanel(usb, vm::startUsbBootstrap)

        if (usb.error != null) {
            Spacer(Modifier.height(12.dp))
            MessageBanner(usb.error, true)
            // A cable failure is the one thing here worth sending back: the report now
            // carries what the phone saw on the bus.
            Spacer(Modifier.height(6.dp))
            ShareLogButton(vm, Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("On the bike, first")
        Spacer(Modifier.height(4.dp))
        Step("01", "Unlock Developer options", "Tap the top corner of the bike screen → Settings → System → About tablet → tap Build number seven times. Enter the bike PIN if it asks.")
        Step("02", "Turn on USB debugging", "Back in System → Developer options, switch on USB debugging. If you see “Verify apps over USB”, turn it off.")
        Step("03", "Plug the cable in", "A USB-C to micro-B data cable, phone end in this phone, micro end in the bike. Charge-only cables look identical and will not work.")

        Spacer(Modifier.height(16.dp))
        SectionLabel("Then here")
        Spacer(Modifier.height(4.dp))
        Step("04", "Tap Enable Wi-Fi mode", "Android asks whether PeloBreak may use the cable — allow it.")
        Step("05", "Approve on the bike", "The bike shows “Allow USB debugging?”. Tick “Always allow”, then tap Allow. That one approval also covers every later Wi-Fi connection.")
        Step("06", "Unplug and let it scan", "When it says Wi-Fi mode is on, pull the cable out. The bike restarts its debugging bridge and PeloBreak finds it on this Wi-Fi.")

        Spacer(Modifier.height(18.dp))
        Panel(borderColor = Amber.copy(alpha = 0.55f), background = Color(0xFFFBF1DF)) {
            SectionLabel("Not permanent", Amber)
            Spacer(Modifier.height(5.dp))
            Text(
                "Wi-Fi mode is a setting Android forgets when the bike reboots. Once a Wi-Fi connection works, PeloBreak asks the bike to remember the port, and the Connect screen tells you whether it agreed. If it refused — or if the bike restarts before that — come back here and repeat the cable step. Everything PeloBreak installed stays put.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(18.dp))
        TextButton(onClick = vm::toggleUsbPcSteps, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (usb.showPcSteps) "HIDE THE COMPUTER STEPS" else "NO CABLE? DO IT FROM A COMPUTER",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Ink
            )
        }

        if (usb.showPcSteps) {
            Spacer(Modifier.height(6.dp))
            Panel {
                SectionLabel("From a computer")
                Spacer(Modifier.height(5.dp))
                Text(
                    "Platform tools on a Windows, macOS or Linux machine, the bike plugged into it, USB debugging on.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                CodeBlock("adb devices\nadb tcpip 5555")
                Spacer(Modifier.height(8.dp))
                Text(
                    "The bike answers “restarting in TCP mode port: 5555”. Unplug it and scan Wi-Fi from this phone. If adb reports no devices, install the bike's USB driver, or try another cable.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun StatusPanel(usb: UsbUi, onStart: () -> Unit) {
    Panel(
        borderColor = when (usb.stage) {
            UsbStage.DONE -> Moss.copy(alpha = 0.6f)
            UsbStage.FAILED -> Danger.copy(alpha = 0.4f)
            else -> Line
        },
        background = when (usb.stage) {
            UsbStage.DONE -> Color(0xFFEDF2E9)
            UsbStage.FAILED -> Color(0xFFFBEBE7)
            else -> Paper2
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(
                when (usb.stage) {
                    UsbStage.DONE -> "Wi-Fi mode is on"
                    UsbStage.FAILED -> "Not yet"
                    UsbStage.WAITING_FOR_APPROVAL -> "Look at the bike"
                    UsbStage.ENABLING_TCP, UsbStage.CONNECTING -> "Working"
                    UsbStage.IDLE -> "Ready when you are"
                },
                when (usb.stage) {
                    UsbStage.DONE -> Moss
                    UsbStage.FAILED -> Danger
                    else -> Orange
                }
            )
            Spacer(Modifier.weight(1f))
            if (usb.stage != UsbStage.IDLE) {
                Pill(usb.stage.name.replace('_', ' ').lowercase())
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            usb.message ?: when (usb.stage) {
                UsbStage.WAITING_FOR_APPROVAL ->
                    "The bike is showing “Allow USB debugging?”. Tick “Always allow” and tap Allow."
                UsbStage.ENABLING_TCP -> "Telling the bike to switch its debugging bridge to Wi-Fi…"
                UsbStage.CONNECTING -> "Talking to the bike over the cable…"
                UsbStage.DONE -> "Unplug the cable whenever you like."
                UsbStage.FAILED -> "Fix the point above, then try again."
                UsbStage.IDLE ->
                    "Plug the cable in first. Android only hands the connection over while something is physically attached."
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = when (usb.stage) {
                UsbStage.DONE -> "Wi-Fi mode on"
                UsbStage.FAILED -> "Try again"
                else -> if (usb.running) "Working…" else "Enable Wi-Fi mode"
            },
            onClick = onStart,
            enabled = !usb.running && usb.stage != UsbStage.DONE,
            busy = usb.running,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Step(number: String, title: String, body: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            number,
            modifier = Modifier.width(32.dp),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = Orange,
                fontStyle = FontStyle.Italic,
                fontSize = 20.sp
            )
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Ink
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
    HorizontalDivider(color = Line)
}
