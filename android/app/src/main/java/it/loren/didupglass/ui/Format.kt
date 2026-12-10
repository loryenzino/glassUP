package it.loren.didupglass.ui

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val GIORNI = listOf("lun", "mar", "mer", "gio", "ven", "sab", "dom")
private val MESI = listOf(
    "gen", "feb", "mar", "apr", "mag", "giu",
    "lug", "ago", "set", "ott", "nov", "dic",
)

fun parseDataOrNull(raw: String): LocalDate? {
    if (raw.isBlank()) return null
    val s = raw.trim()
    runCatching { return LocalDate.parse(s.take(10)) }
    runCatching { return LocalDate.parse(s.take(10), DateTimeFormatter.ofPattern("dd/MM/yyyy")) }
    runCatching { return LocalDate.parse(s.take(10), DateTimeFormatter.ofPattern("dd-MM-yyyy")) }
    return null
}

fun formatData(raw: String): String {
    val d = parseDataOrNull(raw) ?: return raw.take(10)
    return "${d.dayOfMonth} ${MESI[d.monthValue - 1]}"
}

fun formatDataConGiorno(raw: String): String {
    val d = parseDataOrNull(raw) ?: return raw.take(10)
    return "${GIORNI[d.dayOfWeek.value - 1]} ${d.dayOfMonth} ${MESI[d.monthValue - 1]}"
}

fun formatDataCompleta(raw: String): String {
    val d = parseDataOrNull(raw) ?: return raw.take(10)
    return d.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ITALIAN))
}

fun formatMedia(value: Double?): String {
    if (value == null) return "—"
    return String.format(Locale.ITALIAN, "%.2f", value)
}

fun formatVoto(value: Double?): String {
    if (value == null) return "—"
    return if (value == value.toInt().toDouble()) value.toInt().toString()
    else String.format(Locale.ITALIAN, "%.1f", value)
}

/** "1 voto" / "3 voti" senza sforzo. */
fun plurale(n: Int, singolare: String, plurale: String): String =
    "$n ${if (n == 1) singolare else plurale}"

fun coloreVoto(value: Double?, accent: Color): Color = when {
    value == null -> Color(0xFF8A93A8)
    value >= 9 -> Color(0xFF34D399)
    value >= 8 -> Color(0xFF4ADE80)
    value >= 6 -> accent
    value >= 5 -> Color(0xFFFBBF24)
    else -> Color(0xFFF87171)
}

fun saluto(): String {
    val h = java.time.LocalTime.now().hour
    return when {
        h < 6 -> "Buonanotte"
        h < 13 -> "Buongiorno"
        h < 18 -> "Buon pomeriggio"
        else -> "Buonasera"
    }
}

fun isDarkMode(mode: Int, systemDark: Boolean): Boolean = when (mode) {
    1 -> false
    2 -> true
    else -> systemDark
}
