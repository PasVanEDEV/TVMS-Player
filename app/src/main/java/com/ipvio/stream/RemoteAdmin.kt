package com.ipvio.stream

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * B-039: the management actions of the portal page "Settings" that are buttons on the TV, not plain settings: API keys,
 * Memory, Diagnostics, Trakt, update check, profiles, parental PIN and "Reset all". Each one calls the same code as its
 * TV button. Runs on the server thread of [PhoneImport]; [onMain] runs a block on the main thread and waits for it.
 *
 * API keys are write-only: the portal learns whether a key is stored, never the key. Secrets come by POST (the page
 * sends them in the form body, not in the address).
 */
internal object RemoteAdmin {
    val ACTIONS = setOf("admin", "keysset", "keysdel", "store", "storeclr", "diag", "reload", "traktsync", "traktoff", "updcheck",
        "profadd", "profren", "profdel", "profgo", "pinset", "pinclr", "resetall")

    private const val OK = "{\"ok\":true}"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    fun handle(
        name: String, q: Map<String, String>, c: Context,
        post: (() -> Unit) -> Unit, onMain: (() -> Boolean) -> Boolean, mainText: (() -> String) -> String?
    ): String? {
        val li = q["li"]?.toIntOrNull()?.coerceIn(0, I18nCore.CODES.lastIndex) ?: 1
        val t = { k: String -> PortalSettings.tr(k, li) }
        return when (name) {
            // Everything the cards show at once (the storage sizes and the report load when their card opens)
            "admin" -> {
                Config.initSubs(c)
                Profiles.init(c)
                val tok = TraktAuth.load(c.applicationContext) != null
                val trakt = TraktSync.status.ifBlank { if (tok) TraktSync.lastSummary(c) else "" }
                "{\"keys\":" + keysStored(c) +
                    ",\"pin\":" + Parental.pinSet +
                    ",\"profs\":" + profilesJson(c, t) +
                    ",\"trakt\":{\"c\":" + tok + ",\"run\":" + TraktSync.running + ",\"st\":" + RemoteLogic.q(t(trakt)) + "}" +
                    ",\"ver\":" + RemoteLogic.q(t("Installiert: Version " + AppUpdate.currentName(c))) + "}"
            }
            // Store the keys typed in the portal (blank = keep), then check every stored key like "Save and check" on the TV
            "keysset" -> {
                Config.initSubs(c)
                val typed = PortalAdminLogic.KEY_FIELDS.associateWith { PortalAdminLogic.typedKey(q[it]) }
                val tmdb = typed["tmdb"] ?: Config.ownTmdb(c)
                val omdb = typed["omdb"] ?: Config.ownOmdb(c)
                val os = typed["os"] ?: Config.OS_KEY
                val sd = typed["sd"] ?: Config.SD_KEY
                if (!onMain { Config.save(c, tmdb, omdb); Config.saveSubs(c, os, sd); true }) return null
                val stored = mapOf("tmdb" to Config.ownTmdb(c), "omdb" to Config.ownOmdb(c), "os" to Config.OS_KEY, "sd" to Config.SD_KEY)
                val st = runBlocking {
                    stored.mapValues { (k, v) ->
                        if (v.isEmpty()) "" else when (k) {
                            "tmdb" -> KeyCheck.tmdb(v)
                            "omdb" -> KeyCheck.omdb(v)
                            "os" -> KeyCheck.openSubtitles(v)
                            else -> KeyCheck.subdl(v)
                        } ?: "Schlüssel gültig"
                    }
                }
                "{\"keys\":" + keysStored(c) + ",\"st\":{" + st.entries.joinToString(",") { (k, v) ->
                    "\"" + k + "\":{\"t\":" + RemoteLogic.q(if (v.isEmpty()) "" else t(v)) + ",\"ok\":" + (v == "Schlüssel gültig") + "}"
                } + "}}"
            }
            "keysdel" -> {
                if (!onMain { Config.save(c, "", ""); Config.saveSubs(c, "", ""); true }) return null
                "{\"keys\":" + keysStored(c) + "}"
            }
            // Settings > Memory: cache areas with their size
            "store" -> {
                val sizes = General.AREAS.map { General.areaSize(c, it) }
                "{\"a\":" + RemoteLogic.arr(General.AREAS.mapIndexed { i, a ->
                    "{\"k\":" + i + ",\"n\":" + RemoteLogic.q(t(a.name)) + ",\"d\":" + RemoteLogic.q(t(a.note)) +
                        ",\"s\":" + RemoteLogic.q(SettingsLogic.fmtBytes(sizes[i])) + "}"
                }) + ",\"t\":" + RemoteLogic.q(t("Gesamt") + ": " + SettingsLogic.fmtBytes(sizes.sum())) + "}"
            }
            "storeclr" -> {
                val area = PortalAdminLogic.area(q["k"], General.AREAS.size)
                val kind = PortalAdminLogic.historyKind(q["k"])
                when {
                    area != null -> General.clearArea(c, General.AREAS[area])
                    kind == PortalAdminLogic.SEARCH -> onMain { AppSettings.clearSearch(c); true }
                    kind == PortalAdminLogic.HISTORY -> onMain { General.clearHistory(c); true }
                    kind == PortalAdminLogic.RESUME -> onMain { General.clearResume(c); true }
                    else -> return null
                }
                OK
            }
            // Settings > Diagnostics: the same report as "Copy report" (in the TV's language)
            "diag" -> "{\"t\":" + RemoteLogic.q(mainText { phoneDiagReport(c) } ?: "") + "}"
            "reload" -> {
                val u = PlaylistStore.savedUrl(c) ?: return "{\"ok\":false}"
                if (PortalAddLogic.refuse(PlaylistStore.busy)) return PortalAddLogic.BUSY   // B-050
                val app = c.applicationContext
                scope.launch { PlaylistStore.load(app, u, false) }
                OK
            }
            "traktsync" -> { post { TraktSync.syncAsync(c) }; OK }
            "traktoff" -> { post { TraktSync.disconnect(c) }; OK }
            // Settings > About > "Check for updates now": a new version shows in the bell on the TV, installing stays there
            "updcheck" -> {
                val r = runBlocking { AppUpdate.check(c) }
                r.fold(
                    { u -> "{\"new\":" + RemoteLogic.q(u?.name.orEmpty()) + ",\"st\":" + RemoteLogic.q(if (u == null) t("Du hast die neueste Version.") else t("Neu: Version " + u.name)) + "}" },
                    { e -> "{\"new\":\"\",\"st\":" + RemoteLogic.q(t(e.message ?: "Fehler")) + "}" }
                )
            }
            // Settings > Profiles: while the active profile is locked (PIN and adult content hidden) every action needs its PIN
            "profadd" -> profileGate(c, q) ?: if (onMain { Profiles.add(c) }) OK else "{\"ok\":false}"
            "profren" -> profileGate(c, q) ?: run {
                val id = q["id"]?.toIntOrNull() ?: return null
                val n = PortalAdminLogic.profileName(q["n"]) ?: return null
                if (Profiles.list.none { it.id == id }) return null
                onMain { Profiles.rename(c, id, n); true }
                OK
            }
            "profdel" -> profileGate(c, q) ?: run {
                val id = q["id"]?.toIntOrNull() ?: return null
                if (onMain { Profiles.remove(c, id) }) OK else "{\"ok\":false}"
            }
            "profgo" -> profileGate(c, q) ?: run {
                val id = q["id"]?.toIntOrNull() ?: return null
                if (id == Profiles.active || Profiles.list.none { it.id == id }) return null
                // Answer first: the switch restarts the app (and this server)
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ Profiles.switchTo(c, id) }, 1200)
                OK
            }
            // PIN of a profile (id; none = the active profile, like Settings > Parental controls). Changing needs the current PIN.
            "pinset" -> {
                val id = q["id"]?.toIntOrNull() ?: Profiles.active
                if (Profiles.list.none { it.id == id }) return null
                if (id != Profiles.active) profileGate(c, q)?.let { return it }
                val has = Parental.hasPinFor(c, id)
                val oldOk = has && onMain { Parental.verifyFor(c, id, q["old"].orEmpty()) }
                val newPin = q["new"].orEmpty()
                val r = PortalAdminLogic.pinOutcome(has, oldOk, Parental.lockSec(), newPin, ParentalLogic::validPin)
                if (r == PortalAdminLogic.OK) onMain {
                    if (id == Profiles.active) Parental.setPin(c, newPin) else Parental.setPinFor(c, id, newPin)
                    true
                }
                PortalAdminLogic.pinJson(r, Parental.lockSec())
            }
            // Remove the PIN of the active profile (Settings > Parental controls > "Remove PIN")
            "pinclr" -> {
                val has = Parental.pinSet
                val oldOk = has && onMain { Parental.verify(c, q["old"].orEmpty()) }
                val r = PortalAdminLogic.pinOutcome(has, oldOk, Parental.lockSec(), null, ParentalLogic::validPin)
                if (r == PortalAdminLogic.OK) onMain { Parental.clearPin(c); true }
                PortalAdminLogic.pinJson(r, Parental.lockSec())
            }
            // Settings > Reset all (the page asks twice and only then sends the word)
            "resetall" -> {
                if (!PortalAdminLogic.resetConfirmed(q["sure"])) return null
                onMain { SettingsReset.all(c); true }
                OK
            }
            else -> null
        }
    }

    private fun keysStored(c: Context): String = PortalAdminLogic.keysJson(mapOf(
        "tmdb" to Config.ownTmdb(c).isNotEmpty(), "omdb" to Config.ownOmdb(c).isNotEmpty(),
        "os" to Config.OS_KEY.isNotEmpty(), "sd" to Config.SD_KEY.isNotEmpty()
    ))

    private fun profilesJson(c: Context, t: (String) -> String): String =
        "{\"a\":" + Profiles.active + ",\"max\":" + Profiles.MAX + ",\"lock\":" + Parental.profileLocked(c, Profiles.active) +
            ",\"l\":" + RemoteLogic.arr(Profiles.list.toList().map { p ->
                val n = if (p.name == Profiles.defaultName(p.id)) t(p.name) else p.name
                "{\"id\":" + p.id + ",\"n\":" + RemoteLogic.q(n) + ",\"pin\":" + Parental.hasPinFor(c, p.id) + "}"
            }) + "}"

    /** null = the action may run; otherwise the answer for a missing or wrong PIN of the locked active profile. */
    private fun profileGate(c: Context, q: Map<String, String>): String? {
        if (!Parental.profileLocked(c, Profiles.active)) return null
        val ok = Parental.verifyFor(c, Profiles.active, q["pin"].orEmpty())
        if (ok) return null
        val wait = Parental.lockSec()
        return PortalAdminLogic.pinJson(if (wait > 0) PortalAdminLogic.LOCKED else PortalAdminLogic.BAD, wait)
    }
}
