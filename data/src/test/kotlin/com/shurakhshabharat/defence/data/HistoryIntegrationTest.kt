package com.shurakhshabharat.defence.data

import com.shurakhshabharat.defence.data.history.FileHistoryRepository
import com.shurakhshabharat.defence.domain.linkcheck.CheckLink
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HistoryIntegrationTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun storesCountsButNeverTheLink() {
        val file = File(folder.root, "h.csv")
        CheckLink(FileHistoryRepository(file)) { 5L }("http://secret.example")
        assertFalse("secret" in file.readText())
        assertEquals(1, FileHistoryRepository(file).all().single().warnings)
    }

    @Test fun ignoresCorruptLinesAndCapsSize() {
        val file = folder.newFile().apply { writeText("junk\n1,x\n") }
        val repository = FileHistoryRepository(file)
        val check = CheckLink(repository) { 1L }
        repeat(60) { check("https://example.com") }
        assertEquals(50, repository.all().size)
        repository.clear()
        assertEquals(0, repository.all().size)
    }

    @Test fun reportsFailedSave() {
        val missing = File(folder.root, "no/such/h.csv")
        assertFalse(CheckLink(FileHistoryRepository(missing)) { 1L }("a.com").saved)
    }
}
