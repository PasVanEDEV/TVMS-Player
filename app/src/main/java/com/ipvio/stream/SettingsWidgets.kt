package com.ipvio.stream

import android.content.Context
import android.widget.Toast
import java.io.File
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.animateScrollBy

// Shared building blocks of the settings pages (rows, chips, PIN pad). Moved out of SettingsHub.kt (U-4a).

@Composable
internal fun Hint(text: String) {
    Text(text, color = Muted, fontSize = DS.TextSmall, lineHeight = 20.sp, modifier = Modifier.widthIn(max = 680.dp))
}

@Composable
internal fun SectionTitle(text: String) {
    Text(text, color = Color.White, fontSize = spx(22), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}

/** Choice chip with optional color dots. The chosen entry carries a check mark and a light border. */
@Composable
internal fun ChoiceChip(label: String, selected: Boolean, dots: List<Color> = emptyList(), modifier: Modifier = Modifier, onFocus: ((Boolean) -> Unit)? = null, check: Boolean = true, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val sc by animateFloatAsState(if (f) focusScale(1.05f) else 1f, label = "chip")
    val shape = RoundedCornerShape(50)
    // Focus like all buttons: white surface, dark text. Selected (without focus): lighter surface, light border and check mark.
    Row(
        modifier.graphicsLayer { scaleX = sc; scaleY = sc }.height(46.dp).clip(shape)
            .background(if (f) DS.FocusFill else if (selected) DS.Overlay3 else Surf)
            .border(DS.Border, if (f) DS.FocusFill else if (selected) Color(0x99FFFFFF) else DS.Hairline, shape)
            .onFocusChanged { if (f != it.isFocused) { f = it.isFocused; onFocus?.invoke(it.isFocused) } }
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        dots.forEach { Box(Modifier.size(18.dp).clip(CircleShape).background(it).border(1.dp, if (f) DS.FocusInk.copy(alpha = .3f) else DS.Overlay3, CircleShape)) }
        Text(label, color = if (f) DS.FocusInk else Color.White, fontSize = DS.TextBody, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
        if (selected && check) AppIcon(AIcon.Check, if (f) DS.FocusInk else Accent2, size = 18.dp)
    }
}

/** Chip for the sub pages of "View" (ViewSettings.kt). */
@Composable
internal fun ViewChip(label: String, selected: Boolean, onFocus: (Boolean) -> Unit, onClick: () -> Unit) =
    ChoiceChip(label, selected, onFocus = onFocus, check = false, onClick = onClick)   // headings: no check mark (only real settings get one)

/** Round color swatch for the custom color. */
@Composable
internal fun Swatch(rgb: Int, selected: Boolean, onFocus: ((Boolean) -> Unit)? = null, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val sc by animateFloatAsState(if (f) focusScale(1.18f) else 1f, label = "sw")
    val col = Color(0xFF000000.toInt() or rgb)
    Box(
        Modifier.graphicsLayer { scaleX = sc; scaleY = sc }.size(44.dp).clip(CircleShape).background(col)
            .border(if (f) 3.dp else 1.dp, if (f) Color.White else Color(0x44FFFFFF), CircleShape)
            .onFocusChanged { if (f != it.isFocused) { f = it.isFocused; onFocus?.invoke(it.isFocused) } }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) AppIcon(AIcon.Check, if (ThemeMath.luminance(rgb) > 0.45) Color.Black else Color.White, size = 22.dp)
    }
}

/** Switch row as in standard apps: title, explanation and an on/off switch. OK toggles. */
@Composable
internal fun ToggleRow(title: String, desc: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusM)
    Row(
        Modifier.fillMaxWidth().widthIn(max = 760.dp).clip(shape)
            .background(if (f) RowFocus else Surf)
            .border(DS.Border, if (f) Accent2 else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable { onChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            if (desc != null) Text(desc, color = Muted, fontSize = 13.sp, lineHeight = 17.sp)
        }
        Box(
            Modifier.width(54.dp).height(30.dp).clip(RoundedCornerShape(50))
                .background(if (checked) Accent1 else Color(0x44FFFFFF)).padding(3.dp)
        ) {
            Box(Modifier.align(if (checked) Alignment.CenterEnd else Alignment.CenterStart).size(24.dp).clip(CircleShape).background(Color.White))
        }
        Text(if (checked) "An" else "Aus", color = if (checked) Accent2 else Muted, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
    }
}

/** Dangerous action with confirmation: the first press asks, the second executes (the question expires after 4 s). */
@Composable
internal fun ConfirmPill(label: String, onConfirm: () -> Unit) {
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(armed) { if (armed) { kotlinx.coroutines.delay(4000); armed = false } }
    PillButton(if (armed) "Wirklich? OK zum Bestätigen" else label, light = armed) {
        if (armed) { armed = false; onConfirm() } else armed = true
    }
}

internal fun appVersion(ctx: Context): String =
    runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "?"

/** Selection row in the same style as ToggleRow: title left, current value right, OK opens the list. */
@Composable
internal fun SelectRow(label: String, value: String, options: List<String>, selected: Int, active: Boolean = false, onPick: (Int) -> Unit) {
    var f by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusM)
    Box {
        Row(
            Modifier.fillMaxWidth().widthIn(max = 760.dp).clip(shape)
                .background(if (f) RowFocus else Surf)
                .border(DS.Border, if (f) Accent2 else DS.Hairline, shape)
                .onFocusChanged { f = it.isFocused }
                .clickable { open = true }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
            Text(value, color = if (active) Accent2 else DS.TextSoft, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 380.dp))
            AppIcon(AIcon.Caret, Muted, size = 18.dp)
        }
        if (open) OptionPopup(options, selected, { open = false }) { onPick(it); open = false }
    }
}

