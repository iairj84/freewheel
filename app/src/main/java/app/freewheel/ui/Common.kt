package app.freewheel.ui

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.freewheel.BuildConfig
import app.freewheel.data.Screen

@Composable
fun BrandHeader(step: Screen, connected: Boolean, status: String) {
    Column(Modifier.fillMaxWidth().background(Paper).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "FREEWHEEL",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = Ink
                )
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(6.dp)
                    .background(if (connected) Moss else LineDark, androidx.compose.foundation.shape.CircleShape)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                status.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (connected) Moss else Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "STEP 0${step.index + 1}/0${Screen.entries.size}",
                style = MaterialTheme.typography.labelSmall,
                color = Muted
            )
        }
        HorizontalDivider(color = Line)
    }
}

@Composable
fun ManualScaffold(
    step: Screen,
    title: String,
    accent: String,
    subtitle: String? = null,
    connected: Boolean,
    status: String,
    onBack: (() -> Unit)?,
    nextLabel: String,
    nextEnabled: Boolean,
    busy: Boolean,
    onNext: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        containerColor = Paper,
        topBar = { BrandHeader(step, connected, status) },
        bottomBar = {
            Column(Modifier.background(Paper).navigationBarsPadding()) {
                HorizontalDivider(color = Line)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        TextButton(onClick = onBack, enabled = !busy) {
                            Text(
                                "← BACK",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    PrimaryButton(
                        text = nextLabel,
                        onClick = onNext,
                        enabled = nextEnabled && !busy,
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
            Text(title, style = MaterialTheme.typography.displayLarge)
            Text(
                accent,
                style = MaterialTheme.typography.displayLarge.copy(
                    color = Orange,
                    fontStyle = FontStyle.Italic
                )
            )
            if (subtitle != null) {
                Spacer(Modifier.height(14.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(24.dp))
            content()
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    busy: Boolean = false,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Ink,
            contentColor = Paper2,
            // A grey plate with washed-out text read as broken on a phone; tan with
            // dark text says “not now” and stays legible.
            disabledContainerColor = LineDark,
            disabledContentColor = Ink
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp)
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 1.5.dp,
                color = Paper2
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.Unspecified,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = OrangeDeep,
            contentColor = Paper2,
            disabledContainerColor = OrangeSoft,
            disabledContentColor = InkSoft
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp)
    ) {
        Text(
            text.uppercase(),
            // The label style carries Muted, and left alone it painted grey on orange.
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.Unspecified,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun SectionLabel(text: String, color: Color = Muted, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = color
    )
}

@Composable
fun Pill(text: String, color: Color = Muted, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier
            .border(1.dp, color.copy(alpha = 0.65f), androidx.compose.foundation.shape.RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        maxLines = 1
    )
}

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    borderColor: Color = Line,
    background: Color = Paper2,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
            .background(background)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        SectionLabel(label)
        Spacer(Modifier.height(5.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 15.sp,
                color = Ink
            ),
            cursorBrush = SolidColor(Orange),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDark, androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                        .background(Paper2)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                color = LineDark,
                                fontSize = 15.sp
                            )
                        )
                    }
                    inner()
                }
            }
        )
    }
}

@Composable
fun CheckRow(
    checked: Boolean,
    onToggle: () -> Unit,
    enabled: Boolean = true,
    title: String,
    subtitle: String? = null,
    trailing: String? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onToggle)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = 1.dp)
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
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = if (enabled) Ink else Muted,
                    fontWeight = FontWeight.Medium
                )
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
        }
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
    }
}

@Composable
fun CodeBlock(code: String) {
    Text(
        code,
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace,
            color = Paper2,
            fontSize = 11.sp
        )
    )
}

@Composable
fun BikeGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.2.dp.toPx()
        val line = Stroke(width = stroke, cap = StrokeCap.Round)
        val rear = Offset(w * 0.24f, h * 0.70f)
        val front = Offset(w * 0.77f, h * 0.70f)
        val radius = h * 0.20f

        drawCircle(Ink, radius = radius, center = rear, style = line)
        drawCircle(Ink, radius = radius, center = front, style = line)
        drawCircle(Ink, radius = 4.dp.toPx(), center = rear)
        drawCircle(Ink, radius = 4.dp.toPx(), center = front)

        val crank = Offset(w * 0.47f, h * 0.70f)
        val seat = Offset(w * 0.37f, h * 0.34f)
        val stem = Offset(w * 0.71f, h * 0.38f)

        drawLine(Ink, rear, crank, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(Ink, crank, seat, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(Ink, seat, stem, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(Ink, crank, stem, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(Ink, rear, seat, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(Ink, front, stem, strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(Ink, stem, Offset(w * 0.76f, h * 0.30f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(
            Ink,
            Offset(w * 0.73f, h * 0.30f),
            Offset(w * 0.84f, h * 0.30f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(Ink, seat, Offset(w * 0.32f, h * 0.31f), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)

        // tablet
        drawRoundRect(
            color = Orange,
            topLeft = Offset(w * 0.79f, h * 0.12f),
            size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.13f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
            style = Stroke(width = stroke)
        )
        drawLine(
            Ink,
            Offset(w * 0.76f, h * 0.30f),
            Offset(w * 0.82f, h * 0.25f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        // ground
        drawLine(
            Muted.copy(alpha = 0.35f),
            Offset(w * 0.04f, h * 0.92f),
            Offset(w * 0.96f, h * 0.92f),
            strokeWidth = 1.dp.toPx()
        )
    }
}

/**
 * Hands the run report to any app on the phone — mail, messages, a note. The bike that
 * goes wrong is not the one this app was written on, so the log has to travel.
 */
@Composable
fun ShareLogButton(vm: FreewheelViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    TextButton(
        onClick = {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Freewheel ${BuildConfig.VERSION_NAME} run report")
                putExtra(Intent.EXTRA_TEXT, vm.buildRunReport())
            }
            context.startActivity(Intent.createChooser(send, "Share the log"))
        },
        modifier = modifier
    ) {
        Text(
            "SHARE THIS LOG",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Ink,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
