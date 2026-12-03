package app.pelobreak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.pelobreak.data.Endpoint
import app.pelobreak.data.EndpointKind
import app.pelobreak.data.PlainPortResult
import app.pelobreak.data.Screen
import app.pelobreak.data.UiState

/**
 * Two states, one action each. While searching, there is nothing to configure: the scan
 * starts on arrival and a lone bike connects itself. Once connected, the whole setup is
 * one button — everything else on this screen is either a fallback or a way to see more.
 */
@Composable
fun ConnectScreen(vm: PeloBreakViewModel) {
    val ui = vm.ui
    val busy = ui.busy != null

    ManualScaffold(
        step = Screen.CONNECT,
        title = if (ui.connected) "Your bike," else "Finding",
        accent = if (ui.connected) "ready to go." else "your bike.",
        subtitle = if (ui.connected) {
            "Nothing has been changed yet. One tap does the usual setup, and the last screen undoes it."
        } else {
            "Phone and bike on the same Wi-Fi, bike screen awake. No codes or addresses to type — PeloBreak sorts that out."
        },
        connected = ui.connected,
        status = statusText(ui),
        onBack = vm::back,
        nextLabel = when {
            ui.connected -> "Set up my bike"
            ui.scanning -> "Looking…"
            else -> "Look again"
        },
        nextEnabled = if (ui.connected) !busy && !ui.install.running else !ui.scanning && !busy,
        busy = busy,
        onNext = { if (ui.connected) vm.setUpEverything() else vm.scan() }
    ) {
        if (ui.connected) ConnectedContent(ui, vm) else SearchingContent(ui, vm)
    }
}

@Composable
private fun ConnectedContent(ui: UiState, vm: PeloBreakViewModel) {
    val info = ui.bikeInfo ?: return

    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(Moss, CircleShape))
            Spacer(Modifier.width(7.dp))
            SectionLabel("Connected", Moss)
            Spacer(Modifier.weight(1f))
            Pill("Ready", Moss)
        }
        Spacer(Modifier.height(8.dp))
        Text(info.model, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(2.dp))
        Text("Android ${info.androidVersion}", style = MaterialTheme.typography.bodyMedium)
        if (info.has("dev.digitalducktape.openride.real") || info.has("com.spop.poverlay")) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (info.has("dev.digitalducktape.openride.real")) Pill("OpenRide already here", Moss)
                if (info.has("com.spop.poverlay")) Pill("Grupetto already here", Moss)
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    SectionLabel("What one tap does")
    Spacer(Modifier.height(6.dp))
    val openRideHere = info.has("dev.digitalducktape.openride.real")
    val grupettoHere = info.has("com.spop.poverlay")
    Text(
        when {
            openRideHere && grupettoHere ->
                "Both apps are already on the bike, so nothing is sent again. One tap pauses Peloton's update services so a firmware push cannot undo it."
            openRideHere || grupettoHere ->
                "Sends only the app the bike does not have yet, and pauses Peloton's update services so a firmware push cannot undo it."
            else ->
                "Installs OpenRide and Grupetto, and pauses Peloton's update services so a firmware push cannot undo it."
        },
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(6.dp))
    Text(
        if (info.hasOtherHome) {
            "It also turns Peloton's own app off — the bike already starts into something else, so nothing is left blank."
        } else {
            "It leaves Peloton's own app on, because that is what the bike starts into; turning it off now would leave a blank screen. OpenRide's own switch for the home screen is the one step it cannot do for you."
        },
        style = MaterialTheme.typography.bodyMedium
    )

    Spacer(Modifier.height(16.dp))
    AfterRestart(ui, vm)

    Spacer(Modifier.height(16.dp))
    SecondaryButton(
        text = "Choose the apps myself",
        onClick = { vm.go(Screen.APPS) },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(6.dp))
    // Reading the bike is always safe, so this sits next to the setup rather than behind
    // a menu: it is the first thing to tap when something has stopped working.
    TextButton(onClick = vm::openHealth) {
        Text(
            "CHECK MY BIKE",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Ink,
                fontWeight = FontWeight.Bold
            )
        )
    }

    Spacer(Modifier.height(6.dp))
    TextButton(onClick = vm::forgetBike) {
        Text(
            "FORGET THIS BIKE",
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
    }
}

