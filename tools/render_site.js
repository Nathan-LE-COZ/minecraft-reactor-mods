#!/usr/bin/env node
// Rendus du site avec Playwright (Chromium headless, WebGL logiciel) :
//   1. icônes isométriques de chaque bloc   -> site/img/blocks/*.png (+ site/img/vanilla/*.png : dérivées de textures Mojang, ignorées par git)
//   2. rendus des réacteurs MK1/MK2/MK3     -> site/img/renders/*.png
//   3. captures de contrôle (--captures)    -> docs/site_captures/*.png
// Usage : node tools/render_site.js [--captures]
const fs = require('fs');
const path = require('path');
let chromium;
try { ({ chromium } = require('playwright')); } catch (e) { ({ chromium } = require('playwright-core')); }

const ROOT = path.resolve(__dirname, '..');
const SITE = path.join(ROOT, 'site');
const url = f => 'file://' + path.join(SITE, f);

function save(dataUrl, file) {
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, Buffer.from(dataUrl.split(',')[1], 'base64'));
}

(async () => {
  const browser = await chromium.launch({ args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 900 } });
  const page = await ctx.newPage();
  page.on('pageerror', e => console.error('pageerror:', e.message));
  page.on('console', m => { if (m.type() === 'error' && !/vanilla\.js|404/.test(m.text())) console.error('console:', m.text()); });

  // 1. icônes
  await page.goto(url('icons.html'));
  await page.waitForFunction(() => window.__icons !== null, null, { timeout: 120000 });
  const icons = await page.evaluate(() => window.__icons);
  if (icons.error) throw new Error(icons.error);
  fs.rmSync(path.join(SITE, 'img/vanilla'), { recursive: true, force: true });
  let n = 0;
  for (const [key, data] of Object.entries(icons)) { save(data, path.join(SITE, 'img', key + '.png')); n++; }
  console.log('  icônes :', n);

  // 2. rendus de réacteurs
  const p2 = await ctx.newPage();
  await p2.goto(url('shots.html'));
  await p2.waitForFunction(() => window.__shots !== null, null, { timeout: 120000 });
  const shots = await p2.evaluate(() => window.__shots);
  if (shots.error) throw new Error(shots.error);
  for (const [key, data] of Object.entries(shots)) save(data, path.join(SITE, 'img/renders', key + '.png'));
  console.log('  rendus :', Object.keys(shots).length);

  // 3. captures de contrôle
  if (process.argv.includes('--captures')) {
    const out = path.join(ROOT, 'docs/site_captures');
    fs.mkdirSync(out, { recursive: true });
    const shot = async (hash, name, wait = 1800, full = false) => {
      const pg = await ctx.newPage();
      await pg.emulateMedia({ reducedMotion: 'reduce' }); // crafts et procédés figés sur leur état complet
      await pg.goto(url('index.html') + hash);
      await pg.waitForTimeout(wait);
      await pg.screenshot({ path: path.join(out, name + '.png'), fullPage: full });
      await pg.close();
    };
    await shot('#/', '1_accueil', 2500);
    await shot('#/centrale/mk1', '8_centrale_mk1', 3000);
    await shot('#/centrale/mk3', '8b_centrale_mk3', 3000);
    await shot('#/machines/centrifuge_mk2', '9_salle_machines', 3000);
    await shot('#/crafts', '10_crafts', 1500);
    await shot('#/guide', '11_guide', 2500);
    await shot('#/guide/fuel', '11b_guide_combustible', 3000);
    await shot('#/guide/power', '11c_guide_courant', 3000);
    await shot('#/guide/nebrium', '11d_guide_nebrium', 3000);
    await shot('#/objets/buckets', '13_seaux', 1500);
    await shot('#/machines/foundry_mk2', '9b_fonderie', 3000);
    await shot('#/c/nebrium', '2b_chapitre_nebrium', 1500);
    await shot('#/o/uo2_fuel_assembly', '12_arbre_assemblage', 2000, true);
    await shot('#/reacteur/mk2', '4b_reacteur_mk2', 2500);
    await shot('#/c/fuel', '2_chapitre_combustible', 1200);
    await shot('#/o/crusher_mk2', '3_objet_concasseur_mk2', 2000);
    await shot('#/o/fluid_pipe', '3b_objet_tuyau', 2000);
    await shot('#/reacteur/mk3', '4_reacteur_mk3_3d', 2500);
    await shot('#/objets', '5_index_objets', 1500);
    await shot('#/o/boric_acid', '3c_objet_fluide', 2000);
    await shot('#/o/steel_ingot', '3d_objet_lingot', 1200);
    {
      const pg = await ctx.newPage();
      await pg.setViewportSize({ width: 390, height: 844 });
      await pg.goto(url('index.html') + '#/c/start');
      await pg.waitForTimeout(1200);
      await pg.screenshot({ path: path.join(out, '7_mobile_chapitre.png') });
      await pg.emulateMedia({ reducedMotion: 'reduce' });
      await pg.goto(url('index.html') + '#/guide/fuel');
      await pg.reload();
      await pg.waitForTimeout(2500);
      await pg.screenshot({ path: path.join(out, '7b_mobile_guide.png') });
      await pg.close();
    }
    await shot('#/recherche/' + encodeURIComponent('uranium'), '6_recherche', 800);
    console.log('  captures : docs/site_captures');
  }
  await browser.close();
})().catch(e => { console.error(e); process.exit(1); });
