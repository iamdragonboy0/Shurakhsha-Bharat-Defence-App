package com.shurakhshabharat.defence.data.history

import com.shurakhshabharat.defence.domain.linkcheck.HistoryEntry
import com.shurakhshabharat.defence.domain.linkcheck.HistoryRepository
import java.io.File
import java.io.IOException

class FileHistoryRepository(private val file: File) : HistoryRepository {
    @Synchronized
    override fun all(): List<HistoryEntry> {
        if (!file.exists()) return emptyList()
        return file.readLines().mapNotNull { line ->
            val parts = line.split(',')
            val time = parts.getOrNull(0)?.toLongOrNull()
            val count = parts.getOrNull(1)?.toIntOrNull()
            if (parts.size == 2 && time != null && count != null) HistoryEntry(time, count) else null
        }.takeLast(LIMIT)
    }

    @Synchronized
    override fun add(entry: HistoryEntry) {
        val kept = (all() + entry).takeLast(LIMIT)
        val temp = File(file.path + ".tmp")
        temp.writeText(kept.joinToString("") { "${it.timeMillis},${it.warnings}\n" })
        if (!temp.renameTo(file)) throw IOException("Could not save history")
    }

    @Synchronized
    override fun clear() {
        if (file.exists() && !file.delete()) throw IOException("Could not clear history")
    }

    companion object { const val LIMIT = 50 }
}
