// SPDX-License-Identifier: GPL-3.0-only
package com.aurora.store.data.installer

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SaiSplitsTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun part(name: String, text: String) = tmp.newFile(name).apply { writeText(text) }

    @Test fun writesAllPartsAndAllowsRetry() {
        val parts = SaiSplits(listOf(part("base.apk", "base"), part("split.apk", "arm")))
        assertEquals(7L, parts.size)
        repeat(2) {
            val received = mutableListOf<String>()
            parts.stage { name, length, source ->
                val out = ByteArrayOutputStream()
                source.writeSplit(out)
                received.add("$name $length $out")
            }
            assertEquals(listOf("0.apk 4 base", "1.apk 3 arm"), received)
        }
    }

    @Test fun emptyOrMissingIsRejected() {
        assertThrows(IOException::class.java) { SaiSplits(emptyList()) }
        assertThrows(IOException::class.java) { SaiSplits(listOf(part("zero.apk", ""))) }
        assertThrows(IOException::class.java) { SaiSplits(listOf(File(tmp.root, "missing.apk"))) }
    }

    @Test fun changedDownloadCannotCommit() {
        val file = part("base.apk", "abc")
        val parts = SaiSplits(listOf(file))
        file.writeText("a")
        assertThrows(IOException::class.java) {
            parts.stage { _, _, source -> source.writeSplit(ByteArrayOutputStream()) }
        }
    }

    @Test fun stopsStagingAfterFailure() {
        val parts = SaiSplits(listOf(part("one.apk", "a"), part("two.apk", "b")))
        var calls = 0
        assertThrows(IOException::class.java) {
            parts.stage { _, _, _ -> calls++; throw IOException("write failed") }
        }
        assertEquals(1, calls)
    }
}
