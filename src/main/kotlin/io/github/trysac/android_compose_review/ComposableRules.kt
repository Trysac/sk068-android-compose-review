package io.github.trysac.android_compose_review

/** Rules evaluated per composable function: R01, R02, R05 and R06. */
internal object ComposableRules {
    private const val WINDOW = 160
    private val mutableState = Regex("""\bmutable(?:Int|Long|Float|Double)?State(?:List|Map)?Of\b""")
    private val unstable = Regex(""":\s*(?:kotlin\.collections\.)?(?:Mutable)?(?:List|Map|Set|Collection)\s*<""")
    private val stableMark = Regex("""@(?:Immutable|Stable)\b""")
    private val effectCall =
        Regex("""\b(?:launch|async|runBlocking)\s*[({]|\.(?:enqueue|execute|newCall|openConnection)\s*\(""")
    private val modifierParam = Regex(""":\s*Modifier\b""")
    private val hidden = Regex("""\b(?:private|internal|protected)\b""")

    fun check(
        emitter: Emitter,
        fn: ComposableFn,
    ) {
        stateInComposable(emitter, fn)
        unstableParams(emitter, fn)
        bodyEffects(emitter, fn)
        missingModifier(emitter, fn)
    }

    private fun stateInComposable(
        emitter: Emitter,
        fn: ComposableFn,
    ) {
        val text = emitter.text
        val body = text.substring(fn.bodyStart, fn.bodyEnd)
        for (match in mutableState.findAll(body)) {
            val at = fn.bodyStart + match.range.first
            if (!insideRemember(text, at)) {
                emitter.add(Rule.R01, at)
            }
        }
    }

    private fun insideRemember(
        text: String,
        at: Int,
    ): Boolean {
        val window = text.substring(maxOf(0, at - WINDOW), at)
        val index = window.lastIndexOf("remember")
        return index >= 0 && !window.substring(index).contains('}')
    }

    private fun unstableParams(
        emitter: Emitter,
        fn: ComposableFn,
    ) {
        val params = emitter.text.substring(fn.paramsStart, fn.paramsEnd)
        for ((offset, segment) in splitParams(params)) {
            if (unstable.containsMatchIn(segment) && !stableMark.containsMatchIn(segment)) {
                val lead = segment.length - segment.trimStart().length
                emitter.add(Rule.R02, fn.paramsStart + offset + lead)
            }
        }
    }

    private fun splitParams(params: String): List<Pair<Int, String>> {
        val parts = mutableListOf<Pair<Int, String>>()
        var depth = 0
        var from = 0
        for (i in params.indices) {
            if (params[i] == ',' && depth == 0) {
                parts.add(from to params.substring(from, i))
                from = i + 1
            } else {
                depth += nesting(params, i)
            }
        }
        parts.add(from to params.substring(from))
        return parts
    }

    private fun nesting(
        text: String,
        i: Int,
    ): Int =
        when (text[i]) {
            '<' -> 1
            '>' -> if (i > 0 && text[i - 1] == '-') 0 else -1
            else -> Balance.delta(text[i])
        }

    private fun bodyEffects(
        emitter: Emitter,
        fn: ComposableFn,
    ) {
        val text = emitter.text
        val body = text.substring(fn.bodyStart, fn.bodyEnd)
        for (match in effectCall.findAll(body)) {
            val at = fn.bodyStart + match.range.first
            if (Balance.depth(text, fn.bodyStart, at) == 0) {
                emitter.add(Rule.R05, at)
            }
        }
    }

    private fun missingModifier(
        emitter: Emitter,
        fn: ComposableFn,
    ) {
        val params = emitter.text.substring(fn.paramsStart, fn.paramsEnd)
        val isPublic = !hidden.containsMatchIn(fn.header)
        val isUi = fn.name.first().isUpperCase() && !fn.returnsValue
        val isPreview = fn.header.contains("@Preview")
        val candidate = isPublic && isUi && !isPreview
        if (candidate && !modifierParam.containsMatchIn(params)) {
            emitter.add(Rule.R06, fn.nameOffset)
        }
    }
}
