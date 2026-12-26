package com.shurakhshabharat.defence.domain

import com.shurakhshabharat.defence.domain.linkcheck.UrlAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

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

    @Test fun digitsAfterColonStillAScheme() {
        flags("javascript:1", "scheme")
        flags("tel:12345", "scheme")
    }

    @Test fun hexAddressIsNumeric() = flags("http://0x7f.0x0.0x0.0x1", "numeric")

    @Test fun ordinaryLinks() {
        listOf("https://example.com/a?b=@c", "example.com:443").forEach {
            assertEquals(it, emptyList<String>(), UrlAnalyzer.analyze(it))
        }
    }

    @Test fun hostileInputNeverThrows() {
        val random = Random(1)
        val alphabet = "ahtp:/@[].?#%\\ 0x1\u0000\u202E"
        repeat(20_000) {
            val input = String(CharArray(random.nextInt(40)) { alphabet.random(random) })
            UrlAnalyzer.analyze(input)
        }
    }
}
