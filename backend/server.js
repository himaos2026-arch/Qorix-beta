require('dotenv').config({ path: require('path').join(__dirname, '.env') });
const { createApp } = require('./src/app');
const { loadConfig } = require('./src/config');
const { firebaseVerifier } = require('./src/auth');

const config = loadConfig();
const app = createApp({ config, verifyToken: firebaseVerifier(config.firebaseProjectId) });
const server = app.listen(config.port, () => console.log(`QORIX backend listening on port ${config.port}`));

for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => server.close(() => process.exit(0)));
