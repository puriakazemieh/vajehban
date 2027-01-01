// Usage: node tools/check_redesign_gallery.cjs path/to/gallery
// Requires Playwright with Chromium or a local CHROME_PATH.
const { chromium } = require("playwright")
const assert = require("node:assert/strict")
const path = require("node:path")
const { pathToFileURL } = require("node:url")

async function checkGallery(directory) {
  const browser = await chromium.launch({ executablePath: process.env.CHROME_PATH, headless: true })
  try {
    const page = await browser.newPage({ viewport: { width: 1160, height: 870 } })
    const errors = []
    page.on("pageerror", error => errors.push(error.message))
    await page.goto(pathToFileURL(path.resolve(directory, "index.html")).href + "#115-dark")
    assert.equal(await page.locator("#screen option").count(), 132)
    assert.equal(await page.locator("#screen").inputValue(), "114")
    assert.equal(await page.locator("#theme").inputValue(), "dark")
    assert.equal(await page.locator("#title").textContent(), "یادداشت هوشمند")
    await page.click("#prev")
    await page.waitForURL(/#114-dark$/)
    await page.selectOption("#theme", "light")
    await page.waitForURL(/#114-light$/)
    await page.selectOption("#screen", "0")
    await page.waitForURL(/#1-light$/)
    assert(await page.isDisabled("#prev"))
    await page.goBack()
    await page.waitForSelector('#screen option[value="113"]:checked', { state: "attached" })
    await page.setViewportSize({ width: 320, height: 640 })
    const last = await page.evaluate(async () => {
      const sheet = document.getElementById("sheet")
      for (let i = 0; i < 132; i++) {
        for (const mode of ["dark", "light"]) {
          history.replaceState(null, "", "#" + (i + 1) + "-" + mode)
          window.dispatchEvent(new HashChangeEvent("hashchange"))
          await sheet.decode()
          if (sheet.naturalWidth !== 2000 || sheet.naturalHeight !== 1362) throw Error(sheet.src)
          if (document.documentElement.scrollWidth > 320) throw Error("Overflow at " + (i + 1))
          const rect = sheet.getBoundingClientRect()
          const clip = document.getElementById("crop").getBoundingClientRect()
          const horizontal = mode === "dark" ? clip.width : 0
          if (Math.abs(clip.x - rect.x - horizontal) > 1 ||
              Math.abs(clip.y - rect.y - i % 3 * clip.height) > 1) {
            throw Error("Wrong crop at " + (i + 1))
          }
        }
      }
      return document.getElementById("next").disabled
    })
    assert(last)
    assert.deepEqual(errors, [])
    console.log("264 previews loaded. Navigation, theme, history, and crop bounds passed.")
  } finally {
    await browser.close()
  }
}

checkGallery(process.argv[2] || ".").catch(error => {
  console.error(error)
  process.exitCode = 1
})
