package io.github.trysac.android_compose_review

private const val MAX_ECHO = 80

/**
 * Base error of the library. [code] is a stable machine-readable identifier, see [ErrorCode].
 * Messages never carry more than a short excerpt of the input.
 */
public class ComposeReviewException(
    public val code: String,
    message: String,
) : IllegalArgumentException(message)

/** Stable machine-readable codes carried by [ComposeReviewException]. */
public object ErrorCode {
    /** Malformed command line. */
    public const val USAGE: String = "usage"

    /** Missing, unreadable or empty input. */
    public const val INPUT: String = "input"

    /** A size limit was exceeded. */
    public const val LIMIT: String = "limit"
}

internal fun clip(text: String): String = if (text.length > MAX_ECHO) text.take(MAX_ECHO) + "..." else text

internal fun fail(
    code: String,
    message: String,
): Nothing = throw ComposeReviewException(code, message)