/** Same row as [SelectRow], but OK opens a list where several options are ticked on and off (B-029). */
@Composable
internal fun CheckSelectRow(label: String, value: String, options: List<String>, checked: Set<Int>, onToggle: (Int) -> Unit) {
    var f by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusM)
    Box {
        Row(
            Modifier.fillMaxWidth().widthIn(max = 760.dp).clip(shape)
                .background(if (f) RowFocus else Surf)
                .border(DS.Border, if (f) Accent2 else DS.Hairline, shape)
                .onFocusChanged { f = it.isFocused }
                .clickable { open = true }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
            Text(value, color = DS.TextSoft, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 380.dp), raw = true)
            AppIcon(AIcon.Caret, Muted, size = 18.dp)
        }
        if (open) CheckPopup(options, checked, { open = false }, onToggle)
    }
}

/** Number pad for the PIN: arrow keys + OK or directly the digit keys of the remote. */
@Composable
internal fun PinPad(title: String, hint: String?, error: String?, onSubmit: (String) -> Unit, onCancel: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    val start = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { start.requestFocus() } }
    LaunchedEffect(pin) { if (pin.length == 4) { val p = pin; pin = ""; onSubmit(p) } }
    BackHandler { onCancel() }
    fun add(d: Char) { if (pin.length < 4) pin += d }
    Column(
        Modifier.onPreviewKeyEvent { e ->
            val ne = e.nativeKeyEvent
            if (ne.action != android.view.KeyEvent.ACTION_DOWN) false
            else {
                val kc = ne.keyCode
                val d = when {
                    kc in android.view.KeyEvent.KEYCODE_0..android.view.KeyEvent.KEYCODE_9 -> '0' + (kc - android.view.KeyEvent.KEYCODE_0)
                    kc in android.view.KeyEvent.KEYCODE_NUMPAD_0..android.view.KeyEvent.KEYCODE_NUMPAD_9 -> '0' + (kc - android.view.KeyEvent.KEYCODE_NUMPAD_0)
                    else -> null
                }
                if (d != null) { add(d); true } else false
            }
        },
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        if (hint != null) Hint(hint)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(4) { i ->
                Box(Modifier.size(22.dp).clip(CircleShape).background(if (i < pin.length) Accent2 else DS.Overlay3))
            }
            if (error != null) Text(error, color = DS.Danger, fontSize = 15.sp)
        }
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "DEL", "0", "ESC")
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { k ->
                    val ic = when (k) { "DEL" -> AIcon.Backspace; "ESC" -> AIcon.Close; else -> null }
                    SmallPill(if (ic != null) "" else k, Modifier.width(78.dp).then(if (k == "5") Modifier.focusRequester(start) else Modifier), icon = ic) {
                        when (k) {
                            "DEL" -> pin = pin.dropLast(1)
                            "ESC" -> onCancel()
                            else -> add(k[0])
                        }
                    }
                }
            }
        }
    }
}
