package com.shurakhshabharat.defence.domain.linkcheck

/** Offline heuristics only: no network, and never a guarantee of safety. */
object UrlAnalyzer {
    private val shorteners = setOf("bit.ly", "tinyurl.com", "t.co", "goo.gl", "is.gd", "cutt.ly")
    private val schemePattern = Regex("^([A-Za-z][A-Za-z0-9+.-]*):")
    private val numericLabel = Regex("0x[0-9a-f]*|[0-9]+")

    fun analyze(input: String): List<String> {
        val url = input.trim()
        if (url.isEmpty()) return listOf("Enter a link to check.")
        if (url.length > 2048) return listOf("Link is unusually long (over 2048 characters).")
        if (url.any { it.isWhitespace() || it.isISOControl() || it == '\\' })
            return listOf("Link contains spaces, backslashes or control characters.")
        // "example.com:443" is a host and port, not a scheme.
        val scheme = schemePattern.find(url)?.groupValues?.get(1)?.lowercase()?.takeUnless {
            url.getOrNull(it.length + 1)?.isDigit() == true && ('.' in it || it == "localhost")
        }
        if (scheme != null && scheme != "http" && scheme != "https")
            return listOf("Not a web link: it uses the \"$scheme\" scheme.")
        val rest = if (scheme != null) url.substringAfter(':').removePrefix("//") else url
        val authority = rest.takeWhile { it !in "/?#" }
        val hostPort = authority.substringAfterLast('@')
        val v6 = hostPort.startsWith("[")
        val host = (if (v6) hostPort.substringBefore(']') + "]" else hostPort.substringBefore(':'))
            .lowercase().trimEnd('.')
        if (host.isEmpty()) return listOf("No website name found.")
        val port = hostPort.substring(minOf(host.length, hostPort.length)).substringAfter(':', "")
        return buildList {
            if (scheme == "http") add("Uses HTTP, so the connection is not encrypted.")
            if ('@' in authority) add("Has text before \"@\" that can disguise the real website.")
            if (v6 || host.split('.').all { numericLabel.matches(it) })
                add("Uses a numeric address instead of a name.")
            if (host.any { it.code > 127 } || host.split('.').any { it.startsWith("xn--") })
                add("Uses international characters that can imitate another name.")
            if ('%' in host) add("Website name is percent-encoded.")
            if (host in shorteners) add("Shortened link: the destination is hidden.")
            if (!v6 && host.count { it == '.' } >= 4) add("Has many subdomains.")
            if (port.isNotEmpty() && port != "80" && port != "443") add("Uses an unusual port ($port).")
        }
    }
}
