package io.github.trysac.android_compose_review

import java.io.IOException
import java.io.UncheckedIOException
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.LinkOption
import java.nio.file.Path

/** A Kotlin source read from disk; [name] is the stable, slash-separated display name. */
internal data class SourceFile(
    val name: String,
    val text: String,
)

/** Finds and reads `.kt` sources under a path, enforcing file count, file size and depth limits. */
internal object SourceFinder {
    const val MAX_FILES: Int = 5000
    const val MAX_BYTES: Long = 1_048_576L
    private const val MAX_DEPTH = 32
    private val skipped = setOf("build", ".git", ".gradle")

    fun find(
        path: String,
        maxFiles: Int = MAX_FILES,
    ): List<SourceFile> {
        val root = toPath(path)
        if (!Files.exists(root)) {
            fail(ErrorCode.INPUT, "path does not exist: ${clip(path)}")
        }
        val files = if (Files.isRegularFile(root)) single(root, path) else walk(root)
        if (files.isEmpty()) {
            fail(ErrorCode.INPUT, "no .kt files found under ${clip(path)}")
        }
        if (files.size > maxFiles) {
            fail(ErrorCode.LIMIT, "more than $maxFiles .kt files under ${clip(path)}")
        }
        return files.map { read(it, nameOf(root, it)) }
    }

    private fun toPath(text: String): Path =
        try {
            Path.of(text)
        } catch (e: InvalidPathException) {
            fail(ErrorCode.INPUT, "invalid path (${e.javaClass.simpleName})")
        }

    private fun single(
        root: Path,
        path: String,
    ): List<Path> =
        if (root.fileName.toString().endsWith(
                ".kt",
            )
        ) {
            listOf(root)
        } else {
            fail(ErrorCode.INPUT, "not a .kt file: ${clip(path)}")
        }

    private fun walk(root: Path): List<Path> {
        try {
            val found = Files.walk(root, MAX_DEPTH).use { stream -> stream.filter { isSource(root, it) }.toList() }
            return found.sorted()
        } catch (e: UncheckedIOException) {
            fail(ErrorCode.INPUT, "cannot read directory (${e.javaClass.simpleName})")
        }
    }

    private fun isSource(
        root: Path,
        path: Path,
    ): Boolean {
        val inSkipped = root.relativize(path).any { it.toString() in skipped }
        val regular = Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
        return !inSkipped && regular && path.fileName.toString().endsWith(".kt")
    }

    private fun nameOf(
        root: Path,
        file: Path,
    ): String =
        if (file ==
            root
        ) {
            file.fileName.toString()
        } else {
            root.relativize(file).joinToString("/") { it.toString() }
        }

    private fun read(
        file: Path,
        name: String,
    ): SourceFile {
        try {
            if (Files.size(file) > MAX_BYTES) {
                fail(ErrorCode.LIMIT, "file exceeds $MAX_BYTES bytes: ${clip(name)}")
            }
            return SourceFile(name, Files.readString(file))
        } catch (e: IOException) {
            fail(ErrorCode.INPUT, "cannot read ${clip(name)} (${e.javaClass.simpleName})")
        }
    }
}
