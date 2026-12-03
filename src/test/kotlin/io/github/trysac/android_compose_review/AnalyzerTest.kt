package io.github.trysac.android_compose_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

/** Unit tests of the analyzer: one positive and one negative fixture per rule, plus adversarial neighbours. */
class AnalyzerTest {
    private fun rules(source: String): List<String> = Analyzer.analyze("a.kt", source).map { it.rule }.distinct()

    private fun only(rule: Rule): List<String> = listOf(rule.id)

    @ParameterizedTest
    @EnumSource(Rule::class)
    fun positiveFixtureReportsOnlyItsRule(rule: Rule) {
        assertEquals(only(rule), rules(Samples.positive.getValue(rule)))
    }

    @ParameterizedTest
    @EnumSource(Rule::class)
    fun negativeFixtureIsClean(rule: Rule) {
        assertEquals(emptyList<String>(), rules(Samples.negative.getValue(rule)))
    }

    @ParameterizedTest
    @EnumSource(Rule::class)
    fun everyMessageCarriesAConcreteFix(rule: Rule) {
        assertTrue(rule.message().contains("Fix: "), rule.message())
    }

    @Test
    fun ruleIdsAreStable() {
        assertEquals((1..8).map { "SK068-R0$it" }, Rule.entries.map { it.id })
    }

    @Test
    fun valStateWithoutRememberIsReportedOnItsLine() {
        val finding = Analyzer.analyze("a.kt", Samples.positive.getValue(Rule.R01)).single()
        assertEquals(3, finding.line)
        assertEquals(Severity.ERROR, finding.severity)
        assertTrue(finding.message.contains("remember"))
    }

    @Test
    fun commentsAndStringsDoNotFireRules() {
        assertEquals(emptyList<String>(), rules(Samples.quiet))
    }

    @Test
    fun cleanComposableHasNoFindings() {
        assertEquals(emptyList<String>(), rules(Samples.clean))
    }

    @Test
    fun collectAsStateNeighboursAreNotConfused() {
        val body =
            "    val a = flow.collectAsStateWithLifecycle()\n" +
                "    val b = mycollectAsState()\n    val c = collectAsState2()"
        assertEquals(emptyList<String>(), rules(src("@Composable", "fun A(m: Modifier = Modifier) {", body, "}")))
        assertEquals(only(Rule.R04), rules(src("fun f() {", "    val s = flow.collectAsState(initial = 0)", "}")))
    }

    @Test
    fun importLinesAreIgnored() {
        val source = src("import androidx.compose.runtime.collectAsState", "package a.b")
        assertEquals(emptyList<String>(), rules(source))
    }

    @Test
    fun unstableCollectionParameters() {
        val head = "@Composable"
        assertEquals(only(Rule.R02), rules(src(head, "fun A(a: Map<String, Int>, m: Modifier = Modifier) {", "}")))
        assertEquals(only(Rule.R02), rules(src(head, "fun A(a: Set<String>, m: Modifier = Modifier) {", "}")))
        assertEquals(only(Rule.R02), rules(src(head, "fun A(a: MutableList<Int>, m: Modifier = Modifier) {", "}")))
        val stable = "fun A(@Immutable a: Set<String>, m: Modifier = Modifier) {"
        assertEquals(emptyList<String>(), rules(src(head, stable, "}")))
        val cb = "fun A(cb: (List<Int>) -> Unit, m: Modifier = Modifier) {"
        assertEquals(emptyList<String>(), rules(src(head, cb, "}")))
    }

    @Test
    fun lazyItemsVariants() {
        val head = src("@Composable", "fun A(l: ImmutableList<Int>, m: Modifier = Modifier) {")
        val noParens = src(head, "    LazyColumn {", "        itemsIndexed(l) { i, x -> Text(x) }", "    }", "}")
        assertEquals(only(Rule.R03), rules(noParens))
        val row =
            src(head, "    LazyRow(contentPadding = p) {", "        items(l, key = { it }) { Text(it) }", "    }", "}")
        assertEquals(emptyList<String>(), rules(row))
        val outside = src("@Composable", "fun A(m: Modifier = Modifier) {", "    items(5)", "}")
        assertEquals(emptyList<String>(), rules(outside))
        val multi =
            src(
                head,
                "    LazyColumn(",
                "        modifier = m,",
                "    ) {",
                "        items(l) { Text(it) }",
                "    }",
                "}",
            )
        assertEquals(only(Rule.R03), rules(multi))
    }

    @Test
    fun effectsInTheBody() {
        val head = src("@Composable", "fun A(m: Modifier = Modifier) {")
        assertEquals(only(Rule.R05), rules(src(head, "    client.newCall(request).enqueue(cb)", "}")))
        assertEquals(only(Rule.R05), rules(src(head, "    val d = async { load() }", "}")))
        assertEquals(only(Rule.R05), rules(src(head, "    runBlocking { load() }", "}")))
        val handler = src(head, "    Button(onClick = { scope.launch { go() } }) { Text(x) }", "}")
        assertEquals(emptyList<String>(), rules(handler))
    }

