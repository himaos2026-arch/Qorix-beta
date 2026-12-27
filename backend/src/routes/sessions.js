const crypto = require('crypto');
const fs = require('fs/promises');
const path = require('path');
const express = require('express');
const { HttpError, wrap } = require('../http');

const MAX_SESSIONS = 50;
const validId = (id) => typeof id === 'string' && /^[A-Za-z0-9_-]{1,128}$/.test(id);

/** One file per user, so no user can ever see another user's chats. Suits a single server instance. */
module.exports = ({ dataDir }) => {
  const router = express.Router();
  const queues = new Map();
  const fileFor = (uid) => path.join(dataDir, `${crypto.createHash('sha256').update(uid).digest('hex')}.json`);

  const read = async (uid) => {
    try {
      return JSON.parse(await fs.readFile(fileFor(uid), 'utf8'));
    } catch (e) {
      if (e.code === 'ENOENT') return [];
      throw e;
    }
  };
  // Serialise writes per user and replace the file atomically.
  const update = (uid, change) => {
    const run = (queues.get(uid) || Promise.resolve()).catch(() => {}).then(async () => {
      const next = change(await read(uid)).slice(0, MAX_SESSIONS);
      await fs.mkdir(dataDir, { recursive: true });
      const tmp = `${fileFor(uid)}.${crypto.randomUUID()}.tmp`;
      await fs.writeFile(tmp, JSON.stringify(next), { mode: 0o600 });
      await fs.rename(tmp, fileFor(uid));
      return next;
    });
    queues.set(uid, run);
    return run.finally(() => { if (queues.get(uid) === run) queues.delete(uid); });
  };

  router.get('/', wrap(async (req, res) => res.json({ sessions: await read(req.uid) })));
  router.post('/', wrap(async (req, res) => {
    const session = req.body?.session;
    if (!session || !validId(session.id)) throw new HttpError(400, 'A session with a valid id is required');
    const all = await update(req.uid, (l) => [session, ...l.filter((s) => s.id !== session.id)]);
    res.json({ ok: true, count: all.length });
  }));
  router.delete('/:id', wrap(async (req, res) => {
    if (!validId(req.params.id)) throw new HttpError(400, 'Invalid id');
    await update(req.uid, (l) => l.filter((s) => s.id !== req.params.id));
    res.json({ ok: true });
  }));
  return router;
};
