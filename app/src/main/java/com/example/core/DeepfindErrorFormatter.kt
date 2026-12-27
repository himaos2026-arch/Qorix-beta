package com.example.core

import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class FormattedDeepfindError(
    val title: String,
    val detail: String,
    val guidance: String,
    val code: String
) {
    fun asInlineNotice(): String = "$title — $detail"
}

/**
 * Translates raw technical exceptions into calm, actionable, user-facing notices.
 * Never exposes stack traces, raw SDK codes, or cryptic HTTP payloads.
 */
object DeepfindErrorFormatter {

    fun format(throwable: Throwable?, contextLabel: String = "request"): FormattedDeepfindError {
        val raw = throwable?.message.orEmpty().lowercase()

        return when {
            throwable is UnknownHostException ||
                throwable is ConnectException ||
                "unable to resolve host" in raw ||
                "network" in raw ||
                "offline" in raw ||
                "no address associated" in raw -> FormattedDeepfindError(
                title = "Connection Interrupted",
                detail = "QORIX couldn't reach its workspace servers to complete your $contextLabel.",
                guidance = "Check your internet connection and try again.",
                code = "DF-NET"
            )

            throwable is TimeoutCancellationException ||
                throwable is RequestTimeoutException ||
                throwable is SocketTimeoutException ||
                "deadline" in raw ||
                "timed out" in raw ||
                "timeout" in raw -> FormattedDeepfindError(
                title = "Request Timed Out",
                detail = "This $contextLabel took longer than expected to finish.",
                guidance = "Retry in a moment, or enable Fast Model in Settings for quicker runs.",
                code = "DF-TMO"
            )

            throwable is QuotaExceededException ||
                "429" in raw ||
                "503" in raw ||
                "quota" in raw ||
                "rate limit" in raw ||
                "overloaded" in raw ||
                "resource_exhausted" in raw ||
                "resource exhausted" in raw -> FormattedDeepfindError(
                title = "Workspace Temporarily Busy",
                detail = "AI capacity is momentarily saturated while handling your $contextLabel.",
                guidance = "Wait a few seconds and retry — your input is preserved.",
                code = "DF-CAP"
            )

            throwable is FirebaseFirestoreException &&
                throwable.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                "permission_denied" in raw ||
                "permission denied" in raw ||
                "app check" in raw -> FormattedDeepfindError(
                title = "Access Verification Required",
                detail = "This $contextLabel isn't authorized for the current session.",
                guidance = "Confirm you're signed in with your owner Google account and try again.",
                code = "DF-PERM"
            )

            "unauthenticated" in raw ||
                "credential" in raw ||
                "sign in" in raw ||
                "sign-in" in raw ||
                "id token" in raw -> FormattedDeepfindError(
                title = "Sign-In Could Not Complete",
                detail = "We couldn't verify your Google account session right now.",
                guidance = "Tap Sign in with Google again to restore your private workspace.",
                code = "DF-AUTH"
            )

            throwable is IOException -> FormattedDeepfindError(
                title = "Sync Interrupted",
                detail = "A temporary connection drop interrupted your $contextLabel.",
                guidance = "Your saved workspace data is safe. Please try again.",
                code = "DF-SYNC"
            )

            else -> FormattedDeepfindError(
                title = "Unable to Complete Action",
                detail = "QORIX ran into an unexpected hiccup during your $contextLabel.",
                guidance = "Your data is unaffected. Please retry in a moment.",
                code = "DF-SYS"
            )
        }
    }

    fun validation(title: String, detail: String, guidance: String): FormattedDeepfindError =
        FormattedDeepfindError(title = title, detail = detail, guidance = guidance, code = "DF-INPUT")

    fun halted(): FormattedDeepfindError = FormattedDeepfindError(
        title = "AI Execution Paused",
        detail = "Emergency AI Halt is currently turned on in Security Settings.",
        guidance = "Disable Emergency AI Halt in Settings whenever you're ready to resume.",
        code = "DF-HALT"
    )
}
