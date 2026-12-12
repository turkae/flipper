package com.flipperdevices.toolstab.impl.badusb

/**
 * Ready-made DuckyScript starting points for each target OS. These are
 * intentionally harmless (open a text editor / terminal and type a message)
 * so that pasting a template never runs anything destructive by itself -
 * the user still edits and reviews the script before running it.
 */
object DuckyScriptTemplates {
    data class Template(val label: String, val script: String)

    val all: List<Template> = listOf(
        Template(
            label = "Windows",
            script = """
                REM Windows ornek: Calistir penceresini ac ve Not Defteri'ni baslat
                DELAY 1000
                GUI r
                DELAY 300
                STRING notepad
                ENTER
                DELAY 800
                STRING Bu script Flipper Zero Android uygulamasindan calistirildi.
            """.trimIndent()
        ),
        Template(
            label = "macOS",
            script = """
                REM macOS ornek: Spotlight ile TextEdit'i ac
                DELAY 1000
                GUI SPACE
                DELAY 300
                STRING TextEdit
                ENTER
                DELAY 800
                STRING Bu script Flipper Zero Android uygulamasindan calistirildi.
            """.trimIndent()
        ),
        Template(
            label = "Linux",
            script = """
                REM Linux ornek: bir terminal acip komut yaz (ortama gore kisayol degisebilir)
                DELAY 1000
                CTRL ALT t
                DELAY 800
                STRING echo "Bu script Flipper Zero Android uygulamasindan calistirildi."
                ENTER
            """.trimIndent()
        ),
        Template(
            label = "Android",
            script = """
                REM Android ornek: BadUSB HID klavye olarak bosluk tusuna basar (ekrani uyandirir)
                DELAY 1000
                SPACE
                DELAY 300
                STRING Bu script Flipper Zero Android uygulamasindan calistirildi.
            """.trimIndent()
        )
    )
}
