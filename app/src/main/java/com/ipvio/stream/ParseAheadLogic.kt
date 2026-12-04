package com.ipvio.stream

/**
 * B-054: rules for parsing the playlist while it downloads. The result is only a head start: it is used when the
 * download ended cleanly in one go, otherwise it is discarded and the list is parsed after the download as before.
 * Pure, without Android: testable.
 */
object ParseAheadLogic {
    /** Switch to turn the parse during the download off in one place. */
    const val ENABLED = true

    /**
     * Start the parse during the download? Not for uploaded files and Stalker portals (already local or small), and not
     * when the load first needs the language question or a scan of the list (first load, default languages not applied
     * yet, nothing chosen, question requested): then the hidden languages are not known before the download.
     */
    fun start(
        enabled: Boolean,
        uploaded: Boolean,
        stalker: Boolean,
        forceAsk: Boolean,
        askRequested: Boolean,
        nothingHidden: Boolean,
        allChosen: Boolean,
        defaultApplied: Boolean,
    ): Boolean =
        enabled && !uploaded && !stalker && !forceAsk && !askRequested && !(nothingHidden && (!allChosen || !defaultApplied))

    /**
     * null = use the result of the parse during the download; otherwise the reason it is discarded (shown in the
     * diagnostics, never an address). [failure] = why the parse itself stopped ("memory", "languages", "error"), if it did.
     */
    fun reject(
        state: Int,
        sessions: Int,
        parsed: Boolean,
        failure: String?,
        readBytes: Long,
        fileBytes: Long,
        sameLanguages: Boolean,
        askRequested: Boolean,
    ): String? = when {
        sessions == 0 -> "no download"
        sessions > 1 -> "second download"
        state != GrowingFile.DONE -> "download failed"
        failure != null -> failure
        !parsed -> "error"
        readBytes != fileBytes -> "size"
        !sameLanguages || askRequested -> "languages"
        else -> null
    }

    /** Diagnostics message for the step "parse ahead". */
    fun message(reason: String?): String = if (reason == null) "used" else "discarded: $reason"
}
