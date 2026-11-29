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
import app.freewheel.data.BikeInfo
import app.freewheel.data.Endpoint
import app.freewheel.data.EndpointKind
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
            "Same Wi-Fi, screen awake. Android 11 bikes can pair with a six-digit code."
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
        if (info.updatersPresent.isNotEmpty()) Pill("Updater present", Amber)
    }

    Spacer(Modifier.height(18.dp))
    SectionLabel("What happens next")
    Spacer(Modifier.height(6.dp))
    Text(
        "Pick apps, send them over Wi-Fi, then decide whether to pause Peloton's update services. You can undo both from the last screen.",
        style = MaterialTheme.typography.bodyLarge
    )

    Spacer(Modifier.height(22.dp))
    TextButton(onClick = vm::forgetBike) {
        Text(
            "FORGET THIS BIKE",
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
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
            "Freewheel listens for Android debugging and checks every address on this Wi-Fi.",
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

    if (ui.endpoints.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SectionLabel("Found on this network")
        Spacer(Modifier.height(6.dp))
        ui.endpoints.forEach { endpoint ->
            EndpointRow(endpoint, onClick = { vm.useEndpoint(endpoint) })
            Spacer(Modifier.height(6.dp))
        }
    }

    Spacer(Modifier.height(18.dp))
    SectionLabel("Manual connection")
    Spacer(Modifier.height(5.dp))
    Text(
        "Both ports are on the bike's Wireless debugging screen. Pairing port lives in the pairing dialog; the connection port is on the main screen.",
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(Modifier.height(12.dp))

    Field(
        label = "Bike IP address",
        value = ui.host,
        onValueChange = vm::updateHost,
        placeholder = "192.168.1.42",
        keyboardType = KeyboardType.Decimal
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Field(
            label = "Connection port",
            value = ui.port,
            onValueChange = vm::updatePort,
            placeholder = "5555",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
        Field(
            label = "Pairing port",
            value = ui.pairingPort,
            onValueChange = vm::updatePairingPort,
            placeholder = "37xxx",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(10.dp))
    Field(
        label = "Six-digit pairing code",
        value = ui.code,
        onValueChange = vm::updateCode,
        placeholder = "000000",
        keyboardType = KeyboardType.NumberPassword
    )

    Spacer(Modifier.height(14.dp))
    PrimaryButton(
        text = "Pair and connect",
        onClick = vm::pairAndConnect,
        enabled = !busy &&
            ui.host.isNotBlank() &&
            ui.pairingPort.isNotBlank() &&
            ui.code.length == 6,
        busy = ui.busy == "Pairing",
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedButton(
        onClick = vm::connect,
        enabled = !busy && ui.host.isNotBlank(),
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(2.dp),
        border = BorderStroke(1.dp, LineDark),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
    ) {
        if (ui.busy == "Connecting") {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 1.5.dp,
                color = Ink
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            "CONNECT WITHOUT PAIRING",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        )
    }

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
        }
    }

    Spacer(Modifier.height(18.dp))
    Panel(borderColor = Line) {
        SectionLabel("On the bike screen")
        Spacer(Modifier.height(5.dp))
        Text(
            "Android will ask “Allow USB debugging?”. Tick “Always allow” and tap Allow. If nothing appears, wake the bike and try again — the dialog hides behind the screen.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun EndpointRow(endpoint: Endpoint, onClick: () -> Unit) {
    val pairing = endpoint.kind == EndpointKind.PAIRING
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
                if (pairing) "Pairing dialog" else "Debug connection",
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
        }
        Pill(if (pairing) "Pair" else "ADB", if (pairing) Orange else Moss)
        Spacer(Modifier.width(8.dp))
        Text(
            "USE →",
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
