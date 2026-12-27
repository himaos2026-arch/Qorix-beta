package com.example.autopilot

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

/** Explains each permission before the user turns it on. Everything here is optional. */
@Composable
fun AutopilotScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    var mic by remember { mutableStateOf(false) }
    var service by remember { mutableStateOf(false) }
    var agreed by remember { mutableStateOf(false) }
    val askMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { mic = it }

    // Check again while open, because the user changes these in Android settings.
    LaunchedEffect(Unit) {
        while (true) {
            mic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            service = AutopilotService.isEnabled(context)
            delay(1000)
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Voice Autopilot", style = MaterialTheme.typography.headlineMedium)
        Text("Control your phone by voice with a floating button. It works over other apps.")

        Text("1. Microphone", style = MaterialTheme.typography.titleMedium)
        Text("To hear your command. It listens only after you tap the button. Your phone's speech service turns the sound into text.")
        Button(enabled = !mic, onClick = { askMic.launch(Manifest.permission.RECORD_AUDIO) }) { Text(if (mic) "Allowed ✓" else "Allow microphone") }

        Text("2. Accessibility service", style = MaterialTheme.typography.titleMedium)
        Text("This is a powerful permission. It lets QORIX see what is on your screen, tap, type, scroll and press Back or Home. QORIX uses it only for your voice commands and does not save or send what is on your screen.")
        if (!service) {
            Row { Checkbox(checked = agreed, onCheckedChange = { agreed = it }); Text("I understand and want to turn it on", modifier = Modifier.padding(top = 12.dp)) }
        }
        Button(enabled = agreed && !service, onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) {
            Text(if (service) "Turned on ✓" else "Open accessibility settings")
        }

        Text("Say", style = MaterialTheme.typography.titleMedium)
        Text("open YouTube · WhatsApp kholo · go back · go home · scroll down · tap Search · type hello · search cricket score · call 9876543210 · alarm 6 30 am · torch on · volume up · screenshot · lock phone · stop")
        Text("To switch autopilot off, long press the floating button.")

        Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text(if (mic && service) "Done" else "Skip for now") }
    }
    }
}
