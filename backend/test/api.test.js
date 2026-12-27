const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const os = require('os');
const path = require('path');
const { createApp } = require('../src/app');
const { loadConfig } = require('../src/config');

const realFetch = global.fetch;
let outbound = [];
global.fetch = async (url, options) => {
  if (String(url).startsWith('http://127.0.0.1')) return realFetch(url, options);
  outbound.push({ url: String(url), options });
  if (String(url).includes('groq')) return Response.json({ choices: [{ message: { content: 'hello' } }] });
  return new Response('{}', { status: 500 });
};

async function start(env = {}) {
  const config = loadConfig({ FIREBASE_PROJECT_ID: 'test', GEMINI_API_KEY: 'g-secret', GROQ_API_KEY: 'q-secret',
    DATA_DIR: fs.mkdtempSync(path.join(os.tmpdir(), 'qorix-')), ...env });
  const verifyToken = async (t) => { if (!t.startsWith('user-')) throw new Error('bad'); return { uid: t }; };
  const server = createApp({ config, verifyToken }).listen(0, '127.0.0.1');
  await new Promise((done) => server.once('listening', done));
  const call = (p, { user, body, method } = {}) => realFetch(`http://127.0.0.1:${server.address().port}${p}`, {
    method: method || (body ? 'POST' : 'GET'),
    headers: { 'Content-Type': 'application/json', ...(user && { Authorization: `Bearer ${user}` }) },
    body: typeof body === 'string' ? body : body && JSON.stringify(body) });
  return { call, close: () => server.close() };
}

test('health reveals nothing; everything else needs sign-in', async (t) => {
  const s = await start(); t.after(s.close);
  assert.deepStrictEqual(await (await s.call('/api/health')).json(), { ok: true });
  for (const p of ['/api/sessions', '/api/chat', '/api/search', '/api/image', '/api/mcp/proxy']) {
    assert.strictEqual((await s.call(p)).status, 401, p);
  }
  assert.strictEqual((await s.call('/api/sessions', { user: 'forged' })).status, 401);
});

test('each user sees only their own chats', async (t) => {
  const s = await start(); t.after(s.close);
  await Promise.all(['a', 'b', 'c'].map((id) => s.call('/api/sessions', { user: 'user-1', body: { session: { id } } })));
  assert.strictEqual((await (await s.call('/api/sessions', { user: 'user-1' })).json()).sessions.length, 3);
  await s.call('/api/sessions/a', { user: 'user-2', method: 'DELETE' });
  assert.strictEqual((await (await s.call('/api/sessions', { user: 'user-2' })).json()).sessions.length, 0);
  assert.strictEqual((await (await s.call('/api/sessions', { user: 'user-1' })).json()).sessions.length, 3);
});

test('chat falls back to the second provider and keeps keys out of URLs', async (t) => {
  outbound = [];
  const s = await start(); t.after(s.close);
  const r = await s.call('/api/chat', { user: 'user-1', body: { messages: [{ role: 'user', content: 'hi' }] } });
  assert.strictEqual(r.status, 200);
  assert.strictEqual((await r.json()).text, 'hello');
  assert.ok(outbound.every((o) => !o.url.includes('secret')));
});

test('bad input is rejected without internal details', async (t) => {
  const s = await start(); t.after(s.close);
  assert.strictEqual((await s.call('/api/chat', { user: 'user-1', body: { messages: [] } })).status, 400);
  const r = await s.call('/api/search', { user: 'user-1', body: '{broken' });
  assert.strictEqual(r.status, 400);
  assert.strictEqual((await r.json()).error, 'Invalid request body');
});

test('relay blocks unlisted and internal addresses', async (t) => {
  outbound = [];
  const s = await start({ MCP_ALLOWED_HOSTS: 'mcp.example.com' }); t.after(s.close);
  for (const url of ['http://mcp.example.com', 'https://127.0.0.1', 'https://169.254.169.254', 'https://other.example', 'https://mcp.example.com:8443']) {
    assert.strictEqual((await s.call('/api/mcp/proxy', { user: 'user-1', body: { url } })).status, 403, url);
  }
  assert.strictEqual(outbound.length, 0);
});

test('requests are rate limited per user', async (t) => {
  const s = await start({ RATE_PER_MINUTE: '3' }); t.after(s.close);
  const codes = [];
  for (let i = 0; i < 5; i++) codes.push((await s.call('/api/sessions', { user: 'user-1' })).status);
  assert.deepStrictEqual(codes, [200, 200, 200, 429, 429]);
});
