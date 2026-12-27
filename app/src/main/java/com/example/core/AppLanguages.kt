package com.example.core

/** Languages a user can pick for AI replies and voice. Screen text stays in English. */
object AppLanguages {
    val all = listOf(
        "English" to "English", "Hindi" to "हिन्दी", "Manipuri" to "ꯃꯩꯇꯩꯂꯣꯟ", "Bengali" to "বাংলা",
        "Tamil" to "தமிழ்", "Telugu" to "తెలుగు", "Marathi" to "मराठी"
    )
    private val tags = mapOf(
        "English" to "en-IN", "Hindi" to "hi-IN", "Manipuri" to "mni-IN", "Bengali" to "bn-IN",
        "Tamil" to "ta-IN", "Telugu" to "te-IN", "Marathi" to "mr-IN"
    )

    /** Set from the saved preference when the app opens. */
    @Volatile
    var current: String = "English"

    val tag: String get() = tags[current] ?: "en-IN"
}
