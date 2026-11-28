package com.ipvio.stream

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Request

/**
 * TVMS (B-026): account details of the active Xtream login (end of the subscription, allowed connections).
 * Asked from the provider at most every 12 hours ([AccountLogic.CHECK_EVERY_MS]) and stored per playlist address in
 * `tvms_account` (device-wide, not in backups). Used for the end warning ([AccountWarningHost]), the connection limit of
 * multi view and the extra picture ([ConnectionLimitDialog]) and the portal.
 */
object AccountWatch {
    private const val PREFS = "tvms_account"

    var expires by mutableLongStateOf(0L)
        private set
    var maxConnections by mutableIntStateOf(0)
        private set
    /** Host of the playlist the details belong to (for the warning text). */
    var host by mutableStateOf("")
        private set
    /** Warning to show now (set after a check, cleared with "OK"). */
    var warnNow by mutableStateOf(false)
        private set

    private val client by lazy { Net.withTimeouts(10, 20) }

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun keyOf(url: String) = "a_" + PlaylistStore.key(url)

    /** Stored details of a playlist address, null = none. */
    fun stored(c: Context, url: String): AccountLogic.Stored? = AccountLogic.decode(prefs(c).getString(keyOf(url), null))

    /**
     * One request to player_api.php: (account, 200) or (null, HTTP code / 0 no connection / -1 no readable answer).
     * Runs on the calling thread (network).
     */
    fun query(acct: XtreamLogic.Acct, ua: String): Pair<PortalLogic.Account?, Int> = try {
        client.newCall(Request.Builder().url(XtreamLogic.api(acct)).header("User-Agent", ua).header("Accept", "*/*").build()).execute().use { r ->
            if (!r.isSuccessful) null to r.code
            else PortalLogic.account(r.body?.string().orEmpty().take(64 * 1024))?.let { it to 200 } ?: (null to -1)
        }
    } catch (e: Exception) {
        null to 0
    }

    /** Store fresh details of [url]; updates the shown state when it is the active playlist. */
    fun store(c: Context, url: String, a: PortalLogic.Account) {
        prefs(c).edit().putString(keyOf(url), AccountLogic.encode(a, System.currentTimeMillis())).apply()
        if (url == PlaylistStore.savedUrl(c)) show(c, url)
    }

    private fun show(c: Context, url: String) {
        val s = stored(c, url)
        expires = s?.expires ?: 0L
        maxConnections = s?.maxConnections ?: 0
        host = PlaylistStore.hostOf(url)
        val now = System.currentTimeMillis() / 1000
        warnNow = s != null && AccountLogic.shouldWarn(s.expires, now, prefs(c).getLong("warn_day", -1L))
    }

    /** At start (after the playlist): show the stored details, ask the provider again when due. Errors stay silent. */
    suspend fun refresh(c: Context) = withContext(Dispatchers.IO) {
        val url = PlaylistStore.savedUrl(c) ?: return@withContext
        val acct = XtreamLogic.fromUrl(url)
        if (acct == null) { expires = 0L; maxConnections = 0; warnNow = false; return@withContext }
        show(c, url)
        if (!AccountLogic.checkDue(stored(c, url)?.checkedAtMs ?: 0L, System.currentTimeMillis())) return@withContext
        val (a, _) = query(acct, PlaylistStore.userAgent(c, url))
        if (a != null) store(c, url, a)
    }

    /** "OK" on the warning: not again today. */
    fun dismissWarning(c: Context) {
        prefs(c).edit().putLong("warn_day", AccountLogic.dayOf(System.currentTimeMillis() / 1000)).apply()
        warnNow = false
    }

    /** Can [streams] streams play at once? Unknown limit = yes. */
    fun allows(streams: Int) = AccountLogic.allows(maxConnections, streams)

    fun dateText(exp: Long): String =
        java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(exp * 1000))
}

/** Warning a few days before the subscription ends, or after it ended; once a day. */
@Composable
fun AccountWarningHost() {
    val ctx = LocalContext.current
    // Not over a running stream (e.g. "Play last channel on start"): wait until nothing plays. AppNav.playing is no
    // Compose state, so it is looked at every 2 seconds while a warning is due.
    var idle by remember { mutableStateOf(!AppNav.playing) }
    LaunchedEffect(AccountWatch.warnNow) { while (AccountWatch.warnNow) { idle = !AppNav.playing; delay(2_000) } }
    if (!AccountWatch.warnNow || !idle || (AppUpdate.available != null && !AppUpdate.promptDismissed)) return
    val exp = AccountWatch.expires
    val now = System.currentTimeMillis() / 1000
    val left = AccountLogic.daysLeft(exp, now) ?: return
    val ended = AccountLogic.expired(exp, now)
    val date = AccountWatch.dateText(exp)
    val body = when {
        ended -> Lang.tr("Dein Abo bei {0} ist am {1} abgelaufen. Nach der Verlängerung bei deinem Anbieter läuft alles wieder.")
        left <= 1 -> Lang.tr("Dein Abo bei {0} endet morgen oder heute ({1}). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.")
        else -> Lang.tr("Dein Abo bei {0} endet am {1} (in {2} Tagen). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.")
    }.replace("{0}", AccountWatch.host).replace("{1}", date).replace("{2}", left.toString())
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusSoon(focus) }
    Dialog(onDismissRequest = { AccountWatch.dismissWarning(ctx) }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xE6000000)), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 560.dp).clip(RoundedCornerShape(20.dp)).background(Tok.GlassStrong).padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(if (ended) "Abo abgelaufen" else "Abo läuft bald ab", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Text(body, color = Tok.TextMid, fontSize = 18.sp, lineHeight = 25.sp, raw = true)
                Row { PillButton("OK", light = true, modifier = Modifier.focusRequester(focus)) { AccountWatch.dismissWarning(ctx) } }
            }
        }
    }
}

/** Multi view or extra picture with a subscription that allows fewer connections: explain, "Open anyway" or cancel. */
@Composable
fun ConnectionLimitDialog(onOpen: () -> Unit, onCancel: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusSoon(focus) }
    val n = AccountWatch.maxConnections
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xE6000000)), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 600.dp).clip(RoundedCornerShape(20.dp)).background(Tok.GlassStrong).padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(Lang.tr("Dein Abo erlaubt {0} Verbindung").replace("{0}", n.toString()), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, raw = true)
                Text(
                    "Mehrfachansicht und Zusatzbild spielen mehrere Sender gleichzeitig. Dein Anbieter erlaubt das nicht: weitere Bilder bleiben schwarz, oder das laufende Bild bricht ab.",
                    color = Tok.TextMid, fontSize = 18.sp, lineHeight = 25.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillButton("Abbrechen", light = true, modifier = Modifier.focusRequester(focus)) { onCancel() }
                    PillButton("Trotzdem öffnen") { onOpen() }
                }
            }
        }
    }
}

/**
 * The dialog window may attach after the first frame (busy start screen): ask for focus a few times, but only within the
 * first half second, so a quick Right press of the user is not undone (the delays add up).
 */
private suspend fun focusSoon(f: FocusRequester) {
    for (ms in listOf(100L, 150L, 250L)) { delay(ms); runCatching { f.requestFocus() } }
}
