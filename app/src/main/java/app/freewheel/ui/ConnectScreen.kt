package app.freewheel.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.freewheel.data.Endpoint
import app.freewheel.data.EndpointKind
import app.freewheel.data.PlainPortResult
import app.freewheel.data.Screen
import app.freewheel.data.UiState

@Composable
fun ConnectScreen(vm: FreewheelViewModel) {
    val ui = vm.ui

    ManualScaffold(
        step = Screen.CONNECT,
        title = if (ui.connected) "Meet your" else "Find your",
        accent = if (ui.connected) "bike." else "bike on Wi-Fi.",
        subtitle = if (ui.connected) {
            "This is what Freewheel sees. Nothing has been changed yet."
        } else {
            "Same Wi-Fi, screen awake. Tap the bike you find — most bikes need nothing typed at all."
        },
        connected = ui.connected,
        status = statusText(ui),
        onBack = vm::back,
        nextLabel = "Choose apps",
        nextEnabled = ui.connected,
        busy = ui.busy != null,
        onNext = { vm.go(Screen.APPS) }
    ) {
        if (ui.connected) {
            ConnectedContent(ui, vm)
        } else {
            ConnectionForm(ui, vm)
        }
    }
}

@Composable
private fun ConnectedContent(ui: UiState, vm: FreewheelViewModel) {
    val info = ui.bikeInfo ?: return

    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(Moss, CircleShape)
            )
            Spacer(Modifier.width(7.dp))
            SectionLabel("Connected", Moss)
            Spacer(Modifier.weight(1f))
            Pill("ADB", Moss)
        }
        Spacer(Modifier.height(8.dp))
        Text(info.model, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(2.dp))
        Text(
            "Android ${info.androidVersion} · SDK ${info.sdk}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Line)
        LabelValue("Address", "${ui.host}:${ui.port}")
        LabelValue("Build", info.build)
        LabelValue("Home app", info.homeApp)
        if (info.storageTotalGb != null) {
            LabelValue(
                "Storage",
                "${info.storageUsedGb} of ${info.storageTotalGb} GB used"
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (info.has("dev.digitalducktape.openride.real")) Pill("OpenRide", Moss)
        if (info.has("com.spop.poverlay")) Pill("Grupetto", Moss)
        if (info.corePresent.isNotEmpty()) Pill("Peloton app present", Orange)
        if (info.updatersPresent.isNotEmpty()) Pill("Updater present", Amber)
    }

    Spacer(Modifier.height(12.dp))
    PlainPortPanel(ui.plainPortChecking, ui.plainPort, vm)

    Spacer(Modifier.height(18.dp))
    SectionLabel("What happens next")
    Spacer(Modifier.height(6.dp))
    Text(
        "Pick apps, send them over Wi-Fi, then decide whether to turn off Peloton's own app and update services. You can undo both from the last screen.",
        style = MaterialTheme.typography.bodyLarge
    )

    Spacer(Modifier.height(14.dp))
    OutlinedButton(
        onClick = { vm.go(Screen.DONE) },
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(2.dp),
        border = BorderStroke(1.dp, LineDark),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
    ) {
        Text(
            "SKIP AHEAD — JUST TURN THINGS OFF",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        )
    }

    Spacer(Modifier.height(18.dp))
    TextButton(onClick = vm::forgetBike) {
        Text(
            "FORGET THIS BIKE",
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
    }
}

/**
 * Whether the bike will keep port 5555 after a reboot. The app asks on every successful
 * connection, so this is a report of what the bike just said, not a preference.
 */
@Composable
private fun PlainPortPanel(
    checking: Boolean,
    result: PlainPortResult?,
    vm: FreewheelViewModel
) {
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(
                "Plain port after a reboot",
                if (accepted) Moss else Amber
            )
            Spacer(Modifier.weight(1f))
            when {
                checking -> Pill("Checking", Amber)
                accepted -> Pill("No code", Moss)
                result != null -> Pill("Refused", Orange)
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            when {
                checking ->
                    "Asking the bike to keep its plain debugging port, 5555, after a reboot…"
                accepted ->
                    "The bike accepted it. Port 5555 comes back with the bike at boot, so after a restart you connect with an Allow tap — no code, no cable."
                else -> {
                    val why = result?.detail?.takeIf { it.isNotBlank() }
                        ?: "it gave no reason"
                    "The bike refused it — $why. Android therefore still drops Wi-Fi debugging when the bike restarts, and the plain port with it. The cable step writes it again in seconds: after that, a reboot just means repeating the cable."
                }
            },
            style = MaterialTheme.typography.bodyMedium
        )
        if (!checking && result != null && !accepted) {
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Use the cable",
                onClick = vm::openUsbBootstrap,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ConnectionForm(ui: UiState, vm: FreewheelViewModel) {
    val busy = ui.busy != null

    if (ui.error != null) {
        MessageBanner(ui.error, true)
        Spacer(Modifier.height(12.dp))
    } else if (ui.notice != null) {
        MessageBanner(ui.notice, false)
        Spacer(Modifier.height(12.dp))
    }

    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Find it")
            Spacer(Modifier.weight(1f))
            if (ui.scanning) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.5.dp,
                    color = Orange
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            "Freewheel checks every address on this Wi-Fi, asks each one what it is, then keeps listening while this screen is open. It tries the bike's plain debugging port first, which only needs an Allow tap on the bike — a code appears only when that port is off.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = if (ui.scanning) "Scanning…" else "Scan this Wi-Fi",
            onClick = vm::scan,
            enabled = !busy && !ui.scanning,
            busy = ui.scanning,
            modifier = Modifier.fillMaxWidth()
        )
        if (ui.scanning) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = Orange,
                trackColor = Line
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    Panel(borderColor = Amber.copy(alpha = 0.55f), background = Color(0xFFFBF1DF)) {
        SectionLabel("Nothing to pair with?", Amber)
        Spacer(Modifier.height(5.dp))
        Text(
            "Bike and Bike+ have no pairing-code screen, so they never appear here until Wi-Fi debugging is switched on through the USB port once. A USB-C to micro-B data cable and this phone do it — no computer.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "Use the cable",
            onClick = vm::openUsbBootstrap,
            modifier = Modifier.fillMaxWidth()
        )
    }

    val bikes = ui.endpoints.filter { it.peloton == true }
        .sortedWith(compareBy({ !it.classic }, { it.port }))
    val unconfirmed = ui.endpoints.filter { it.peloton == null }
        .sortedWith(compareBy({ !it.classic }, { it.port }))
    val hidden = ui.endpoints.count { it.peloton == false }
    // A bike that has not approved this phone cannot identify itself, so those stay
    // visible until at least one confirmed bike is on screen.
    val showUnconfirmed = bikes.isEmpty()

    if (bikes.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SectionLabel("Bikes on this Wi-Fi")
        Spacer(Modifier.height(6.dp))
        bikes.forEach { endpoint ->
            EndpointRow(endpoint, onClick = { vm.connectEndpoint(endpoint) })
            Spacer(Modifier.height(6.dp))
        }
    }

    if (showUnconfirmed && unconfirmed.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SectionLabel("Found on this network")
        Spacer(Modifier.height(5.dp))
        Text(
            "These answer Android debugging but have not approved this phone, so they cannot say what they are yet.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(6.dp))
        unconfirmed.forEach { endpoint ->
            EndpointRow(endpoint, onClick = { vm.connectEndpoint(endpoint) })
            Spacer(Modifier.height(6.dp))
        }
    }

    if (hidden > 0) {
        Spacer(Modifier.height(4.dp))
        Text(
            "$hidden other ${if (hidden == 1) "device" else "devices"} on this Wi-Fi answered but ${if (hidden == 1) "is" else "are"} not a Peloton, so ${if (hidden == 1) "it is" else "they are"} hidden.",
            style = MaterialTheme.typography.bodySmall.copy(color = Muted)
        )
    }

    if (ui.needsCode) {
        Spacer(Modifier.height(12.dp))
        PairingPanel(ui, vm)
    }

    Spacer(Modifier.height(18.dp))
    SectionLabel("By address")
    Spacer(Modifier.height(5.dp))
    Text(
        "Only if the scan finds nothing. The port stays at 5555 unless the bike advertised another one.",
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(Modifier.height(12.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Field(
            label = "Bike IP address",
            value = ui.host,
            onValueChange = vm::updateHost,
            placeholder = "192.168.1.42",
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.weight(2f)
        )
        Field(
            label = "Port",
            value = ui.port,
            onValueChange = vm::updatePort,
            placeholder = "5555",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(14.dp))
    PrimaryButton(
        text = "Connect",
        onClick = vm::connect,
        enabled = !busy && ui.host.isNotBlank(),
        busy = ui.busy == "Connecting",
        modifier = Modifier.fillMaxWidth()
    )

    if (ui.savedBike != null) {
        Spacer(Modifier.height(18.dp))
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Last connected")
                Spacer(Modifier.weight(1f))
                Pill("Saved")
            }
            Spacer(Modifier.height(6.dp))
            Text(ui.savedBike.model, style = MaterialTheme.typography.titleLarge)
            Text(
                "${ui.savedBike.host}:${ui.savedBike.port}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            )
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = "Connect to this bike",
                onClick = vm::connectSaved,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            )
            if (ui.tcpipBefore) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Set this bike up over the cable before? Android forgets Wi-Fi mode when the bike reboots, so if it will not answer, repeat the cable step.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(6.dp))
                SecondaryButton(
                    text = "Repeat the cable step",
                    onClick = vm::openUsbBootstrap,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    Spacer(Modifier.height(18.dp))
    Panel(borderColor = Line) {
        SectionLabel("Why a code sometimes appears")
        Spacer(Modifier.height(5.dp))
        Text(
            "Turning on debugging on the bike is usually enough: Freewheel connects and Android shows an “Allow USB debugging?” dialog on the bike — tick “Always allow” and tap Allow. That dialog is the only approval most bikes need.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Android 11's wireless debugging replaces that dialog with a six-digit code. Freewheel only asks for one after the plain port has failed to answer, and it fills in the bike's pairing address by itself, so the code is the only thing left to type — and only while that dialog is open.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun PairingPanel(ui: UiState, vm: FreewheelViewModel) {
    val busy = ui.busy != null

    Panel(
        borderColor = Orange.copy(alpha = 0.45f),
        background = Color(0xFFFBF1DF)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Pairing code", Orange)
            Spacer(Modifier.weight(1f))
            if (ui.pairingPort.isNotBlank()) {
                Pill("Port ${ui.pairingPort}", Orange)
            } else {
                Pill("Listening", Amber)
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            if (ui.pairingPort.isBlank()) {
                "On the bike, open Settings → Wireless debugging → “Pair device with pairing code”. Freewheel is listening on this Wi-Fi and fills the address in the moment that dialog opens."
            } else {
                "The bike's pairing address is filled in. Type the six digits shown on the bike's screen."
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(10.dp))
        Field(
            label = "Six-digit code",
            value = ui.code,
            onValueChange = vm::updateCode,
            placeholder = "000000",
            keyboardType = KeyboardType.NumberPassword
        )
        Spacer(Modifier.height(10.dp))
        PrimaryButton(
            text = "Pair and connect",
            onClick = vm::pairAndConnect,
            enabled = !busy && ui.pairingPort.isNotBlank() && ui.code.length == 6,
            busy = ui.busy == "Pairing",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Codes come from Android 11's wireless debugging, and only because the bike's plain port is off. The cable step switches that port on once: after it, a connection needs an Allow tap and nothing typed. Android drops Wi-Fi debugging when the bike reboots, and the same step brings it back.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton(
            text = "Use the cable instead",
            onClick = vm::openUsbBootstrap,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EndpointRow(endpoint: Endpoint, onClick: () -> Unit) {
    val pairing = endpoint.kind == EndpointKind.PAIRING
    val title = when {
        pairing -> "Waiting for a code"
        endpoint.peloton == true -> endpoint.model?.takeIf { it.isNotBlank() } ?: "Peloton bike"
        endpoint.peloton == false -> endpoint.model?.takeIf { it.isNotBlank() } ?: "Another Android device"
        else -> "Android device"
    }
    val badge = when {
        pairing -> "Pair" to Orange
        endpoint.classic -> "No code" to Moss
        endpoint.peloton == true -> "Peloton" to Moss
        else -> "ADB" to Muted
    }
    Row(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Line, RoundedCornerShape(2.dp))
            .background(Paper2)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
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
                "${endpoint.host}:${endpoint.port}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Muted
                )
            )
            if (endpoint.classic) {
                Text(
                    "Plain port — tap Allow on the bike, no code.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = Moss)
                )
            }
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
private fun LabelValue(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label.uppercase(),
            modifier = Modifier.width(92.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
        Text(
            value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                color = Ink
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
