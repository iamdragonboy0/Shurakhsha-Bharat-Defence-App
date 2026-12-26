package com.shurakhshabharat.defence.domain.linkcheck

/** The link itself is deliberately never stored. */
data class HistoryEntry(val timeMillis: Long, val warnings: Int)

interface HistoryRepository {
    fun all(): List<HistoryEntry>
    fun add(entry: HistoryEntry)
    fun clear()
}

data class CheckResult(val warnings: List<String>, val saved: Boolean)

class CheckLink(private val history: HistoryRepository, private val now: () -> Long) {
    operator fun invoke(link: String): CheckResult {
        val warnings = UrlAnalyzer.analyze(link)
        val saved = link.isBlank() || runCatching { history.add(HistoryEntry(now(), warnings.size)) }.isSuccess
        return CheckResult(warnings, saved)
    }
}
