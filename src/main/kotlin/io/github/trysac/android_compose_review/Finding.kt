package io.github.trysac.android_compose_review

/** Severity of a finding, ordered from the least to the most severe. */
public enum class Severity(
    /** Text used on the command line and in reports. */
    public val label: String,
) {
    /** Style or convention issue. */
    INFO("info"),

    /** Likely performance or accessibility problem. */
    WARNING("warning"),

    /** Likely functional bug. */
    ERROR("error"),
    ;

    /** Parsing of the `--min-severity` value. */
    public companion object {
        /** Returns the severity labelled [text]; throws [ComposeReviewException] when unknown. */
        public fun parse(text: String): Severity =
            entries.firstOrNull { it.label == text }
                ?: fail(ErrorCode.USAGE, "unknown severity: ${clip(text)}")
    }
}

/** The rules of the review, with their stable ids, severities and concrete fixes. */
public enum class Rule(
    /** Stable rule id. */
    public val id: String,
    /** Severity of the findings of this rule. */
    public val severity: Severity,
    private val title: String,
    private val fix: String,
) {
    /** mutableStateOf in a composable without remember. */
    R01(
        "SK068-R01",
        Severity.ERROR,
        "mutableStateOf in a composable without remember",
        "wrap it in remember { mutableStateOf(...) } or rememberSaveable, or hoist the state to the caller",
    ),

    /** List/Map/Set parameter without a stable type. */
    R02(
        "SK068-R02",
        Severity.WARNING,
        "List/Map/Set parameter without a stable type",
        "use ImmutableList/ImmutableMap from kotlinx.collections.immutable or wrap it in an @Immutable class",
    ),

    /** Lazy list items without a key. */
    R03(
        "SK068-R03",
        Severity.WARNING,
        "LazyColumn/LazyRow items without key",
        "pass key = { item -> item.id } so item state survives reordering",
    ),

    /** collectAsState instead of collectAsStateWithLifecycle. */
    R04(
        "SK068-R04",
        Severity.WARNING,
        "collectAsState instead of collectAsStateWithLifecycle",
        "call collectAsStateWithLifecycle() from lifecycle-runtime-compose",
    ),

    /** Side effect in the composable body. */
    R05(
        "SK068-R05",
        Severity.ERROR,
        "side effect in the composable body",
        "move launch and network calls into LaunchedEffect(key) { ... } or into the ViewModel",
    ),

    /** Public composable without a Modifier parameter. */
    R06(
        "SK068-R06",
        Severity.INFO,
        "public composable without a Modifier parameter",
        "add modifier: Modifier = Modifier and apply it to the root element",
    ),

    /** Image/Icon without a usable contentDescription. */
    R07(
        "SK068-R07",
        Severity.WARNING,
        "Image/Icon without a usable contentDescription",
        "pass a meaningful contentDescription string; null is only for decorative elements outside clickable parents",
    ),

    /** clickable target smaller than 48.dp. */
    R08(
        "SK068-R08",
        Severity.WARNING,
        "clickable target smaller than 48.dp",
        "add .minimumInteractiveComponentSize() before clickable or size the element to at least 48.dp",
    ),
    ;

    /** Message of a finding of this rule: what is wrong and the concrete fix. */
    public fun message(): String = "$title. Fix: $fix."
}

/** One finding: [file] is the display name, [line] is 1-based. */
public data class Finding(
    public val file: String,
    public val line: Int,
    /** Rule id. */
    public val rule: String,
    /** Severity of the rule. */
    public val severity: Severity,
    /** What is wrong and the fix. */
    public val message: String,
)
