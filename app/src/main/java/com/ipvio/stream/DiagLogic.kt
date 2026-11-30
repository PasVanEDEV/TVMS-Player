package com.ipvio.stream

/** History of the diagnostics log (T-032): the last messages with their time, oldest first. Pure, no Android. */
object DiagLogic {
    const val MAX = 60

    /** [list] plus one entry; the message is cut to 160 characters and only the newest [max] entries are kept. */
    fun append(list: List<Pair<Long, String>>, at: Long, msg: String, max: Int = MAX): List<Pair<Long, String>> =
        (list + (at to msg.take(160))).takeLast(max)

    /**
     * One entry of the "screen kept on" history. [ScreenAwake] stores "on (reasons)" or "off";
     * [on] and [off] are the texts in the UI language. Before, the entries were compared with "aus"/"an",
     * so every entry was shown with an extra "on" in front ("onon (playlist)", "onoff").
     */
    fun awakeEntry(raw: String, on: String, off: String): String =
        if (raw == "off") off else on + raw.removePrefix("on")

    /**
     * The diagnostics report as text ("Bericht kopieren", phone page): every label and every line of a value goes
     * through [tr], the same way the TV page translates each shown line. Before, labels and values were copied
     * untranslated (German keys such as "Installiert" or "lädt …" in an English report).
     */
    fun reportText(lines: List<Pair<String, String>>, tr: (String) -> String): String =
        lines.joinToString("\n") { (k, v) -> tr(k) + ": " + v.split("\n").joinToString("\n") { tr(it) } }
}
