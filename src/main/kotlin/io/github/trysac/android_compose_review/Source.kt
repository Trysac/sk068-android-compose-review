package io.github.trysac.android_compose_review

/** A cleaned source text (see [Sanitizer]) with line lookup helpers. */
internal class CleanSource(
    val text: String,
) {
    private val starts: IntArray = lineStarts(text)

    /** 1-based line of the character at [offset]. */
    fun lineAt(offset: Int): Int {
        val index = starts.binarySearch(offset)
        return if (index >= 0) index + 1 else -index - 1
    }

    /** Text of the 1-based [line] without its line break. */
    fun lineText(line: Int): String {
        val from = starts[line - 1]
        val to = if (line < starts.size) starts[line] else text.length
        return text.substring(from, to).trimEnd('\n', '\r')
    }

    /** Text before [offset] on its line plus the annotation-only lines directly above it. */
    fun header(offset: Int): String {
        val line = lineAt(offset)
        val sb = StringBuilder(text.substring(starts[line - 1], offset))
        var k = line - 1
        while (k >= 1 && lineText(k).trimStart().startsWith("@")) {
            sb.append(' ').append(lineText(k))
            k--
        }
        return sb.toString()
    }

    /** The line plus the neighbouring lines that continue a `.call()` chain. */
    fun chain(line: Int): String {
        var first = line
        while (first > 1 && lineText(first).trimStart().startsWith(".")) {
            first--
        }
        var last = line
        while (last < starts.size && lineText(last + 1).trimStart().startsWith(".")) {
            last++
        }
        return (first..last).joinToString("\n") { lineText(it) }
    }
}

private fun lineStarts(text: String): IntArray {
    val list = mutableListOf(0)
    text.forEachIndexed { index, c ->
        if (c == '\n') {
            list.add(index + 1)
        }
    }
    return list.toIntArray()
}

/** Bracket matching helpers over cleaned text. */
internal object Balance {
    /** Index of the bracket closing the one at [open], or -1 when unbalanced. */
    fun close(
        text: String,
        open: Int,
    ): Int {
        val opener = text[open]
        val closer = closerOf(opener)
        var depth = 0
        var found = -1
        var i = open
        while (i < text.length && found < 0) {
            val c = text[i]
            if (c == opener) {
                depth++
            } else if (c == closer) {
                depth--
                if (depth == 0) {
                    found = i
                }
            }
            i++
        }
        return found
    }

    /** Like [close], but the end of the text when unbalanced. */
    fun closeOrEnd(
        text: String,
        open: Int,
    ): Int {
        val index = close(text, open)
        return if (index < 0) text.length else index
    }

    /** Net nesting of all bracket kinds in `[from, to)`. */
    fun depth(
        text: String,
        from: Int,
        to: Int,
    ): Int {
        var total = 0
        for (i in from until to) {
            total += delta(text[i])
        }
        return total
    }

    /** Net count of [opener] minus [closer] in `[from, to)`. */
    fun net(
        text: String,
        from: Int,
        to: Int,
        opener: Char,
        closer: Char,
    ): Int {
        var total = 0
        for (i in from until to) {
            if (text[i] == opener) {
                total++
            } else if (text[i] == closer) {
                total--
            }
        }
        return total
    }

    /** +1 for an opening bracket, -1 for a closing one, 0 otherwise. */
    fun delta(c: Char): Int =
        when (c) {
            '(', '{', '[' -> 1
            ')', '}', ']' -> -1
            else -> 0
        }

    private fun closerOf(opener: Char): Char =
        when (opener) {
            '(' -> ')'
            '{' -> '}'
            else -> ']'
        }
}
