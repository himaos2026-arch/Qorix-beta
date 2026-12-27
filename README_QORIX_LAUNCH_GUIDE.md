# QORIX by TESLOK EDUTECH AI — Production Launch Guide

**Made by Athokpam Labs · Founder: BISHANTA ATHOKPAM (14 yrs old)**

## 1. Prerequisites
- Android Studio Ladybug (or newer) with JDK 17 & Android SDK 36
- A Firebase project with **Authentication**, **Cloud Firestore**, and **Firebase AI Logic** enabled

## 2. Install the published APK
On an Android phone running Android 10 or newer, download [QORIX-v1.0.1.apk](https://github.com/himaos2026-arch/Qorix-beta/releases/download/v1.0.1/QORIX-v1.0.1.apk) from the [v1.0.1 release](https://github.com/himaos2026-arch/Qorix-beta/releases/tag/v1.0.1). Open the downloaded file, allow your browser or Files app to install unknown apps if prompted, then tap **Install**. Installing the APK does not require Android Studio or the Android SDK.

**QORIX 2 launches January 12, 2027.**

## QORIX features
- Nine AI specialists with automatic routing and multi-agent board meetings.
- Study, exam assistance, research projects, and saved conversation memories.
- Android voice-assistant access and one-tap email, messaging, calendar, and phone actions.
- Optional MCP connections for services such as Slack, Gmail, GitHub, Notion, and PostgreSQL.

AI services and integrations may require Firebase/provider configuration, Android permissions, and your own MCP endpoints.

## 3. Configure Firebase (Real Auth + Firestore)
1. Download `google-services.json` from Firebase Console for package `com.aistudio.deepfind.kqvxzm` and place it in `app/google-services.json`.
2. In Firebase Console → **Authentication → Sign-in method**, enable:
   - **Google** (add your debug & release SHA-1 fingerprints from `./gradlew signingReport`)
   - **Email/Password**
3. Set your Web Client ID in `local.properties` or `AuthHelper.kt` for Android Credential Manager Google Sign-In.
4. Deploy per-UID Firestore security rules:
   ```bash
   firebase deploy --only firestore:rules
   ```

## 4. Enable Power-Button Digital Assistant (On Device)
After installing the app on Android:
- Open **Settings → Apps → Default apps → Digital assistant app → QORIX**
- Long-press the hardware power button from any screen to open the floating **QORIX** assistant overlay.

## 5. Connect Live MCP Servers (JSON-RPC 2.0)
Open **Settings → MCP Server Hub** inside QORIX, paste your HTTPS MCP endpoint + Bearer token (Slack, Gmail, GitHub, Notion, PostgreSQL, or Custom MCP), and tap **Test & Sync** (`initialize` → `tools/list`).

## 6. Build Signed Release APK / Play Store AAB
```bash
./gradlew assembleRelease   # Signed APK
./gradlew bundleRelease     # Play Store App Bundle (.aab)
```
