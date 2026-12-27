const { HttpError, wrap } = require('./http');

/** Verifying ID tokens needs only the project id, not a service-account key. */
function firebaseVerifier(projectId) {
  const { initializeApp } = require('firebase-admin/app');
  const { getAuth } = require('firebase-admin/auth');
  const auth = getAuth(initializeApp({ projectId }));
  return (token) => auth.verifyIdToken(token);
}

const requireUser = (verifyToken) => wrap(async (req, _res, next) => {
  const match = /^Bearer (\S+)$/.exec(req.get('authorization') || '');
  if (!match) throw new HttpError(401, 'Sign in required');
  try {
    req.uid = (await verifyToken(match[1])).uid;
  } catch {
    throw new HttpError(401, 'Invalid or expired sign-in');
  }
  if (!req.uid) throw new HttpError(401, 'Invalid sign-in');
  next();
});
module.exports = { firebaseVerifier, requireUser };
