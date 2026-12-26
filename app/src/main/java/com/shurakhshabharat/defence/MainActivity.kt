package com.shurakhshabharat.defence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { Scanner() } } }
    }
}

@Composable
private fun Scanner() {
    var link by rememberSaveable { mutableStateOf("") }
    var result by remember { mutableStateOf<List<String>?>(null) }
    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Check a link", style = MaterialTheme.typography.headlineMedium)
        Text("Checked on this phone. The link is not opened or sent anywhere.")
        OutlinedTextField(link, { link = it.take(2049); result = null },
            label = { Text("Link") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { result = UrlAnalyzer.analyze(link) }) { Text("Check link") }
        result?.let { found ->
            if (found.isEmpty()) Text("No warning signs found. This does not prove the link is safe.")
            else found.forEach { Text(it) }
        }
    }
}
