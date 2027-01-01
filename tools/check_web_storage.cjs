// After :composeApp:jsBrowserDevelopmentExecutableDistribution, serve the generated
// directory on localhost. Run with Node, Playwright and a local Chrome installation.
// All test records live in a new non-persistent browser context.
const {chromium} = require("playwright")
const assert = require("node:assert/strict")
const fs = require("node:fs")
const path = require("node:path")

async function check() {
    const url = new URL(process.argv[2] || "http://127.0.0.1:8080")
    assert.ok(["127.0.0.1", "localhost"].includes(url.hostname))
    const output = process.argv[3]
    if (output) fs.mkdirSync(output, {recursive: true})
    const browser = await chromium.launch({channel: "chrome", args: ["--enable-unsafe-swiftshader"]})
    try {
        const errors = []
        const page = await browser.newPage({viewport: {width: 390, height: 844}, colorScheme: "light"})
        page.on("pageerror", e => errors.push(e.message))
        page.on("console", msg => { if (msg.type() === "error") errors.push(msg.text()) })
        page.on("response", response => {
            if (!response.ok() && response.status() !== 304) errors.push(response.url())
        })
        await page.goto(url.href)
        for (const mode of ["light", "dark"]) {
            if (mode === "dark") {
                await page.emulateMedia({colorScheme: mode})
                await page.reload()
            }
            await page.locator("canvas").first().waitFor({state: "visible"})
            await page.waitForTimeout(3000)
            if (output) await page.screenshot({path: path.join(output, mode + ".png")})
            if (mode === "light") {
                // Compose Web paints controls on a canvas. Drive the fixed phone viewport,
                // then verify the persisted effects through a separate database worker.
                const tap = async (x, y) => {
                    await page.mouse.click(x, y)
                    await page.waitForTimeout(800)
                }
                const reload = async () => {
                    await page.reload()
                    await page.locator("canvas").first().waitFor({state: "visible"})
                    await page.waitForTimeout(3000)
                }
                await tap(50, 794) // Dictionary
                await tap(181, 98)
                await page.keyboard.type("Kuchen", {delay: 100})
                await page.waitForTimeout(800)
                await tap(148, 224)
                await tap(196, 799) // Add to Leitner
                await reload()
                await tap(300, 417) // Leitner
                await tap(197, 233) // Start review
                for (const x of [270, 89]) {
                    await tap(191, 810) // Reveal
                    await tap(x, 810) // Remembered, then forgotten
                }
                await reload()
                if (output) await page.screenshot({path: path.join(output, "after-review.png")})
            }
            await page.evaluate(async mode => {
                let seq = 0
                function database() {
                    const worker = new Worker("kotlin_webdb_js.js")
                    return (sql, action = "exec") => new Promise((resolve, reject) => {
                        const alarm = setTimeout(() => reject(Error("Database timed out")), 8000)
                        worker.onmessage = ({data}) => {
                            clearTimeout(alarm)
                            if (data.error) reject(Error(data.error.message))
                            else resolve(data.results.values)
                        }
                        worker.postMessage({action, sql, id: ++seq})
                    })
                }
                const query = database()
                const tables = await query("SELECT name FROM sqlite_master WHERE type='table'")
                for (const name of ["user_note", "daily_stats", "bag_word", "word"]) {
                    if (!tables.some(([table]) => table === name)) throw Error("Missing " + name)
                }
                const cards = await query("SELECT COUNT(*) FROM word w JOIN leitner_card c ON c.word_id=w.id WHERE w.de='Kuchen' AND w.deleted_at IS NULL")
                if (cards[0][0] !== 1) throw Error("Expected one saved Kuchen card")
                const grades = await query("SELECT is_correct, from_box, to_box FROM review_log ORDER BY id DESC LIMIT 2")
                if (grades.length !== 2 || grades[0][0] !== 0 || grades[0][2] !== 1 ||
                    grades[1][0] !== 1 || grades[1][2] !== grades[1][1] + 1) {
                    throw Error("Unexpected review results " + JSON.stringify(grades))
                }
                if (mode === "light") {
                    await query("CREATE TABLE audit_fixture (id INTEGER PRIMARY KEY, label TEXT)")
                    const stale = database()
                    await stale("SELECT * FROM audit_fixture")
                    await query(null, "begin_transaction")
                    await query("INSERT INTO audit_fixture(label) VALUES ('لغت')")
                    await query(null, "end_transaction")
                    await query(null, "begin_transaction")
                    await query("INSERT INTO audit_fixture(label) VALUES ('temporary')")
                    await query(null, "rollback_transaction")
                    try {
                        await stale("INSERT INTO audit_fixture(label) VALUES ('old copy')")
                        throw Error("Stale write was accepted")
                    } catch (e) {
                        if (!e.message.includes("another tab")) throw e
                    }
                }
                const rows = await query("SELECT id, label FROM audit_fixture")
                if (JSON.stringify(rows) !== JSON.stringify([[1, "لغت"]])) throw Error("Unexpected rows " + JSON.stringify(rows))
            }, mode)
        }
        assert.deepEqual(errors, [])
        console.log("Chrome: dictionary, review, schema, transaction, rollback, stale writes, reload and both themes passed")
    } finally {
        await browser.close()
    }
}
check().catch(error => {console.error(error); process.exitCode = 1})
