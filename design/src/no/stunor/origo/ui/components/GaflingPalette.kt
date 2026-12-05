package no.stunor.origo.ui.components

/** Course-map purple: reserved for segments shared by every fork of a course. */
const val COURSE_COMMON_COLOR_HEX = "#9C27B0"

private val GAFLING_COLORS = listOf("#D32F2F", "#1976D2", "#388E3C", "#F57C00", "#00838F", "#6D4C41")

/** Stable per-fork colour, cycling if a course somehow has more forks than colours. */
fun gaflingColorHex(index: Int): String = GAFLING_COLORS[index.mod(GAFLING_COLORS.size)]

/** "#RRGGBB" -> opaque ARGB long usable as `Color(value)`. */
fun parseHexColorArgb(hex: String): Long = 0xFF000000L or hex.removePrefix("#").toLong(16)
