package app.freewheel.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.freewheel.data.BikeChoice
import app.freewheel.data.Screen
import app.freewheel.data.UiState

@Composable
fun WelcomeScreen(vm: FreewheelViewModel) {
    val ui = vm.ui

    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "FREEWHEEL",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = Ink
                )
            )
            Spacer(Modifier.weight(1f))
            Pill("Phone only", Orange)
        }

        Spacer(Modifier.height(34.dp))
        Text("Your bike.", style = MaterialTheme.typography.displayLarge)
        Text("Your phone.", style = MaterialTheme.typography.displayLarge)
        Text(
            "Your rules.",
            style = MaterialTheme.typography.displayLarge.copy(
                color = Orange,
                fontStyle = FontStyle.Italic
            )
        )

        Spacer(Modifier.height(18.dp))
        Text(
            "Freewheel talks to your Peloton over Wi-Fi. It pairs, installs free open-source apps, and keeps a way back — with no computer, no terminal and no subscription.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(22.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .border(1.dp, Line, RoundedCornerShape(2.dp))
                .background(Paper2)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            BikeGlyph(Modifier.fillMaxWidth().height(180.dp))
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Pill("No root")
            Pill("No account")
            Pill("No PC needed*", Moss)
        }

        Spacer(Modifier.height(28.dp))
        Fact("01", "One phone", "Scan, pair, install and restore from the device in your hand.")
        Fact("02", "Reversible", "Every app and service is journaled. Restore turns the bike back over to Peloton.")
        Fact("03", "Two apps deep", "OpenRide gives you a ride screen. Grupetto puts the numbers over anything else.")

        Spacer(Modifier.height(22.dp))
        if (ui.update.available || ui.update.message != null || ui.update.error != null) {
            UpdateCard(vm)
            Spacer(Modifier.height(12.dp))
        }
        PrimaryButton(
            text = "Start the setup",
            onClick = { vm.go(Screen.PREPARE) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        Text(
            "*Fully phone-only on bikes with Wireless debugging (Android 11). Original Bike and Bike+ have no pairing-code screen, so they need one computer step to switch Wi-Fi debugging on. Freewheel walks you through it.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun Fact(number: String, title: String, body: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp)
    ) {
        HorizontalDivider(color = Line)
        Spacer(Modifier.height(11.dp))
        Row(verticalAlignment = Alignment.Top) {
            Text(
                number,
                modifier = Modifier.width(32.dp),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Orange,
                    fontWeight = FontWeight.Bold
                )
            )
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp)
                )
                Spacer(Modifier.height(2.dp))
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun PrepareScreen(vm: FreewheelViewModel) {
    val ui = vm.ui
    val bike = ui.bike

    ManualScaffold(
        step = Screen.PREPARE,
        title = "Wake up the",
        accent = "developer menu.",
        subtitle = "This is the only part Peloton hides. You tap the bike; Freewheel does the rest.",
        connected = ui.connected,
        status = statusText(ui),
        onBack = vm::back,
        nextLabel = "I've done this",
        nextEnabled = true,
        busy = false,
        onNext = { vm.go(Screen.CONNECT) }
    ) {
        SectionLabel("Your bike")
        Spacer(Modifier.height(8.dp))
        BikeChoice.entries.forEach { choice ->
            BikeCard(
                choice = choice,
                selected = bike == choice,
                onClick = { vm.chooseBike(choice) }
            )
            Spacer(Modifier.height(7.dp))
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("On the bike screen")
        Spacer(Modifier.height(4.dp))
        StepRow("01", "Open the hidden Settings app", "Tap the very top or bottom-right corner of the bike screen, then choose Settings.")
        StepRow("02", "Find About tablet", "Go to Device Settings → System → About tablet.")
        StepRow("03", "Unlock Developer options", "Tap Build number seven times. Enter the bike PIN if it asks.")
        StepRow("04", "Turn on USB debugging", "Go back to System → Developer options and switch on USB debugging. Turn off “Verify apps over USB” if you see it.")
        if (bike.wireless) {
            StepRow(
                "05",
                "Turn on Wireless debugging",
                "Switch it on, tap the words “Wireless debugging”, then “Pair device with pairing code”. Leave that dialog open."
            )
        }

        Spacer(Modifier.height(16.dp))
        if (bike.wireless) {
            Panel {
                SectionLabel("Good to know", Moss)
                Spacer(Modifier.height(5.dp))
                Text(
                    "The bike and this phone must be on the same Wi-Fi. Guest networks and some routers block pairing. The six-digit code expires after a couple of minutes.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            Panel(borderColor = Amber.copy(alpha = 0.55f), background = Color(0xFFFBF1DF)) {
                SectionLabel("One-time cable step", Amber)
                Spacer(Modifier.height(5.dp))
                Text(
                    "${bike.shortLabel} has no pairing-code screen, so Wi-Fi debugging has to be switched on through its USB port once. Plug a USB-C to micro-B data cable from this phone into the bike and Freewheel does it from here — no computer.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    text = "Open the cable step",
                    onClick = vm::openUsbBootstrap,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Already done this? Then continue — nothing to repeat until the bike reboots. The same screen has the two computer commands if you have no cable that carries data.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Panel(borderColor = Danger.copy(alpha = 0.35f), background = Color(0xFFFBEBE7)) {
            SectionLabel("Do not factory reset", Danger)
            Spacer(Modifier.height(5.dp))
            Text(
                "If a guide tells you to wipe the bike before connecting, close it. Try another USB cable first — charge-only cables are the usual culprit.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun BikeCard(choice: BikeChoice, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .border(1.dp, if (selected) Ink else Line, RoundedCornerShape(2.dp))
            .background(if (selected) Paper2 else Paper)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(44.dp)
                .background(if (selected) Orange else Color.Transparent)
        )
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(choice.label, style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp))
                Spacer(Modifier.weight(1f))
                Pill(choice.android, if (selected) Moss else Muted)
            }
            Spacer(Modifier.height(2.dp))
            Text(choice.summary, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .padding(top = 14.dp, end = 12.dp)
                .width(16.dp)
                .height(16.dp)
                .border(1.dp, if (selected) Moss else LineDark, CircleShape)
                .background(if (selected) Moss else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Text("✓", color = Paper2, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StepRow(number: String, title: String, body: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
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

fun statusText(ui: UiState): String = when {
    ui.bikeInfo != null -> ui.bikeInfo.model
    ui.busy != null -> ui.busy
    else -> "Not connected"
}
