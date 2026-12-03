package io.github.trysac.android_compose_review

/** A `@Composable fun` found in a cleaned source; offsets index the cleaned text. */
internal data class ComposableFn(
    val name: String,
    val nameOffset: Int,
    val header: String,
    val paramsStart: Int,
    val paramsEnd: Int,
    val bodyStart: Int,
    val bodyEnd: Int,
    val returnsValue: Boolean,
)

/** Finds composable functions with bracket matching; it never resolves types. */
internal object ComposableParser {
    private const val MODIFIERS = """(?:(?:public|private|internal|protected|inline|open|override)\s+)*"""
    private val signature = Regex("""@Composable\s+($MODIFIERS)fun\s+(?:<[^>(]*>\s*)?(?:[\w.<>?]+\.)?(\w+)\s*\(""")
    private val bodyStart = Regex("[{=]")
    private val unitReturn = Regex("""^:\s*Unit$""")

    fun parse(src: CleanSource): List<ComposableFn> {
        val text = src.text
        return signature.findAll(text).mapNotNull { build(src, it) }.toList()
    }

    private fun build(
        src: CleanSource,
        match: MatchResult,
    ): ComposableFn? {
        val text = src.text
        val close = Balance.close(text, match.range.last)
        val at = if (close < 0) -1 else bodyStart.find(text, close + 1)?.range?.first ?: -1
        val between = if (at < 0) "" else text.substring(close + 1, at).trim()
        val valid = at >= 0 && (between.isEmpty() || between.startsWith(":"))
        return if (valid) assemble(src, match, close, at) else null
    }

    private fun assemble(
        src: CleanSource,
        match: MatchResult,
        close: Int,
        at: Int,
    ): ComposableFn {
        val text = src.text
        val between = text.substring(close + 1, at).trim()
        val end = if (text[at] == '{') Balance.closeOrEnd(text, at) else expressionEnd(text, at + 1)
        return ComposableFn(
            name = match.groupValues[2],
            nameOffset = match.groups[2]?.range?.first ?: match.range.first,
            header = src.header(match.range.first) + " " + match.groupValues[1],
            paramsStart = match.range.last + 1,
            paramsEnd = close,
            bodyStart = at + 1,
            bodyEnd = end,
            returnsValue = between.isNotEmpty() && !unitReturn.matches(between),
        )
    }

    private fun expressionEnd(
        text: String,
        from: Int,
    ): Int {
        var depth = 0
        var i = from
        while (i < text.length && !(text[i] == '\n' && depth <= 0)) {
            depth += Balance.delta(text[i])
            i++
        }
        return i
    }
}
