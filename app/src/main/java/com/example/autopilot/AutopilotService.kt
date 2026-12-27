package com.example.autopilot

import android.Manifest
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView

/**
 * Voice control for the phone. The user switches it on in Android's Accessibility settings.
 * It listens only after the floating button is tapped, and the button shows when it is listening.
 * Screen content is read only to find the thing the user asked to tap, and is never sent anywhere.
 */
class AutopilotService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var button: TextView? = null
    private var recognizer: SpeechRecognizer? = null
    private var listening = false
    private var silences = 0
    private val listenAgain = Runnable { if (listening) listen() }

    override fun onServiceConnected() {
        val view = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(32, 24, 32, 24)
            maxWidth = resources.displayMetrics.widthPixels * 2 / 3
            setOnClickListener { if (listening) stopAutopilot() else startAutopilot() }
            // Long press switches autopilot off completely.
            setOnLongClickListener { stopAutopilot(); disableSelf(); true }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.END or Gravity.CENTER_VERTICAL }
        button = view
        show("🎤 QORIX")
        (getSystemService(Context.WINDOW_SERVICE) as WindowManager).addView(view, params)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = stopAutopilot()

    override fun onUnbind(intent: Intent?): Boolean {
        stopAutopilot()
        button?.let { (getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(it) }
        button = null
        return super.onUnbind(intent)
    }

    private fun show(text: String) {
        button?.text = text
        button?.background = GradientDrawable().apply {
            cornerRadius = 60f
            setColor(if (listening) Color.rgb(200, 30, 45) else Color.rgb(25, 25, 30))
        }
    }

    private fun startAutopilot() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            show("Allow the microphone in QORIX first")
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            show("No speech service on this phone")
            return
        }
        listening = true
        silences = 0
        listen()
    }

    private fun stopAutopilot() {
        listening = false
        handler.removeCallbacks(listenAgain)
        recognizer?.destroy()
        recognizer = null
        show("🎤 QORIX")
    }

    private fun listen() {
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle?) {
                    val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    silences = 0
                    val reply = run(CommandParser.parse(heard))
                    if (listening) {
                        show("● $heard\n$reply\nTap to stop")
                        handler.postDelayed(listenAgain, 1500)
                    }
                }

                override fun onError(error: Int) {
                    // Give up after a few quiet rounds so the microphone is not left on.
                    if (++silences >= 3) stopAutopilot() else handler.postDelayed(listenAgain, 500)
                }

                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
        show("● Listening… tap to stop")
        recognizer?.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
        )
    }

    /** Does one command and returns a short line describing what happened. */
    private fun run(command: Command): String = runCatching {
        when (command) {
            is Command.Open -> openApp(command.app)
            is Command.Tap -> tap(command.label)
            is Command.Type -> type(command.text)
            is Command.Dial -> start(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${command.number}")), "Press call to dial")
            is Command.Search -> start(Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, command.query), "Searching")
            is Command.Alarm -> start(
                Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_HOUR, command.hour)
                    .putExtra(AlarmClock.EXTRA_MINUTES, command.minute),
                "Opening alarm"
            )
            is Command.Torch -> torch(command.on)
            is Command.Volume -> {
                val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                audio.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    if (command.up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
                    AudioManager.FLAG_SHOW_UI
                )
                "Volume changed"
            }
            is Command.Scroll -> scroll(command.down)
            Command.Back -> global(GLOBAL_ACTION_BACK)
            Command.Home -> global(GLOBAL_ACTION_HOME)
            Command.Recents -> global(GLOBAL_ACTION_RECENTS)
            Command.Notifications -> global(GLOBAL_ACTION_NOTIFICATIONS)
            Command.QuickSettings -> global(GLOBAL_ACTION_QUICK_SETTINGS)
            Command.Lock -> if (Build.VERSION.SDK_INT >= 28) global(GLOBAL_ACTION_LOCK_SCREEN) else "Needs Android 9"
            Command.Screenshot -> if (Build.VERSION.SDK_INT >= 28) global(GLOBAL_ACTION_TAKE_SCREENSHOT) else "Needs Android 9"
            Command.Wifi -> start(Intent(Settings.ACTION_WIFI_SETTINGS), "Wi-Fi settings")
            Command.Bluetooth -> start(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Bluetooth settings")
            Command.Stop -> { stopAutopilot(); "Stopped" }
            Command.Unknown -> "I don't know that command"
        }
    }.getOrDefault("Could not do that")

    private fun global(action: Int): String = if (performGlobalAction(action)) "Done" else "Could not do that"

    private fun start(intent: Intent, reply: String): String {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return reply
    }

    private fun openApp(name: String): String {
        val launchers = packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        fun plain(text: String) = text.lowercase().filter { it.isLetterOrDigit() }
        val wanted = plain(name)
        if (wanted.isEmpty()) return "Say the app name"
        val apps = launchers.map { plain(it.loadLabel(packageManager).toString()) to it.activityInfo.packageName }
        val match = apps.firstOrNull { it.first == wanted } ?: apps.firstOrNull { it.first.startsWith(wanted) }
            ?: return "No app called $name"
        val intent = packageManager.getLaunchIntentForPackage(match.second) ?: return "Cannot open $name"
        return start(intent, "Opening $name")
    }

    private fun tap(label: String): String {
        if (CommandParser.isBlocked(label)) return "For safety, tap that yourself"
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        fun collect(node: AccessibilityNodeInfo?) {
            if (node == null) return
            if (node.isVisibleToUser) nodes.add(node)
            for (i in 0 until node.childCount) collect(node.getChild(i))
        }
        collect(rootInActiveWindow)
        fun name(node: AccessibilityNodeInfo) = (node.text ?: node.contentDescription)?.toString().orEmpty()
        val found = nodes.firstOrNull { name(it).equals(label, ignoreCase = true) }
            ?: nodes.firstOrNull { name(it).contains(label, ignoreCase = true) }
            ?: return "I can't see \"$label\""
        // The full button text must be safe too, not only the word that was spoken.
        if (CommandParser.isBlocked(name(found))) return "For safety, tap that yourself"
        var target: AccessibilityNodeInfo? = found
        while (target != null && !target.isClickable) target = target.parent
        return if (target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) "Tapped $label" else "Could not tap $label"
    }

    private fun type(text: String): String {
        val field = rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return "Tap a text box first"
        if (field.isPassword) return "I never type in password boxes"
        val arguments = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
        return if (field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) "Typed" else "Could not type here"
    }

    private fun scroll(down: Boolean): String {
        val width = resources.displayMetrics.widthPixels.toFloat()
        val height = resources.displayMetrics.heightPixels.toFloat()
        val path = Path().apply {
            moveTo(width / 2, height * if (down) 0.7f else 0.3f)
            lineTo(width / 2, height * if (down) 0.3f else 0.7f)
        }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 350)).build()
        return if (dispatchGesture(gesture, null, null)) "Scrolled" else "Could not scroll"
    }

    private fun torch(on: Boolean): String {
        val cameras = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = cameras.cameraIdList.firstOrNull {
            cameras.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return "No flashlight"
        cameras.setTorchMode(id, on)
        return if (on) "Torch on" else "Torch off"
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
            val name = "${context.packageName}/${AutopilotService::class.java.name}"
            return enabled.split(':').any { it.equals(name, ignoreCase = true) }
        }
    }
}
