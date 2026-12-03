package io.github.trysac.android_compose_review

/** Rules evaluated over call sites in the whole file: R03, R04, R07 and R08. */
internal object CallRules {
    private const val MIN_TARGET_DP: Double = 48.0
    private const val LAZY = "Column|Row|VerticalGrid|HorizontalGrid|VerticalStaggeredGrid|HorizontalStaggeredGrid"
    private const val BUTTONS =
        "IconToggleButton|IconButton|OutlinedButton|TextButton|FilledTonalButton|ElevatedButton|Button"
    private const val FABS = "SmallFloatingActionButton|ExtendedFloatingActionButton|FloatingActionButton"
    private const val DIMS = "size|requiredSize|width|requiredWidth|height|requiredHeight"
    private val lazyHost = Regex("""\bLazy(?:$LAZY)\s*[({]""")
    private val itemsCall = Regex("""(?<![\w.])(?:items|itemsIndexed)\s*(?:<[^>(]*>)?\s*\(""")
    private val keyArg = Regex("""\bkey\s*=""")
    private val collectState = Regex("""\bcollectAsState\b""")
    private val imageCall = Regex("""\b(?:Image|Icon)\s*\(""")
    private val nullDescription = Regex("""\bcontentDescription\s*=\s*null\b""")
    private val interactiveParent = Regex("""\b(?:$BUTTONS|$FABS)\s*[({]""")
    private val interactiveModifier = Regex("""\.(?:combinedC|c)lickable\b|\.toggleable\b|\.selectable\b""")
    private val clickable = Regex("""\b(?:combinedC|c)lickable\b""")
    private val smallSize = Regex("""\.(?:$DIMS)\s*\(\s*(\d+(?:\.\d+)?)\s*\.dp""")

    fun check(emitter: Emitter) {
        lazyKeys(emitter)
        for (match in collectState.findAll(emitter.text)) {
            emitter.add(Rule.R04, match.range.first)
        }
        images(emitter)
        clickTargets(emitter)
    }

    private fun lazyKeys(emitter: Emitter) {
        val text = emitter.text
        for (host in lazyHost.findAll(text)) {
            val (start, end) = hostRegion(text, host.range.last)
            itemsWithoutKey(emitter, start, end)
        }
    }

    private fun hostRegion(
        text: String,
        open: Int,
    ): Pair<Int, Int> {
        var end = Balance.closeOrEnd(text, open)
        val next = nextNonSpace(text, end + 1)
        if (text[open] == '(' && next < text.length && text[next] == '{') {
            end = Balance.closeOrEnd(text, next)
        }
        return open to minOf(end + 1, text.length)
    }

    private fun nextNonSpace(
        text: String,
        from: Int,
    ): Int {
        var i = from
        while (i < text.length && text[i].isWhitespace()) {
            i++
        }
        return i
    }

    private fun itemsWithoutKey(
        emitter: Emitter,
        start: Int,
        end: Int,
    ) {
        val text = emitter.text
        for (match in itemsCall.findAll(text.substring(start, end))) {
            val open = start + match.range.last
            val args = text.substring(open, minOf(Balance.closeOrEnd(text, open) + 1, text.length))
            if (!keyArg.containsMatchIn(args)) {
                emitter.add(Rule.R03, start + match.range.first)
            }
        }
    }

    private fun images(emitter: Emitter) {
        val text = emitter.text
        for (match in imageCall.findAll(text)) {
            val open = match.range.last
            val args = text.substring(open, minOf(Balance.closeOrEnd(text, open) + 1, text.length))
            val missing = !args.contains("contentDescription")
            val hidden = nullDescription.containsMatchIn(args) && isInteractive(text, open, args)
            if (missing || hidden) {
                emitter.add(Rule.R07, match.range.first)
            }
        }
    }

    private fun isInteractive(
        text: String,
        open: Int,
        args: String,
    ): Boolean {
        if (interactiveModifier.containsMatchIn(args)) {
            return true
        }
        return interactiveParent.findAll(text.substring(0, open)).any { enclosing(text, it.range.last, open) }
    }

    private fun enclosing(
        text: String,
        from: Int,
        to: Int,
    ): Boolean = Balance.net(text, from, to, '{', '}') > 0 || Balance.net(text, from, to, '(', ')') > 0

    private fun clickTargets(emitter: Emitter) {
        for (match in clickable.findAll(emitter.text)) {
            val chain = emitter.source.chain(emitter.source.lineAt(match.range.first))
            if (!chain.contains("minimumInteractiveComponentSize") && tooSmall(chain)) {
                emitter.add(Rule.R08, match.range.first)
            }
        }
    }

    private fun tooSmall(chain: String): Boolean =
        smallSize.findAll(chain).any { it.groupValues[1].toDouble() < MIN_TARGET_DP }
}
