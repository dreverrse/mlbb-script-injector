package com.dreverrse.shurascript

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shura.get(applicationContext)
        setContent { ShuraApp() }
    }
}

private val Bg = Color(0xFF0B0D12)
private val Surface2 = Color(0xFF141922)
private val Accent = Color(0xFF7C5CFF)
private val Good = Color(0xFF3DDC97)

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "-"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1) String.format("%.1f MB", mb) else String.format("%.0f KB", bytes / 1024.0)
}

private fun displayName(ctx: Context, uri: Uri): String? = runCatching {
    ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    }
}.getOrNull()

@Composable
fun ShuraApp() {
    val ctx = LocalContext.current
    val api = remember { Shura.get(ctx) }
    val shizuku by ShizukuBridge.state.collectAsState()
    val scope = rememberCoroutineScope()
    val handler = remember { Handler(Looper.getMainLooper()) }

    var shelf by remember { mutableStateOf(emptyList<SkinScript>()) }
    var full by remember { mutableStateOf(emptyList<SkinScript>()) }
    var showAll by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val logs = remember { mutableStateListOf<String>() }

    fun log(msg: String) {
        handler.post {
            logs.add(0, msg)
            while (logs.size > 120) logs.removeAt(logs.size - 1)
        }
    }

    fun refresh() {
        scope.launch {
            val (s, a) = withContext(Dispatchers.IO) { api.shelf() to api.catalog() }
            shelf = s
            full = a
        }
    }

    LaunchedEffect(Unit) {
        ShizukuBridge.refresh()
        refresh()
    }

    fun run(action: String, block: () -> Boolean) {
        scope.launch {
            busy = true
            log("$action…")
            val ok = withContext(Dispatchers.IO) { runCatching { block() }.getOrElse { log("Error: ${it.message}"); false } }
            if (ok) log("$action ok")
            refresh()
            busy = false
        }
    }

    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val name = displayName(ctx, uri) ?: uri.lastPathSegment ?: "script.zip"
            withContext(Dispatchers.IO) { api.importZip(uri, name) }
                .onSuccess { log("Import ${it.name} — ${it.fileCount} file") }
                .onFailure { log("Import gagal: ${it.message}") }
            refresh()
            busy = false
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            withContext(Dispatchers.IO) { api.importFolder(uri) }
                .onSuccess { log("Import ${it.name} — ${it.fileCount} file") }
                .onFailure { log("Import gagal: ${it.message}") }
            refresh()
            busy = false
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, surface = Surface2)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(34.dp).background(Accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text("S", fontWeight = FontWeight.Bold, color = Color.White) }
                    Spacer(Modifier.size(10.dp))
                    Column {
                        Text("Shura Script", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(api.summary(), fontSize = 11.sp, color = Color(0xFF9AA4B2))
                    }
                }

                Spacer(Modifier.height(10.dp))
                ShizukuBar(shizuku, api, ::log)

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !showAll, onClick = { showAll = false }, label = { Text("Pilihan") })
                    FilterChip(selected = showAll, onClick = { showAll = true }, label = { Text("Semua") })
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) }) {
                        Text("ZIP")
                    }
                    TextButton(onClick = { folderPicker.launch(null) }) { Text("Folder") }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Cari hero / script", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (busy) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Accent)
                }

                val source = if (showAll) full else shelf
                val visible = if (query.isBlank()) source else source.filter {
                    it.hero.contains(query, true) || it.name.contains(query, true)
                }

                LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                    if (visible.isEmpty()) item {
                        Text("Belum ada script. Import ZIP/folder atau muat ulang.", fontSize = 13.sp)
                    }
                    items(visible, key = { it.id }) { s ->
                        ScriptRow(
                            s = s,
                            busy = busy,
                            install = { run("Install ${s.name}") { api.install(s, ::log) } },
                            restore = { run("Restore ${s.name}") { api.restore(s, ::log) } },
                            delete = {
                                api.delete(s.id)
                                refresh()
                            },
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF1F2633))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(formatSize(api.storageUsed()) + " terpakai", fontSize = 11.sp, color = Color(0xFF9AA4B2))
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { run("Reset game") { api.resetAll(::log) } }, enabled = !busy) {
                        Text("Reset game")
                    }
                }
                LazyColumn(modifier = Modifier.heightIn(max = 110.dp)) {
                    items(logs) { Text(it, fontSize = 11.sp, color = Color(0xFF9AA4B2)) }
                }
            }
        }
    }
}

@Composable
private fun ShizukuBar(state: ShizukuBridge.State, api: ShuraApi, log: (String) -> Unit) {
    val (text, color) = when {
        state.bound -> "Shizuku siap" to Good
        state.granted -> "Izin ada, service belum nyambung" to Color(0xFFFFC857)
        state.available -> "Shizuku aktif — minta izin" to Color(0xFFFFC857)
        else -> "Shizuku belum jalan" to Color(0xFFE5544B)
    }
    Card(colors = CardDefaults.cardColors(containerColor = Surface2), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(8.dp).background(color, CircleShape))
            Spacer(Modifier.size(8.dp))
            Text(text, fontSize = 12.sp, modifier = Modifier.weight(1f))
            if (state.available && !state.granted) {
                Button(onClick = { api.requestShizuku() }) { Text("Izin", fontSize = 12.sp) }
            }
            if (!state.available) {
                Button(onClick = { if (!api.openShizukuManager()) log("Shizuku tidak terpasang") }) {
                    Text("Buka", fontSize = 12.sp)
                }
            }
            TextButton(onClick = { api.refreshShizuku() }) { Text("Cek", fontSize = 12.sp) }
        }
    }
}

@Composable
private fun ScriptRow(
    s: SkinScript,
    busy: Boolean,
    install: () -> Unit,
    restore: () -> Unit,
    delete: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface2), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(
                if (s.hero.isBlank()) s.name else s.hero.replaceFirstChar { it.uppercase() } + " · " + s.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
            Text(
                buildString {
                    append("${s.fileCount} file")
                    if (s.sizeBytes > 0) append(" · ${formatSize(s.sizeBytes)}")
                    if (s.builtin) append(if (s.ready) " · tersimpan" else " · unduh")
                    if (s.installed) append(" · terpasang")
                    if (s.password.isNotBlank()) append(" · password: ${s.password}")
                },
                fontSize = 11.sp,
                color = Color(0xFF9AA4B2),
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = install, enabled = !busy) { Text("Install", fontSize = 12.sp) }
                OutlinedButton(onClick = restore, enabled = !busy && s.installed) { Text("Restore", fontSize = 12.sp) }
                TextButton(onClick = delete, enabled = !busy) { Text("Hapus", fontSize = 12.sp) }
            }
        }
    }
}
