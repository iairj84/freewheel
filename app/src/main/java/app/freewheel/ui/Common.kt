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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin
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

/**
 * A bike drawn once in a fixed 820 × 450 design box and then scaled to whatever
 * space the screen gives it, so the proportions never stretch with the viewport.
 */
@Composable
fun BikeGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val scale = minOf(size.width / 820f, size.height / 450f)
        val originX = (size.width - 820f * scale) / 2f - 70f * scale
        val originY = (size.height - 450f * scale) / 2f - 100f * scale
        fun at(x: Float, y: Float) = Offset(originX + x * scale, originY + y * scale)
        fun tube(x1: Float, y1: Float, x2: Float, y2: Float, width: Float) {
            drawLine(Ink, at(x1, y1), at(x2, y2), strokeWidth = width * scale, cap = StrokeCap.Round)
        }

        val rearHub = at(250f, 370f)
        val frontHub = at(715f, 370f)
        val bar = Stroke(width = 9f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)

        for (hub in listOf(rearHub, frontHub)) {
            drawCircle(Ink, radius = 150f * scale, center = hub, style = Stroke(width = 9f * scale))
            drawCircle(Ink, radius = 139f * scale, center = hub, style = Stroke(width = 2.5f * scale))
            repeat(16) { i ->
                val angle = (Math.PI * 2 * i / 16 + 0.2).toFloat()
                val cos = cos(angle)
                val sin = sin(angle)
                drawLine(
                    Ink.copy(alpha = 0.32f),
                    hub + Offset(cos * 14f * scale, sin * 14f * scale),
                    hub + Offset(cos * 135f * scale, sin * 135f * scale),
                    strokeWidth = 1.2f * scale,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(Ink, radius = 9f * scale, center = hub)
        }
        drawCircle(Ink, radius = 20f * scale, center = rearHub, style = Stroke(width = 4f * scale))

        // Frame: two triangles, a fork with rake, and the cockpit above the head tube.
        tube(250f, 370f, 445f, 395f, 7f)   // chainstay
        tube(250f, 370f, 372f, 156f, 6f)   // seat stay
        tube(445f, 395f, 372f, 156f, 9f)   // seat tube
        tube(372f, 156f, 632f, 178f, 9f)   // top tube
        tube(445f, 395f, 650f, 233f, 9f)   // down tube
        tube(632f, 178f, 650f, 233f, 12f)  // head tube
        tube(372f, 156f, 368f, 124f, 7f)   // seat post
        tube(346f, 123f, 384f, 120f, 10f)  // saddle
        tube(384f, 120f, 400f, 121f, 6f)   // saddle nose
        tube(445f, 395f, 464f, 424f, 6f)   // crank arm
        tube(452f, 424f, 476f, 424f, 6f)   // pedal
        tube(632f, 178f, 642f, 150f, 9f)   // stem
        drawLine(
            Ink.copy(alpha = 0.3f),
            at(253f, 355f),
            at(437f, 376f),
            strokeWidth = 2.5f * scale,
            cap = StrokeCap.Round
        )

        val fork = Path().apply {
            val top = at(650f, 233f)
            val bend = at(676f, 305f)
            val hub = at(715f, 370f)
            moveTo(top.x, top.y)
            quadraticTo(bend.x, bend.y, hub.x, hub.y)
        }
        drawPath(fork, Ink, style = bar)

        drawCircle(Ink, radius = 24f * scale, center = at(445f, 395f), style = Stroke(width = 4f * scale))

        val handlebar = Path().apply {
            val start = at(642f, 150f)
            val forward = at(678f, 148f)
            val bend = at(700f, 148f)
            val drop = at(700f, 162f)
            val grip = at(687f, 170f)
            moveTo(start.x, start.y)
            lineTo(forward.x, forward.y)
            quadraticTo(bend.x, bend.y, drop.x, drop.y)
            lineTo(grip.x, grip.y)
        }
        drawPath(handlebar, Ink, style = bar)

        drawLine(
            LineDark.copy(alpha = 0.75f),
            at(90f, 520f),
            at(900f, 520f),
            strokeWidth = 1.5f * scale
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