/** Whether the bike keeps its connection after a restart, in one sentence and no jargon. */
@Composable
private fun AfterRestart(ui: UiState, vm: PeloBreakViewModel) {
    val result: PlainPortResult? = ui.plainPort
    if (!ui.plainPortChecking && result == null) return

    val accepted = result?.accepted == true
    Panel(
        borderColor = when {
            accepted -> Moss.copy(alpha = 0.55f)
            result != null -> Amber.copy(alpha = 0.55f)
            else -> Line
        },
        background = when {
            accepted -> Color(0xFFEDF2E9)
            result != null -> Color(0xFFFBF1DF)
            else -> Paper2
        }
    ) {
        SectionLabel(
            "After a restart",
            if (accepted) Moss else Amber
        )
        Spacer(Modifier.height(5.dp))
        Text(
            when {
                ui.plainPortChecking ->
                    "Asking the bike whether it will remember this connection…"
                accepted ->
                    "This bike remembers it. If it restarts, one Allow tap on its screen is all it takes — no code, no cable."
                else ->
                    "This bike forgets the connection when it restarts. Come back to this screen and PeloBreak finds it again; if it does not show up, the cable brings it back in about ten seconds."
            },
            style = MaterialTheme.typography.bodyMedium
        )
        // The port is a lasting change, so the rider who would rather not have it has a
        // button for exactly that instead of undoing the setup to get rid of it.
        if (accepted) {
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Turn network debugging off",
                onClick = vm::turnOffPlainPort,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SearchingContent(ui: UiState, vm: PeloBreakViewModel) {
    var showAddress by remember { mutableStateOf(false) }

    if (ui.error != null) {
        MessageBanner(ui.error, true)
        Spacer(Modifier.height(12.dp))
    } else if (ui.notice != null) {
        MessageBanner(ui.notice, false)
        Spacer(Modifier.height(12.dp))
    }

    if (ui.scanning) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 1.5.dp,
                    color = Orange
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Looking for your bike", style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp))
                    Spacer(Modifier.height(2.dp))
                    Text("About ten seconds. Keep the bike's screen awake.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = Orange,
                trackColor = Line
            )
        }
        Spacer(Modifier.height(12.dp))
    }

    // One row per address: a bike often advertises several ports across its interfaces,
    // and six identical rows were worse than useless.
    val bikes = ui.endpoints
        .filter { it.peloton != false }
        .groupBy { it.host to it.kind }
        .map { (_, same) ->
            same.sortedWith(compareBy({ it.peloton != true }, { !it.classic }, { it.port })).first()
        }
        .sortedWith(
            compareBy(
                { !it.looksPeloton },
                { it.peloton != true },
                { it.host.substringAfterLast('.').toIntOrNull() ?: 0 }
            )
        )

    if (bikes.isNotEmpty()) {
        SectionLabel("On this Wi-Fi")
        Spacer(Modifier.height(6.dp))
        bikes.forEach { endpoint ->
            BikeRow(endpoint) { vm.connectEndpoint(endpoint) }
            Spacer(Modifier.height(6.dp))
        }
    }

    // “Use the cable” used to live only in the panel below, which appears when the scan
    // found nothing at all. One unrelated device on the Wi-Fi — a camera, a printer,
    // another Peloton — fills that list, hides the panel, and takes the only way into a
    // bike with no wireless screen with it. So the cable keeps its own line whenever the
    // list is populated.
    if (!ui.scanning && bikes.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = vm::openUsbBootstrap, modifier = Modifier.fillMaxWidth()) {
            Text(
                "BIKE WITHOUT WIRELESS? USE THE CABLE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Ink
            )
        }
    }

    if (ui.needsCode) {
        Spacer(Modifier.height(6.dp))
        PairingPanel(ui, vm)
    }

    // The cable, the manual address and the bike-side steps answer one case: the scan
    // ended and nothing answered. While it is still looking, or a bike is listed, none
    // of them is the next thing to do.
    if (!ui.scanning && bikes.isEmpty()) {
        Spacer(Modifier.height(16.dp))
        Panel(borderColor = Amber.copy(alpha = 0.55f), background = Color(0xFFFBF1DF)) {
            SectionLabel("Nothing showed up?", Amber)
            Spacer(Modifier.height(5.dp))
            Text(
                "On the bike, tap the very top or bottom-right corner of the screen, then Settings → System → About tablet → tap Build number seven times. Go back to Developer options and switch on USB debugging. Bikes on Android 11 also have a Wireless debugging switch — turn that on too.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "The original Bike and Bike+ have no wireless screen at all. They need the cable once, and this does that part from the phone.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Use the cable",
                onClick = vm::openUsbBootstrap,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { showAddress = !showAddress }) {
                Text(
                    if (showAddress) "HIDE THE ADDRESS" else "TYPE THE ADDRESS INSTEAD",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Ink
                )
            }
            if (showAddress) {
                Field(
                    label = "Bike's IP address",
                    value = ui.host,
                    onValueChange = vm::updateHost,
                    placeholder = "192.168.1.42",
                    keyboardType = KeyboardType.Decimal
                )
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = "Connect",
                    onClick = vm::connect,
                    enabled = !ui.scanning && ui.host.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PairingPanel(ui: UiState, vm: PeloBreakViewModel) {
    val busy = ui.busy != null

    Panel(
        borderColor = Orange.copy(alpha = 0.45f),
        background = Color(0xFFFBF1DF)
    ) {
        SectionLabel("The bike wants a code", Orange)
        Spacer(Modifier.height(5.dp))
        Text(
            if (ui.pairingPort.isBlank()) {
                "Open Settings → Wireless debugging on the bike and tap “Pair device with pairing code”. PeloBreak fills the address in the moment that window appears."
            } else {
                "Type the six digits the bike is showing. The address is already filled in for you."
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(10.dp))
        Field(
            label = "Six digits",
            value = ui.code,
            onValueChange = vm::updateCode,
            placeholder = "000000",
            keyboardType = KeyboardType.NumberPassword
        )
        Spacer(Modifier.height(10.dp))
        PrimaryButton(
            text = "Connect",
            onClick = vm::pairAndConnect,
            enabled = !busy && ui.pairingPort.isNotBlank() && ui.code.length == 6,
            busy = ui.busy == "Pairing",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "A code is only asked for when the bike's simpler connection is off. Type the six digits and PeloBreak connects for good.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/**
 * What the network alone can tell us. A bike that has not approved this phone will not
 * answer a shell command, but it often broadcasts its own name, and that is worth using.
 */
private val Endpoint.looksPeloton: Boolean
    get() = peloton == true ||
        model?.contains("peloton", ignoreCase = true) == true ||
        name.contains("peloton", ignoreCase = true) ||
        name.contains("pltn", ignoreCase = true)

@Composable
private fun BikeRow(endpoint: Endpoint, onClick: () -> Unit) {
    val pairing = endpoint.kind == EndpointKind.PAIRING
    val title = when {
        pairing -> "The bike is showing six digits"
        !endpoint.model.isNullOrBlank() -> endpoint.model
        endpoint.peloton == true -> "Peloton bike"
        // A broadcast name is a better label than an address, when there is one.
        endpoint.looksPeloton -> endpoint.name.trim()
        // Otherwise the address is the only honest label — and the only way to tell rows apart.
        else -> "Device at ${endpoint.host}"
    }
    val badge = when {
        pairing -> "Tap to pair" to Orange
        endpoint.classic -> "No code" to Moss
        endpoint.looksPeloton -> "Peloton" to Moss
        else -> "Device" to Muted
    }

    Row(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Line, CardShape)
            .background(Paper2, CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .background(if (pairing) Orange else Moss, CircleShape)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = Ink
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                if (pairing) "Pairing window is open · ${endpoint.host}" else "${endpoint.host} · tap to connect",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Muted
                )
            )
        }
        Pill(badge.first, badge.second)
        Spacer(Modifier.width(8.dp))
        Text(
            if (pairing) "PAIR →" else "CONNECT →",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Ink,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun MessageBanner(text: String, error: Boolean) {
    Panel(
        borderColor = if (error) Danger.copy(alpha = 0.45f) else Line,
        background = if (error) Color(0xFFFBEBE7) else Paper2
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                if (error) "!" else "i",
                modifier = Modifier.width(20.dp),
                style = MaterialTheme.typography.titleLarge.copy(
                    color = if (error) Danger else Moss,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium.copy(color = Ink)
            )
        }
    }
}
