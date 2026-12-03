package com.ipvio.stream

/**
 * TVMS (B-024): management portal in the browser (laptop or phone), pure parts without Android.
 * The TV serves the page at "/" of the phone server ([PortalPage]); it calls the same /api/ actions as the phone page
 * ([RemoteHub], [RemoteMore], [RemotePortal]).
 */
object PortalLogic {
    /** Most names or ids one bulk request may change. */
    const val BULK_MAX = 2000

    /** Length of the fixed code used while "Reachable while the app is open" is on. */
    const val FIXED_CODE_LENGTH = 6

    /** Fixed code: 6 digits, never starting with 0 (so it reads as a number everywhere). */
    fun newFixedCode(rnd: java.util.Random): String = (100_000 + rnd.nextInt(900_000)).toString()

    fun isFixedCode(s: String?): Boolean = s != null && s.length == FIXED_CODE_LENGTH && s.all { it in '0'..'9' } && s[0] != '0'

    /** B-048: the [items] whose category ([group]) is not hidden; [hidden] is asked once per category. */
    fun <T> outsideHidden(items: List<T>, group: (T) -> String, hidden: (String) -> Boolean): List<T> {
        val memo = HashMap<String, Boolean>()
        return items.filter { !memo.getOrPut(group(it)) { hidden(group(it)) } }
    }

    /** B-047: the names of [all] that are not in [except], in the order of [all] ("all but these"). */
    fun allExcept(all: List<String>, except: List<String>): List<String> {
        val skip = except.toHashSet()
        return all.filter { it !in skip }.distinct()
    }

    /** Names or ids of a bulk request: one per line, trimmed, without blanks and repeats, at most [BULK_MAX]. */
    fun bulk(s: String?): List<String> =
        s.orEmpty().split('\n').map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(BULK_MAX)

    /**
     * Country or bundle prefix of a category name, for "only show these countries": "NL | General" → "NL", "|UK| Sport" → "UK",
     * "[DE] Kino" → "DE", "FR: Films" → "FR", "4K | NL" → "4K", "24/7 | Series" → "24/7". Null when the name has no such prefix.
     */
    fun prefixOf(name: String): String? {
        val s = name.trim().trimStart('|', '[', '(', ' ')
        val end = s.indexOfFirst { it == '|' || it == ']' || it == ')' || it == ':' || it == '-' || it == '•' || it == '★' || it == ' ' }
        if (end <= 0) return null
        val p = s.substring(0, end).trim().uppercase()
        if (p.length !in 2..5) return null
        if (!p.all { it.isLetterOrDigit() || it == '/' || it == '+' }) return null
        if (!p.any { it.isLetter() } && p != "24/7") return null
        // The separator must follow the prefix (a word like "Movies" alone is no prefix)
        val rest = s.substring(end).trimStart(' ')
        return if (rest.isEmpty() || rest[0] in "|]):-•★") p else null
    }

    /** Account details of an Xtream login, read from the player_api.php answer. */
    class Account(val auth: Boolean?, val status: String, val expires: Long, val maxConnections: Int, val activeConnections: Int, val trial: Boolean)

    /** Value of a flat field in a JSON text (string, number, true/false), without a JSON library. Null = not there. */
    fun field(json: String, key: String): String? {
        val m = Regex("\"" + Regex.escape(key) + "\"\\s*:\\s*(\"((?:[^\"\\\\]|\\\\.)*)\"|-?[0-9.]+|true|false|null)").find(json) ?: return null
        val raw = m.groupValues[1]
        if (raw == "null") return null
        return if (raw.startsWith("\"")) m.groupValues[2].replace("\\/", "/").replace("\\\"", "\"") else raw
    }

    fun account(json: String): Account? {
        if (!json.contains("\"user_info\"")) return null
        val auth = XtreamLogic.authOk(field(json, "auth"), field(json, "status"))
        return Account(
            auth,
            field(json, "status").orEmpty(),
            field(json, "exp_date")?.toLongOrNull() ?: 0L,
            field(json, "max_connections")?.toIntOrNull() ?: 0,
            field(json, "active_cons")?.toIntOrNull() ?: 0,
            field(json, "is_trial") == "1"
        )
    }

    /**
     * Answer for the portal: "ok" (login accepted), "st" (provider status), "exp" (end of the subscription, epoch seconds, 0 = unknown
     * or unlimited), "max"/"act" (allowed and used connections), "trial", or "err" with the HTTP code (0 = no connection, -1 = no
     * readable answer).
     */
    fun accountJson(a: Account): String =
        "{\"ok\":" + (a.auth == true) + ",\"st\":" + RemoteLogic.q(a.status) + ",\"exp\":" + a.expires + ",\"max\":" + a.maxConnections +
            ",\"act\":" + a.activeConnections + ",\"trial\":" + a.trial + "}"

    fun errorJson(code: Int): String = "{\"ok\":false,\"err\":$code}"

    /** B-028: a value for a portal setting: 0/1 for a switch ([options] null), else an index into its options. */
    fun validSetting(options: Int?, v: Int): Boolean = if (options == null) v == 0 || v == 1 else v in 0 until options

    /** B-036: moving an entry of the menu or home list goes one place at a time. */
    fun validStep(d: Int): Boolean = d == -1 || d == 1

    /** B-028: own XMLTV address: "" = none (use the playlist's), else http(s) on one line, at most 1,000 characters. Null = invalid. */
    fun cleanGuideUrl(u: String?): String? {
        val s = u?.trim() ?: return null
        if (s.isEmpty()) return ""
        if (s.length > 1000 || s.any { it == '\n' || it == '\r' || it == ' ' }) return null
        val l = s.lowercase()
        return if (l.startsWith("http://") || l.startsWith("https://")) s else null
    }
}
