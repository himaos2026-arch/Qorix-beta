package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguages

/** One short screen for a guest: name and language. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    initialLanguage: String,
    onComplete: (name: String, language: String) -> Unit
) {
    val context = LocalContext.current
    val terms = remember(context) {
        runCatching {
            context.assets.open("qorix_beta_terms.txt").bufferedReader().use { it.readText() }
        }.getOrDefault("Terms are not available.")
    }
    var name by remember { mutableStateOf(initialName) }
    var language by remember { mutableStateOf(initialLanguage) }
    var agreed by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Welcome to QORIX BETA", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
            Text("What is your name?", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text("Your name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Choose your language", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguages.all.forEach { (key, label) ->
                    FilterChip(selected = language == key, onClick = { language = key }, label = { Text(label) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = agreed, onCheckedChange = { agreed = it })
                Text("I agree to the Terms")
                TextButton(onClick = { showTerms = true }) { Text("Read") }
            }
            Button(
                enabled = name.trim().length >= 2 && agreed,
                onClick = { onComplete(name.trim(), language) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Start") }
        }
    }

    if (showTerms) {
        AlertDialog(
            onDismissRequest = { showTerms = false },
            confirmButton = { TextButton(onClick = { showTerms = false }) { Text("Close") } },
            title = { Text("Terms and Privacy") },
            text = { Text(terms, modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) }
        )
    }
}
