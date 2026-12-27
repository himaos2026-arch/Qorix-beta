const { HttpError, request } = require('../http');

const GROQ_MODELS = ['llama-3.3-70b-versatile', 'meta-llama/llama-4-scout-17b-16e-instruct', 'qwen/qwen3-32b', 'openai/gpt-oss-20b'];
const json = { 'Content-Type': 'application/json' };

/** Keys travel in headers, never in URLs (URLs end up in logs). */
const geminiUrls = (key, model, method) => {
  const urls = [
    `https://generativelanguage.googleapis.com/v1beta/models/${model}:${method}`,
    `https://aiplatform.googleapis.com/v1/publishers/google/models/${model}:${method}`,
  ];
  return key.startsWith('AQ.') ? urls.reverse() : urls;
};

async function gemini(key, { system, messages, image, thinker }) {
  if (!key) throw new Error('Gemini is not configured');
  const contents = messages.map((m, i) => {
    const parts = [{ text: m.content }];
    if (image && i === messages.length - 1) parts.push({ inlineData: { mimeType: image.mimeType, data: image.base64 } });
    return { role: m.role === 'assistant' ? 'model' : 'user', parts };
  });
  const body = JSON.stringify({ systemInstruction: { parts: [{ text: system }] }, contents,
    generationConfig: { temperature: thinker ? 0.5 : 0.7, maxOutputTokens: thinker ? 4096 : 3072 } });
  let status = 0;
  for (const url of geminiUrls(key, 'gemini-2.5-flash', 'generateContent')) {
    const r = await request(url, { method: 'POST', headers: { ...json, 'x-goog-api-key': key }, body });
    status = r.status;
    if (!r.ok) continue;
    const d = await r.json();
    const out = d?.candidates?.[0]?.content?.parts?.map((p) => p.text || '').join('').trim();
    if (out) return { text: out, engine: image ? 'QORIX Vision' : thinker ? 'QORIX Thinker' : 'QORIX Pro' };
  }
  throw new Error(`Gemini HTTP ${status}`);
}

async function groq(key, { system, messages, thinker }) {
  if (!key) throw new Error('Groq is not configured');
  let status = 0;
  for (const model of GROQ_MODELS) {
    const r = await request('https://api.groq.com/openai/v1/chat/completions', {
      method: 'POST', headers: { ...json, Authorization: `Bearer ${key}` },
      body: JSON.stringify({ model, temperature: thinker ? 0.5 : 0.7, max_tokens: thinker ? 4096 : 3072,
        messages: [{ role: 'system', content: system }, ...messages] }),
    });
    status = r.status;
    if (!r.ok) continue;
    const out = (await r.json())?.choices?.[0]?.message?.content?.trim();
    if (out) return { text: out, engine: thinker ? 'QORIX Thinker' : 'QORIX Fast' };
  }
  throw new Error(`Groq HTTP ${status}`);
}

async function tavily(key, query, deep) {
  if (!key) throw new HttpError(503, 'Search is not configured');
  const r = await request('https://api.tavily.com/search', { method: 'POST', headers: { ...json, Authorization: `Bearer ${key}` },
    body: JSON.stringify({ query, search_depth: deep ? 'advanced' : 'basic', include_answer: true, max_results: 4 }) });
  if (!r.ok) throw new HttpError(502, 'Search failed');
  return r.json();
}

async function image(keys, prompt) {
  const attempts = [];
  if (keys.gemini) for (const model of ['imagen-4.0-generate-001', 'imagen-3.0-generate-002']) attempts.push(async () => {
    const r = await request(geminiUrls(keys.gemini, model, 'predict')[0], { method: 'POST', headers: { ...json, 'x-goog-api-key': keys.gemini },
      body: JSON.stringify({ instances: [{ prompt }], parameters: { sampleCount: 1, aspectRatio: '1:1' } }) }, 60_000);
    const b64 = r.ok && (await r.json())?.predictions?.[0]?.bytesBase64Encoded;
    return b64 && { url: `data:image/png;base64,${b64}`, engine: 'Imagen' };
  });
  if (keys.together) attempts.push(async () => {
    const r = await request('https://api.together.xyz/v1/images/generations', { method: 'POST', headers: { ...json, Authorization: `Bearer ${keys.together}` },
      body: JSON.stringify({ model: 'black-forest-labs/FLUX.1-schnell-Free', prompt, width: 1024, height: 1024, n: 1, response_format: 'b64_json' }) }, 60_000);
    const b64 = r.ok && (await r.json())?.data?.[0]?.b64_json;
    return b64 && { url: `data:image/png;base64,${b64}`, engine: 'Together FLUX' };
  });
  if (keys.hf) attempts.push(async () => {
    const r = await request('https://api-inference.huggingface.co/models/black-forest-labs/FLUX.1-schnell', { method: 'POST',
      headers: { ...json, Authorization: `Bearer ${keys.hf}` }, body: JSON.stringify({ inputs: prompt }) }, 60_000);
    return r.ok && { url: `data:image/jpeg;base64,${Buffer.from(await r.arrayBuffer()).toString('base64')}`, engine: 'FLUX Schnell' };
  });
  for (const attempt of attempts) {
    try { const out = await attempt(); if (out) return out; } catch { /* try the next provider */ }
  }
  return { url: `https://image.pollinations.ai/prompt/${encodeURIComponent(prompt)}?width=1024&height=1024&nologo=true`, engine: 'FLUX (Pollinations)' };
}
module.exports = { gemini, groq, tavily, image };
