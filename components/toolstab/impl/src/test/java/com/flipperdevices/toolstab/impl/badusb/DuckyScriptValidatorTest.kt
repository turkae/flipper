package com.flipperdevices.toolstab.impl.badusb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DuckyScriptValidatorTest {

    @Test
    fun `valid script produces no issues`() {
        val script = """
            REM Open notepad and type hello
            DEFAULTDELAY 100
            GUI r
            DELAY 500
            STRING notepad
            ENTER
            DELAY 1000
            STRING hello world
        """.trimIndent()

        val issues = DuckyScriptValidator.validate(script)
        assertTrue(issues.isEmpty())
    }

    @Test
    fun `unknown command is reported`() {
        val issues = DuckyScriptValidator.validate("FOOBAR something")
        assertEquals(1, issues.size)
        assertTrue(issues[0].message.contains("FOOBAR"))
    }

    @Test
    fun `non numeric delay is reported`() {
        val issues = DuckyScriptValidator.validate("DELAY abc")
        assertEquals(1, issues.size)
        assertTrue(issues[0].message.contains("DELAY"))
    }

    @Test
    fun `string without argument is reported`() {
        val issues = DuckyScriptValidator.validate("STRING")
        assertEquals(1, issues.size)
        assertTrue(issues[0].message.contains("STRING"))
    }

    @Test
    fun `blank script is reported as empty`() {
        val issues = DuckyScriptValidator.validate("   \n  \n")
        assertEquals(1, issues.size)
        assertTrue(issues[0].message.contains("boş"))
    }

    @Test
    fun `comment lines are ignored`() {
        val issues = DuckyScriptValidator.validate("REM this is a comment\nREM another one")
        assertTrue(issues.isEmpty())
    }

    @Test
    fun `no-arg commands do not require an argument`() {
        val issues = DuckyScriptValidator.validate("ENTER\nTAB\nCAPSLOCK\nF5")
        assertTrue(issues.isEmpty())
    }
}
