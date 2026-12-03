package io.github.trysac.android_compose_review

import java.io.PrintStream

/** Parsed command line of `compose-review check`. */
internal data class Options(
    val path: String,
    val format: Format,
    val minSeverity: Severity,
)

/** Strict parser of the command line; every problem is a [ComposeReviewException] with code `usage`. */
internal object ArgParser {
    private val valueFlags = setOf("--format", "--min-severity")

    fun parse(args: List<String>): Options {
        if (args.firstOrNull() != "check") {
            fail(ErrorCode.USAGE, Cli.USAGE_TEXT)
        }
        var format = Format.JSON
        var minSeverity = Severity.INFO
        var path: String? = null
        var i = 1
        while (i < args.size) {
            val arg = args[i]
            val name = arg.substringBefore('=')
            when {
                name in valueFlags -> {
                    val inline = if (arg.contains('=')) arg.substringAfter('=') else null
                    val value =
                        inline ?: args.getOrNull(i + 1) ?: fail(ErrorCode.USAGE, "missing value for ${clip(name)}")
                    if (inline == null) {
                        i++
                    }
                    if (name == "--format") format = Format.parse(value) else minSeverity = Severity.parse(value)
                }

                arg.startsWith("--") -> {
                    fail(ErrorCode.USAGE, "unknown option: ${clip(arg)}")
                }

                path == null -> {
                    path = arg
                }

                else -> {
                    fail(ErrorCode.USAGE, "unexpected argument: ${clip(arg)}")
                }
            }
            i++
        }
        return Options(path ?: fail(ErrorCode.USAGE, "missing path. ${Cli.USAGE_TEXT}"), format, minSeverity)
    }
}

/** The `compose-review` command line interface. */
public object Cli {
    /** Exit code: no findings. */
    public const val EXIT_OK: Int = 0

    /** Exit code: at least one finding. */
    public const val EXIT_FINDINGS: Int = 1

    /** Exit code: usage or input error. */
    public const val EXIT_USAGE: Int = 2

    internal const val USAGE_TEXT: String =
        "usage: compose-review check <path> [--format json|md] [--min-severity info|warning|error]"

    /**
     * Runs the command line [args], writes the report to [out] and errors to [err], and returns the
     * exit code: 0 without findings, 1 with findings, 2 on a usage or input error.
     */
    public fun run(
        args: List<String>,
        out: PrintStream,
        err: PrintStream,
    ): Int =
        try {
            execute(args, out)
        } catch (e: ComposeReviewException) {
            err.print("compose-review: ${e.code}: ${e.message}\n")
            err.flush()
            EXIT_USAGE
        }

    private fun execute(
        args: List<String>,
        out: PrintStream,
    ): Int {
        val options = ArgParser.parse(args)
        val sources = SourceFinder.find(options.path)
        val all = sources.flatMap { Analyzer.analyze(it.name, it.text) }
        val findings = all.filter { it.severity >= options.minSeverity }.sortedWith(Analyzer.order)
        out.print(Report.render(findings, options.format))
        out.flush()
        return if (findings.isEmpty()) EXIT_OK else EXIT_FINDINGS
    }
}
