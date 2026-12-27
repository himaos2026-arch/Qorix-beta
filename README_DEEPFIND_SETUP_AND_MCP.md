# DEEPFIND Android — Professional Setup, Real Login, Power-Button Assistant & MCP Guide

DEEPFIND is a 9-specialist personal AI workspace built with **Jetpack Compose**, **Firebase Authentication**, **Cloud Firestore**, **Firebase AI Logic**, **Android Default Digital Assistant (`VoiceInteractionService`)**, and **Model Context Protocol (MCP) JSON-RPC 2.0**.

---

## 1. Real Login Setup (Google Sign-In + Email & Password)

DEEPFIND supports two real Firebase Authentication methods out of the box:

1. **Continue with Google (Android Credential Manager)**
   - In **Firebase Console → Project Settings → Your Android App (`com.aistudio.deepfind.kqvxzm`)**, add your **SHA-1** and **SHA-256** signing fingerprints (`./gradlew signingReport`).
   - Download the updated `google-services.json` and place it in `app/google-services.json`.
   - Enable **Google** under **Firebase Console → Authentication → Sign-in method**.
2. **Email & Password Sign-In / Sign-Up + Password Reset**
   - Enable **Email/Password** under **Firebase Console → Authentication → Sign-in method**.
   - Users can sign in, create a new account with a display name, or request a password reset email directly from `AuthScreen`.
3. **Firestore Security Rules**
   - Deploy `firestore.rules` so every user's conversations (`companionMessages`), memories, tasks, meetings, research projects, and exam reports remain strictly isolated under `users/{uid}`.

---

## 2. Enabling the Power-Button System Assistant

DEEPFIND registers a real `DeepfindVoiceInteractionService` and translucent `DeepfindAssistantActivity` (`ACTION_ASSIST` / `ACTION_VOICE_ASSIST`):

1. Install the APK on your Android device.
2. Open **DEEPFIND → Settings → Power-Button System Assistant** and tap **Enable Power-Button Assistant** (or open Android **Settings → Apps → Default apps → Digital assistant app → DEEPFIND**).
3. Long-press the **Power Button** (or swipe up from a bottom corner) from any screen to launch the translucent **"How can I assist you?"** sheet with voice input, live AI streaming, and one-tap app actions.

---

## 3. Connecting & Using MCP (Model Context Protocol) Servers

DEEPFIND includes a real **JSON-RPC 2.0 Streamable HTTP / SSE MCP Client** (`core/McpClientManager.kt`) with built-in blueprints for:

- **Slack MCP** — Channel updates, thread reading, workspace search
- **Gmail & Workspace MCP** — Email search/drafts, Google Calendar & Drive
- **GitHub MCP** — Repos, issues, PR reviews, CI checks
- **Notion MCP** — Workspace pages & task databases
- **PostgreSQL / DB MCP** — Schema inspection & analytical SQL
- **Custom HTTPS MCP** — Any self-hosted or cloud Streamable HTTP MCP endpoint

### How to Connect an MCP Server
1. Open **DEEPFIND → Settings → MCP Server Hub**.
2. Expand any server (e.g., **Slack MCP**, **GitHub MCP**, or **Custom HTTPS MCP**).
3. Paste your live **HTTPS Endpoint URL** (e.g., `https://your-mcp-gateway.example.com/mcp`) and optional **Bearer Token / API Key**.
4. Tap **Test & Sync Tools**. DEEPFIND performs a real MCP `initialize` (`protocolVersion: 2024-11-05`) and `tools/list` handshake, then displays the discovered tools.
5. Toggle the server **ON**. All 9 DEEPFIND agents automatically receive your active MCP server and tool context.

---

## 4. Workspace App Actions (Zero-Config Android Intents)

Even without an MCP server connected, DEEPFIND's `WorkspaceActionRouter` automatically detects intent in both Companion Chat and the Power-Button overlay and gives you a one-tap launch card for:

- **Email / Gmail** (`mailto:` pre-filled with recipient, subject, and AI-drafted body)
- **Slack** (direct `com.Slack` share intent or Android chooser)
- **WhatsApp** (`https://wa.me/` deep link)
- **SMS** (`smsto:`), **Calendar** (`CalendarContract.Events`), and **Phone Dialer** (`tel:`).

---

## 5. Using the 9-Specialist Team

- **Auto Mode**: Chat normally; DEEPFIND routes to the right specialist automatically.
- **Full-Stack Coding (#4 Coding Agent)**: Ask for React/Next.js/Kotlin/Flutter, FastAPI/Node/Go, PostgreSQL/Firestore, or Docker — outputs copyable file cards tagged by layer (`FRONTEND`, `BACKEND`, `DATABASE`, `DEVOPS`).
- **Board Meeting Calling**: Tap **Board Meeting** or say *"Call a board meeting on..."* to convene multiple agents and record structured decisions and action items.