    @Test
    fun expressionBodiedComposableIsAnalyzed() {
        val source =
            src(
                "@Composable",
                "fun Hi(modifier: Modifier = Modifier) = Column(",
                "    modifier,",
                ") {",
                "    val x = mutableStateOf(1)",
                "}",
            )
        assertEquals(only(Rule.R01), rules(source))
    }

    @Test
    fun modifierRuleExemptions() {
        assertEquals(only(Rule.R06), rules(src("@Composable", "fun Title(t: String): Unit {", "}")))
        assertEquals(only(Rule.R06), rules(src("@Composable", "fun <T> Box2(item: T) {", "}")))
        assertEquals(only(Rule.R06), rules(src("@Composable", "fun ColumnScope.Row2(t: String) {", "}")))
        assertEquals(only(Rule.R06), rules(src("@Composable", "fun Hi(name: String) = Text(name)")))
        assertEquals(emptyList<String>(), rules(src("@Preview", "@Composable", "fun Title(t: String) {", "}")))
        assertEquals(emptyList<String>(), rules(src("private @Composable fun Title(t: String) {", "}")))
        assertEquals(emptyList<String>(), rules(src("@Composable", "internal fun Title(t: String) {", "}")))
        assertEquals(emptyList<String>(), rules(src("@Composable", "fun title(t: String) {", "}")))
        assertEquals(emptyList<String>(), rules(src("@Composable", "fun Remember(): Int {", "    return 1", "}")))
    }

    @Test
    fun imageDescriptions() {
        val head = src("@Composable", "fun A(p: Painter, m: Modifier = Modifier) {")
        assertEquals(only(Rule.R07), rules(src(head, "    Image(painter = p)", "}")))
        assertEquals(emptyList<String>(), rules(src(head, "    AsyncImage(model = p)", "}")))
        assertEquals(
            emptyList<String>(),
            rules(src(head, "    Row(modifier = m) { Icon(p, contentDescription = null) }", "}")),
        )
        val clickableImage = "    Image(painter = p, contentDescription = null, modifier = Modifier.clickable { go() })"
        assertEquals(only(Rule.R07), rules(src(head, clickableImage, "}")))
        val closedButton = "    Button(onClick = go) { Text(x) }\n    Icon(p, contentDescription = null)"
        assertEquals(emptyList<String>(), rules(src(head, closedButton, "}")))
    }

    @Test
    fun clickTargetSizes() {
        val head = src("@Composable", "fun A(m: Modifier = Modifier) {")
        val chain =
            src(
                head,
                "    Box(",
                "        modifier = m",
                "            .size(24.dp)",
                "            .clickable { go() },",
                "    )",
                "}",
            )
        val finding = Analyzer.analyze("a.kt", chain).single()
        assertEquals(Rule.R08.id, finding.rule)
        assertEquals(6, finding.line)
        assertEquals(
            only(Rule.R08),
            rules(src(head, "    Box(modifier = m.width(10.dp).combinedClickable { go() })", "}")),
        )
        assertEquals(only(Rule.R08), rules(src(head, "    Box(modifier = m.height(40.5.dp).clickable { go() })", "}")))
        val fixed = "    Box(modifier = m.size(24.dp).minimumInteractiveComponentSize().clickable { go() })"
        assertEquals(emptyList<String>(), rules(src(head, fixed, "}")))
        assertEquals(emptyList<String>(), rules(src(head, "    Box(modifier = m.clickable { go() })", "}")))
    }

    @Test
    fun unbalancedInputNeverThrows() {
        assertEquals(emptyList<String>(), rules(src("@Composable", "fun A(")))
        assertEquals(emptyList<String>(), rules(src("@Composable fun A()")))
        assertEquals(emptyList<String>(), rules(src("@Composable fun A()", "val x = 1 {")))
        assertEquals(only(Rule.R06), rules(src("@Composable fun A() = ")))
        assertEquals(only(Rule.R01), rules(src("@Composable", "fun A(m: Modifier) {", "  val x = mutableStateOf(1)")))
        assertEquals(only(Rule.R03), rules("LazyColumn( items("))
    }

    @Test
    fun findingsAreSortedAndStable() {
        val source = src(Samples.r06Positive, Samples.r04Positive)
        val first = Analyzer.analyze("a.kt", source)
        assertEquals(first, Analyzer.analyze("a.kt", source))
        assertEquals(first.sortedWith(Analyzer.order), first)
        assertEquals(listOf(Rule.R06.id, Rule.R04.id), first.map { it.rule })
    }
}
