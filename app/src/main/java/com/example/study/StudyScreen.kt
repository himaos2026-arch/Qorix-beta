package com.example.study

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val TOOLS = listOf("Quiz", "Photo solver", "Planner", "Hindi voice")
private const val FAILED = "Could not get an answer. Check that the backend is running and you are online."

@Composable
fun StudyScreen(emergencyHalt: Boolean) {
    var tool by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Study", style = MaterialTheme.typography.headlineMedium)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TOOLS.forEachIndexed { index, name ->
                Button(
                    onClick = { tool = index },
                    colors = if (tool == index) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors()
                ) { Text(name) }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (emergencyHalt && tool != 2) {
                Text("Emergency AI Halt is on. Turn it off in Settings to use this tool.")
            } else {
                when (tool) {
                    0 -> QuizTool()
                    1 -> PhotoTool()
                    2 -> PlannerTool()
                    else -> HindiVoiceTool()
                }
            }
        }
    }
}

@Composable
private fun HindiSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Switch(checked = checked, onCheckedChange = onChange)
        Text("Answer in Hindi")
    }
}

@Composable
private fun QuizTool() {
    val scope = rememberCoroutineScope()
    var topic by remember { mutableStateOf("") }
    var hindi by remember { mutableStateOf(false) }
    var flashcards by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var questions by remember { mutableStateOf(emptyList<QuizQuestion>()) }
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }

    OutlinedTextField(value = topic, onValueChange = { topic = it.take(300) }, label = { Text("Topic, e.g. Photosynthesis") }, modifier = Modifier.fillMaxWidth())
    HindiSwitch(hindi) { hindi = it }
    Button(enabled = !loading && topic.isNotBlank(), onClick = {
        loading = true
        error = ""
        scope.launch {
            runCatching { StudyAi.quiz(topic, 5, hindi) }
                .onSuccess { questions = it; index = 0; picked = -1; score = 0 }
                .onFailure { error = FAILED }
            loading = false
        }
    }) { Text("Make 5 questions") }
    if (loading) CircularProgressIndicator()
    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
    if (questions.isEmpty()) return

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { flashcards = !flashcards; picked = -1 }) { Text(if (flashcards) "Switch to quiz" else "Switch to flashcards") }
    }
    if (index >= questions.size) {
        Text(if (flashcards) "All cards done." else "Finished. Score: $score of ${questions.size}", style = MaterialTheme.typography.titleLarge)
        Button(onClick = { index = 0; picked = -1; score = 0 }) { Text("Start again") }
        return
    }
    val q = questions[index]
    Text("Question ${index + 1} of ${questions.size}", style = MaterialTheme.typography.labelLarge)
    Text(q.question, style = MaterialTheme.typography.titleMedium)
    if (flashcards) {
        if (picked < 0) Button(onClick = { picked = q.answer }) { Text("Show answer") }
        else Text("${q.options[q.answer]}\n${q.why}")
    } else {
        q.options.forEachIndexed { i, option ->
            OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                if (picked < 0) {
                    picked = i
                    if (i == q.answer) score++
                }
            }) {
                val mark = if (picked < 0) "" else if (i == q.answer) "✓ " else if (i == picked) "✗ " else ""
                Text(mark + option)
            }
        }
        if (picked >= 0) Text("${q.why}\n(AI-made question: check it in your textbook.)")
    }
    if (picked >= 0) Button(onClick = { index++; picked = -1 }) { Text("Next") }
}

/** Reads a photo, shrinks it and turns it upright so it can be sent to the backend. */
private fun encodePhoto(context: Context, uri: Uri): String {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        ?: error("Could not read the photo")
    var degrees = 0f
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        context.contentResolver.openInputStream(uri)?.use {
            degrees = when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }
    }
    val upright = if (degrees == 0f) bitmap else
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(degrees) }, true)
    val out = ByteArrayOutputStream()
    upright.compress(Bitmap.CompressFormat.JPEG, 85, out)
    return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}

@Composable
private fun PhotoTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hindi by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var answer by remember { mutableStateOf("") }
    val cameraUri = remember {
        val file = File(context.cacheDir, "question.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.photos", file)
    }

    fun solve(uri: Uri) {
        loading = true
        answer = ""
        scope.launch {
            answer = runCatching {
                val image = withContext(Dispatchers.IO) { encodePhoto(context, uri) }
                StudyAi.solvePhoto(image, hindi)
            }.getOrDefault(FAILED)
            loading = false
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken -> if (taken) solve(cameraUri) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) solve(uri) }

    Text("Take a clear photo of one question.")
    HindiSwitch(hindi) { hindi = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !loading, onClick = { runCatching { camera.launch(cameraUri) }.onFailure { answer = "No camera app found." } }) { Text("Take photo") }
        OutlinedButton(enabled = !loading, onClick = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("Choose photo") }
    }
    if (loading) CircularProgressIndicator()
    if (answer.isNotEmpty()) Text(answer)
}

