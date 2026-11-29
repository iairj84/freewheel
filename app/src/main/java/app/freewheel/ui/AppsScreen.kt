package app.freewheel.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.freewheel.data.CatalogApp
import app.freewheel.data.ResolvedApp
import app.freewheel.data.Screen
import app.freewheel.data.UiState
import java.util.Locale

@Composable
fun AppsScreen(vm: FreewheelViewModel) {
    val ui = vm.ui
    val sdk = ui.bikeInfo?.sdk ?: 0
    val chosen = ui.catalog.count { resolved ->
        resolved.app.id in ui.selected && sdk >= resolved.app.minSdk
    }

    ManualScaffold(
        step = Screen.APPS,
        title = "Pack the bike",
        accent = "with good things.",
        subtitle = "These are the community's own releases. Freewheel checks GitHub for the newest build before it downloads.",
        connected = ui.connected,
        status = statusText(ui),
        onBack = vm::back,
        nextLabel = if (chosen == 0) "Install apps" else "Install $chosen ${if (chosen == 1) "app" else "apps"}",
        nextEnabled = chosen > 0 && !ui.catalogLoading,
        busy = false,
        onNext = vm::startInstall
    ) {
        if (ui.catalogLoading) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 1.5.dp,
                    color = Orange
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Checking the latest releases…",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (ui.catalogError != null) {
            MessageBanner(ui.catalogError, true)
            TextButton(onClick = vm::loadCatalog) {
                Text(
                    "TRY AGAIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = Orange
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        if (sdk in 1..28) {
            Panel(borderColor = Amber.copy(alpha = 0.5f), background = Color(0xFFFBF1DF)) {
                SectionLabel("Older Android", Amber)
                Spacer(Modifier.height(5.dp))
                Text(
                    "OpenRide needs Android 10 or newer, so it will be skipped on this bike. Grupetto still works, and the optional apps have older builds.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        SectionLabel("Choose what goes on")
        Spacer(Modifier.height(7.dp))

        ui.catalog.forEach { resolved ->
            val app = resolved.app
            val compatible = sdk == 0 || sdk >= app.minSdk
            AppCard(
                resolved = resolved,
                checked = app.id in ui.selected,
                compatible = compatible,
                installed = ui.bikeInfo?.has(app.packageId ?: "") == true,
                onToggle = { vm.toggleApp(app.id) }
            )
            Spacer(Modifier.height(8.dp))
        }

        if (ui.catalog.isEmpty() && !ui.catalogLoading && ui.catalogError == null) {
            Panel {
                Text(
                    "The catalog is empty. Reconnect to the bike and try again.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = Line)
        Spacer(Modifier.height(12.dp))

        val selectedApps = ui.catalog.filter { it.app.id in ui.selected }
        val total = selectedApps.sumOf { it.sizeBytes ?: 0L }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${selectedApps.size} selected",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp)
                )
                Text(
                    if (total > 0) "About ${formatBytes(total)} to download" else "Sizes are checked at download time",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Pill("Wi-Fi", Moss)
        }

        Spacer(Modifier.height(6.dp))
        TextButton(onClick = { vm.go(Screen.DONE) }, modifier = Modifier.fillMaxWidth()) {
            Text(
                "SKIP INSTALLING — GO TO CUSTOMIZE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Ink,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(Modifier.height(6.dp))
        Panel {
            SectionLabel("What Freewheel will do")
            Spacer(Modifier.height(5.dp))
            Text(
                "Download each APK to this phone, then hand it to the bike with adb. It grants Grupetto overlay permission so the numbers can float over other apps. Nothing is rooted.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AppCard(
    resolved: ResolvedApp,
    checked: Boolean,
    compatible: Boolean,
    installed: Boolean,
    onToggle: () -> Unit
) {
    val app = resolved.app
    val border = when {
        !compatible -> Line
        checked -> Ink
        else -> Line
    }

    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, border, RoundedCornerShape(2.dp))
            .background(if (checked && compatible) Paper2 else Paper)
            .clickable(enabled = compatible, onClick = onToggle)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
                    .border(1.dp, if (checked) Moss else LineDark)
                    .background(if (checked) Moss else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Text("✓", color = Paper2, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        app.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = if (compatible) Ink else Muted
                        )
                    )
                    Spacer(Modifier.width(7.dp))
                    if (app.core) Pill("Core", Orange)
                    if (installed) {
                        Spacer(Modifier.width(5.dp))
                        Pill("On bike", Moss)
                    }
                }
                Spacer(Modifier.height(1.dp))
                Text(
                    app.role.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (compatible) Orange else Muted,
                        fontStyle = FontStyle.Italic
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    app.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (compatible) InkSoft else Muted
                    )
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        resolved.version,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    )
                    if (resolved.sizeBytes != null) {
                        Text(
                            formatBytes(resolved.sizeBytes),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                        )
                    }
                    if (!compatible) {
                        Text(
                            "NEEDS ANDROID ${androidName(app.minSdk)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Danger,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun androidName(sdk: Int): String = when {
    sdk <= 26 -> "8"
    sdk == 27 || sdk == 28 -> "9"
    sdk == 29 -> "10"
    sdk == 30 -> "11"
    sdk == 31 || sdk == 32 -> "12"
    sdk == 33 -> "13"
    sdk >= 34 -> "14+"
    else -> "$sdk"
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "unknown size"
    val mb = bytes / 1024.0 / 1024.0
    return if (mb >= 100) {
        String.format(Locale.US, "%.0f MB", mb)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}
