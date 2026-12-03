package io.github.trysac.android_compose_review

/** Builds a source text from [lines]. */
internal fun src(vararg lines: String): String = lines.joinToString("\n")

/** Inert sample sources, never executed: one positive and one negative fixture per rule. */
internal object Samples {
    val r01Positive =
        """
        @Composable
        fun Counter(modifier: Modifier = Modifier) {
            val x = mutableStateOf(0)
            Text("a", modifier)
        }
        """.trimIndent()

    val r01Negative =
        """
        @Composable
        fun Counter(modifier: Modifier = Modifier) {
            var count by remember { mutableStateOf(0) }
            Text("a", modifier)
        }
        """.trimIndent()

    val r02Positive =
        """
        @Composable
        fun Names(names: List<String>, modifier: Modifier = Modifier) {
            Text("n", modifier)
        }
        """.trimIndent()

    val r02Negative =
        """
        @Composable
        fun Names(names: ImmutableList<String>, modifier: Modifier = Modifier) {
            Text("n", modifier)
        }
        """.trimIndent()

    val r03Positive =
        """
        @Composable
        fun Rows(rows: ImmutableList<String>, modifier: Modifier = Modifier) {
            LazyColumn(modifier = modifier) {
                items(rows) { Text(it) }
            }
        }
        """.trimIndent()

    val r03Negative =
        """
        @Composable
        fun Rows(rows: ImmutableList<String>, modifier: Modifier = Modifier) {
            LazyColumn(modifier = modifier) {
                items(rows, key = { it }) { Text(it) }
            }
        }
        """.trimIndent()

    val r04Positive =
        """
        @Composable
        fun Screen(flow: Flow<Int>, modifier: Modifier = Modifier) {
            val state = flow.collectAsState()
            Text("s", modifier)
        }
        """.trimIndent()

    val r04Negative =
        """
        @Composable
        fun Screen(flow: Flow<Int>, modifier: Modifier = Modifier) {
            val state = flow.collectAsStateWithLifecycle()
            Text("s", modifier)
        }
        """.trimIndent()

    val r05Positive =
        """
        @Composable
        fun Loader(scope: CoroutineScope, modifier: Modifier = Modifier) {
            scope.launch { fetch() }
            Text("l", modifier)
        }
        """.trimIndent()

    val r05Negative =
        """
        @Composable
        fun Loader(modifier: Modifier = Modifier) {
            LaunchedEffect(Unit) {
                launch { fetch() }
            }
            Text("l", modifier)
        }
        """.trimIndent()

    val r06Positive =
        """
        @Composable
        fun Title(text: String) {
            Text(text)
        }
        """.trimIndent()

    val r06Negative =
        """
        @Composable
        fun Title(text: String, modifier: Modifier = Modifier) {
            Text(text, modifier)
        }
        """.trimIndent()

    val r07Positive =
        """
        @Composable
        fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
            IconButton(onClick = onClick, modifier = modifier) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
        """.trimIndent()

    val r07Negative =
        """
        @Composable
        fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
            IconButton(onClick = onClick, modifier = modifier) {
                Icon(Icons.Default.Add, contentDescription = "Add item")
            }
        }
        """.trimIndent()

    val r08Positive =
        """
        @Composable
        fun Tap(onTap: () -> Unit, modifier: Modifier = Modifier) {
            Box(modifier = modifier.size(24.dp).clickable { onTap() })
        }
        """.trimIndent()

    val r08Negative =
        """
        @Composable
        fun Tap(onTap: () -> Unit, modifier: Modifier = Modifier) {
            Box(modifier = modifier.size(48.dp).clickable { onTap() })
        }
        """.trimIndent()

    val clean =
        """
        @Composable
        fun Names(names: ImmutableList<String>, modifier: Modifier = Modifier) {
            var count by remember { mutableStateOf(0) }
            LazyColumn(modifier = modifier) {
                items(names, key = { it }) { Text(it) }
            }
        }
        """.trimIndent()

    val quiet =
        """
        @Composable
        fun Quiet(modifier: Modifier = Modifier) {
            // val x = mutableStateOf(0)
            /* collectAsState() */
            Text("collectAsState() items(list) launch { } Icon(a)", modifier)
        }
        """.trimIndent()

    val positive: Map<Rule, String> =
        mapOf(
            Rule.R01 to r01Positive,
            Rule.R02 to r02Positive,
            Rule.R03 to r03Positive,
            Rule.R04 to r04Positive,
            Rule.R05 to r05Positive,
            Rule.R06 to r06Positive,
            Rule.R07 to r07Positive,
            Rule.R08 to r08Positive,
        )

    val negative: Map<Rule, String> =
        mapOf(
            Rule.R01 to r01Negative,
            Rule.R02 to r02Negative,
            Rule.R03 to r03Negative,
            Rule.R04 to r04Negative,
            Rule.R05 to r05Negative,
            Rule.R06 to r06Negative,
            Rule.R07 to r07Negative,
            Rule.R08 to r08Negative,
        )
}
