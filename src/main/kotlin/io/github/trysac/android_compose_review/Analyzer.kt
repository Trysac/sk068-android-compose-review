package io.github.trysac.android_compose_review

/** Collects findings of one file. */
internal class Emitter(
    private val path: String,
    val source: CleanSource,
) {
    val text: String = source.text
    val findings: MutableList<Finding> = mutableListOf()

    fun add(
        rule: Rule,
        offset: Int,
    ) {
        findings.add(Finding(path, source.lineAt(offset), rule.id, rule.severity, rule.message()))
    }
}

/**
 * Textual analyzer of Kotlin sources. It tokenizes on its own, never compiles, resolves types or
 * executes the analysed code, and reads no environment or network.
 */
public object Analyzer {
    /** Total order of findings: file, line, rule, message. */
    public val order: Comparator<Finding> = compareBy<Finding>({ it.file }, { it.line }, { it.rule }, { it.message })

    /** Analyzes [source], shown as [path] in the findings, and returns them sorted and without duplicates. */
    public fun analyze(
        path: String,
        source: String,
    ): List<Finding> {
        val clean = CleanSource(Sanitizer.clean(source))
        val emitter = Emitter(path, clean)
        for (composable in ComposableParser.parse(clean)) {
            ComposableRules.check(emitter, composable)
        }
        CallRules.check(emitter)
        return emitter.findings.distinct().sortedWith(order)
    }
}
