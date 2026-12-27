<div align="center">

# QORIX

### AI-powered learning, research and productivity

**An open-source project by TESLOK EDUTECH AI · Athokpam Labs**

[![License: Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20Web-brightgreen)](#platforms)

*Learn Smarter. Think Deeper. Build the Future.*

</div>

---

## About

QORIX is a multi-platform software project combining an Android application with a Node.js backend. The repository includes the app source, backend API, configuration examples, and project documentation.

The project is intended to provide a unified place for AI-assisted conversations, research and productivity workflows. Capabilities depend on the configured services, credentials, and integrations.

## QORIX features

- **Nine AI specialists** with automatic routing, plus multi-agent board meetings.
- **Learning and research tools**, including exam assistance, study support, and saved research projects.
- **Voice assistant access** through Android's default digital assistant, with voice input and one-tap actions.
- **Workspace actions** for launching email, messaging, calendar, and phone apps with prepared content.
- **Optional MCP integrations** for services such as Slack, Gmail, GitHub, Notion, and PostgreSQL, using your configured server endpoints.

Some AI, account, and integration features require your own Firebase setup, provider credentials, Android permissions, or MCP server configuration.

## Repository contents

- `app/` — native Android application source (Kotlin and Jetpack Compose).
- `backend/` — Node.js/Express API, authentication middleware, and server-side integrations.
- `README_FULLSTACK_QUICKSTART.md` — additional project setup notes.
- `.env.example` — example environment-variable names; add your own values locally.

## Platforms and technology

| Area | Technology |
|---|---|
| Android | Kotlin, Jetpack Compose, Gradle |
| Backend | Node.js 20+, Express |
| Authentication / data integrations | Firebase (configure your own project) |
| Build | Android Gradle Plugin, Gradle |

## Getting started

### Install the Android app

To install the latest published APK on an Android phone running Android 10 or newer, download [QORIX-v1.1.2.apk](https://github.com/himaos2026-arch/Qorix-beta/releases/download/v1.1.2/QORIX-v1.1.2.apk) from the [QORIX v1.1.2 release](https://github.com/himaos2026-arch/Qorix-beta/releases/tag/v1.1.2). No Android SDK or Android Studio is needed on the phone.

1. Open the downloaded APK on your phone.
2. If Android asks, allow your browser or Files app to install unknown apps.
3. Return to the APK and tap **Install**.

This is a debug build. The **Get Started** button uses Firebase anonymous sign-in; the Firebase project configured for the APK must have **Authentication → Sign-in method → Anonymous** enabled. Connected services may also require your own configuration.

**QORIX 2 launches January 12, 2027.**

### Requirements

- Android Studio and a compatible Android SDK for the Android app.
- JDK version required by the Gradle wrapper / Android Gradle Plugin.
- Node.js 20 or newer for the backend.
- Your own Firebase project and any provider credentials required by the features you enable.

### 1. Get the source

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd <YOUR_REPOSITORY_FOLDER>
```

### 2. Configure the backend

```bash
cd backend
npm install
cp .env.example .env
```

Edit `backend/.env` and provide the values required by the backend. Do not commit `.env` or put private provider credentials in client-side code.

Start the backend:

```bash
npm start
```

For development with automatic restart:

```bash
npm run dev
```

Run the backend tests:

```bash
npm test
```

### 3. Configure and run Android

1. Open the repository root in Android Studio.
2. Configure your own Firebase project, enable **Authentication → Sign-in method → Anonymous**, and place its Android configuration file at `app/google-services.json`.
3. Create/configure the root `.env` using `.env.example` as a reference. Add only your own local development credentials.
4. Sync Gradle.
5. Run the app on an emulator or a physical Android device.

Do not use another developer's signing keystore or credentials. Configure your own release signing credentials outside source control.

## Configuration and security

- Never commit `.env`, access tokens, passwords, private keys, or release-signing files.
- Use your own Firebase project and review Firebase Authentication settings and Firestore/Storage security rules.
- Restrict Firebase API keys to the appropriate applications and APIs.
- Keep provider secrets on the backend; do not embed private server credentials in the Android app.
- Review all configuration files before making a repository public.
- If a credential was ever committed, revoke or rotate it. Adding it to `.gitignore` does not remove it from Git history.

## Open-source license

QORIX project files authored and controlled by the project copyright holder are released under the **Apache License, Version 2.0**. See [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).

Third-party libraries, assets, APIs, trademarks, and other materials remain subject to their own licenses and terms. The Apache license for this repository does not relicense third-party materials.

## Contributing

Contributions are welcome. Before submitting a pull request:

1. Describe the change and its purpose.
2. Keep credentials and personal data out of commits.
3. Test the affected Android or backend components.
4. Include relevant documentation updates.

By submitting a contribution, you agree that it may be distributed under the repository's Apache-2.0 license, to the extent you have the right to do so.

## Project

**QORIX**  
Developed under **TESLOK EDUTECH AI · Athokpam Labs**.

---

**Disclaimer:** This project is provided for development and educational use. Integrations may require separate accounts, API keys, permissions, and third-party service terms.
