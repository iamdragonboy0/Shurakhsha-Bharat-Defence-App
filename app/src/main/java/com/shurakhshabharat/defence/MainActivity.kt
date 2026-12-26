package com.shurakhshabharat.defence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shurakhshabharat.defence.data.history.FileHistoryRepository
import com.shurakhshabharat.defence.domain.linkcheck.CheckLink
import com.shurakhshabharat.defence.domain.linkcheck.CheckResult
import com.shurakhshabharat.defence.domain.linkcheck.HistoryRepository
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val history = FileHistoryRepository(File(noBackupFilesDir, "history.csv"))
        val check = CheckLink(history, System::currentTimeMillis)
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            MaterialTheme(colors) { Surface(Modifier.fillMaxSize()) { Scanner(check, history) } }
        }
    }
}

@Composable
private fun Scanner(check: CheckLink, history: HistoryRepository) {
    var link by rememberSaveable { mutableStateOf("") }
    var result by remember { mutableStateOf<CheckResult?>(null) }
    var saved by remember { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    suspend fun refresh() {
        runCatching { withContext(Dispatchers.IO) { history.all().size } }
            .onSuccess { saved = it }.onFailure { error = "Could not read history." }
    }
    LaunchedEffect(Unit) { refresh() }
    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Check a link", style = MaterialTheme.typography.headlineMedium)
        Text("Checked on this phone. The link is not opened, sent or saved to history.")
        OutlinedTextField(link, { link = it.take(2049); result = null },
            label = { Text("Link") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            scope.launch {
                error = null
                result = withContext(Dispatchers.IO) { check(link) }
                refresh()
            }
        }) { Text("Check link") }
        result?.let { found ->
            if (found.warnings.isEmpty()) Text("No warning signs found. This does not prove the link is safe.")
            else found.warnings.forEach { Text(it) }
            if (!found.saved) Text("Could not save this check to history.")
        }
        Text("Checks in history: $saved")
        TextButton(onClick = {
            scope.launch {
                error = null
                runCatching { withContext(Dispatchers.IO) { history.clear() } }
                    .onFailure { error = "Could not clear history." }
                refresh()
            }
        }) { Text("Clear history") }
        error?.let { Text(it) }
    }
}
