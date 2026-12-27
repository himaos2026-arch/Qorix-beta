class HttpError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}
/** fetch with a hard timeout so a slow provider cannot hold a request open. */
const request = (url, options = {}, ms = 45_000) => fetch(url, { ...options, signal: AbortSignal.timeout(ms) });
const wrap = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);
const text = (v, name, max, required = true) => {
  if (v === undefined || v === null || v === '') {
    if (required) throw new HttpError(400, `${name} is required`);
    return '';
  }
  if (typeof v !== 'string' || v.length > max) throw new HttpError(400, `${name} must be text up to ${max} characters`);
  return v;
};
module.exports = { HttpError, request, wrap, text };
