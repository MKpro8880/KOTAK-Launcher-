package com.kotak.ioslauncher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class LaunchApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KotakLauncher { packageName -> launchPackage(packageName) } }
    }

    private fun launchPackage(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launch)
    }
}

@Composable
private fun KotakLauncher(onLaunch: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showLibrary by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val apps = remember {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        context.packageManager.queryIntentActivities(intent, 0)
            .map { LaunchApp(it.loadLabel(context.packageManager).toString(), it.activityInfo.packageName) }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
    val featured = apps.filterNot { it.packageName == context.packageName }.take(20)
    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 720.dp
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF17243C), Color(0xFF526D91), Color(0xFFB6C5D8), Color(0xFF293C58)))
        ))
        // Soft atmospheric glow behind the translucent surfaces.
        Box(Modifier.align(Alignment.TopEnd).size(240.dp).offset(x = 65.dp, y = 95.dp)
            .background(Color(0x66D9E8FF), CircleShape).blur(65.dp))

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Wednesday, December 30", color = Color.White.copy(.82f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("6:42", color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
                    }
                    GlassButton("Control", onClick = { showControls = true })
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Good evening", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                    Text("K.O.T.A.K", color = Color.White.copy(.72f), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }

                val visibleApps = if (compact) featured.take(12) else featured.take(16)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth().height(if (compact) 300.dp else 390.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp),
                    userScrollEnabled = false
                ) {
                    items(visibleApps) { app ->
                        AppTile(app.label, onClick = { onLaunch(app.packageName) })
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.fillMaxWidth().background(Color.White.copy(.18f), RoundedCornerShape(28.dp))
                        .clickable { showLibrary = true }.padding(horizontal = 18.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = Color.White.copy(.9f))
                    Spacer(Modifier.width(10.dp))
                    Text("Search apps", color = Color.White.copy(.85f), fontSize = 15.sp)
                    Spacer(Modifier.weight(1f))
                    Text("⌘", color = Color.White.copy(.7f), fontSize = 18.sp)
                }
                Row(
                    Modifier.fillMaxWidth().background(Color.White.copy(.23f), RoundedCornerShape(30.dp))
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    featured.take(4).forEach { app ->
                        AppTile(app.label, compact = true, onClick = { onLaunch(app.packageName) })
                    }
                    Box(Modifier.size(48.dp).background(Color.White.copy(.24f), CircleShape)
                        .clickable { showLibrary = true }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Apps, null, tint = Color.White)
                    }
                }
            }
        }

        AnimatedVisibility(showLibrary) {
            Box(Modifier.fillMaxSize().background(Color(0xCC101827)).clickable { showLibrary = false }) {
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(.82f)
                        .background(Color(0xF2E9EFF7), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .clickable(enabled = false) {}.padding(20.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("App Library", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243C))
                        TextButton(onClick = { showLibrary = false }) { Text("Done") }
                    }
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        placeholder = { Text("Search apps") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        shape = RoundedCornerShape(18.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyVerticalGrid(columns = GridCells.Fixed(4), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(filtered) { app ->
                            AppTile(app.label, dark = true, onClick = { showLibrary = false; onLaunch(app.packageName) })
                        }
                    }
                }
            }
        }

        AnimatedVisibility(showControls) {
            Box(Modifier.fillMaxSize().background(Color(0x990B1424)).clickable { showControls = false }) {
                Column(
                    Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(14.dp).width(250.dp)
                        .background(Color(0xE8EAF1F8), RoundedCornerShape(28.dp))
                        .clickable(enabled = false) {}.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Control Center", color = Color(0xFF17243C), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlTile("Wi-Fi", "◉")
                        ControlTile("Bluetooth", "ᛒ")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlTile("Focus", "☾")
                        ControlTile("Airplane", "✈")
                    }
                    Button(onClick = { showControls = false; context.startActivity(Intent(Settings.ACTION_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Settings, null); Spacer(Modifier.width(8.dp)); Text("Android Settings")
                    }
                    Text("Visual launcher controls • Android system controls stay with Android", color = Color(0xFF526174), fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun AppTile(label: String, compact: Boolean = false, dark: Boolean = false, onClick: () -> Unit) {
    val tint = if (dark) Color(0xFF18263A) else Color.White
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Box(
            Modifier.size(if (compact) 48.dp else 54.dp)
                .background(if (dark) Color(0xFFD6E0EC) else Color.White.copy(.24f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(label.take(1).uppercase(), color = tint, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        }
        if (!compact) {
            Spacer(Modifier.height(5.dp))
            Text(label, color = tint, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun GlassButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
        modifier = Modifier.background(Color.White.copy(.18f), RoundedCornerShape(22.dp))) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ControlTile(label: String, symbol: String) {
    Column(
        Modifier.weight(1f).background(Color(0xFFD8E2EE), RoundedCornerShape(18.dp)).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(symbol, color = Color(0xFF20334D), fontSize = 22.sp)
        Text(label, color = Color(0xFF20334D), fontSize = 12.sp)
    }
}
