package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.provider.Settings

enum class WorkspaceActionType(val label: String, val ctaLabel: String) {
    EMAIL("Email Draft", "Open in Email App"),
    SLACK("Slack Message", "Send in Slack"),
    WHATSAPP("WhatsApp Draft", "Open in WhatsApp"),
    SMS("Text Message", "Open in Messages"),
    CALENDAR("Calendar Event", "Add to Calendar"),
    DIAL("Phone Call", "Open Dialer")
}

data class WorkspaceAction(
    val type: WorkspaceActionType,
    val title: String,
    val recipient: String = "",
    val subject: String = "",
    val body: String = ""
)

/**
 * Real Android intent & deep-link router for Email, Slack, WhatsApp, SMS, Calendar, Dialer,
 * and Android's Default Digital Assistant (Power Button) system settings.
 */
object WorkspaceActionRouter {

    fun detectAction(userPrompt: String, assistantDraft: String): WorkspaceAction? {
        val lower = userPrompt.lowercase()
        val emailMatch = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}").find(userPrompt)?.value.orEmpty()
        val phoneMatch = Regex("\\+?[0-9][0-9\\s-]{7,15}").find(userPrompt)?.value?.replace(" ", "").orEmpty()
        val cleanBody = assistantDraft.trim()

        return when {
            listOf("email", "e-mail", "gmail", "send mail", "draft mail", "mail to").any { it in lower } -> {
                val subject = userPrompt
                    .replace(Regex("(?i)(send|write|draft|compose)?\\s*(an?)?\\s*(e-?mail|gmail|mail)\\s*(to)?"), "")
                    .trim()
                    .take(72)
                    .ifBlank { "Quick update from QORIX" }
                WorkspaceAction(
                    type = WorkspaceActionType.EMAIL,
                    title = if (emailMatch.isNotBlank()) "Email to $emailMatch" else "Email Draft Ready",
                    recipient = emailMatch,
                    subject = subject,
                    body = cleanBody
                )
            }

            "slack" in lower -> WorkspaceAction(
                type = WorkspaceActionType.SLACK,
                title = "Slack Update Ready",
                body = cleanBody
            )

            "whatsapp" in lower -> WorkspaceAction(
                type = WorkspaceActionType.WHATSAPP,
                title = if (phoneMatch.isNotBlank()) "WhatsApp to $phoneMatch" else "WhatsApp Message Ready",
                recipient = phoneMatch,
                body = cleanBody
            )

            listOf("send sms", "text message", "send a text").any { it in lower } -> WorkspaceAction(
                type = WorkspaceActionType.SMS,
                title = if (phoneMatch.isNotBlank()) "SMS to $phoneMatch" else "SMS Draft Ready",
                recipient = phoneMatch,
                body = cleanBody
            )

            listOf("calendar", "schedule event", "add event", "book meeting on calendar", "remind me on").any { it in lower } -> {
                val eventTitle = userPrompt
                    .replace(Regex("(?i)(add|schedule|create|book)?\\s*(a|an)?\\s*(calendar|event|meeting)?\\s*(for|on|about)?"), "")
                    .trim()
                    .take(80)
                    .ifBlank { "QORIX Scheduled Event" }
                WorkspaceAction(
                    type = WorkspaceActionType.CALENDAR,
                    title = eventTitle,
                    subject = eventTitle,
                    body = cleanBody
                )
            }

            listOf("call ", "dial ").any { it in lower } && phoneMatch.isNotBlank() -> WorkspaceAction(
                type = WorkspaceActionType.DIAL,
                title = "Call $phoneMatch",
                recipient = phoneMatch
            )

            else -> null
        }
    }

    fun execute(context: Context, action: WorkspaceAction): Boolean {
        val intent: Intent = when (action.type) {
            WorkspaceActionType.EMAIL -> Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:${Uri.encode(action.recipient)}")
                putExtra(Intent.EXTRA_SUBJECT, action.subject)
                putExtra(Intent.EXTRA_TEXT, action.body)
            }

            WorkspaceActionType.SLACK -> {
                val directSlack = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    setPackage("com.Slack")
                    putExtra(Intent.EXTRA_TEXT, action.body)
                }
                if (directSlack.resolveActivity(context.packageManager) != null) {
                    directSlack
                } else {
                    Intent.createChooser(
                        Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, action.body)
                        },
                        "Share to Slack or Workspace App"
                    )
                }
            }

            WorkspaceActionType.WHATSAPP -> {
                val digits = action.recipient.filter { it.isDigit() }
                val uri = if (digits.isNotEmpty()) {
                    Uri.parse("https://wa.me/$digits?text=${Uri.encode(action.body)}")
                } else {
                    Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(action.body)}")
                }
                Intent(Intent.ACTION_VIEW, uri)
            }

            WorkspaceActionType.SMS -> Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:${Uri.encode(action.recipient)}")
                putExtra("sms_body", action.body)
            }

            WorkspaceActionType.CALENDAR -> Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, action.subject.ifBlank { action.title })
                putExtra(CalendarContract.Events.DESCRIPTION, action.body)
            }

            WorkspaceActionType.DIAL -> Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${Uri.encode(action.recipient)}")
            }
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openDefaultAssistantSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                true
            }.getOrDefault(false)
        }
    }
}
