package com.ulva.launcher

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner

private const val MC_PACKAGE = "com.mojang.minecraftpe"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) { UlvaHome() }
            }
        }
    }
}

@Composable
fun UlvaHome() {
    val ctx = LocalContext.current
    var mcInstalled by remember { mutableStateOf(false) }
    var overlayOk by remember { mutableStateOf(false) }

    fun refresh() {
        mcInstalled = ctx.packageManager.getLaunchIntentForPackage(MC_PACKAGE) != null
        overlayOk = Settings.canDrawOverlays(ctx)
    }

    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) refresh() }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ULVA Launcher", fontSize = 32.sp)
        Spacer(Modifier.height(24.dp))

        Text(if (mcInstalled) "Minecraft bulundu ✓" else "Minecraft kurulu değil ✗")
        Text(if (overlayOk) "Ekran üstü izni verildi ✓" else "Ekran üstü izni gerekli ✗")
        Spacer(Modifier.height(24.dp))

        if (!overlayOk) {
            Button(onClick = {
                ctx.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))
                )
            }) { Text("İzni ver") }
            Spacer(Modifier.height(12.dp))
        }

        Button(
            enabled = mcInstalled && overlayOk,
            onClick = {
                val svc = Intent(ctx, OverlayService::class.java)
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(svc) else ctx.startService(svc)
                ctx.packageManager.getLaunchIntentForPackage(MC_PACKAGE)?.let { ctx.startActivity(it) }
            }
        ) { Text("Minecraft'ı ULVA ile başlat") }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { ctx.stopService(Intent(ctx, OverlayService::class.java)) }) {
            Text("Menüyü kapat")
        }
    }
}
