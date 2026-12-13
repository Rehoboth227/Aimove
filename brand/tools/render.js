// Render an SVG/HTML file to PNG (or PDF when the output ends in .pdf) with Playwright.
// usage: node brand/tools/render.js input.(svg|html) out.(png|pdf) width height [scale]
const { chromium } = require('playwright');
const path = require('path');
(async () => {
  const [inp, out, w, h, s] = process.argv.slice(2);
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: +w, height: +h }, deviceScaleFactor: +(s || 1) });
  await page.goto('file://' + path.resolve(inp));
  await page.evaluate(() => document.fonts.ready);
  await page.waitForTimeout(300);
  if (out.endsWith('.pdf')) await page.pdf({ path: out, format: 'A4', printBackground: true });
  else await page.screenshot({ path: out, omitBackground: true, fullPage: true });
  await browser.close();
})();
