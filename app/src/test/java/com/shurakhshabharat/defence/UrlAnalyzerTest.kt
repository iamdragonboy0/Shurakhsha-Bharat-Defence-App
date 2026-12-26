package com.shurakhshabharat.defence

import org.junit.Assert.*
import org.junit.Test

class UrlAnalyzerTest {
    private fun flags(url: String, word: String) =
        assertTrue(url, UrlAnalyzer.analyze(url).any { word in it })

    @Test fun warnings() {
        flags("http://example.com", "HTTP")
        flags("https://bank.com@evil.com", "@")
        flags("192.168.1.1/login", "numeric")
        flags("https://[::1]:8080/", "port")
        flags("https://xn--pple-43d.com", "international")
        flags("javascript:alert(1)", "scheme")
        flags("https://bit.ly./x", "Shortened")
        flags("", "Enter")
    }

    @Test fun ordinaryLinks() {
        listOf("https://example.com/a?b=@c", "example.com:443").forEach {
            assertEquals(it, emptyList<String>(), UrlAnalyzer.analyze(it))
        }
    }
}
