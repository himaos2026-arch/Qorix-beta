const path = require('path');

const list = (v) => String(v || '').split(',').map((s) => s.trim()).filter(Boolean);
const int = (v, fallback) => (Number.parseInt(v, 10) > 0 ? Number.parseInt(v, 10) : fallback);

function loadConfig(env = process.env) {
  if (!env.FIREBASE_PROJECT_ID) throw new Error('FIREBASE_PROJECT_ID is required (see .env.example)');
  const key = (name) => String(env[name] || '').trim();
  return {
    port: int(env.PORT, 3001),
    firebaseProjectId: env.FIREBASE_PROJECT_ID.trim(),
    allowedOrigins: list(env.ALLOWED_ORIGINS),
    mcpAllowedHosts: list(env.MCP_ALLOWED_HOSTS).map((h) => h.toLowerCase()),
    trustProxy: int(env.TRUST_PROXY, 0),
    dataDir: env.DATA_DIR || path.join(__dirname, '..', 'data'),
    perMinute: int(env.RATE_PER_MINUTE, 30),
    perDay: int(env.RATE_PER_DAY, 300),
    keys: {
      gemini: key('GEMINI_API_KEY'), groq: key('GROQ_API_KEY'), tavily: key('TAVILY_API_KEY'),
      together: key('TOGETHER_API_KEY'), hf: key('HF_TOKEN'),
    },
  };
}
module.exports = { loadConfig };
