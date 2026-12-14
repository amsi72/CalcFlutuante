package com.cl0udly.clipflutuante

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private var hasOverlayPermission by mutableStateOf(false)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        hasOverlayPermission = Settings.canDrawOverlays(this)

        setContent {
            LauncherScreen(
                hasOverlayPermission = hasOverlayPermission,
                onRequestOverlayPermission = { openOverlayPermissionSettings() },
                onStartFloating = { startFloatingClipboard() },
                onStopFloating = { stopFloatingClipboard() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        hasOverlayPermission = Settings.canDrawOverlays(this)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun startFloatingClipboard() {
        if (!Settings.canDrawOverlays(this)) {
            openOverlayPermissionSettings()
            return
        }
        ContextCompat.startForegroundService(
            this,
            Intent(this, FloatingClipboardService::class.java)
        )
        finish()
    }

    private fun stopFloatingClipboard() {
        stopService(Intent(this, FloatingClipboardService::class.java))
    }
}

@Composable
private fun LauncherScreen(
    hasOverlayPermission: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onStartFloating: () -> Unit,
    onStopFloating: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF16181D))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ClipFlutuante",
            color = Color(0xFFF2F4F8),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Adicione o bloco ClipFlutuante nas Configuracoes Rapidas (Quick Settings) para abrir a janela flutuante em qualquer tela.",
            color = Color(0xFFA0A8B8),
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (!hasOverlayPermission) {
            Button(
                onClick = onRequestOverlayPermission,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4DA3FF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Permitir sobreposicao de tela", color = Color.White)
            }
        } else {
            Button(
                onClick = onStartFloating,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4DA3FF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Abrir ClipFlutuante", color = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onStopFloating,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Fechar janela ativa", color = Color(0xFFF2F4F8))
            }
        }
    }
}
