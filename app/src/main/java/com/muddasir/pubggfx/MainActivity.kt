package com.muddasir.pubggfx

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

private val Bg = Color(0xFF0B1017)
private val Panel = Color(0xFF151E29)
private val Accent = Color(0xFF39D98A)
private val Muted = Color(0xFF9AA8B7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AppScreen() } }
    }
}

@Composable
private fun AppScreen() {
    var selectedFps by remember { mutableIntStateOf(90) }
    var selectedTab by remember { mutableStateOf("GFX") }
    var showNotice by remember { mutableStateOf(true) }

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
                    Text("v0.1", color = Accent, fontWeight = FontWeight.Bold)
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
                    PanelCard("FPS PROFILE", "Select a target profile") {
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
                        Text("FPS target selected: $selectedFps", color = Accent, fontWeight = FontWeight.Bold)
                        Text(
                            "This is a profile preference only. The app does not unlock unsupported PUBG frame rates or alter game files.",
                            color = Muted, fontSize = 12.sp
                        )
                    }
                    PanelCard("GRAPHICS PRESET", "Safe profile controls") {
                        InfoLine("Graphics quality", "Compatibility check only")
                        InfoLine("Resolution", "Device display information")
                        InfoLine("Anti-aliasing / shadows", "Not applied to PUBG")
                        InfoLine("Restore", "No system changes made")
                    }
                }
                "iPad View" -> {
                    PanelCard("WIDE DISPLAY GUIDE", "Display compatibility") {
                        Text(
                            "Android apps cannot reliably change PUBG's camera FOV or create a genuine iPad perspective. This build only explains display capabilities; it does not modify system density, resolution, or game configuration.",
                            color = Muted, fontSize = 13.sp
                        )
                        InfoLine("Display mode", "Read-only in this version")
                        InfoLine("Aspect ratio", "Reported by Android")
                        InfoLine("Restore", "No changes to restore")
                    }
                }
                else -> {
                    PanelCard("DEVICE INFORMATION", "Basic Android device details") {
                        InfoLine("Android version", android.os.Build.VERSION.RELEASE ?: "Unknown")
                        InfoLine("Device", "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                        InfoLine("SDK", android.os.Build.VERSION.SDK_INT.toString())
                        InfoLine("Refresh rate", "Not yet measured")
                    }
                }
            }

            if (showNotice) {
                PanelCard("ACCOUNT SAFETY", "Important") {
                    Text(
                        "No PUBG login, password, OTP, game-memory access, file patching, code injection, or anti-cheat bypass. No FPS or ban-safety guarantee is made. Actual FPS depends on the device and PUBG's own support.",
                        color = Muted, fontSize = 12.sp
                    )
                    Text("GOT IT", color = Accent, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { showNotice = false }.padding(top = 4.dp))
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
