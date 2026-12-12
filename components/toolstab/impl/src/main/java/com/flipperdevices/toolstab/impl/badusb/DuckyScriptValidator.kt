package com.flipperdevices.toolstab.impl.badusb

/**
 * Basit bir Ducky Script (BadUSB) sözdizimi denetleyicisi.
 *
 * Flipper'ın Bad KB uygulaması çalıştırmadan önce dosyayı kendi
 * yorumlayıcısıyla ayrıştırır; burada amaç cihaza göndermeden önce
 * telefon tarafında bariz yazım hatalarını (yanlış komut adı, sayısal
 * olmayan DELAY/DEFAULTDELAY değeri vb.) yakalamaktır. Flipper'ın kendi
 * yorumlayıcısının her ayrıntısını yeniden üretmez.
 */
object DuckyScriptValidator {

    private val NO_ARG_COMMANDS = setOf(
        "ENTER", "TAB", "SPACE", "CAPSLOCK", "ESC", "ESCAPE", "BACKSPACE",
        "DELETE", "DEL", "HOME", "END", "INSERT", "PAGEUP", "PAGEDOWN",
        "UP", "DOWN", "LEFT", "RIGHT", "PRINTSCREEN", "SCROLLLOCK", "PAUSE",
        "BREAK", "NUMLOCK", "APP", "MENU", "F1", "F2", "F3", "F4", "F5",
        "F6", "F7", "F8", "F9", "F10", "F11", "F12"
    )

    private val ARG_REQUIRED_COMMANDS = setOf(
        "STRING", "STRINGLN", "DELAY", "DEFAULTDELAY", "DEFAULT_DELAY",
        "REPEAT", "GUI", "WINDOWS", "CTRL", "CONTROL", "ALT", "SHIFT",
        "ALTCHAR", "CTRL-ALT", "ID", "WAIT_FOR_BUTTON_PRESS", "LED_OFF",
        "LED_ON"
    )

    private val KNOWN_COMMANDS = NO_ARG_COMMANDS + ARG_REQUIRED_COMMANDS + setOf("REM")

    data class Issue(
        val lineNumber: Int,
        val lineContent: String,
        val message: String,
    )

    fun validate(script: String): List<Issue> {
        val issues = mutableListOf<Issue>()
        val lines = script.lines()

        if (lines.all { it.isBlank() }) {
            return listOf(Issue(0, "", "Script boş"))
        }

        lines.forEachIndexed { index, rawLine ->
            val lineNumber = index + 1
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("REM")) return@forEachIndexed

            val firstToken = line.substringBefore(' ').uppercase()
            val rest = line.substringAfter(' ', missingDelimiterValue = "").trim()

            when {
                firstToken !in KNOWN_COMMANDS -> issues.add(
                    Issue(lineNumber, rawLine, "Bilinmeyen komut: \"$firstToken\"")
                )

                firstToken in setOf("DELAY", "DEFAULTDELAY", "DEFAULT_DELAY", "REPEAT") &&
                    rest.toIntOrNull() == null -> issues.add(
                    Issue(lineNumber, rawLine, "\"$firstToken\" için sayısal bir değer bekleniyor")
                )

                firstToken in ARG_REQUIRED_COMMANDS && rest.isEmpty() &&
                    firstToken !in setOf("LED_OFF", "LED_ON") -> issues.add(
                    Issue(lineNumber, rawLine, "\"$firstToken\" bir argüman bekliyor")
                )
            }
        }

        return issues
    }
}
