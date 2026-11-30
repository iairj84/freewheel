package app.freewheel.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.freewheel.data.Screen
import app.freewheel.data.UiState

/**
 * One screen, one button. The bike model, the Android version and the developer menu are
 * the app's problem, not the rider's: everything technical moved to where it is needed,
 * which is the Connect screen and only when a bike has not turned up.
 */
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
        Row {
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
        Text(
            "Your apps.",
            style = MaterialTheme.typography.displayLarge.copy(
                color = Orange,
                fontStyle = FontStyle.Italic
            )
        )

        Spacer(Modifier.height(16.dp))
        Text(
            "Freewheel puts the bike's own apps on it and gets Peloton's app out of the way. From this phone, in a couple of taps.",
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
            Pill("No account")
            Pill("No root")
            Pill("Undo built in", Moss)
        }

        Spacer(Modifier.height(24.dp))
        Line("It does the work", "Freewheel finds the bike, installs the apps and turns off what gets in their way.")
        Line("You can undo it", "Everything it changes is written down, and one button on the last screen puts it back.")

        Spacer(Modifier.height(22.dp))
        if (ui.update.available || ui.update.message != null || ui.update.error != null) {
            UpdateCard(vm)
            Spacer(Modifier.height(12.dp))
        }
        PrimaryButton(
            text = "Find my bike",
            onClick = { vm.go(Screen.CONNECT) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        Text(
            "Works with the original Bike, Bike+ and newer bikes. If yours needs the one-time cable step, Freewheel says so at the moment it matters.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun Line(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp)
        )
        Spacer(Modifier.height(2.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}

fun statusText(ui: UiState): String = when {
    ui.bikeInfo != null -> ui.bikeInfo.model
    ui.busy != null -> ui.busy
    else -> "Not connected"
}
