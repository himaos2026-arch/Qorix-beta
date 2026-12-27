package com.example.core

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException

object GuestSignInErrorFormatter {

    fun format(error: Exception): String {
        val authErrorCode = (error as? FirebaseAuthException)?.errorCode
        return when {
            error is FirebaseNetworkException || authErrorCode == "ERROR_NETWORK_REQUEST_FAILED" ->
                "Firebase couldn't reach its servers. Check your internet connection and try again."

            authErrorCode == "ERROR_OPERATION_NOT_ALLOWED" ->
                "Guest sign-in is disabled. Enable Anonymous sign-in in Firebase Console."

            authErrorCode == "ERROR_APP_NOT_AUTHORIZED" ->
                "This app isn't authorized for Firebase Authentication. Check its package name and signing certificate in Firebase Console."

            authErrorCode == "ERROR_INVALID_API_KEY" || authErrorCode == "API_KEY_ANDROID_APP_BLOCKED" ->
                "Firebase rejected this app's API key. Check the Firebase configuration included with the APK."

            authErrorCode == "ERROR_TOO_MANY_REQUESTS" ->
                "Firebase temporarily blocked sign-in attempts. Wait a few minutes, then try again."

            authErrorCode != null ->
                "Firebase sign-in failed ($authErrorCode). Check Firebase Authentication and this app's Firebase configuration."

            else ->
                "Sign-in failed. Check Firebase Authentication settings and try again."
        }
    }
}
