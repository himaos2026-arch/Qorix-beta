# QORIX backend

Holds the AI keys. Every request except `/api/health` needs a Firebase sign-in token.

## Run
    npm ci
    cp .env.example .env    # fill in FIREBASE_PROJECT_ID and your keys
    npm test
    npm start

## Host it (Render, Railway, Cloud Run)
1. Deploy the `backend` folder (a Dockerfile is included).
2. Add the values from `.env` as environment variables on the host. Do not upload `.env`.
3. Set `TRUST_PROXY=1`.
4. Put the https address into `BACKEND_URL` in the app's root `.env`, then rebuild the app.

Chats are stored as files in `DATA_DIR`. Give it a persistent disk, or they are lost on redeploy.
Run one instance only; for more, move chats and rate limits to a database.

## API
Send `Authorization: Bearer <Firebase ID token>`.

| Method and path | Body |
|---|---|
| GET /api/health | none, no sign-in |
| POST /api/chat | `messages`, `systemPrompt`, `mode`, `provider`, `useWeb`, `imageObj` |
| POST /api/search | `query`, `deep` |
| POST /api/image | `prompt` |
| GET, POST /api/sessions; DELETE /api/sessions/:id | `session` |
| POST /api/mcp/proxy | `url`, `payload`, `headers` |

The old web preview has no real sign-in, so it cannot use this backend.
