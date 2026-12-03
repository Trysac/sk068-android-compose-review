package io.github.trysac.android_compose_review

import kotlin.system.exitProcess

/** Command line entry point: `compose-review check <path> [--format json|md] [--min-severity ...]`. */
public fun main(args: Array<String>) {
    exitProcess(Cli.run(args.toList(), System.out, System.err))
}
