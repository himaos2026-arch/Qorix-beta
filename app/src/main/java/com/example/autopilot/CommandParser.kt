package com.example.autopilot

sealed class Command {
    data class Open(val app: String) : Command()
    data class Tap(val label: String) : Command()
    data class Type(val text: String) : Command()
    data class Dial(val number: String) : Command()
    data class Search(val query: String) : Command()
    data class Alarm(val hour: Int, val minute: Int) : Command()
    data class Torch(val on: Boolean) : Command()
    data class Volume(val up: Boolean) : Command()
    data class Scroll(val down: Boolean) : Command()
    object Back : Command()
    object Home : Command()
    object Recents : Command()
    object Notifications : Command()
    object QuickSettings : Command()
    object Lock : Command()
    object Screenshot : Command()
    object Wifi : Command()
    object Bluetooth : Command()
    object Stop : Command()
    object Unknown : Command()
}

/** Turns spoken English or Hinglish into one command. No Android code, so it is easy to test. */
object CommandParser {
    /** Autopilot never taps buttons that spend money, remove things or handle codes. */
    private val BLOCKED = Regex("\\b(pay|buy|purchase|order|transfer|recharge|delete|remove|uninstall|reset|erase|otp|password|pin)\\b")

    fun isBlocked(label: String): Boolean = BLOCKED.containsMatchIn(label.lowercase())

    fun parse(spoken: String): Command {
        val s = spoken.lowercase().trim().trimEnd('.', '?', '!')
        fun has(vararg phrases: String) = s in phrases
        when {
            has("stop", "stop listening", "stop autopilot", "band karo", "ruk jao", "bas") -> return Command.Stop
            has("back", "go back", "wapas", "wapas jao", "peeche jao") -> return Command.Back
            has("home", "go home", "go to home", "home screen", "ghar jao") -> return Command.Home
            has("recent apps", "recents", "show recent apps") -> return Command.Recents
            has("notifications", "show notifications", "open notifications", "notification dikhao") -> return Command.Notifications
            has("quick settings", "open quick settings") -> return Command.QuickSettings
            has("lock", "lock phone", "lock screen", "phone lock karo") -> return Command.Lock
            has("screenshot", "take screenshot", "take a screenshot", "screenshot lo") -> return Command.Screenshot
            has("scroll down", "niche", "neeche", "niche jao") -> return Command.Scroll(true)
            has("scroll up", "upar", "upar jao") -> return Command.Scroll(false)
            has("volume up", "increase volume", "awaaz badhao") -> return Command.Volume(true)
            has("volume down", "decrease volume", "awaaz kam karo") -> return Command.Volume(false)
            has("torch on", "flashlight on", "turn on torch", "turn on flashlight", "torch jalao") -> return Command.Torch(true)
            has("torch off", "flashlight off", "turn off torch", "turn off flashlight", "torch band karo") -> return Command.Torch(false)
            has("wifi", "wi-fi", "open wifi", "wifi settings") -> return Command.Wifi
            has("bluetooth", "open bluetooth", "bluetooth settings") -> return Command.Bluetooth
        }
        Regex("^(?:set )?(?:an )?alarm (?:for |at )?(\\d{1,2})(?:[: ](\\d{2}))?\\s*(a\\.?m\\.?|p\\.?m\\.?)?$").find(s)?.let { m ->
            var hour = m.groupValues[1].toInt()
            val minute = m.groupValues[2].ifEmpty { "0" }.toInt()
            val half = m.groupValues[3].replace(".", "")
            if (half.isNotEmpty() && hour !in 1..12) return Command.Unknown
            if (half == "pm" && hour < 12) hour += 12
            if (half == "am" && hour == 12) hour = 0
            return if (hour in 0..23 && minute in 0..59) Command.Alarm(hour, minute) else Command.Unknown
        }
        Regex("^(?:call|dial) ([+\\d][\\d\\s-]{2,})$").find(s)?.let { m ->
            return Command.Dial(m.groupValues[1].filter { it.isDigit() || it == '+' })
        }
        Regex("^(?:search for|search|google) (.+)$").find(s)?.let { return Command.Search(it.groupValues[1]) }
        Regex("^(?:tap|click|press)(?: on)? (.+)$").find(s)?.let { return Command.Tap(it.groupValues[1]) }
        Regex("^type (.+)$").find(spoken.trim().let { it.lowercase() })?.let {
            return Command.Type(spoken.trim().substring(5))
        }
        Regex("^(?:open|launch|start) (.+)$").find(s)?.let { return Command.Open(it.groupValues[1]) }
        Regex("^(.+?) (?:kholo|khol do|open karo)$").find(s)?.let { return Command.Open(it.groupValues[1]) }
        return Command.Unknown
    }
}
