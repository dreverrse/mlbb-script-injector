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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.Modifier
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
        ShizukuBridge.init(applicationContext)
        setContent { InjectorScreen() }
    }
}

private fun displayName(ctx: Context, uri: Uri): String? {
    return runCatching {
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "-"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1) String.format("%.1f MB", mb) else String.format("%.0f KB", bytes / 1024.0)
}

@Composable
fun InjectorScreen() {
    val ctx = LocalContext.current
    val store = remember { ScriptStore(ctx) }
    val installer = remember { Installer(ctx, store) }
    val shizuku by ShizukuBridge.state.collectAsState()
    var scripts by remember { mutableStateOf(emptyList<SkinScript>()) }
    var heroFilter by remember { mutableStateOf("") }
    val logs = remember { mutableStateListOf<String>() }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val handler = remember { Handler(Looper.getMainLooper()) }

    fun log(msg: String) {
        handler.post {
            logs.add(0, msg)
            while (logs.size > 200) logs.removeAt(logs.size - 1)
        }
    }

    fun refresh() {
        scripts = store.list()
    }

    LaunchedEffect(Unit) { refresh() }

    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                val name = displayName(ctx, uri) ?: uri.lastPathSegment ?: "script.zip"
                val result = withContext(Dispatchers.IO) { store.importZip(uri, name) }
                result.onSuccess { log("Import ${it.name} — ${it.fileCount} file") }
                    .onFailure { log("Import gagal: ${it.message}") }
                refresh()
                busy = false
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                val result = withContext(Dispatchers.IO) { store.importFolder(uri) }
                result.onSuccess { log("Import ${it.name} — ${it.fileCount} file") }
                    .onFailure { log("Import gagal: ${it.message}") }
                refresh()
                busy = false
            }
        }
    }

    fun withService(block: (IFileService) -> Unit) {
        val svc = shizuku.service
        if (svc == null) {
            log("Shizuku belum siap — minta izin dulu")
            return
        }
        scope.launch {
            busy = true
            withContext(Dispatchers.IO) { runCatching { block(svc) } }
            refresh()
            busy = false
        }
    }

    fun install(s: SkinScript) = withService { svc ->
        if (!s.ready) {
            log("Menyiapkan ${s.name}…")
            store.ensureContent(s).onFailure {
                log("Gagal menyiapkan ${s.name}: ${it.message}")
                return@withService
            }
            refresh()
        }
        val fresh = scripts.firstOrNull { it.id == s.id } ?: s
        val assets = installer.detectAssets(svc)
        if (assets == null) {
            log("Folder assets MLBB tidak ketemu — MLBB terpasang di HP ini?")
        } else {
            installer.install(fresh, svc, assets) { log(it) }
        }
    }

    fun restore(s: SkinScript) = withService { svc ->
        val assets = installer.detectAssets(svc)
        if (assets == null) {
            log("Folder assets MLBB tidak ketemu")
        } else {
            installer.restore(s, svc, assets) { log(it) }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Shura Script", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                val idx = remember { store.builtinIndex() }
                if (idx.entries.isNotEmpty()) {
                    Text(
                        "${idx.entries.size} script · ${idx.heroes} hero · ${formatSize(idx.totalBytes)} bawaan di app",
                        fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.padding(4.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        val status = when {
                            shizuku.bound -> "Shizuku siap"
                            shizuku.granted -> "Izin diberikan — service belum terhubung"
                            shizuku.available -> "Shizuku jalan — izin belum diberikan"
                            else -> "Shizuku belum berjalan"
                        }
                        Text("Status: $status", fontWeight = FontWeight.Medium)
                        Spacer(Modifier.padding(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (shizuku.available && !shizuku.granted) {
                                Button(onClick = { ShizukuBridge.requestPermission() }) { Text("Minta izin") }
                            }
                            if (!shizuku.available) {
                                Button(onClick = {
                                    if (!ShizukuBridge.openShizuku(ctx)) log("Aplikasi Shizuku tidak terpasang")
                                }) { Text("Buka Shizuku") }
                            }
                            TextButton(onClick = { ShizukuBridge.refresh() }) { Text("Muat ulang") }
                        }
                    }
                }

                Spacer(Modifier.padding(4.dp))
                OutlinedTextField(
                    value = heroFilter,
                    onValueChange = { heroFilter = it },
                    label = { Text("Cari hero atau nama script", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) }) { Text("Import ZIP") }
                    OutlinedButton(onClick = { folderPicker.launch(null) }) { Text("Import Folder") }
                }
                Spacer(Modifier.padding(2.dp))
                if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                val visible = if (heroFilter.isBlank()) scripts else scripts.filter {
                    it.hero.contains(heroFilter, true) || it.name.contains(heroFilter, true)
                }
                LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                    if (visible.isEmpty()) {
                        item { Text("Tidak ada script yang cocok. Import ZIP atau folder script MLBB.", fontSize = 13.sp) }
                    }
                    items(visible, key = { it.id }) { s ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    if (s.hero.isBlank()) s.name else s.hero.replaceFirstChar { it.uppercase() } + " — " + s.name,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    buildString {
                                        append("${s.fileCount} file")
                                        if (s.sizeBytes > 0) append(" · ${formatSize(s.sizeBytes)}")
                                        if (s.builtin) append(" · bawaan")
                                        if (s.installed) append(" · terpasang")
                                        if (s.password.isNotBlank()) append(" · password: ${s.password}")
                                    },
                                    fontSize = 12.sp,
                                )
                                Spacer(Modifier.padding(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { install(s) }, enabled = !busy) { Text("Install") }
                                    OutlinedButton(onClick = { restore(s) }, enabled = !busy) { Text("Restore") }
                                    TextButton(onClick = { store.delete(s.id); refresh() }, enabled = !busy) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                LazyColumn(modifier = Modifier.heightIn(max = 130.dp).padding(top = 6.dp)) {
                    items(logs) { line -> Text(line, fontSize = 11.sp) }
                }
            }
        }
    }
}
