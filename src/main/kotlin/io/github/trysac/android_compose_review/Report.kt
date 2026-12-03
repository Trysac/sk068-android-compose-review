package io.github.trysac.android_compose_review

private const val HEX_WIDTH = 4

/** Output format of the report. */
public enum class Format {
    /** One JSON document on one line. */
    JSON,

    /** Markdown grouped by severity. */
    MD,
    ;

    /** Parsing of the `--format` value. */
    public companion object {
        /** Returns the format named [text]; throws [ComposeReviewException] when unknown. */
        public fun parse(text: String): Format =
            when (text) {
                "json" -> JSON
                "md" -> MD
                else -> fail(ErrorCode.USAGE, "unknown format: ${clip(text)}")
            }
    }
}

/** Renders findings; the output depends only on its input, so it is byte-identical across runs. */
public object Report {
    private const val TOOL = "compose-review"

    /** Renders [findings] in the given [format], ending with a newline. */
    public fun render(
        findings: List<Finding>,
        format: Format,
    ): String =
        when (format) {
            Format.JSON -> json(findings)
            Format.MD -> markdown(findings)
        }

    private fun json(findings: List<Finding>): String {
        val items = findings.joinToString(",") { item(it) }
        return "{\"tool\":\"$TOOL\",\"count\":${findings.size},\"findings\":[$items]}\n"
    }

    private fun item(f: Finding): String =
        "{\"file\":${quote(f.file)},\"line\":${f.line},\"rule\":${quote(f.rule)}," +
            "\"severity\":${quote(f.severity.label)},\"message\":${quote(f.message)}}"

    private fun quote(text: String): String {
        val sb = StringBuilder("\"")
        for (c in text) {
            when {
                c == '"' -> sb.append("\\\"")
                c == '\\' -> sb.append("\\\\")
                c == '\n' -> sb.append("\\n")
                c == '\r' -> sb.append("\\r")
                c == '\t' -> sb.append("\\t")
                c < ' ' -> sb.append("\\u").append(Integer.toHexString(c.code).padStart(HEX_WIDTH, '0'))
                else -> sb.append(c)
            }
        }
        return sb.append('"').toString()
    }

    private fun markdown(findings: List<Finding>): String {
        val lines = mutableListOf("# Compose review", "")
        if (findings.isEmpty()) {
            lines.add("No findings.")
        } else {
            lines.add("Findings: ${findings.size}")
            lines.addAll(Severity.entries.reversed().flatMap { section(findings, it) })
        }
        return lines.joinToString("\n") + "\n"
    }

    private fun section(
        findings: List<Finding>,
        severity: Severity,
    ): List<String> {
        val group = findings.filter { it.severity == severity }
        val bullets = group.map { "- `${it.file}:${it.line}` **${it.rule}** ${it.message}" }
        return if (group.isEmpty()) emptyList() else listOf("", "## ${severity.label} (${group.size})", "") + bullets
    }
}
