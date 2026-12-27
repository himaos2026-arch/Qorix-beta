const express = require('express');
const { HttpError, request, wrap } = require('../http');

/** Relays only to HTTPS hosts you list in MCP_ALLOWED_HOSTS. Empty list = relay switched off. */
module.exports = ({ mcpAllowedHosts }) => {
  const router = express.Router();
  router.post('/proxy', wrap(async (req, res) => {
    const { url, payload, headers } = req.body || {};
    let target;
    try { target = new URL(url); } catch { throw new HttpError(400, 'Invalid MCP URL'); }
    if (target.protocol !== 'https:' || target.port || target.username || !mcpAllowedHosts.includes(target.hostname)) {
      throw new HttpError(403, 'This MCP server is not on the allowed list');
    }
    const forward = { 'Content-Type': 'application/json', Accept: 'application/json, text/event-stream' };
    if (typeof headers?.Authorization === 'string') forward.Authorization = headers.Authorization;
    let r, body;
    try {
      r = await request(target, { method: 'POST', redirect: 'error', headers: forward, body: JSON.stringify(payload || {}) }, 20_000);
      body = (await r.text()).slice(0, 4_000);
    } catch { throw new HttpError(502, 'Could not reach the MCP server'); }
    res.json({ status: r.status, ok: r.ok, body });
  }));
  return router;
};
