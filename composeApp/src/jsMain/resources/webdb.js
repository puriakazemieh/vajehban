// SQLDelight web-worker protocol. Persist a committed database as one IndexedDB record.
import initSqlJs from "sql.js";

const file = "vajehban";
let db, store, version = 0, snapshot;
let inTransaction = false;
let lastInsertId = 0;

function openStore() {
    return new Promise((resolve, reject) => {
        const request = indexedDB.open(file, 1);
        request.onupgradeneeded = () => request.result.createObjectStore("database");
        request.onerror = () => reject(request.error);
        request.onsuccess = () => resolve(request.result);
    });
}

function load() {
    return new Promise((resolve, reject) => {
        const request = store.transaction("database").objectStore("database").get(file);
        request.onerror = () => reject(request.error);
        request.onsuccess = () => resolve(request.result);
    });
}

async function initialize() {
    const sql = await initSqlJs({
        locateFile: () => new URL("sql.js/dist/sql-wasm.wasm", import.meta.url).href
    });
    store = await openStore();
    const saved = await load();
    version = saved?.version ?? 0;
    snapshot = saved?.bytes;
    db = new sql.Database(snapshot);
    return sql;
}

async function persist() {
    // export() reopens SQLite. Preserve the last row ID for SQLDelight's follow-up query.
    const bytes = db.export();
    await new Promise((resolve, reject) => {
        const tx = store.transaction("database", "readwrite");
        const records = tx.objectStore("database");
        const current = records.get(file);
        current.onsuccess = () => {
            // Another open tab may have committed a newer copy. Never replace it with stale data.
            if ((current.result?.version ?? 0) !== version) {
                tx.abort();
                return;
            }
            records.put({ version: version + 1, bytes }, file);
        };
        tx.oncomplete = resolve;
        tx.onabort = () => reject(tx.error ?? new Error("Database changed in another tab"));
    });
    version++;
    snapshot = bytes;
}

async function execute({ action, sql, params }) {
    const engine = await ready;
    if (action === "begin_transaction") sql = "BEGIN TRANSACTION";
    else if (action === "end_transaction") sql = "COMMIT";
    else if (action === "rollback_transaction") sql = "ROLLBACK";
    else if (action !== "exec" || !sql) throw new Error("Unsupported database request");

    const command = sql.trimStart().split(/[\s;]+/, 1)[0].toUpperCase();
    if (/^\s*select\s+last_insert_rowid\(\)\s*;?\s*$/i.test(sql)) {
        return { columns: ["last_insert_rowid()"], values: [[lastInsertId]] };
    }
    const result = db.exec(sql, params)[0] ?? { values: [] };
    if (command === "BEGIN") inTransaction = true;
    if (command === "ROLLBACK" || command === "END" || command === "COMMIT") inTransaction = false;
    if (command === "INSERT" || command === "REPLACE") {
        lastInsertId = db.exec("SELECT last_insert_rowid()")[0].values[0][0];
    }
    if (!inTransaction && command !== "SELECT" && command !== "ROLLBACK" && !/^\s*pragma\s+user_version\s*;?\s*$/i.test(sql)) {
        try {
            await persist();
        } catch (error) {
            db.close();
            db = new engine.Database(snapshot);
            throw error;
        }
    }
    return result;
}

const ready = initialize();
let queue = Promise.resolve();
self.onmessage = ({ data }) => {
    queue = queue.then(async () => {
        try {
            const results = await execute(data);
            self.postMessage({ id: data.id, results });
        } catch (error) {
            self.postMessage({ id: data.id, error: { message: error.message, name: error.name } });
        }
    });
};
