package io.github.trysac.android_compose_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Tests of the tokenizer step. */
class SanitizerTest {
    @Test
    fun stringsAndLineCommentsAreBlankedWithLengthKept() {
        val source = "val a = \"xx\" // yy\nb"
        val clean = Sanitizer.clean(source)
        assertEquals(source.length, clean.length)
        assertFalse(clean.contains('x'))
        assertFalse(clean.contains('y'))
        assertTrue(clean.endsWith("\nb"))
    }

    @Test
    fun nestedBlockCommentsAreBlanked() {
        assertEquals("d", Sanitizer.clean("/* a /* b */ c */ d").trim())
        assertEquals("", Sanitizer.clean("/* open forever").trim())
    }

    @Test
    fun rawStringsKeepLineBreaks() {
        val source = "val s = \"\"\"\nfoo\n\"\"\"\nkeep"
        val clean = Sanitizer.clean(source)
        assertFalse(clean.contains("foo"))
        assertTrue(clean.endsWith("keep"))
        assertEquals(source.count { it == '\n' }, clean.count { it == '\n' })
        assertEquals("", Sanitizer.clean("\"\"\"never closed").trim())
        assertEquals("keep", Sanitizer.clean("\"\"\"\"a\"\"\"\"\" keep").trim())
    }

    @Test
    fun unterminatedStringStopsAtTheLineBreak() {
        assertTrue(Sanitizer.clean("\"abc\nkeep").endsWith("keep"))
        assertEquals("", Sanitizer.clean("\"abc").trim())
        assertEquals("keep", Sanitizer.clean("\"a\\\"b\" keep").trim())
        assertEquals("", Sanitizer.clean("\"a\\").trim())
    }

    @Test
    fun characterLiteralsDoNotStartStrings() {
        assertEquals("keep", Sanitizer.clean("'\"' keep").trim())
        assertEquals("keep", Sanitizer.clean("'\\'' keep").trim())
        assertEquals("keep", Sanitizer.clean("'\\u0041' keep").trim())
        assertTrue(Sanitizer.clean("it's keep").endsWith("keep"))
        assertEquals("'", Sanitizer.clean("'"))
    }

    @Test
    fun importAndPackageLinesAreBlanked() {
        val clean = Sanitizer.clean("package a.b\nimport x.collectAsState\nfun f()")
        assertFalse(clean.contains("collectAsState"))
        assertTrue(clean.endsWith("fun f()"))
    }
}
