package com.example.core

object GuestSignInErrorFormatter {
    fun format(errorCode: String?, message: String?): String {
        val code = errorCode.orEmpty().uppercase()
        val detail = message.orEmpty().lowercase()

        return when {
            code in setOf("ERROR_OPERATION_NOT_ALLOWED", "OPERATION_NOT_ALLOWED") ->
                "Guest sign-in is disabled in Firebase. Enable Authentication > Sign-in method > Anonymous, then try again."

            code in setOf("ERROR_NETWORK_REQUEST_FAILED", "NETWORK_REQUEST_FAILED") ||
                "network error" in detail ||
                "network request" in detail ->
                "Couldn't reach Firebase Authentication. Check your internet connection and try again."

            code in setOf("ERROR_APP_NOT_AUTHORIZED", "ERROR_INVALID_API_KEY") ->
                "This app isn't authorized for its Firebase project. Verify the Firebase app configuration and App Check settings."

            else ->
                "Firebase guest sign-in failed. Check Firebase Authentication setup and try again."
        }
    }
}
