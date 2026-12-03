package io.github.trysac.android_compose_review

import net.jqwik.api.Arbitraries
import net.jqwik.api.Arbitrary
import net.jqwik.api.ForAll
import net.jqwik.api.Property
import net.jqwik.api.Provide
import org.junit.jupiter.api.Assertions.assertEquals

private const val MAX_PARTS = 30

private val pieces =
    arrayOf(
        "@Composable ",
        "fun A(",
        ")",
        "{",
        "}",
        " = ",
        "LazyColumn(",
        "items(",
        "Icon(",
        ".clickable",
        ".size(24.dp)",
        "launch {",
        "mutableStateOf(0)",
        "\n",
        "remember ",
        "contentDescription = null",
        "Modifier",
        ": List<String>",
        "\"",
        "//",
        "/*",
        "*/",
        "'",
        "collectAsState()",
        "IconButton(",
    )

/** Property tests: invariants of the tokenizer and of the analyzer over arbitrary input. */
class PropertiesTest {
    @Provide
    fun fragments(): Arbitrary<List<String>> = Arbitraries.of(*pieces).list().ofMaxSize(MAX_PARTS)

    @Property
    fun cleanKeepsLengthAndLineBreaks(
        @ForAll source: String,
    ) {
        val clean = Sanitizer.clean(source)
        assertEquals(source.length, clean.length)
        assertEquals(source.count { it == '\n' }, clean.count { it == '\n' })
    }

    @Property
    fun analyzerIsDeterministicSortedAndTotal(
        @ForAll("fragments") parts: List<String>,
    ) {
        val source = parts.joinToString("")
        val first = Analyzer.analyze("p.kt", source)
        assertEquals(first, Analyzer.analyze("p.kt", source))
        assertEquals(first.sortedWith(Analyzer.order), first)
    }

    @Property
    fun analyzerNeverThrowsOnArbitraryText(
        @ForAll source: String,
    ) {
        assertEquals(Analyzer.analyze("p.kt", source), Analyzer.analyze("p.kt", source))
    }
}
