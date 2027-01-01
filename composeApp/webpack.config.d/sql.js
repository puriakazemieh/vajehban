// sql.js includes Node-only branches which are unused in a browser worker.
config.resolve = config.resolve || {};
config.resolve.fallback = { ...config.resolve.fallback, fs: false, path: false, crypto: false };
