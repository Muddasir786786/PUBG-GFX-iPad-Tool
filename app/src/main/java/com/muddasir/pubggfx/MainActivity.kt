package com.muddasir.pubggfx

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

private val Bg = Color(0xFF0B1017)
private val Panel = Color(0xFF151E29)
private val Accent = Color(0xFF39D98A)
private val Muted = Color(0xFF9AA8B7)
private const val REQUEST_CODE = 4107

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AppScreen() } }
    }
}

private data class DisplaySnapshot(val size: String, val density: String)

@Composable
private fun AppScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as ComponentActivity
    val scope = rememberCoroutineScope()
    var selectedFps by remember { mutableIntStateOf(60) }
    var selectedTab by remember { mutableStateOf("iPad View") }
    var showNotice by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Shizuku not connected") }
    var displayInfo by remember { mutableStateOf("Connect Shizuku to read display settings") }
    var busy by remember { mutableStateOf(false) }
    var permissionGranted by remember { mutableStateOf(false) }

    fun runShell(command: String): String {
        check(Shizuku.pingBinder()) { "Shizuku service is not running. Start Shizuku first." }
        check(Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            "Shizuku permission is not granted."
        }
        val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val error = process.errorStream.bufferedReader().use { it.readText() }
        val exit = process.waitFor()
        check(exit == 0) { error.ifBlank { output.ifBlank { "Command failed ($exit)" } } }
        return output.trim()
    }

    fun execute(label: String, block: suspend () -> String) {
        if (busy) return
        scope.launch {
            busy = true
            status = label
            try {
                val result = withContext(Dispatchers.IO) { block() }
                status = "$label: successful"
                if (result.isNotBlank()) displayInfo = result
            } catch (e: Exception) {
                status = e.message ?: "Operation failed"
            } finally {
                busy = false
            }
        }
    }

    fun connectShizuku() {
        if (!Shizuku.pingBinder()) {
            status = "Start Shizuku service, then tap Connect again."
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            permissionGranted = true
            status = "Shizuku connected and permission granted"
        } else {
            Shizuku.requestPermission(REQUEST_CODE)
            status = "Permission request sent to Shizuku"
        }
    }

    DisposableEffect(activity) {
        val listener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_CODE) {
                permissionGranted = grantResult == PackageManager.PERMISSION_GRANTED
                status = if (permissionGranted) "Shizuku permission granted" else "Shizuku permission denied"
            }
        }
        Shizuku.addRequestPermissionResultListener(listener)
        onDispose { Shizuku.removeRequestPermissionResultListener(listener) }
    }

    Surface(color = Bg, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MUDDASIR LABS", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("PUBG GFX TOOL", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("GFX profiles • Display tools", color = Muted, fontSize = 13.sp)
                }
                Box(Modifier.background(Accent.copy(alpha = .14f), RoundedCornerShape(12.dp)).padding(12.dp)) {
                    Text("v0.2", color = Accent, fontWeight = FontWeight.Bold)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("GFX", "iPad View", "Device").forEach { tab ->
                    val active = selectedTab == tab
                    Box(
                        Modifier.weight(1f).background(if (active) Accent else Panel, RoundedCornerShape(12.dp))
                            .clickable { selectedTab = tab }.padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tab, color = if (active) Bg else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            when (selectedTab) {
                "GFX" -> {
                    PanelCard("FPS PROFILE", "Choose a target preference") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(40, 60, 90, 120).forEach { fps ->
                                val active = selectedFps == fps
                                Box(
                                    Modifier.weight(1f).background(if (active) Accent else Color(0xFF263342), RoundedCornerShape(10.dp))
                                        .clickable { selectedFps = fps }.padding(vertical = 15.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$fps", color = if (active) Bg else Color.White, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        Text("Selected target: $selectedFps FPS", color = Accent, fontWeight = FontWeight.Bold)
                        Text("This is a preference only. The app cannot unlock unsupported PUBG frame rates. Pixel 6a has a 60Hz display.", color = Muted, fontSize = 12.sp)
                    }
                    PanelCard("SAFETY", "What this app will not do") {
                        Text("No PUBG file edits, game-memory access, code injection, anti-cheat bypass, or account credentials.", color = Muted, fontSize = 13.sp)
                    }
                }
                "iPad View" -> {
                    PanelCard("ANDROID DISPLAY ENGINE", "Shizuku connection") {
                        Text(status, color = if (status.contains("successful") || status.contains("granted")) Accent else Muted, fontSize = 12.sp)
                        Button(onClick = { connectShizuku() }, modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                            Text("CONNECT SHIZUKU")
                        }
                        Button(
                            onClick = {
                                execute("Reading display configuration") {
                                    val size = runShell("wm size")
                                    val density = runShell("wm density")
                                    val prefs = context.getSharedPreferences("display_backup", 0)
                                    if (!prefs.getBoolean("saved", false)) {
                                        prefs.edit()
                                            .putString("size", size)
                                            .putString("density", density)
                                            .putBoolean("saved", true)
                                            .apply()
                                    }
                                    "Current display\n$size\n$density"
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !busy
                        ) { Text("READ & BACK UP ORIGINAL SETTINGS") }
                    }
                    PanelCard("iPAD-STYLE RATIO", "Experimental logical display preset") {
                        Text("The preset changes Android's logical display size system-wide. It does not change PUBG camera FOV. Android or PUBG may add letterboxing, crop content, move UI elements, or reject the ratio.", color = Muted, fontSize = 12.sp)
                        Button(
                            onClick = {
                                execute("Applying experimental 4:3 ratio") {
                                    val prefs = context.getSharedPreferences("display_backup", 0)
                                    check(prefs.getBoolean("saved", false)) { "First read and back up your original display settings." }
                                    runShell("wm size 1440x1920")
                                    "Applied logical size 1440x1920. Check the whole phone display; use Restore if layout is wrong."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !busy
                        ) { Text("APPLY 4:3 EXPERIMENTAL PRESET") }
                        Button(
                            onClick = {
                                execute("Restoring original display") {
                                    val prefs = context.getSharedPreferences("display_backup", 0)
                                    check(prefs.getBoolean("saved", false)) { "No saved display backup found." }
                                    val size = prefs.getString("size", "") ?: ""
                                    val density = prefs.getString("density", "") ?: ""
                                    val sizeOverride = Regex("Override size: (\\d+x\\d+)").find(size)?.groupValues?.get(1)
                                    val densityOverride = Regex("Override density: (\\d+)").find(density)?.groupValues?.get(1)
                                    if (sizeOverride == null) runShell("wm size reset") else runShell("wm size $sizeOverride")
                                    if (densityOverride == null) runShell("wm density reset") else runShell("wm density $densityOverride")
                                    "Original display settings restored."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !busy
                        ) { Text("RESTORE ORIGINAL DISPLAY") }
                        Text("If the screen becomes difficult to use, reconnect with Shizuku and use Restore. ADB command fallback: wm size reset && wm density reset", color = Muted, fontSize = 11.sp)
                    }
                }
                else -> {
                    PanelCard("DEVICE INFORMATION", "Android device details") {
                        InfoLine("Android", android.os.Build.VERSION.RELEASE ?: "Unknown")
                        InfoLine("Device", "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                        InfoLine("SDK", android.os.Build.VERSION.SDK_INT.toString())
                        InfoLine("Display refresh", "Detected by Android at runtime")
                        Text(displayInfo, color = Muted, fontSize = 12.sp)
                    }
                }
            }

            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Accent)
            if (showNotice) {
                PanelCard("IMPORTANT", "Display changes affect the whole phone") {
                    Text("Use only with your permission. Back up the current size/density first. This experimental ratio is not guaranteed to produce iPad camera FOV or a full-screen, no-black-bars result on every device. No ban-safety guarantee is made.", color = Muted, fontSize = 12.sp)
                    Text("GOT IT", color = Accent, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showNotice = false }.padding(top = 4.dp))
                }
            }
            Text("Unofficial companion utility • Not affiliated with PUBG MOBILE", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PanelCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
