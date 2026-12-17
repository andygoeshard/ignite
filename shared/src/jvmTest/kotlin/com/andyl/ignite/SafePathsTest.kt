package com.andyl.ignite

import com.andyl.ignite.data.network.safeFileName
import com.andyl.ignite.data.network.safeRelativePath
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SafePathsTest {

    private val base: File = Files.createTempDirectory("ignite-safe-paths").toFile()
        .resolve("received")
        .apply { mkdirs() }

    @Test
    fun `rejects traversal in relative paths`() {
        assertNull(safeRelativePath(base, "../escape.txt"))
        assertNull(safeRelativePath(base, "folder/../../escape.txt"))
        assertNull(safeRelativePath(base, "..\\escape.txt"))
        assertNull(safeRelativePath(base, "C:/Windows/escape.txt"))
        assertNull(safeRelativePath(base, "folder//file.txt"))
    }

    @Test
    fun `accepts paths that stay inside base`() {
        val target = assertNotNull(safeRelativePath(base, "folder/sub/file.txt"))
        assertEquals(base.canonicalFile, target.parentFile!!.parentFile!!.parentFile)
        assertEquals("file.txt", target.name)
    }

    @Test
    fun `file names cannot contain separators`() {
        assertNull(safeFileName(base, "../escape.txt"))
        assertNull(safeFileName(base, "folder/file.txt"))
        assertNull(safeFileName(base, "file:name.txt"))
        assertNull(safeFileName(base, ".."))
        assertEquals("file.txt", assertNotNull(safeFileName(base, "file.txt")).name)
    }
}
