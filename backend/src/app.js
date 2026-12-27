const crypto = require('crypto');
const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const { rateLimit } = require('express-rate-limit');
const { requireUser } = require('./auth');

function createApp({ config, verifyToken }) {
  const app = express();
  app.disable('x-powered-by');
  if (config.trustProxy) app.set('trust proxy', config.trustProxy);
  app.use(helmet());
  app.use(cors({ origin: config.allowedOrigins.length ? config.allowedOrigins : false }));

  app.use((req, res, next) => {
    req.id = crypto.randomUUID();
    res.set('X-Request-Id', req.id);
    next();
  });

  app.get('/api/health', (_req, res) => res.json({ ok: true }));

  const limit = (options) => rateLimit({ standardHeaders: true, legacyHeaders: false,
    message: { error: 'Too many requests. Please try again later.' }, ...options });
  const byUser = (req) => req.uid;

  // Order matters: limit by address, check sign-in, limit by user, and only then read the body.
  app.use('/api', limit({ windowMs: 60_000, limit: config.perMinute * 4 }));
  // Guest accounts are free to create, so also cap AI use per address per day.
  app.use(['/api/chat', '/api/search', '/api/image', '/api/mcp'],
    limit({ windowMs: 86_400_000, limit: config.perDay * 3 }));
  app.use('/api', requireUser(verifyToken));
  app.use('/api', limit({ windowMs: 60_000, limit: config.perMinute, keyGenerator: byUser }));
  app.use(['/api/chat', '/api/search', '/api/image', '/api/mcp'],
    limit({ windowMs: 86_400_000, limit: config.perDay, keyGenerator: byUser }));
  app.use('/api/chat', express.json({ limit: '8mb' }));
  app.use(express.json({ limit: '256kb' }));

  app.use('/api/sessions', require('./routes/sessions')(config));
  app.use('/api', require('./routes/ai')(config));
  app.use('/api/mcp', require('./routes/mcp')(config));

  app.use((_req, res) => res.status(404).json({ error: 'Not found' }));
  app.use((err, req, res, _next) => {
    const status = err.status || 500;
    // Never log request bodies or tokens; never send internal details to the client.
    if (status >= 500) console.error(`[${req.id}] ${req.method} ${req.path}: ${err.message}`);
    const safe = status === 500 ? 'Something went wrong' : err.type ? 'Invalid request body' : err.message;
    res.status(status).json({ error: safe, requestId: req.id });
  });
  return app;
}
module.exports = { createApp };
