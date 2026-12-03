package io.github.trysac.android_compose_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path

/** End-to-end tests of the command line over temporary copies of the fixtures. */
class CliTest {
    private data class Result(
        val code: Int,
        val out: String,
        val err: String,
    )

    private fun exec(args: List<String>): Result {
        val out = ByteArrayOutputStream()
        val err = ByteArrayOutputStream()
        val code = Cli.run(args, PrintStream(out, true, "UTF-8"), PrintStream(err, true, "UTF-8"))
        return Result(code, out.toString(Charsets.UTF_8), err.toString(Charsets.UTF_8))
    }

    private fun write(
        dir: Path,
        name: String,
        text: String,
    ): Path {
        val file = dir.resolve(name)
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
        return file
    }

    @ParameterizedTest
    @EnumSource(Rule::class)
    fun everyRuleFiresEndToEnd(
        rule: Rule,
        @TempDir dir: Path,
    ) {
        write(dir, "pos.kt", Samples.positive.getValue(rule))
        write(dir, "neg.kt", Samples.negative.getValue(rule))
        val result = exec(listOf("check", dir.toString(), "--format", "json"))
        assertEquals(1, result.code)
        assertTrue(result.out.contains("\"file\":\"pos.kt\""))
        assertTrue(result.out.contains("\"rule\":\"${rule.id}\""))
        assertFalse(result.out.contains("neg.kt"))
        assertEquals("", result.err)
    }

    @ParameterizedTest
    @EnumSource(Rule::class)
    fun negativeFixtureExitsZero(
        rule: Rule,
        @TempDir dir: Path,
    ) {
        write(dir, "neg.kt", Samples.negative.getValue(rule))
        val result = exec(listOf("check", dir.toString(), "--format", "md"))
        assertEquals(0, result.code)
        assertEquals("# Compose review\n\nNo findings.\n", result.out)
    }

    @Test
    fun composableWithRememberAndKeyExitsZero(
        @TempDir dir: Path,
    ) {
        write(dir, "Names.kt", Samples.clean)
        val result = exec(listOf("check", dir.toString()))
        assertEquals(0, result.code)
        assertEquals("{\"tool\":\"compose-review\",\"count\":0,\"findings\":[]}\n", result.out)
    }

    @Test
    fun commentsAndStringsDoNotFire(
        @TempDir dir: Path,
    ) {
        write(dir, "Quiet.kt", Samples.quiet)
        assertEquals(0, exec(listOf("check", dir.toString())).code)
    }

    @Test
    fun folderWithoutKotlinFilesIsAUsageError(
        @TempDir dir: Path,
    ) {
        write(dir, "notes.txt", "nothing")
        val result = exec(listOf("check", dir.toString()))
        assertEquals(2, result.code)
        assertEquals("", result.out)
        assertTrue(result.err.contains("no .kt files"))
    }

    @Test
    fun exactMarkdownAndJsonReports(
        @TempDir dir: Path,
    ) {
        write(dir, "Demo.kt", Samples.r01Positive)
        val message = Rule.R01.message()
        val md = exec(listOf("check", dir.toString(), "--format=md"))
        val expectedMd = "# Compose review\n\nFindings: 1\n\n## error (1)\n\n- `Demo.kt:3` **SK068-R01** $message\n"
        assertEquals(expectedMd, md.out)
        val json = exec(listOf("check", dir.toString(), "--format", "json"))
        val item =
            "{\"file\":\"Demo.kt\",\"line\":3,\"rule\":\"SK068-R01\"," +
                "\"severity\":\"error\",\"message\":\"$message\"}"
        assertEquals("{\"tool\":\"compose-review\",\"count\":1,\"findings\":[$item]}\n", json.out)
    }

    @Test
    fun outputIsByteIdenticalAcrossRuns(
        @TempDir dir: Path,
    ) {
        Samples.positive.forEach { (rule, text) -> write(dir, "${rule.id}/f.kt", text) }
        val args = listOf("check", dir.toString(), "--format", "json")
        val first = exec(args)
        val second = exec(args)
        assertEquals(1, first.code)
        assertEquals(first.out, second.out)
        val order = Rule.entries.map { first.out.indexOf("${it.id}/f.kt") }
        assertEquals(order.sorted(), order)
    }