private data class PlanItem(val text: String, val done: Boolean)

private fun loadPlan(raw: String): List<PlanItem> = runCatching {
    val items = JSONArray(raw)
    List(items.length()) { PlanItem(items.getJSONObject(it).getString("text"), items.getJSONObject(it).getBoolean("done")) }
}.getOrDefault(emptyList())

@Composable
private fun PlannerTool() {
    val context = LocalContext.current
    val store = remember { context.getSharedPreferences("study_planner", Context.MODE_PRIVATE) }
    val today = remember { java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date()) }
    var plan by remember {
        val saved = loadPlan(store.getString("plan", "[]") ?: "[]")
        // A new day starts with every task unticked.
        mutableStateOf(if (store.getString("day", today) == today) saved else saved.map { it.copy(done = false) })
    }
    var task by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(store.getInt("hour", 18)) }
    var reminderOn by remember { mutableStateOf(store.getBoolean("reminder", false)) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun save(items: List<PlanItem>) {
        plan = items
        val json = JSONArray()
        items.forEach { json.put(JSONObject().put("text", it.text).put("done", it.done)) }
        store.edit().putString("plan", json.toString()).putString("day", today).apply()
    }

    fun setReminder(on: Boolean, atHour: Int) {
        reminderOn = on
        hour = atHour
        store.edit().putBoolean("reminder", on).putInt("hour", atHour).apply()
        if (on) StudyReminder.set(context, atHour) else StudyReminder.cancel(context)
    }

    OutlinedTextField(value = task, onValueChange = { task = it.take(120) }, label = { Text("New task, e.g. Maths chapter 3") }, modifier = Modifier.fillMaxWidth())
    Button(enabled = task.isNotBlank() && plan.size < 30, onClick = { save(plan + PlanItem(task.trim(), false)); task = "" }) { Text("Add to today's plan") }
    if (plan.isNotEmpty()) {
        val done = plan.count { it.done }
        Text("$done of ${plan.size} done today")
        LinearProgressIndicator(progress = { done.toFloat() / plan.size }, modifier = Modifier.fillMaxWidth())
    }
    plan.forEachIndexed { i, item ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = item.done, onCheckedChange = { checked -> save(plan.mapIndexed { j, it -> if (i == j) it.copy(done = checked) else it }) })
            Text(item.text, modifier = Modifier.weight(1f), textDecoration = if (item.done) TextDecoration.LineThrough else null)
            TextButton(onClick = { save(plan.filterIndexed { j, _ -> j != i }) }) { Text("Remove") }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Switch(checked = reminderOn, onCheckedChange = { on ->
            if (on && Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            setReminder(on, hour)
        })
        Text("Daily reminder around $hour:00")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { setReminder(reminderOn, (hour + 23) % 24) }) { Text("Earlier") }
        OutlinedButton(onClick = { setReminder(reminderOn, (hour + 1) % 24) }) { Text("Later") }
    }
}

@Composable
private fun HindiVoiceTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var lines by remember { mutableStateOf(emptyList<String>()) }
    var typed by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var speaker by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { result ->
            if (result == TextToSpeech.SUCCESS) {
                val language = engine?.setLanguage(Locale("hi", "IN"))
                if (language == TextToSpeech.LANG_MISSING_DATA || language == TextToSpeech.LANG_NOT_SUPPORTED) {
                    status = "Install the Hindi voice in your phone's text-to-speech settings."
                }
            }
        }
        speaker = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
        }
    }

    fun ask(question: String) {
        if (question.isBlank() || loading) return
        lines = lines + "आप: $question"
        loading = true
        scope.launch {
            runCatching { StudyAi.hindiReply(lines.joinToString("\n")) }
                .onSuccess { reply ->
                    lines = lines + "QORIX: $reply"
                    speaker?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "study_hindi")
                }
                .onFailure { status = FAILED }
            loading = false
        }
    }

    val listen = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            ask(result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty())
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !loading, onClick = {
            speaker?.stop()
            status = ""
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                .putExtra(RecognizerIntent.EXTRA_PROMPT, "बोलिए")
            runCatching { listen.launch(intent) }.onFailure { status = "Voice input is not available on this phone." }
        }) { Text("🎤 बोलिए") }
        OutlinedButton(onClick = { speaker?.stop() }) { Text("Stop voice") }
    }
    OutlinedTextField(value = typed, onValueChange = { typed = it.take(500) }, label = { Text("या यहाँ लिखिए") }, modifier = Modifier.fillMaxWidth())
    Button(enabled = !loading && typed.isNotBlank(), onClick = { ask(typed.trim()); typed = "" }) { Text("भेजें") }
    if (loading) CircularProgressIndicator()
    if (status.isNotEmpty()) Text(status, color = MaterialTheme.colorScheme.error)
    lines.asReversed().forEach { Text(it) }
}
