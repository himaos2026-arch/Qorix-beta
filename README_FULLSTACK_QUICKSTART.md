# QORIX Full-Stack Suite (Web + Node.js Backend + Android)
**Made by Athokpam Labs · Founder: BISHANTA ATHOKPAM (14 yrs old)**

## 1. Run the Full-Stack Web App + Backend API (30 seconds)
Requires Node.js 18+:
```bash
cd backend
npm install
npm start
```
Open **http://localhost:3001** in your browser.
- **Server-side API Proxy:** `/api/chat`, `/api/search`, `/api/mcp/proxy` keep keys off the client and eliminate browser CORS errors on MCP servers.
- **Persistent Chat History DB:** Automatically saves conversations in `backend/data/sessions.json`.
- **Features:** 9-Agent Auto-Routing, Photo Vision Upload, Voice (`en-IN`), Deep Thinker Mode, Live Web Search, Gmail Compose / WhatsApp / Calendar launchers, and Auto Live Code Preview with Fullscreen.

## 2. Run the Native Android App
1. Open the root folder in **Android Studio**.
2. Add your `google-services.json` inside `app/` to activate Firebase Auth & Cloud Firestore.
3. `.env` is pre-configured for Gradle Secrets (`BuildConfig.GEMINI_API_KEY`, `GROQ_API_KEY`, `TAVILY_API_KEY`).
4. Build & run on an Android device (supports Hardware Power-Button Default Assistant, native Intents, and Jetpack Compose `ThinkingTraceCard`).

> **Security Note:** Rotate your API keys and keep `.env` out of public Git repos before Play Store / production deployment.
