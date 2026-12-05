// New Reactors — site du manuel. Une seule page, routage par hash, données embarquées (file:// OK).
(function () {
  'use strict';
  var NR = window.NR, NRI = window.NRI, V = window.NRViewer;
  var MODID = 'newreactors';
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var app = $('#app');

  // ------------------------------------------------------------------ i18n
  var lang = (function () {
    var m = /[?&]lang=(fr|en)/.exec(location.search);
    if (m) return m[1];
    try { var s = localStorage.getItem('nrLang'); if (s) return s; } catch (e) { /* ignore */ }
    return 'fr';
  })();
  var T = {
    fr: { home: 'Accueil', manual: 'Manuel', objects: 'Objets', reactors: 'Réacteurs 3D', interfaces: 'Interfaces', search: 'Rechercher…',
      heroSub: 'Mod Forge 1.10.2 : réacteurs nucléaires MK1, MK2 et MK3, chimie de l’uranium, combustible et centrale électrique complète.',
      openManual: 'Ouvrir le manuel', allObjects: 'Tous les objets', viewReactors: 'Réacteurs en 3D', tiers: 'Trois paliers de réacteur',
      chains: 'Chaînes de production', chainsSub: 'Tirées des procédés du manuel : entrée → machine → sortie.', sections: 'Le manuel',
      interior: 'Intérieur max', output: 'Puissance', drag: 'Glisse pour tourner · molette pour zoomer', chapters: 'Chapitres', page: 'page',
      prev: '← Précédent', next: 'Suivant →', recipes: 'Recettes d’établi et de four', usedIn: 'Utilisé dans', craftedBy: 'Fabrication', appears: 'Dans le manuel',
      noRecipe: 'Pas de recette d’établi : voir le procédé machine ou le minage.', all: 'Tous', filter: 'Filtrer par nom…', objectsCount: 'objets',
      active: 'Allumé', facing: 'Orientation', tier: 'Palier', connections: 'Raccords', fluid: 'Fluide', results: 'Résultats', noResult: 'Aucun résultat.',
      objectsRes: 'Objets', textRes: 'Dans le manuel', shapeless: 'Sans forme', smelt: 'Four', crafting: 'Établi', anyOf: 'Au choix', machine: 'Machine',
      explode: 'Vue éclatée', cut: 'Coupe', cutNone: 'Aucune', ports: 'Ports', glass: 'Verre', rods: 'Barres', steam: 'Vapeur', water: 'Eau', insertion: 'Barres de contrôle',
      dims: 'Intérieur', positions: 'positions de coque', cavity: 'blocs d’air', reset: 'Recentrer', rot: 'Rotation auto', illus: 'Barres et fluide : illustration, pas la simulation.',
      limit: 'Limite par axe', range: 'Plage', guis: 'Interfaces du jeu', guiSub: 'Maquettes des écrans, dans la charte cuivre du mod.', open3d: 'Ouvrir en 3D', noGL: 'WebGL indisponible : aperçu statique.',
      cats: { ores: 'Minerais', materials: 'Matières', fuel: 'Combustible', buckets: 'Seaux', machines: 'Machines', reactor: 'Réacteur', power: 'Électricité & transport', safety: 'Sécurité & outils', fluids: 'Fluides', other: 'Divers', vanilla: 'Vanilla' },
      block: 'Bloc', item: 'Objet', fluidK: 'Fluide', foot: 'Site généré depuis les sources du mod. Les textures Minecraft ne sont pas incluses dans le dépôt.', mb: 'mB', quick: 'Accès rapide' },
    en: { home: 'Home', manual: 'Manual', objects: 'Items', reactors: '3D Reactors', interfaces: 'Interfaces', search: 'Search…',
      heroSub: 'Forge 1.10.2 mod: MK1, MK2 and MK3 nuclear reactors, uranium chemistry, fuel cycle and a full power plant.',
      openManual: 'Open the manual', allObjects: 'All items', viewReactors: 'Reactors in 3D', tiers: 'Three reactor tiers',
      chains: 'Production chains', chainsSub: 'Taken from the manual processes: input → machine → output.', sections: 'The manual',
      interior: 'Max interior', output: 'Output', drag: 'Drag to rotate · wheel to zoom', chapters: 'Chapters', page: 'page',
      prev: '← Previous', next: 'Next →', recipes: 'Crafting & smelting recipes', usedIn: 'Used in', craftedBy: 'Crafting', appears: 'In the manual',
      noRecipe: 'No crafting recipe: see the machine process or mining.', all: 'All', filter: 'Filter by name…', objectsCount: 'items',
      active: 'Running', facing: 'Facing', tier: 'Tier', connections: 'Connections', fluid: 'Fluid', results: 'Results', noResult: 'No result.',
      objectsRes: 'Items', textRes: 'In the manual', shapeless: 'Shapeless', smelt: 'Furnace', crafting: 'Crafting', anyOf: 'Any of', machine: 'Machine',
      explode: 'Exploded view', cut: 'Cutaway', cutNone: 'None', ports: 'Ports', glass: 'Glass', rods: 'Rods', steam: 'Steam', water: 'Water', insertion: 'Control rods',
      dims: 'Interior', positions: 'casing positions', cavity: 'air blocks', reset: 'Recenter', rot: 'Auto rotate', illus: 'Rods and fluid are illustrative, not the simulation.',
      limit: 'Limit per axis', range: 'Range', guis: 'In-game interfaces', guiSub: 'Screen mockups in the mod’s copper style.', open3d: 'Open in 3D', noGL: 'WebGL unavailable: static preview.',
      cats: { ores: 'Ores', materials: 'Materials', fuel: 'Fuel', buckets: 'Buckets', machines: 'Machines', reactor: 'Reactor', power: 'Power & transport', safety: 'Safety & tools', fluids: 'Fluids', other: 'Misc', vanilla: 'Vanilla' },
      block: 'Block', item: 'Item', fluidK: 'Fluid', foot: 'Site generated from the mod sources. Minecraft textures are not part of the repository.', mb: 'mB', quick: 'Quick access' },
  };
  function t(k) { return T[lang][k] != null ? T[lang][k] : k; }
  var CAT_ORDER = ['machines', 'reactor', 'power', 'materials', 'ores', 'fuel', 'fluids', 'buckets', 'safety', 'other'];

  // ------------------------------------------------------------------ utilitaires
  function h(tag, attrs) {
    var e = document.createElement(tag);
    if (attrs) Object.keys(attrs).forEach(function (k) {
      var v = attrs[k];
      if (v == null || v === false) return;
      if (k === 'class') e.className = v;
      else if (k === 'html') e.innerHTML = v;
      else if (k.slice(0, 2) === 'on') e.addEventListener(k.slice(2), v);
      else if (k === 'style' && typeof v === 'object') Object.assign(e.style, v);
      else e.setAttribute(k, v === true ? '' : v);
    });
    for (var i = 2; i < arguments.length; i++) add(e, arguments[i]);
    return e;
  }
  function add(e, c) {
    if (c == null || c === false) return;
    if (Array.isArray(c)) c.forEach(function (x) { add(e, x); });
    else e.appendChild(typeof c === 'string' || typeof c === 'number' ? document.createTextNode(String(c)) : c);
  }
  function fold(s) { return String(s).normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase(); }
  function esc(s) { return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }

  function nm(id) {
    var it = NR.items[id.split('|')[0]];
    return it ? it[lang] : id.split(':').pop().replace(/_/g, ' ');
  }
  function bare(id) { return id.split('|')[0].split(':').pop().split('@')[0]; }
  function objHref(id) { id = id.split('|')[0]; return id.indexOf(MODID + ':') === 0 ? '#/o/' + id.split(':')[1] : null; }

  var viewers = [];
  function disposeViewers() { viewers.forEach(function (v) { try { v.dispose(); } catch (e) { /* ignore */ } }); viewers = []; }

  // ------------------------------------------------------------------ infobulles
  var tip = $('#tip');
  document.addEventListener('mousemove', function (e) {
    var el = e.target.closest ? e.target.closest('[data-tip]') : null;
    if (!el) { tip.hidden = true; return; }
    var parts = el.getAttribute('data-tip').split('\n');
    tip.innerHTML = '';
    tip.appendChild(h('div', null, parts[0]));
    if (parts[1]) tip.appendChild(h('small', null, parts.slice(1).join('\n')));
    tip.hidden = false;
    var x = e.clientX + 16, y = e.clientY + 14;
    tip.style.left = Math.min(x, window.innerWidth - tip.offsetWidth - 6) + 'px';
    tip.style.top = Math.min(y, window.innerHeight - tip.offsetHeight - 6) + 'px';
  });
  document.addEventListener('mouseleave', function () { tip.hidden = true; });

  // ------------------------------------------------------------------ icônes, slots, crafts
  function tipOf(id) {
    var it = NR.items[id.split('|')[0]];
    return nm(id) + (it ? '\n' + it.id : '');
  }

  function slot(id, n, opts) {
    opts = opts || {};
    var href = opts.href !== false && objHref(id);
    var s = h(href ? 'a' : 'span', { class: 'slot', href: href || null, 'data-tip': tipOf(id) }, NRI.icon(id, 32));
    if (n && n > 1) s.appendChild(h('span', { class: 'n' }, n));
    return s;
  }

  /** Case d'ingrédient : plusieurs alternatives (OreDict) -> rotation 1 s + infobulle de la liste. */
  function ingSlot(ing) {
    if (!ing) return h('span', { class: 'slot empty' });
    var alts = ing.alt.length ? ing.alt : [MODID + ':engineer_manual'];
    var s = slot(alts[0], 0);
    if (alts.length > 1) {
      s.setAttribute('data-tip', t('anyOf') + ' :\n' + alts.map(nm).join(', '));
      var i = 0;
      var timer = setInterval(function () {
        if (!document.body.contains(s)) { clearInterval(timer); return; }
        i = (i + 1) % alts.length;
        s.replaceChild(NRI.icon(alts[i], 32), s.firstChild);
        s.setAttribute('href', objHref(alts[i]) || '');
      }, 1000);
    } else if (ing.ore) {
      s.setAttribute('data-tip', tipOf(alts[0]) + '\n(' + ing.ore + ')');
    }
    return s;
  }

  function craftGrid(r) {
    var smelt = r.type === 'smelting';
    var out = r.out;
    var cells = [];
    if (smelt) {
      cells = [h('span', { class: 'slot empty' }), h('span', { class: 'slot empty' }), h('span', { class: 'slot empty' }),
        h('span', { class: 'slot empty' }), ingSlot(r.grid[4]), h('span', { class: 'slot empty' })];
      cells = [ingSlot(r.grid[4])];
    } else cells = r.grid.map(ingSlot);
    var left = smelt ? h('div', { class: 'row' }, cells[0], NRI.icon('minecraft:furnace', 32)) : h('div', { class: 'grid' }, cells);
    return h('div', { class: 'craft' }, left, h('span', { class: 'ar' }, '➜'),
      h('div', { class: 'out' }, slot(out.id, out.n), h('small', null, smelt ? t('smelt') : (r.shapeless ? t('shapeless') : t('crafting')))));
  }

  function recipesFor(id) { return NR.recipes.filter(function (r) { return r.out.id === id; }); }
  function recipesUsing(id) { return NR.recipes.filter(function (r) { return r.grid.some(function (c) { return c && c.alt.indexOf(id) >= 0; }); }); }

  function processFlow(p) {
    function group(list) {
      return h('div', { class: 'grp' }, list.map(function (x) {
        var parts = x.split('|'), m = /^(.*?)\*(\d+)$/.exec(parts[0]), id = m ? m[1] : parts[0], n = m ? +m[2] : 0, href = objHref(id);
        var label = (parts[1] ? parts[1].replace('mB', t('mb')) : nm(id));
        var s = h(href ? 'a' : 'div', { class: 'it', href: href, 'data-tip': tipOf(id) }, h('span', { class: 'slot', style: { background: 'none', border: 0 } }, NRI.icon(id, 40), n > 1 ? h('span', { class: 'n' }, n) : null), h('span', null, label));
        return s;
      }));
    }
    var mh = objHref(p.machine);
    var mach = h(mh ? 'a' : 'div', { class: 'mach', href: mh, 'data-tip': tipOf(p.machine) }, NRI.icon(p.machine, 48), h('span', null, nm(p.machine)));
    return h('div', { class: 'flow' }, group(p['in']), h('span', { class: 'arrow' }, '➜'), mach, h('span', { class: 'arrow' }, '➜'), group(p.out), p.note ? h('div', { class: 'note' }, p.note) : null);
  }

  // ------------------------------------------------------------------ 3D
  function mount3d(box, factory, fallbackId) {
    box.appendChild(h('div', { class: 'hint' }, t('drag')));
    return Promise.resolve(V.ready()).then(function () { return factory(box); }).then(function (v) { viewers.push(v); box.__v = v; return v; })
      .catch(function (e) {
        console.warn('3D indisponible', e);
        box.innerHTML = '';
        if (fallbackId) box.appendChild(h('div', { class: 'big-sprite' }, NRI.icon(fallbackId, 192)));
        box.appendChild(h('div', { class: 'hint' }, t('noGL')));
      });
  }

  function reactorBox(tier, extra, cls) {
    var box = h('div', { class: 'stage ' + (cls || '') });
    var opts = Object.assign({ tier: 'mk' + tier, dims: [3, 3, 3] }, extra || {});
    mount3d(box, function (el) { return V.createReactorViewer(el, opts); });
    return box;
  }

  // ------------------------------------------------------------------ manuel
  function manual() { return NR.manual[lang]; }
  function chapter(id) { return manual().chapters.filter(function (c) { return c.id === id; })[0]; }

  function renderEntries(c, entries) {
    var out = [], page = 1;
    var pageEl = h('div', { class: 'prose', id: 'p1' });
    out.push(pageEl);
    entries.forEach(function (e) {
      if (e.pagebreak) {
        page++;
        out.push(h('div', { class: 'pg', id: 'p' + page }, t('page') + ' ' + page));
        pageEl = h('div', { class: 'prose' });
        out.push(pageEl);
        return;
      }
      var el = null;
      if (e.h) el = h('h3', null, e.h);
      else if (e.text && e.link) el = h('a', { class: 'btn wood linkbtn', href: '#/c/' + e.link }, e.text);
      else if (e.text) el = h('p', null, e.text);
      else if (e.note) el = h('div', { class: 'callout' }, e.note);
      else if (e.table) el = h('table', null, e.table.map(function (row, i) { return h('tr', null, row.map(function (cell) { return h(i ? 'td' : 'th', null, cell); })); }));
      else if (e.items) el = h('div', { class: 'itemsrow' }, e.items.map(function (id) {
        var href = objHref(id);
        return h(href ? 'a' : 'span', { class: 'it', href: href, 'data-tip': tipOf(id) }, h('span', { class: 'slot' }, NRI.icon(id, 32)), nm(id));
      }));
      else if (e.recipe) {
        var rs = recipesFor(e.recipe);
        el = h('div', null, h('div', { class: 'legend' }, nm(e.recipe)),
          rs.length ? h('div', { class: 'recipes' }, rs.map(craftGrid)) : h('p', { class: 'dim' }, t('noRecipe')));
      } else if (e.process) el = processFlow(e.process);
      else if (e.reactorModel) {
        var tier = e.reactorModel;
        el = h('div', null, reactorBox(tier, { dims: [3, 3, 3], ports: false, rods: false, water: 0, steam: false }, 'mini3d'),
          h('a', { class: 'btn small', href: '#/reacteur/mk' + tier }, t('open3d')));
      } else if (e.allRecipes) el = allRecipes();
      if (el) pageEl.appendChild(el);
    });
    return out;
  }

  function allRecipes() {
    var box = h('div');
    var groups = {};
    NR.recipes.forEach(function (r) { var it = NR.items[r.out.id]; var c = it ? it.cat : 'other'; (groups[c] = groups[c] || []).push(r); });
    CAT_ORDER.forEach(function (c) {
      if (!groups[c]) return;
      box.appendChild(h('h3', null, t('cats')[c]));
      box.appendChild(h('div', { class: 'recipes' }, groups[c].map(craftGrid)));
    });
    return box;
  }

  function pageChapter(id, pg) {
    var c = chapter(id) || manual().chapters[0];
    var chs = manual().chapters, idx = chs.indexOf(c);
    var toc = h('details', { class: 'toc panel' }, h('summary', null, t('chapters')), chs.map(function (x) {
      return h('a', { href: '#/c/' + x.id, class: x === c ? 'on' : '' }, NRI.icon(x.icon, 24), x.title);
    }));
    toc.open = !(window.matchMedia && window.matchMedia('(max-width:860px)').matches);
    var body = h('article', { class: 'panel' }, h('div', { class: 'band' }, NRI.icon(c.icon, 28), c.title), renderEntries(c, c.entries),
      h('div', { class: 'pager' },
        idx > 0 ? h('a', { class: 'btn', href: '#/c/' + chs[idx - 1].id }, '← ' + chs[idx - 1].title) : h('span'),
        idx < chs.length - 1 ? h('a', { class: 'btn', href: '#/c/' + chs[idx + 1].id }, chs[idx + 1].title + ' →') : h('span')));
    app.appendChild(h('div', { class: 'layout' }, toc, body));
    if (pg > 1) setTimeout(function () { var p = document.getElementById('p' + pg); if (p) p.scrollIntoView(); }, 60);
  }

  // ------------------------------------------------------------------ accueil
  function pageHome() {
    var m = manual();
    var hero = h('section', { class: 'hero' },
      h('div', null, h('h1', null, 'New ', h('em', null, 'Reactors')), h('p', { class: 'prose' }, h('span', null, m.title + ' — ' + t('heroSub'))),
        h('p', null, m.intro),
        h('div', { class: 'row' }, h('a', { class: 'btn wood', href: '#/c/' + m.chapters[0].id }, t('openManual')), h('a', { class: 'btn', href: '#/reacteur/mk1' }, t('viewReactors')), h('a', { class: 'btn', href: '#/objets' }, t('allObjects')))),
      reactorBox(1, { dims: [3, 3, 3], ports: true, rods: true, water: 0.6, steam: true }));
    app.appendChild(hero);

    // paliers
    var tiers = h('div', { class: 'tiers' });
    [1, 2, 3].forEach(function (k) {
      var r = NR.rules.tiers['mk' + k];
      tiers.appendChild(h('a', { class: 'panel tier mk' + k, href: '#/reacteur/mk' + k, style: { display: 'block', color: 'inherit' } },
        h('img', { class: 'shot', src: 'img/renders/reactor_mk' + k + '.png', alt: 'MK' + k, onerror: function () { this.remove(); } }),
        h('h3', null, 'MK' + k),
        h('dl', { class: 'kv' }, h('dt', null, t('interior')), h('dd', null, r.maxDim + ' × ' + r.maxDim + ' × ' + r.maxDim),
          h('dt', null, t('output')), h('dd', null, fmt(r.minRf) + ' – ' + fmt(r.maxRf) + ' RF/t'))));
    });
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, t('tiers')), tiers));

    // chaînes de production
    var chain = h('section', { class: 'panel' }, h('div', { class: 'band' }, t('chains')), h('p', { class: 'dim' }, t('chainsSub')));
    ['chemistry', 'fuel', 'waste'].forEach(function (id) {
      var c = chapter(id); if (!c) return;
      var ps = c.entries.filter(function (e) { return e.process; });
      if (!ps.length) return;
      chain.appendChild(h('h3', null, h('a', { href: '#/c/' + id }, c.title)));
      ps.forEach(function (e) { chain.appendChild(processFlow(e.process)); });
    });
    app.appendChild(chain);

    // sommaire
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, t('sections')), h('div', { class: 'cards' }, m.chapters.map(function (c) {
      return h('a', { class: 'card', href: '#/c/' + c.id }, NRI.icon(c.icon, 40), h('span', { class: 'nm' }, c.title));
    }))));
    app.appendChild(guiGallery());
  }
  function fmt(n) { return n.toLocaleString(lang === 'fr' ? 'fr-FR' : 'en-US'); }

  function guiGallery() {
    return h('section', { class: 'panel' }, h('div', { class: 'band' }, t('guis')), h('p', { class: 'dim' }, t('guiSub')),
      h('div', { class: 'gal' }, NR.gui.filter(function (f) { return f.charAt(0) !== '_'; }).map(function (f) {
        return h('figure', null, h('img', { src: 'img/gui/' + f, alt: f, loading: 'lazy' }), h('figcaption', null, f.replace(/\.png$/, '').replace(/_/g, ' ')));
      })));
  }

  // ------------------------------------------------------------------ index des objets
  function pageObjects(cat, q) {
    var ids = Object.keys(NR.items).filter(function (id) { return NR.items[id].kind !== 'vanilla'; });
    var cats = CAT_ORDER.filter(function (c) { return ids.some(function (i) { return NR.items[i].cat === c; }); });
    var list = h('div', { class: 'cards' });
    var counter = h('span', { class: 'dim' });
    var input = h('input', { class: 'filter', type: 'search', placeholder: t('filter'), value: q || '' });
    function paint() {
      var fq = fold(input.value);
      var rows = ids.filter(function (id) { var it = NR.items[id]; return (!cat || it.cat === cat) && (!fq || fold(it.fr + ' ' + it.en + ' ' + id).indexOf(fq) >= 0); })
        .sort(function (a, b) { return CAT_ORDER.indexOf(NR.items[a].cat) - CAT_ORDER.indexOf(NR.items[b].cat) || NR.items[a][lang].localeCompare(NR.items[b][lang], lang); });
      list.innerHTML = '';
      rows.forEach(function (id) {
        var it = NR.items[id], pg = (NR.appears[id] || [])[0];
        list.appendChild(h('a', { class: 'card', href: objHref(id) }, NRI.icon(id, 48),
          h('span', { class: 'nm' }, it[lang], h('small', null, t('cats')[it.cat] + (recipesFor(id).length ? ' · ' + t('crafting') : '') + (pg ? ' · ' + chapter(pg[0]).title + ' p.' + pg[1] : '')))));
      });
      counter.textContent = rows.length + ' ' + t('objectsCount');
    }
    var chips = h('div', { class: 'chips' }, h('a', { class: 'btn small' + (!cat ? ' on' : ''), href: '#/objets' }, t('all')),
      cats.map(function (c) { return h('a', { class: 'btn small' + (cat === c ? ' on' : ''), href: '#/objets/' + c }, t('cats')[c]); }));
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, t('objects')), chips, h('div', { class: 'row' }, input, counter), h('div', { style: { height: '12px' } }), list));
    input.addEventListener('input', paint);
    paint();
  }

  // ------------------------------------------------------------------ page objet
  function pageObject(name) {
    var id = MODID + ':' + name, it = NR.items[id];
    if (!it) { app.appendChild(h('p', null, '404')); return; }
    var left = h('div');
    var stage = null;
    var viewerApi = null;
    var props = { facing: 'north', active: 'false' };
    var bs = NR.blockstates[name];
    var curId = id;
    var ctl = h('div', { class: 'ctl' });

    if (it.kind === 'block' || it.kind === 'fluid') {
      stage = h('div', { class: 'stage' });
      left.appendChild(stage);
      var fam = /^(.*)_mk([123])$/.exec(name);
      var startProps = {};
      if (bs && bs.variants && Object.keys(bs.variants).some(function (k) { return k.indexOf('active=') >= 0; })) startProps.active = 'true';
      var isConduit = bs && bs.multipart && !bs.variants;
      if (isConduit && /pipe|cable|shaft/.test(name)) { startProps = { north: 'true', south: 'true', east: 'true' }; }
      Object.assign(props, startProps);
      var fl = it.kind === 'fluid' ? null : (isConduit && !/cable|shaft/.test(name) ? { level: 0.7, ref: NR.items[MODID + ':demineralized_water'].tex } : null);
      mount3d(stage, function (el) { return V.createBlockViewer(el, { id: id, props: props, fluid: null }); }, id).then(function (v) { viewerApi = v; if (v) v.set(id, props); });
      // contrôles
      if (fam) {
        var tabs = h('div', { class: 'row' }, h('span', { class: 'dim' }, t('tier')), [1, 2, 3].map(function (k) {
          var sid = MODID + ':' + fam[1] + '_mk' + k;
          return h('a', { class: 'btn small' + (k === +fam[2] ? ' on' : ''), href: objHref(sid) }, 'MK' + k);
        }));
        ctl.appendChild(tabs);
      }
      if (bs && bs.variants && Object.keys(bs.variants).some(function (k) { return k.indexOf('active=') >= 0; })) {
        var cb = h('input', { type: 'checkbox', checked: true });
        cb.addEventListener('change', function () { props.active = cb.checked ? 'true' : 'false'; if (viewerApi) viewerApi.set(null, props); });
        ctl.appendChild(h('label', null, cb, t('active')));
      }
      if (bs && bs.variants && Object.keys(bs.variants).some(function (k) { return k.indexOf('facing=') >= 0; })) {
        var sel = h('select', null, ['north', 'east', 'south', 'west', 'up', 'down'].filter(function (d) { return Object.keys(bs.variants).some(function (k) { return k.indexOf('facing=' + d) >= 0; }); })
          .map(function (d) { return h('option', { value: d }, d); }));
        sel.addEventListener('change', function () { props.facing = sel.value; if (viewerApi) viewerApi.set(null, props); });
        ctl.appendChild(h('label', null, t('facing'), sel));
      }
      if (isConduit) {
        ['north', 'east', 'south', 'west', 'up', 'down'].forEach(function (d) {
          var c = h('input', { type: 'checkbox', checked: props[d] === 'true' });
          c.addEventListener('change', function () { props[d] = c.checked ? 'true' : 'false'; if (viewerApi) viewerApi.set(null, props); });
          ctl.appendChild(h('label', null, c, d));
        });
      }
      var auto = h('input', { type: 'checkbox', checked: true });
      auto.addEventListener('change', function () { if (viewerApi) viewerApi.setAuto(auto.checked); });
      ctl.appendChild(h('label', null, auto, t('rot')));
      ctl.appendChild(h('button', { class: 'btn small', onclick: function () { if (viewerApi) viewerApi.reset(); } }, t('reset')));
      left.appendChild(ctl);
    } else {
      left.appendChild(h('div', { class: 'big-sprite' }, NRI.icon(id, 192)));
    }

    var kindTxt = it.kind === 'block' ? t('block') : it.kind === 'fluid' ? t('fluidK') : t('item');
    var info = h('div', null, h('h1', null, it[lang]), h('p', { class: 'dim' }, it[lang === 'fr' ? 'en' : 'fr'] + ' · ' + id),
      h('div', { class: 'row' }, h('span', { class: 'tag' }, kindTxt), h('span', { class: 'tag' }, t('cats')[it.cat]), tierTag(name)));
    var ap = NR.appears[id];
    if (ap) {
      info.appendChild(h('h3', null, t('appears')));
      info.appendChild(h('div', { class: 'row' }, ap.map(function (a) { return h('a', { class: 'btn small', href: '#/c/' + a[0] + '/' + a[1] }, chapter(a[0]).title + ' · ' + t('page') + ' ' + a[1]); })));
    }
    var rs = recipesFor(id);
    info.appendChild(h('h3', null, t('craftedBy')));
    info.appendChild(rs.length ? h('div', { class: 'recipes' }, rs.map(craftGrid)) : h('p', { class: 'dim' }, t('noRecipe')));
    var us = recipesUsing(id);
    if (us.length) {
      info.appendChild(h('h3', null, t('usedIn')));
      info.appendChild(h('div', { class: 'row' }, us.slice(0, 40).map(function (r) { return slot(r.out.id, r.out.n); })));
    }
    app.appendChild(h('div', { class: 'panel' }, h('div', { class: 'band' }, NRI.icon(id, 28), it[lang]), h('div', { class: 'objhead' }, left, info)));
  }
  function tierTag(name) {
    var m = /_mk([123])$/.exec(name);
    return m ? h('span', { class: 'tag mk' + m[1] }, 'MK' + m[1]) : null;
  }

  // ------------------------------------------------------------------ réacteurs
  function pageReactor(mk) {
    mk = /^mk[123]$/.test(mk) ? mk : 'mk1';
    var r = NR.rules.tiers[mk];
    var st = { tier: mk, dims: [3, 3, 3], explode: 0, cut: 'none', ports: true, glass: false, rods: true, insertion: 0.5, water: 0.6, steam: true, auto: true };
    var stage = h('div', { class: 'stage big' });
    var apiP = null;
    var stats = h('dl', { class: 'kv' });
    function upd(p) { Object.assign(st, p); if (apiP) apiP.update(p); paintStats(); }
    function paintStats() {
      var W = st.dims[0] + 2, H = st.dims[1] + 2, D = st.dims[2] + 2;
      var cas = W * H * D - st.dims[0] * st.dims[1] * st.dims[2];
      stats.innerHTML = '';
      [[t('dims'), st.dims.join(' × ')], ['Ext.', W + ' × ' + H + ' × ' + D], [t('positions'), cas], [t('cavity'), st.dims[0] * st.dims[1] * st.dims[2]],
        [t('limit'), r.maxDim], [t('range'), fmt(r.minRf) + ' – ' + fmt(r.maxRf) + ' RF/t']].forEach(function (kv) { stats.appendChild(h('dt', null, kv[0])); stats.appendChild(h('dd', null, String(kv[1]))); });
    }
    function slider(label, min, max, step, val, fn, show) {
      var out = h('span', { class: 'dim' }, show ? show(val) : String(val));
      var i = h('input', { type: 'range', min: min, max: max, step: step, value: val });
      i.addEventListener('input', function () { var v = +i.value; out.textContent = show ? show(v) : String(v); fn(v); });
      return h('label', null, label, i, out);
    }
    function toggle(label, key, on) {
      var c = h('input', { type: 'checkbox', checked: !!on });
      c.addEventListener('change', function () { var p = {}; p[key] = c.checked; upd(p); });
      return h('label', null, c, label);
    }
    var tabs = h('div', { class: 'row' }, [1, 2, 3].map(function (k) { return h('a', { class: 'btn' + ('mk' + k === mk ? ' on' : ''), href: '#/reacteur/mk' + k }, 'MK' + k); }));
    var dimsCtl = h('div', { class: 'ctl' }, ['X', 'Y', 'Z'].map(function (ax, i) {
      return slider(ax, 1, r.maxDim, 1, 3, function (v) { var d = st.dims.slice(); d[i] = v; upd({ dims: d }); });
    }));
    var cutSel = h('select', null, [['none', t('cutNone')], ['x', 'X'], ['y', 'Y'], ['z', 'Z']].map(function (o) { return h('option', { value: o[0] }, o[1]); }));
    cutSel.addEventListener('change', function () { upd({ cut: cutSel.value }); });
    var panel = h('div', null,
      tabs, h('h3', null, t('dims')), dimsCtl,
      h('div', { class: 'ctl' }, slider(t('explode'), 0, 1, 0.01, 0, function (v) { upd({ explode: v }); }, function (v) { return Math.round(v * 100) + ' %'; }), h('label', null, t('cut'), cutSel)),
      h('div', { class: 'ctl' }, toggle(t('ports'), 'ports', true), toggle(t('glass'), 'glass', false), toggle(t('rods'), 'rods', true), toggle(t('steam'), 'steam', true)),
      h('div', { class: 'ctl' }, slider(t('water'), 0, 1, 0.05, 0.6, function (v) { upd({ water: v }); }, function (v) { return Math.round(v * 100) + ' %'; }),
        slider(t('insertion'), 0, 1, 0.05, 0.5, function (v) { upd({ insertion: v }); }, function (v) { return Math.round(v * 100) + ' %'; })),
      h('div', { class: 'ctl' }, toggle(t('rot'), 'auto', true), h('button', { class: 'btn small', onclick: function () { if (apiP) apiP.reset(); } }, t('reset'))),
      stats, h('p', { class: 'dim' }, t('illus')),
      h('div', { class: 'row' }, ['reactor_controller_' + mk, 'reactor_casing', 'reactor_water_port', 'reactor_steam_port', 'reactor_glass'].map(function (n) { return slot(MODID + ':' + n); })));
    app.appendChild(h('div', { class: 'panel' }, h('div', { class: 'band' }, t('reactors') + ' · ' + mk.toUpperCase()), h('div', { class: 'objhead' }, h('div', null, stage), panel)));
    mount3d(stage, function (el) { return V.createReactorViewer(el, st); }).then(function (v) { apiP = v; });
    paintStats();
  }

  function pageGui() { app.appendChild(guiGallery()); }

  // ------------------------------------------------------------------ recherche
  var index = null;
  function buildIndex() {
    index = [];
    manual().chapters.forEach(function (c) {
      var page = 1;
      c.entries.forEach(function (e) {
        if (e.pagebreak) { page++; return; }
        var txt = e.h || e.text || e.note || (e.table && e.table.map(function (r) { return r.join(' '); }).join(' ')) || (e.process && (e.process.note || '')) || '';
        if (!txt) return;
        index.push({ c: c.id, ct: c.title, p: page, txt: txt, f: fold(txt), head: !!e.h });
      });
    });
  }
  function search(q) {
    var toks = fold(q).split(/\s+/).filter(Boolean);
    if (!toks.length) return { objs: [], text: [] };
    var objs = Object.keys(NR.items).filter(function (id) {
      var f = fold(NR.items[id].fr + ' ' + NR.items[id].en + ' ' + id);
      return toks.every(function (k) { return f.indexOf(k) >= 0; });
    }).sort(function (a, b) {
      var A = fold(NR.items[a][lang]).indexOf(toks[0]), B = fold(NR.items[b][lang]).indexOf(toks[0]);
      return (A < 0 ? 99 : A) - (B < 0 ? 99 : B);
    });
    var text = index.filter(function (e) { return toks.every(function (k) { return e.f.indexOf(k) >= 0; }); })
      .sort(function (a, b) { return (b.head ? 1 : 0) - (a.head ? 1 : 0); });
    return { objs: objs, text: text };
  }
  function snippet(txt, q) {
    var toks = fold(q).split(/\s+/).filter(Boolean), f = fold(txt);
    var i = f.indexOf(toks[0]); var s = Math.max(0, i - 50);
    var piece = txt.slice(s, s + 200);
    toks.forEach(function (k) {
      var re = new RegExp('(' + k.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + ')', 'ig');
      piece = esc(piece).replace(re, '<mark>$1</mark>');
    });
    return (s ? '… ' : '') + (piece.indexOf('<mark>') < 0 ? esc(txt.slice(s, s + 200)) : piece) + (txt.length > s + 200 ? ' …' : '');
  }
  function pageSearch(q) {
    q = decodeURIComponent(q || '');
    var r = search(q);
    var box = h('section', { class: 'panel' }, h('div', { class: 'band' }, t('results') + ' · « ' + q + ' »'));
    if (r.objs.length) {
      box.appendChild(h('h3', null, t('objectsRes') + ' (' + r.objs.length + ')'));
      box.appendChild(h('div', { class: 'cards' }, r.objs.slice(0, 60).map(function (id) { return h('a', { class: 'card', href: objHref(id) || '#/objets' }, NRI.icon(id, 40), h('span', { class: 'nm' }, NR.items[id][lang])); })));
    }
    if (r.text.length) {
      box.appendChild(h('h3', null, t('textRes') + ' (' + r.text.length + ')'));
      r.text.slice(0, 40).forEach(function (e) {
        box.appendChild(h('a', { class: 'res', href: '#/c/' + e.c + '/' + e.p }, h('b', null, e.ct + ' · ' + t('page') + ' ' + e.p), h('div', { html: snippet(e.txt, q) })));
      });
    }
    if (!r.objs.length && !r.text.length) box.appendChild(h('p', { class: 'dim' }, t('noResult')));
    app.appendChild(box);
  }

  var qIn = $('#q'), sugg = $('#sugg');
  qIn.addEventListener('input', function () {
    var q = qIn.value.trim(); sugg.innerHTML = '';
    if (q.length < 2) { sugg.hidden = true; return; }
    var r = search(q);
    r.objs.slice(0, 6).forEach(function (id) { sugg.appendChild(h('a', { href: objHref(id) || '#/objets' }, NRI.icon(id, 24), NR.items[id][lang], h('small', null, t('cats')[NR.items[id].cat]))); });
    r.text.slice(0, 4).forEach(function (e) { sugg.appendChild(h('a', { href: '#/c/' + e.c + '/' + e.p }, h('span', { style: { width: '24px' } }, '¶'), e.txt.slice(0, 44) + '…', h('small', null, e.ct))); });
    sugg.appendChild(h('a', { href: '#/recherche/' + encodeURIComponent(q) }, h('b', null, t('results') + ' →')));
    sugg.hidden = false;
  });
  qIn.addEventListener('keydown', function (e) { if (e.key === 'Enter' && qIn.value.trim()) { location.hash = '#/recherche/' + encodeURIComponent(qIn.value.trim()); sugg.hidden = true; } });
  document.addEventListener('click', function (e) { if (!e.target.closest('.searchbox')) sugg.hidden = true; else if (e.target.closest('.sugg a')) sugg.hidden = true; });

  // ------------------------------------------------------------------ routage
  function renderNav(active) {
    var nav = $('#nav'); nav.innerHTML = '';
    [['#/', t('home'), 'home'], ['#/c/' + manual().chapters[0].id, t('manual'), 'c'], ['#/objets', t('objects'), 'objets'], ['#/reacteur/mk1', t('reactors'), 'reacteur'], ['#/interfaces', t('interfaces'), 'interfaces']].forEach(function (n) {
      nav.appendChild(h('a', { href: n[0], class: n[2] === active ? 'on' : '' }, n[1]));
    });
  }
  function route() {
    disposeViewers();
    var parts = (location.hash || '#/').replace(/^#\/?/, '').split('?')[0].split('/');
    var r = parts[0] || 'home';
    app.innerHTML = '';
    document.title = 'New Reactors — ' + manual().title;
    renderNav(r);
    qIn.placeholder = t('search');
    $('#lang').textContent = lang === 'fr' ? 'EN' : 'FR';
    $('#foot').textContent = t('foot');
    try {
      if (r === 'c') pageChapter(parts[1] || manual().chapters[0].id, +parts[2] || 1);
      else if (r === 'objets') pageObjects(parts[1]);
      else if (r === 'o') pageObject(parts[1]);
      else if (r === 'reacteur') pageReactor(parts[1]);
      else if (r === 'interfaces') pageGui();
      else if (r === 'recherche') pageSearch(parts[1]);
      else pageHome();
    } catch (e) { console.error(e); app.appendChild(h('pre', null, String(e && e.stack || e))); }
    if (!(r === 'c' && +parts[2] > 1)) window.scrollTo(0, 0);
  }
  $('#lang').addEventListener('click', function () {
    lang = lang === 'fr' ? 'en' : 'fr';
    try { localStorage.setItem('nrLang', lang); } catch (e) { /* ignore */ }
    document.documentElement.lang = lang;
    buildIndex(); route();
  });
  window.addEventListener('hashchange', route);
  document.documentElement.lang = lang;
  NRI.init().then(function () { buildIndex(); route(); });
  window.NRApp = { route: route, setLang: function (l) { lang = l; buildIndex(); route(); } };
})();
