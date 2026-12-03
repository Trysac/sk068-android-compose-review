# Line-based heuristics for the eight android-compose-review rules. One file per run.
# Output: file:line: RULE message.
function report(at, rule, msg) {
    print FILENAME ":" at ": " rule " " msg
}
function count(text, pat,    tmp) {
    tmp = text
    return gsub(pat, "", tmp)
}
function strip(text) {
    gsub(/"([^"\\]|\\.)*"/, "\"\"", text)
    sub(/\/\/.*/, "", text)
    return text
}
function small(text,    part, num) {
    while (match(text, /[.](size|requiredSize|width|requiredWidth|height|requiredHeight)[ \t]*[(][ \t]*[0-9]+([.][0-9]+)?[ \t]*[.]dp/)) {
        part = substr(text, RSTART, RLENGTH)
        sub(/^[^(]*[(][ \t]*/, "", part)
        sub(/[ \t]*[.]dp$/, "", part)
        num = part + 0
        if (num < 48) return 1
        text = substr(text, RSTART + RLENGTH)
    }
    return 0
}
function endsig(    name) {
    if (sigtext ~ /[a-z][A-Za-z0-9]*[ \t]*:[ \t]*(Mutable)?(List|Map|Set)</ && sigtext !~ /@(Immutable|Stable)/) {
        report(sigline, "SK068-R02", "List/Map/Set parameter without a stable type. Fix: use ImmutableList or an @Immutable class.")
    }
    name = sigtext
    sub(/^.*[ \t]fun[ \t]+/, "", name)
    sub(/^<[^>]*>[ \t]*/, "", name)
    sub(/[ \t]*[(].*$/, "", name)
    sub(/^.*[.]/, "", name)
    if (ispublic && !preview && name ~ /^[A-Z]/ && sigtext !~ /:[ \t]*Modifier/ && sigtext !~ /[)][ \t]*:[ \t]*[A-Za-z]/) {
        report(sigline, "SK068-R06", "public composable without a Modifier parameter. Fix: add modifier: Modifier = Modifier.")
    }
}
function check7() {
    if (imgtext !~ /contentDescription/) {
        report(imgline, "SK068-R07", "Image/Icon without contentDescription. Fix: pass a meaningful description.")
    } else if (imgtext ~ /contentDescription[ \t]*=[ \t]*null/ && (imgtext ~ /clickable/ || NR <= btnuntil)) {
        report(imgline, "SK068-R07", "null contentDescription on an interactive element. Fix: pass a meaningful description.")
    }
}
{
    line = strip($0)
    if (incomment) {
        if (index(line, "*/") == 0) next
        sub(/^.*\*\//, "", line)
        incomment = 0
    }
    if (match(line, /\/\*/)) {
        if (index(substr(line, RSTART), "*/") > 0) {
            sub(/\/\*.*\*\//, "", line)
        } else {
            line = substr(line, 1, RSTART - 1)
            incomment = 1
        }
    }
    if (line ~ /^[ \t]*(import|package)[ \t]/) next
    if (line ~ /^[ \t]*@Preview/) preview = 1
    if (line ~ /^[ \t]*(private |internal |public )?@Composable/) pending = 1
    if (line ~ /(^|[ \t])fun[ \t]/) {
        if (pending) {
            comp = 1; depth = 0; seen = 0; sig = 1; sp = 0; sigline = NR; sigtext = ""
            ispublic = (line !~ /(private|internal)[ \t]/)
        } else {
            comp = 0; sig = 0
        }
        pending = 0
    }
    opens = count(line, "[{]")
    closes = count(line, "[}]")
    startdepth = depth
    if (comp) {
        depth += opens - closes
        if (opens > 0) seen = 1
    }
    if (sig) {
        sigtext = sigtext " " line
        sp += count(line, "[(]") - count(line, "[)]")
        if (sp <= 0 && index(sigtext, "(") > 0) {
            endsig()
            sig = 0
            preview = 0
        }
    }
    if (comp && line ~ /mutable(Int|Long|Float|Double)?State(List|Map)?Of/ && line !~ /remember/ && prev1 !~ /remember/) {
        report(NR, "SK068-R01", "mutableStateOf in a composable without remember. Fix: wrap it in remember { mutableStateOf(...) } or hoist it.")
    }
    if (comp && startdepth == 1 && line ~ /(^|[^A-Za-z])(launch|async|runBlocking)[ \t]*[({]|[.](enqueue|execute|newCall|openConnection)[ \t]*[(]/) {
        report(NR, "SK068-R05", "side effect in the composable body. Fix: move it into LaunchedEffect(key) { ... } or the ViewModel.")
    }
    if (line ~ /Lazy(Column|Row|VerticalGrid|HorizontalGrid)/) lazy = 1
    if (lazy && line ~ /(^|[^A-Za-z0-9_.])items(Indexed)?[ \t]*[(<]/ && line !~ /key[ \t]*=/ && line !~ /[(][ \t]*$/) {
        report(NR, "SK068-R03", "lazy items without key. Fix: pass key = { item -> item.id }.")
    }
    if (line ~ /collectAsState([^A-Za-z0-9_]|$)/) {
        report(NR, "SK068-R04", "collectAsState instead of collectAsStateWithLifecycle. Fix: call collectAsStateWithLifecycle().")
    }
    if (line ~ /(IconToggleButton|IconButton|Button|FloatingActionButton)[ \t]*[({]/) btnuntil = NR + 4
    if (img) {
        imgtext = imgtext " " line
        ip += count(line, "[(]") - count(line, "[)]")
        if (ip <= 0) { check7(); img = 0 }
    } else if (line ~ /(^|[^A-Za-z0-9_.])(Image|Icon)[ \t]*[(]/) {
        img = 1; imgline = NR; imgtext = line
        ip = count(line, "[(]") - count(line, "[)]")
        if (ip <= 0) { check7(); img = 0 }
    }
    if (line ~ /(combinedC|c)lickable/) {
        chain = line
        if (line ~ /^[ \t]*[.]/) chain = prev2 " " prev1 " " line
        if (chain !~ /minimumInteractiveComponentSize/ && small(chain)) {
            report(NR, "SK068-R08", "clickable target smaller than 48.dp. Fix: add .minimumInteractiveComponentSize().")
        }
    }
    if (comp && seen && depth <= 0) comp = 0
    prev2 = prev1
    prev1 = line
}
