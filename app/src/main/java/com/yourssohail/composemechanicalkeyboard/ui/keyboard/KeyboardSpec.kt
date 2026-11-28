package com.yourssohail.composemechanicalkeyboard.ui.keyboard

internal data class KeySpec(
    val id: Int,
    val label: String,
    val row: Int,
    val xUnits: Float,
    val widthUnits: Float = 1f,
)

internal enum class RgbMode(val label: String) {
    STATIC("Static"),
    WAVE("Wave"),
    BREATHING("Breathe"),
    REACTIVE("Reactive"),
    RIPPLE("Ripple"),
    OFF("Off"),
}

internal data class RgbSettings(
    val mode: RgbMode = RgbMode.WAVE,
    val hue: Float = 190f,
    val brightness: Float = 0.85f,
    val speed: Float = 1f,
)

/**
 * Classic ANSI 60% QWERTY: 15 units wide, 5 rows tall.
 * Every key is declared explicitly so no row can be skipped by a generator loop.
 */
internal object KeyboardSpec {
    const val COLUMNS = 15
    const val ROWS = 5

    val keys: List<KeySpec> = listOf(
        // Row 0
        KeySpec(0, "Esc", 0, 0f),
        KeySpec(1, "1", 0, 1f),
        KeySpec(2, "2", 0, 2f),
        KeySpec(3, "3", 0, 3f),
        KeySpec(4, "4", 0, 4f),
        KeySpec(5, "5", 0, 5f),
        KeySpec(6, "6", 0, 6f),
        KeySpec(7, "7", 0, 7f),
        KeySpec(8, "8", 0, 8f),
        KeySpec(9, "9", 0, 9f),
        KeySpec(10, "0", 0, 10f),
        KeySpec(11, "-", 0, 11f),
        KeySpec(12, "=", 0, 12f),
        KeySpec(13, "Backspace", 0, 13f, 2f),

        // Row 1 — QWERTY
        KeySpec(14, "Tab", 1, 0f, 1.5f),
        KeySpec(15, "Q", 1, 1.5f),
        KeySpec(16, "W", 1, 2.5f),
        KeySpec(17, "E", 1, 3.5f),
        KeySpec(18, "R", 1, 4.5f),
        KeySpec(19, "T", 1, 5.5f),
        KeySpec(20, "Y", 1, 6.5f),
        KeySpec(21, "U", 1, 7.5f),
        KeySpec(22, "I", 1, 8.5f),
        KeySpec(23, "O", 1, 9.5f),
        KeySpec(24, "P", 1, 10.5f),
        KeySpec(25, "[", 1, 11.5f),
        KeySpec(26, "]", 1, 12.5f),
        KeySpec(27, "\\", 1, 13.5f, 1.5f),

        // Row 2 — ASDF
        KeySpec(28, "Caps", 2, 0f, 1.75f),
        KeySpec(29, "A", 2, 1.75f),
        KeySpec(30, "S", 2, 2.75f),
        KeySpec(31, "D", 2, 3.75f),
        KeySpec(32, "F", 2, 4.75f),
        KeySpec(33, "G", 2, 5.75f),
        KeySpec(34, "H", 2, 6.75f),
        KeySpec(35, "J", 2, 7.75f),
        KeySpec(36, "K", 2, 8.75f),
        KeySpec(37, "L", 2, 9.75f),
        KeySpec(38, ";", 2, 10.75f),
        KeySpec(39, "'", 2, 11.75f),
        KeySpec(40, "Enter", 2, 12.75f, 2.25f),

        // Row 3 — ZXCV
        KeySpec(41, "Shift", 3, 0f, 2.25f),
        KeySpec(42, "Z", 3, 2.25f),
        KeySpec(43, "X", 3, 3.25f),
        KeySpec(44, "C", 3, 4.25f),
        KeySpec(45, "V", 3, 5.25f),
        KeySpec(46, "B", 3, 6.25f),
        KeySpec(47, "N", 3, 7.25f),
        KeySpec(48, "M", 3, 8.25f),
        KeySpec(49, ",", 3, 9.25f),
        KeySpec(50, ".", 3, 10.25f),
        KeySpec(51, "/", 3, 11.25f),
        KeySpec(52, "Shift", 3, 12.25f, 2.75f),

        // Row 4
        KeySpec(53, "Ctrl", 4, 0f, 1.25f),
        KeySpec(54, "Win", 4, 1.25f, 1.25f),
        KeySpec(55, "Alt", 4, 2.5f, 1.25f),
        KeySpec(56, "Space", 4, 3.75f, 6.25f),
        KeySpec(57, "Alt", 4, 10f, 1.25f),
        KeySpec(58, "Fn", 4, 11.25f, 1.25f),
        KeySpec(59, "Menu", 4, 12.5f, 1.25f),
        KeySpec(60, "Ctrl", 4, 13.75f, 1.25f),
    )
}