    @Test
    fun minSeverityFiltersFindings(
        @TempDir dir: Path,
    ) {
        write(dir, "w.kt", Samples.r03Positive)
        assertEquals(0, exec(listOf("check", dir.toString(), "--min-severity", "error")).code)
        assertEquals(1, exec(listOf("check", dir.toString(), "--min-severity=warning")).code)
        write(dir, "i.kt", Samples.r06Positive)
        val result = exec(listOf("check", dir.toString(), "--min-severity", "warning"))
        assertFalse(result.out.contains("SK068-R06"))
        write(dir, "e.kt", Samples.r01Positive)
        assertEquals(1, exec(listOf("check", dir.toString(), "--min-severity", "error")).code)
    }

    @Test
    fun usageErrorsExitTwo() {
        val cases =
            listOf(
                emptyList(),
                listOf("scan", "x"),
                listOf("check"),
                listOf("check", "--bogus", "x"),
                listOf("check", "x", "--format"),
                listOf("check", "x", "--format", "xml"),
                listOf("check", "x", "--min-severity", "loud"),
                listOf("check", "a", "b"),
                listOf("check", "does-not-exist-anywhere"),
            )
        for (args in cases) {
            val result = exec(args)
            assertEquals(2, result.code, args.toString())
            assertEquals("", result.out)
            assertTrue(result.err.startsWith("compose-review: "))
        }
        assertTrue(exec(listOf("check", "--bogus", "x")).err.contains("unknown option"))
        assertEquals(2, exec(listOf("check", "a\u0000b")).code)
    }

    @Test
    fun singleFileUsesItsNameAndMustEndInKt(
        @TempDir dir: Path,
    ) {
        val file = write(dir, "deep/One.kt", Samples.r04Positive)
        val result = exec(listOf("check", file.toString()))
        assertEquals(1, result.code)
        assertTrue(result.out.contains("\"file\":\"One.kt\""))
        val text = write(dir, "notes.txt", "x")
        assertEquals(2, exec(listOf("check", text.toString())).code)
    }

    @Test
    fun buildFoldersAreSkipped(
        @TempDir dir: Path,
    ) {
        write(dir, "build/gen/Gen.kt", Samples.r01Positive)
        write(dir, "ok.kt", Samples.clean)
        assertEquals(0, exec(listOf("check", dir.toString())).code)
    }

    @Test
    fun unreadableAndOversizedFilesAreInputErrors(
        @TempDir dir: Path,
    ) {
        Files.write(dir.resolve("bad.kt"), byteArrayOf(0xC3.toByte(), 0x28))
        val bad = exec(listOf("check", dir.toString()))
        assertEquals(2, bad.code)
        assertTrue(bad.err.contains("cannot read"))
        Files.delete(dir.resolve("bad.kt"))
        Files.write(dir.resolve("big.kt"), ByteArray((SourceFinder.MAX_BYTES + 1).toInt()) { 'a'.code.toByte() })
        val big = exec(listOf("check", dir.toString()))
        assertEquals(2, big.code)
        assertTrue(big.err.contains("exceeds"))
    }

    @Test
    fun tooManyFilesAreRejected(
        @TempDir dir: Path,
    ) {
        write(dir, "a.kt", Samples.clean)
        write(dir, "b.kt", Samples.clean)
        val error = assertThrows<ComposeReviewException> { SourceFinder.find(dir.toString(), 1) }
        assertEquals(ErrorCode.LIMIT, error.code)
        assertEquals(2, SourceFinder.find(dir.toString(), 2).size)
    }

    @Test
    fun parserReportsCodes() {
        assertEquals(ErrorCode.USAGE, assertThrows<ComposeReviewException> { ArgParser.parse(emptyList()) }.code)
        val options = ArgParser.parse(listOf("check", "p", "--format", "md", "--min-severity", "error"))
        assertEquals(Options("p", Format.MD, Severity.ERROR), options)
    }
}
