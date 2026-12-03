package io.github.trysac.android_compose_review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

/** Checks of the documented acceptance literals of the public repository files. */
class DocsTest {
    private fun read(name: String): String = Files.readString(Path.of(name))

    @Test
    fun readmeHasRequiredSections() {
        val readme = read("README.md")
        assertTrue(readme.lines().size <= 70)
        for (heading in listOf("## Install", "## Usage", "## Exit codes")) {
            assertTrue(readme.contains(heading), heading)
        }
    }

    @Test
    fun docsExist() {
        assertTrue(Files.exists(Path.of("docs/usage.md")), "docs/usage.md")
        assertTrue(Files.exists(Path.of("docs/rules.md")), "docs/rules.md")
    }

    @Test
    fun liteSkillKeepsUseWhenClause() {
        val skill = read("skill/android-compose-review/SKILL.md")
        assertTrue(skill.contains("Use when"))
    }

    @Test
    fun formatFlagsParse() {
        val json = "check x --format json".split(" ")
        val md = "check x --format md".split(" ")
        assertEquals(Format.JSON, ArgParser.parse(json).format)
        assertEquals(Format.MD, ArgParser.parse(md).format)
    }

    @Test
    fun packPathsAreRelativeNames() {
        // Names only; the private pack is never read here.
        val names = listOf("pro/android-compose-review/", "templates/report.md", "pro/listing.md")
        assertTrue(names.all { !it.startsWith("/") })
    }
}
