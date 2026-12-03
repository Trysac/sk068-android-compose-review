package io.github.trysac.android_compose_review

/**
 * Own tokenizer step: blanks comments, string literals, character literals and import/package
 * lines with spaces. Offsets, line breaks and length are preserved, so a finding position in the
 * cleaned text is the position in the source.
 */
internal object Sanitizer {
    private const val RAW = "\"\"\""
    private const val MAX_ESCAPE = 8
    private const val ESCAPE_SKIP = 3
    private val importLine = Regex("""(?m)^[ \t]*(?:import|package)\b.*$""")

    fun clean(source: String): String {
        val out = StringBuilder(source.length)
        var i = 0
        while (i < source.length) {
            val end = literalEnd(source, i)
            if (end > i) {
                blank(source, i, end, out)
                i = end
            } else {
                out.append(source[i])
                i++
            }
        }
        return importLine.replace(out.toString()) { " ".repeat(it.value.length) }
    }

    private fun literalEnd(
        source: String,
        start: Int,
    ): Int =
        when {
            source.startsWith("//", start) -> lineEnd(source, start)
            source.startsWith("/*", start) -> blockEnd(source, start)
            source.startsWith(RAW, start) -> rawEnd(source, start)
            source[start] == '"' -> stringEnd(source, start)
            source[start] == '\'' -> charEnd(source, start)
            else -> start
        }

    private fun lineEnd(
        source: String,
        start: Int,
    ): Int {
        val newline = source.indexOf('\n', start)
        return if (newline < 0) source.length else newline
    }

    private fun blockEnd(
        source: String,
        start: Int,
    ): Int {
        var depth = 0
        var i = start
        var end = source.length
        var done = false
        while (i < source.length && !done) {
            if (source.startsWith("/*", i)) {
                depth++
                i += 2
            } else if (source.startsWith("*/", i)) {
                depth--
                i += 2
                if (depth == 0) {
                    end = i
                    done = true
                }
            } else {
                i++
            }
        }
        return end
    }

    private fun rawEnd(
        source: String,
        start: Int,
    ): Int {
        val close = source.indexOf(RAW, start + RAW.length)
        var end = if (close < 0) source.length else close + RAW.length
        while (close >= 0 && end < source.length && source[end] == '"') {
            end++
        }
        return end
    }

    private fun stringEnd(
        source: String,
        start: Int,
    ): Int {
        var i = start + 1
        var end = source.length
        var done = false
        while (i < source.length && !done) {
            when (source[i]) {
                '\\' -> {
                    i += 2
                }

                '"' -> {
                    end = i + 1
                    done = true
                }

                '\n' -> {
                    end = i
                    done = true
                }

                else -> {
                    i++
                }
            }
        }
        return end
    }

    private fun charEnd(
        source: String,
        start: Int,
    ): Int {
        val close =
            when {
                start + 1 >= source.length -> -1
                source[start + 1] == '\\' -> source.indexOf('\'', start + ESCAPE_SKIP)
                source.getOrNull(start + 2) == '\'' -> start + 2
                else -> -1
            }
        val valid = close >= 0 && close - start <= MAX_ESCAPE
        return if (valid) close + 1 else start
    }

    private fun blank(
        source: String,
        from: Int,
        to: Int,
        out: StringBuilder,
    ) {
        for (i in from until to) {
            val c = source[i]
            out.append(if (c == '\n' || c == '\r') c else ' ')
        }
    }
}
