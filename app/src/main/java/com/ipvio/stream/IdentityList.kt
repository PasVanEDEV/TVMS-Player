package com.ipvio.stream

/**
 * T-082: the shown playlist, equal only to itself. Screens use the list as a key (`remember(all)`, `LaunchedEffect(all)`),
 * and Compose compares keys with equals. A reloaded playlist with the same content was "equal" to the old one, so derived
 * lists, caches and the genre detection kept the old titles in memory next to the new ones. Reads go straight to [base].
 */
class IdentityList<T> private constructor(private val base: List<T>) : List<T> by base, RandomAccess {
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
    override fun toString(): String = "IdentityList(size=$size)"

    companion object {
        fun <T> of(l: List<T>): List<T> = if (l is IdentityList<T> || l.isEmpty()) l else IdentityList(l)
    }
}

/** T-082: same as [IdentityList] for the grouped lists of the home screen (category name → titles, id → title). */
class IdentityMap<K, V> private constructor(private val base: Map<K, V>) : Map<K, V> by base {
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
    override fun toString(): String = "IdentityMap(size=$size)"

    companion object {
        fun <K, V> of(m: Map<K, V>): Map<K, V> = if (m is IdentityMap<K, V> || m.isEmpty()) m else IdentityMap(m)
    }
}
