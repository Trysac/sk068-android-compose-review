package io.github.trysac.android_compose_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Tests of the report renderers and of the value parsers. */
class ReportTest {
    @Test
    fun jsonEscapesQuotesBackslashesAndControlCharacters() {
        val finding = Finding("a\"b\\c.kt", 2, "SK068-R01", Severity.ERROR, "tab\there\u0001\nr\r")
        val expected =
            """{"tool":"compose-review","count":1,"findings":[{"file":"a\"b\\c.kt","line":2,"rule":"SK068-R01",""" +
                """"severity":"error","message":"tab\there\u0001\nr\r"}]}"""
        assertEquals(expected + "\n", Report.render(listOf(finding), Format.JSON))
    }

    @Test
    fun emptyReports() {
        assertEquals(
            "{\"tool\":\"compose-review\",\"count\":0,\"findings\":[]}\n",
            Report.render(emptyList(), Format.JSON),
        )
        assertEquals("# Compose review\n\nNo findings.\n", Report.render(emptyList(), Format.MD))
    }

    @Test
    fun markdownGroupsBySeverityMostSevereFirst() {
        val findings =
            listOf(
                Finding("a.kt", 1, "SK068-R03", Severity.WARNING, "w"),
                Finding("a.kt", 2, "SK068-R01", Severity.ERROR, "e"),
                Finding("a.kt", 3, "SK068-R06", Severity.INFO, "i"),
            )
        val md = Report.render(findings, Format.MD)
        assertTrue(md.indexOf("## error (1)") < md.indexOf("## warning (1)"))
        assertTrue(md.indexOf("## warning (1)") < md.indexOf("## info (1)"))
        assertTrue(md.contains("- `a.kt:2` **SK068-R01** e"))
        assertTrue(md.contains("Findings: 3"))
    }

    @Test
    fun valueParsers() {
        assertEquals(Format.MD, Format.parse("md"))
        assertEquals(Format.JSON, Format.parse("json"))
        assertEquals(Severity.WARNING, Severity.parse("warning"))
        assertEquals(ErrorCode.USAGE, assertThrows<ComposeReviewException> { Format.parse("xml") }.code)
        assertEquals(ErrorCode.USAGE, assertThrows<ComposeReviewException> { Severity.parse("loud") }.code)
    }

    @Test
    fun errorMessagesAreShort() {
        val error = assertThrows<ComposeReviewException> { Format.parse("x".repeat(500)) }
        assertTrue((error.message ?: "").length < 200)
    }
}
