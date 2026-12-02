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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import app.pelobreak.data.HealthItem
import app.pelobreak.data.HealthState

/**
 * A detour like the cable step, not a stage: it opens over whatever the rider was doing
 * and closing it puts them back there. The button only ever acts on what the check
 * marked, so a bike that is fine is read and left alone.
 */
@Composable
fun HealthScreen(vm: PeloBreakViewModel) {
    val ui = vm.ui
    val report = ui.health
    val busy = ui.healthBusy != null

    Scaffold(
        containerColor = Paper,
        topBar = {
            Column(Modifier.fillMaxWidth().background(Paper).statusBarsPadding()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "CHECK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = Ink
                        )
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = vm::closeHealth, enabled = !busy) {
                        Text("CLOSE", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
                HorizontalDivider(color = Line)
            }
        },
        bottomBar = {
            Column(Modifier.background(Paper).navigationBarsPadding()) {
                HorizontalDivider(color = Line)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = vm::checkHealth, enabled = !busy && !ui.healthChecking) {
                        Text(
                            "CHECK AGAIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Ink,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    PrimaryButton(
                        text = "Fix what's broken",
                        onClick = vm::repairHealth,
                        enabled = report != null && report.toFix.isNotEmpty() && !ui.healthChecking,
                        busy = busy
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Text("Is everything", style = MaterialTheme.typography.displayLarge)
            Text(
                "still in place?",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = Orange,
                    fontStyle = FontStyle.Italic
                )
            )
            Spacer(Modifier.height(14.dp))
            Text(
                when {
                    ui.healthChecking && report == null -> "Reading the bike — this asks it directly, so it takes a moment."
                    report == null -> "Nothing has been read yet."
                    report.allWell -> "Checked ${report.checked} things on ${report.model}. Nothing needs changing."
                    report.toFix.size == 1 -> "One thing on ${report.model} can be put right from here. Everything else is left exactly as it is."
                    else -> "${report.toFix.size} things on ${report.model} can be put right from here. Everything else is left exactly as it is."
                },
                style = MaterialTheme.typography.bodyLarge
            )

            if (ui.healthMessage != null) {
                Spacer(Modifier.height(12.dp))
                MessageBanner(ui.healthMessage, false)
            }

            if (ui.healthChecking) {
                Spacer(Modifier.height(12.dp))
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 1.5.dp,
                            color = Orange
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Reading the bike", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (busy) {
                Spacer(Modifier.height(12.dp))
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 1.5.dp,
                            color = Orange
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(ui.healthBusy.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            report?.items?.forEach { item ->
                HealthRow(item)
                Spacer(Modifier.height(8.dp))
            }

            if (report != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "A check only reads. Nothing on the bike changes until Fix is tapped, and Fix only touches the lines marked Fix.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun HealthRow(item: HealthItem) {
    val border = when (item.state) {
        HealthState.OK -> Moss.copy(alpha = 0.45f)
        HealthState.FIX -> Amber.copy(alpha = 0.55f)
        HealthState.INFO -> Line
    }
    val background = when (item.state) {
        HealthState.OK -> Color(0xFFEDF2E9)
        HealthState.FIX -> Color(0xFFFBF1DF)
        HealthState.INFO -> Paper2
    }
    Panel(borderColor = border, background = background) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(item.title, Ink)
            Spacer(Modifier.weight(1f))
            Pill(
                when (item.state) {
                    HealthState.OK -> "Fine"
                    HealthState.FIX -> "Fix"
                    HealthState.INFO -> "Note"
                },
                when (item.state) {
                    HealthState.OK -> Moss
                    HealthState.FIX -> Amber
                    HealthState.INFO -> Muted
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(item.detail, style = MaterialTheme.typography.bodyMedium)
    }
}
