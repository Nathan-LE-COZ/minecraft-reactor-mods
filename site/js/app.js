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
      interior: 'Intérieur max', output: 'Puissance', drag: 'Gauche : tourner · Droit / Maj : déplacer · Molette / pincer : zoom · Double-clic : recentrer', chapters: 'Chapitres', page: 'page',
      prev: '← Précédent', next: 'Suivant →', recipes: 'Recettes d’établi et de four', usedIn: 'Utilisé dans', craftedBy: 'Fabrication', appears: 'Dans le manuel',
      noRecipe: 'Pas de recette d’établi : voir le procédé machine ou le minage.', all: 'Tous', filter: 'Filtrer par nom…', objectsCount: 'objets',
      active: 'Allumé', facing: 'Orientation', tier: 'Palier', connections: 'Raccords', fluid: 'Fluide', results: 'Résultats', noResult: 'Aucun résultat.',
      objectsRes: 'Objets', textRes: 'Dans le manuel', shapeless: 'Sans forme', smelt: 'Four', crafting: 'Établi', anyOf: 'Au choix', machine: 'Machine',
      explode: 'Vue éclatée', cut: 'Coupe', cutNone: 'Aucune', ports: 'Ports', glass: 'Verre', rods: 'Barres', steam: 'Vapeur', water: 'Eau', insertion: 'Barres de contrôle',
      dims: 'Intérieur', positions: 'positions de coque', cavity: 'blocs d’air', reset: 'Recentrer', rot: 'Rotation auto', illus: 'Barres et fluide : illustration, pas la simulation.',
      limit: 'Limite par axe', range: 'Plage', guis: 'Interfaces du jeu', guiSub: 'Maquettes des écrans, dans la charte cuivre du mod.', open3d: 'Ouvrir en 3D', noGL: 'WebGL indisponible : aperçu statique.',
      cats: { ores: 'Minerais', materials: 'Matières', fuel: 'Combustible', buckets: 'Seaux', machines: 'Machines', reactor: 'Réacteur', power: 'Électricité & transport', safety: 'Sécurité & outils', fluids: 'Fluides', other: 'Divers', vanilla: 'Vanilla' },
      block: 'Bloc', item: 'Objet', fluidK: 'Fluide', foot: 'Site généré depuis les sources du mod. Les textures Minecraft ne sont pas incluses dans le dépôt.', mb: 'mB', quick: 'Accès rapide',
      full: 'Plein écran', reactorsSub: 'MK1, MK2, MK3 : montage pas à pas, vue éclatée, coupe, couches, ports et barres.', explore: 'Explorer en 3D', clickOpen: 'Clic : ouvrir la fiche', plant: 'Centrale 3D', plantSub: 'Une centrale complète, du réacteur aux machines. Survole un bloc pour son nom, clique pour sa fiche. Les numéros suivent l’ordre de montage.',
      flows: 'Flux animés', labelsT: 'Repères', stepsT: 'Étapes de la centrale', machinesT: 'Salle des machines', machinesSub: 'Toutes les machines aux 3 paliers. Clique une machine : recette, procédés et interface.',
      families: 'Familles de machines', processes: 'Procédés', gui: 'Interface', crafts: 'Crafts', craftsSub: 'Toutes les recettes d’établi et de four, lues dans ModRecipes.java. Filtre par résultat ou ingrédient.',
      filterCraft: 'Résultat ou ingrédient…', buildT: 'Montage', layers: 'Couches', allLayers: 'toutes', animate: 'Animer', viewT: 'Vue',
      hoverHelp: 'Survole un bloc pour son nom, clique pour ouvrir sa fiche.',
      buildSteps: ['1. Les 8 coins en blocs de coque.', '2. Les 12 arêtes, toujours en coque.', '3. Les faces ferment la cavité (air uniquement à l’intérieur).', '4. Le contrôleur au milieu d’une face verticale.', '5. Les équipements du palier : séparateur (MK2) au-dessus, pressuriseur au-dessus et récupérateur de corium en dessous (MK3).', '6. Ports et verre sur les faces, à l’intérieur du cadre.'],
      steps: { s1: 'Cuve et contrôleur. Le verre laisse voir les barres.', s2: 'Sort la vapeur vers la turbine par tuyau.', s3: 'Choisis-la selon le débit de vapeur du réacteur.', s4: 'Transmet la rotation à l’alternateur.', s5: 'Bobine cuivre 90 %, électrum 95 %, supraconducteur 99 %.', s6: 'Porte le courant vers la sous-station.', s7: 'Rendement 98 %. Le câble BT se branche après elle.', s8: 'Alimente les machines et les batteries.', s9: 'Batterie : 1 000 000 RF, jusqu’à 10 000 RF/t.', s10: 'Condense la vapeur détendue de la turbine (tuyau ou contact).', s11: 'Blocs reliés entre eux et au condenseur pour le refroidir.', s12: '1 mB d’eau déminéralisée pour 1 000 mB de vapeur, renvoyée au port d’eau.' },
      chapterN: 'Chapitre', of: 'sur', backHome: 'Accueil', prevCh: '← Précédent', nextCh: 'Chapitre suivant →', firstMk1: 'Premier démarrage', firstMk1Sub: 'Ton premier MK1, étape par étape.',
      pipeT: 'Du minerai au réseau électrique', pipeSub: 'Toutes les machines existent en MK1, MK2 et MK3.', fuelL: 'Combustible', energyL: 'Énergie', summary: 'Sommaire', chaptersN: 'chapitres', compare: 'MK1, MK2 ou MK3 ?', explore3d: 'Explorer en 3D',
      stOres: 'minerais', stMach: 'machines × paliers', stReact: 'réacteurs multiblocs', stFluids: 'fluides animés', readCh: 'Lire le chapitre', nebEyebrow: 'Matériau fictif · End',
      guide: 'Guide', guideCta: 'Tu découvres le mod ? Suis le guide en 13 étapes', guideSub: 'Miner, la chimie, le combustible, le réacteur, le courant, la sécurité : dans l’ordre, en 3D, avec chaque craft animé.', howGet: 'Comment l’obtenir', expandAll: 'Tout déplier', collapseAll: 'Replier', basics: 'Matières de base nécessaires :', otherWay: 'Autre façon de l’obtenir',
      leaf: { vanilla: 'Vanilla', mine: 'À miner', reactor: 'Sort du réacteur', other: 'Base' },
      flowNames: { steam: 'Vapeur', exhaust: 'Vapeur détendue', water: 'Eau déminéralisée', heat: 'Chaleur', rot: 'Rotation', hv: 'Haute tension', lv: 'Basse tension' },
    },
    en: { home: 'Home', manual: 'Manual', objects: 'Items', reactors: '3D Reactors', interfaces: 'Interfaces', search: 'Search…',
      heroSub: 'Forge 1.10.2 mod: MK1, MK2 and MK3 nuclear reactors, uranium chemistry, fuel cycle and a full power plant.',
      openManual: 'Open the manual', allObjects: 'All items', viewReactors: 'Reactors in 3D', tiers: 'Three reactor tiers',
      chains: 'Production chains', chainsSub: 'Taken from the manual processes: input → machine → output.', sections: 'The manual',
      interior: 'Max interior', output: 'Output', drag: 'Left: rotate · Right / Shift: pan · Wheel / pinch: zoom · Double-click: recenter', chapters: 'Chapters', page: 'page',
      prev: '← Previous', next: 'Next →', recipes: 'Crafting & smelting recipes', usedIn: 'Used in', craftedBy: 'Crafting', appears: 'In the manual',
      noRecipe: 'No crafting recipe: see the machine process or mining.', all: 'All', filter: 'Filter by name…', objectsCount: 'items',
      active: 'Running', facing: 'Facing', tier: 'Tier', connections: 'Connections', fluid: 'Fluid', results: 'Results', noResult: 'No result.',
      objectsRes: 'Items', textRes: 'In the manual', shapeless: 'Shapeless', smelt: 'Furnace', crafting: 'Crafting', anyOf: 'Any of', machine: 'Machine',
      explode: 'Exploded view', cut: 'Cutaway', cutNone: 'None', ports: 'Ports', glass: 'Glass', rods: 'Rods', steam: 'Steam', water: 'Water', insertion: 'Control rods',
      dims: 'Interior', positions: 'casing positions', cavity: 'air blocks', reset: 'Recenter', rot: 'Auto rotate', illus: 'Rods and fluid are illustrative, not the simulation.',
      limit: 'Limit per axis', range: 'Range', guis: 'In-game interfaces', guiSub: 'Screen mockups in the mod’s copper style.', open3d: 'Open in 3D', noGL: 'WebGL unavailable: static preview.',
      cats: { ores: 'Ores', materials: 'Materials', fuel: 'Fuel', buckets: 'Buckets', machines: 'Machines', reactor: 'Reactor', power: 'Power & transport', safety: 'Safety & tools', fluids: 'Fluids', other: 'Misc', vanilla: 'Vanilla' },
      block: 'Block', item: 'Item', fluidK: 'Fluid', foot: 'Site generated from the mod sources. Minecraft textures are not part of the repository.', mb: 'mB', quick: 'Quick access',
      full: 'Fullscreen', reactorsSub: 'MK1, MK2, MK3: step-by-step assembly, exploded view, cutaway, layers, ports and rods.', explore: 'Explore in 3D', clickOpen: 'Click: open the page', plant: '3D power plant', plantSub: 'A complete plant, from the reactor to the machines. Hover a block for its name, click for its page. Numbers follow the build order.',
      flows: 'Animated flows', labelsT: 'Markers', stepsT: 'Power plant steps', machinesT: 'Machine hall', machinesSub: 'Every machine in 3 tiers. Click a machine: recipe, processes and interface.',
      families: 'Machine families', processes: 'Processes', gui: 'Interface', crafts: 'Crafting', craftsSub: 'Every crafting and smelting recipe, read from ModRecipes.java. Filter by result or ingredient.',
      filterCraft: 'Result or ingredient…', buildT: 'Assembly', layers: 'Layers', allLayers: 'all', animate: 'Animate', viewT: 'View',
      hoverHelp: 'Hover a block for its name, click to open its page.',
      buildSteps: ['1. The 8 corners in casing blocks.', '2. The 12 edges, always casing.', '3. Faces close the cavity (only air inside).', '4. The controller in the middle of a vertical face.', '5. Tier equipment: separator (MK2) above, pressurizer above and core catcher below (MK3).', '6. Ports and glass on the faces, inside the frame.'],
      steps: { s1: 'Vessel and controller. Glass shows the rods.', s2: 'Sends steam to the turbine through a pipe.', s3: 'Pick it for the reactor steam flow.', s4: 'Carries rotation to the alternator.', s5: 'Copper coil 90 %, electrum 95 %, superconductor 99 %.', s6: 'Carries power to the substation.', s7: '98 % efficiency. LV cable goes after it.', s8: 'Feeds machines and batteries.', s9: 'Battery: 1,000,000 RF, up to 10,000 RF/t.', s10: 'Condenses the turbine exhaust steam (pipe or contact).', s11: 'Blocks linked together and to the condenser to cool it.', s12: '1 mB of demineralized water per 1,000 mB of steam, back to the water port.' },
      chapterN: 'Chapter', of: 'of', backHome: 'Home', prevCh: '← Previous', nextCh: 'Next chapter →', firstMk1: 'First start', firstMk1Sub: 'Your first MK1, step by step.',
      pipeT: 'From ore to the power grid', pipeSub: 'Every machine comes in MK1, MK2 and MK3.', fuelL: 'Fuel', energyL: 'Power', summary: 'Contents', chaptersN: 'chapters', compare: 'MK1, MK2 or MK3?', explore3d: 'Explore in 3D',
      stOres: 'ores', stMach: 'machines × tiers', stReact: 'multiblock reactors', stFluids: 'animated fluids', readCh: 'Read the chapter', nebEyebrow: 'Fictional material · End',
      guide: 'Guide', guideCta: 'New to the mod? Follow the 13-step guide', guideSub: 'Mining, chemistry, fuel, reactor, power, safety: in order, in 3D, with every recipe animated.', howGet: 'How to get it', expandAll: 'Expand all', collapseAll: 'Collapse', basics: 'Base materials needed:', otherWay: 'Another way to get it',
      leaf: { vanilla: 'Vanilla', mine: 'Mine it', reactor: 'From the reactor', other: 'Base' },
      flowNames: { steam: 'Steam', exhaust: 'Exhaust steam', water: 'Demineralized water', heat: 'Heat', rot: 'Rotation', hv: 'High voltage', lv: 'Low voltage' },
    },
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
  /** Texte dont les chiffres passent en VT323 (Pixelify confond 5/S et 2/8). */
  function dg(txt) { return String(txt).split(/(\d+)/).map(function (p, i) { return i % 2 ? h('span', { class: 'd' }, p) : p; }).filter(function (p) { return p !== ''; }); }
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

  function recipesFor(id) { return NR.recipes.filter(function (r) { return r.out.id === id; }); }
  function recipesUsing(id) { return NR.recipes.filter(function (r) { return r.grid.some(function (c) { return c && c.alt.indexOf(id) >= 0; }); }); }

  // ------------------------------------------------------------------ animations (crafts, procédés)
  /** Moteur unique : chaque élément animé a une durée de cycle et apply(t) idempotent ; seuls les éléments visibles tournent.
   *  Survol = pause sur l'état complet (pour lire la recette). */
  var REDUCE = !!(window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches);
  var anims = [];
  var animIO = 'IntersectionObserver' in window ? new IntersectionObserver(function (es) {
    es.forEach(function (e) { var a = e.target.__anim; if (a) { if (e.isIntersecting && !a.vis) a.t0 = performance.now(); a.vis = e.isIntersecting; } });
  }, { rootMargin: '60px' }) : null;
  function animTick(now) {
    for (var i = anims.length - 1; i >= 0; i--) {
      var a = anims[i];
      if (!a.el.isConnected) { if (a.seen) { anims.splice(i, 1); if (animIO) animIO.unobserve(a.el); } continue; }
      a.seen = true;
      if (a.vis && !a.hold) a.apply((now - a.t0) % a.len);
    }
    requestAnimationFrame(animTick);
  }
  requestAnimationFrame(animTick);
  function animate(el, len, apply, full) {
    var a = { el: el, len: len, apply: apply, vis: !animIO, t0: performance.now(), full: full };
    el.__anim = a;
    if (REDUCE) { apply(full); return el; }
    apply(0);
    anims.push(a); if (animIO) animIO.observe(el);
    el.addEventListener('mouseenter', function () { a.hold = true; apply(full); });
    el.addEventListener('mouseleave', function () { a.hold = false; a.t0 = performance.now() - full; });
    return el;
  }
  function cls(el, c, on) { if (el.classList.contains(c) !== on) el.classList.toggle(c, on); }
  function clamp01(x) { return x < 0 ? 0 : x > 1 ? 1 : x; }
  function mcArrow() { return h('span', { class: 'mcar' }, h('i')); }

  /** Établi / four animé : les ingrédients tombent un par un, la flèche se remplit, le résultat apparaît. */
  function craftGrid(r) {
    var smelt = r.type === 'smelting', out = r.out, ings = [], left, flame = null;
    if (smelt) {
      var inp = ingSlot(r.grid[4]); inp.classList.add('ing'); ings.push(inp);
      var fuel = slot('minecraft:coal', 0); fuel.classList.add('fuel');
      flame = h('span', { class: 'flame' }, h('i'));
      left = h('div', { class: 'furnace' }, inp, flame, fuel);
    } else {
      left = h('div', { class: 'grid' }, r.grid.map(function (c) { var s = ingSlot(c); if (c) { s.classList.add('ing'); ings.push(s); } return s; }));
    }
    var ar = mcArrow(), o = slot(out.id, out.n);
    o.classList.add('outs');
    var kind = smelt ? t('smelt') : (r.shapeless ? t('shapeless') : t('crafting'));
    var el = h('div', { class: 'craft anim' + (smelt ? ' smelt' : '') }, left, ar,
      h('div', { class: 'out' }, o, h('small', null, NRI.icon(smelt ? 'minecraft:furnace' : 'minecraft:crafting_table', 16), ' ', kind)));
    var st = 250, gap = smelt ? 0 : 150, tA = st + Math.max(0, ings.length - 1) * gap + 380, dur = smelt ? 1700 : 900, tO = tA + dur, len = tO + 2600;
    var fill = ar.firstChild, fi = flame && flame.firstChild;
    return animate(el, len, function (tm) {
      var end = tm > len - 330;
      ings.forEach(function (s, k) { cls(s, 'in', tm >= st + k * gap && !end); });
      var p = clamp01((tm - tA) / dur);
      fill.style.width = (end ? 0 : p * 100) + '%';
      if (fi) fi.style.height = (tm < tA - 200 || end ? 0 : 100 - 70 * p) + '%';
      cls(o, 'in', tm >= tO && !end);
      cls(el, 'done', tm >= tO && tm < tO + 700);
    }, tO + 300);
  }

  function parseRef(x) { var parts = x.split('|'), m = /^(.*?)\*(\d+)$/.exec(parts[0]); return { id: m ? m[1] : parts[0], n: m ? +m[2] : 1, label: parts[1] || '' }; }
  /** Fluide derrière un id de seau (couleur moyenne de sa texture, calculée au build). */
  function fluidOf(id) {
    if (id === 'minecraft:water_bucket') return { color: '#3f76e4', name: lang === 'fr' ? 'Eau' : 'Water' };
    var f = NR.items[id.replace(/_bucket$/, '')];
    return f && f.kind === 'fluid' ? { color: f.color || '#888', name: f[lang] } : null;
  }

  /** Procédé animé : entrées aspirées, machine en marche (FE + progression), cuves en mB qui se vident / se remplissent, sorties. */
  function processFlow(p) {
    var ins = [], outs = [];
    function group(list, isOut) {
      return h('div', { class: 'grp ' + (isOut ? 'gout' : 'gin') }, list.map(function (x) {
        var r = parseRef(x), href = objHref(r.id), fl = fluidOf(r.id), vis, fillEl = null;
        var label = r.label ? r.label.replace('mB', t('mb')) : nm(r.id);
        if (fl) {
          fillEl = h('i', { style: { background: fl.color } });
          vis = h('span', { class: 'tank' }, fillEl, h('b'));
          label = h('span', null, h('small', null, fl.name), r.label ? r.label.replace('mB', t('mb')) : '');
        } else vis = h('span', { class: 'slot' }, NRI.icon(r.id, 40), r.n > 1 ? h('span', { class: 'n' }, r.n) : null);
        var e = h(href ? 'a' : 'div', { class: 'it' + (fl ? ' fl' : ''), href: href, 'data-tip': tipOf(r.id) }, vis, h('span', null, label));
        (isOut ? outs : ins).push({ el: e, fill: fillEl });
        return e;
      }));
    }
    var mh = objHref(p.machine);
    var prog = h('i');
    var mach = h(mh ? 'a' : 'div', { class: 'mach', href: mh, 'data-tip': tipOf(p.machine) }, h('span', { class: 'bolt' }, 'FE'), NRI.icon(p.machine, 48), h('span', null, nm(p.machine)), h('span', { class: 'mprog' }, prog));
    function pipe() { return h('span', { class: 'arrow pipe' }, h('i'), h('i'), h('i')); }
    var a1 = pipe(), a2 = pipe();
    var el = h('div', { class: 'flow anim' }, group(p['in'], false), a1, mach, a2, group(p.out, true), p.note ? h('div', { class: 'note' }, p.note) : null);
    var tGo = 500, tW = 1000, tE = 3800, len = 6200;
    return animate(el, len, function (tm) {
      var still = tm === tE + 1000, end = tm > len - 350, w = clamp01((tm - tW) / (tE - tW));
      ins.forEach(function (x) {
        if (x.fill) x.fill.style.height = (still ? 100 : 100 - 100 * w) + '%';
        else cls(x.el, 'go', tm >= tGo && tm < tE + 200);
      });
      cls(a1, 'run', tm >= tGo - 200 && tm < tE - 400);
      cls(mach, 'on', tm >= tW && tm < tE);
      prog.style.width = (still ? 100 : tm >= tE ? 0 : w * 100) + '%';
      cls(a2, 'run', tm >= tE - 300 && tm < tE + 900);
      var o = clamp01((tm - tE) / 900);
      outs.forEach(function (x) {
        if (x.fill) x.fill.style.height = (end ? 0 : o * 100) + '%';
        else cls(x.el, 'in', tm >= tE + 150 && !end);
      });
    }, tE + 1000);
  }

  // ------------------------------------------------------------------ 3D
  /** Monte une vue 3D dans box : barre d'outils (plein écran, recentrer, rotation), aide, repli sans WebGL. */
  function mount3d(box, factory, fallbackId) {
    box.classList.add('stage');
    var help = h('div', { class: 'hint' }, t('drag'));
    var playBtn = h('button', { class: 'tb-btn', title: t('rot') }, '⏸');
    var bar = h('div', { class: 'tb' },
      playBtn,
      h('button', { class: 'tb-btn', title: t('reset'), onclick: function () { if (box.__v) box.__v.reset(); } }, '⟲'),
      h('button', { class: 'tb-btn', title: t('full'), onclick: function () { if (box.__v) box.__v.fullscreen(); } }, '⛶'));
    playBtn.addEventListener('click', function () {
      var v = box.__v; if (!v) return;
      v.stage.auto = !v.stage.auto; playBtn.textContent = v.stage.auto ? '⏸' : '▶';
    });
    box.appendChild(help); box.appendChild(bar);
    return Promise.resolve(V.ready()).then(function () { return factory(box); }).then(function (v) {
      viewers.push(v); box.__v = v;
      playBtn.textContent = v.stage.auto ? '⏸' : '▶';
      return v;
    }).catch(function (e) {
      console.warn('3D indisponible', e);
      box.innerHTML = '';
      if (fallbackId) box.appendChild(h('div', { class: 'big-sprite' }, NRI.icon(fallbackId, 192)));
      box.appendChild(h('div', { class: 'hint' }, t('noGL')));
    });
  }

  /** Infobulle et clic sur un bloc d'une scène : nom + lien vers sa page. */
  function hover3d(box) {
    return function (cell) {
      var id = cell && (cell.id || MODID + ':' + cell.block);
      if (id && NR.items[id]) box.setAttribute('data-tip', nm(id) + (cell.note ? '\n' + cell.note : '\n' + t('clickOpen')));
      else box.removeAttribute('data-tip');
    };
  }
  function pick3d(cell) {
    var id = cell && (cell.id || MODID + ':' + cell.block);
    var href = id && objHref(id);
    if (href && NR.items[id]) location.hash = href;
  }

  function reactorBox(tier, extra, cls) {
    var box = h('div', { class: 'stage ' + (cls || '') });
    var opts = Object.assign({ tier: 'mk' + tier, dims: [3, 3, 3], onHover: hover3d(box), onPick: pick3d }, extra || {});
    mount3d(box, function (el) { return V.createReactorViewer(el, opts); });
    return box;
  }

  // ------------------------------------------------------------------ centrale électrique (diorama)
  var ALT = { mk1: 'alternator_copper', mk2: 'alternator_electrum', mk3: 'alternator_superconductor' };
  /** Centrale complète, coordonnées en blocs. Tracé conforme au chapitre « Produire du courant ». */
  function plantScene(mk) {
    var cells = [];
    var L = V.reactorLayout(mk, [3, 3, 3], { ports: 'plant', glass: true });
    L.cells.forEach(function (c) { cells.push({ block: c.block, props: c.props, pos: [c.x, c.y, c.z] }); });
    function C(block, x, y, z, extra) { var c = Object.assign({ block: block, pos: [x, y, z] }, extra || {}); cells.push(c); return cells.length - 1; }
    var on = { active: 'true', facing: 'east' };
    C('fluid_pipe', 5, 1, 1, { link: ['west'] }); C('fluid_pipe', 5, 0, 1); C('fluid_pipe', 6, 0, 1, { link: ['east'] });
    var iTurb = C('turbine_' + mk, 7, 0, 1);
    C('drive_shaft', 8, 0, 1, { link: ['west', 'east'] });
    var iAlt = C(ALT[mk], 9, 0, 1);
    C('hv_cable', 10, 0, 1, { link: ['west'] }); C('hv_cable', 11, 0, 1); C('hv_cable', 12, 0, 1, { link: ['east'] });
    var iSub = C('substation', 13, 0, 1);
    C('lv_cable', 14, 0, 1, { link: ['west'] }); C('lv_cable', 15, 0, 1, { link: ['north', 'east'] });
    C('lv_cable', 15, 0, 2, { link: ['east'] }); C('lv_cable', 15, 0, 3, { link: ['east'] });
    C('battery', 15, 0, 0);
    C('crusher_' + mk, 16, 0, 1, { props: on }); C('leacher_' + mk, 16, 0, 2, { props: on }); C('distiller_' + mk, 16, 0, 3, { props: on });
    C('condenser', 7, 0, 2);
    [[7, 0, 3], [8, 0, 3], [7, 1, 3], [8, 1, 3], [7, 2, 3], [8, 2, 3]].forEach(function (p) { C('cooling_tower', p[0], p[1], p[2]); });
    C('fluid_pipe', 7, 1, 2, { link: ['down'] }); C('fluid_pipe', 6, 1, 2); C('fluid_pipe', 6, 1, 3); C('fluid_pipe', 5, 1, 3, { link: ['west'] });
    var flows = [
      { k: 'steam', path: [[4.5, 1.5, 1.5], [5.5, 1.5, 1.5], [5.5, 0.5, 1.5], [7.5, 0.5, 1.5]], color: 0xf4f4f4, speed: 1.4 },
      { k: 'exhaust', path: [[7.5, 0.5, 1.5], [7.5, 0.5, 2.5]], color: 0x9aa7ad, speed: 0.8 },
      { k: 'water', path: [[7.5, 0.5, 2.5], [7.5, 1.5, 2.5], [6.5, 1.5, 2.5], [6.5, 1.5, 3.5], [4.5, 1.5, 3.5]], color: 0x3f76e4, speed: 1.2 },
      { k: 'heat', path: [[7.5, 0.5, 2.5], [7.5, 0.5, 3.5], [7.5, 3.3, 3.5]], color: 0xff8a5c, speed: 0.9, density: 1.6 },
      { k: 'heat', path: [[8.5, 0.5, 3.5], [8.5, 3.3, 3.5]], color: 0xff8a5c, speed: 0.7, density: 1.6 },
      { k: 'rot', path: [[7.5, 0.5, 1.5], [9.5, 0.5, 1.5]], color: 0xf29b38, speed: 1.6 },
      { k: 'hv', path: [[9.5, 0.5, 1.5], [13.5, 0.5, 1.5]], color: 0xffe14d, speed: 2.6 },
      { k: 'lv', path: [[13.5, 0.5, 1.5], [15.5, 0.5, 1.5], [16.5, 0.5, 1.5]], color: 0xff6a2f, speed: 1.8 },
      { k: 'lv', path: [[15.5, 0.5, 1.5], [15.5, 0.5, 0.5]], color: 0xff6a2f, speed: 1.2 },
      { k: 'lv', path: [[15.5, 0.5, 1.5], [15.5, 0.5, 3.5], [16.5, 0.5, 3.5]], color: 0xff6a2f, speed: 1.8 },
      { k: 'lv', path: [[15.5, 0.5, 2.5], [16.5, 0.5, 2.5]], color: 0xff6a2f, speed: 1.4 },
    ];
    var steps = [
      [1, 'reactor_controller_' + mk, [2.5, 5.7, 2.5], 's1'], [2, 'reactor_steam_port', [4.5, 2.4, 1.5], 's2'], [3, 'turbine_' + mk, [7.3, 1.8, 1.2], 's3'],
      [4, 'drive_shaft', [8.5, 1.2, 1.5], 's4'], [5, ALT[mk], [9.5, 1.6, 1.5], 's5'], [6, 'hv_cable', [11.5, 1.1, 1.5], 's6'],
      [7, 'substation', [13.5, 1.6, 1.5], 's7'], [8, 'lv_cable', [14.5, 1.1, 1.5], 's8'], [9, 'battery', [16.5, 1.6, 2.5], 's9'],
      [10, 'condenser', [8.3, 0.7, 2.6], 's10'], [11, 'cooling_tower', [8.5, 3.7, 3.5], 's11'], [12, 'reactor_water_port', [4.5, 2.4, 3.5], 's12'],
    ];
    return { cells: cells, flows: flows, steps: steps, floor: [-2, -2, 19, 6] };
  }

  function stepTxt(k) { return (T[lang].steps || {})[k] || ''; }

  function pageCentrale(mk) {
    mk = /^mk[123]$/.test(mk) ? mk : 'mk1';
    var sc = plantScene(mk);
    var box = h('div', { class: 'stage big' });
    var api = null;
    var show = { flows: true, labels: true };
    var labels = sc.steps.map(function (s) {
      return { pos: s[2], html: '<b>' + s[0] + '</b>', cls: 'num', tip: nm(MODID + ':' + s[1]), onClick: function () { var li = document.getElementById('step' + s[0]); if (li) { li.scrollIntoView({ block: 'nearest', behavior: 'smooth' }); flash(li); } } };
    });
    function flash(li) { li.classList.add('hot'); setTimeout(function () { li.classList.remove('hot'); }, 1200); }
    function cellIndexOf(block) { for (var i = 0; i < sc.cells.length; i++) if (sc.cells[i].block === block) return i; return -1; }
    mount3d(box, function (el) {
      return V.createSceneViewer(el, { cells: sc.cells, flows: sc.flows, labels: labels, floor: sc.floor, az: 150, elev: 34, frame: 7.6, speed: 4, onHover: hover3d(box), onPick: pick3d });
    }).then(function (v) { api = v; });
    var legend = h('ol', { class: 'steps' }, sc.steps.map(function (s) {
      var id = MODID + ':' + s[1];
      var li = h('li', { id: 'step' + s[0] }, h('span', { class: 'num' }, s[0]), h('a', { href: objHref(id) }, NRI.icon(id, 32)),
        h('div', null, h('b', null, nm(id)), h('div', { class: 'dim' }, stepTxt(s[3]))));
      li.addEventListener('mouseenter', function () { var i = cellIndexOf(s[1]); if (api && i >= 0) api.select(i); });
      li.addEventListener('mouseleave', function () { if (api) api.select(-1); });
      return li;
    }));
    var swatches = h('div', { class: 'swatches' }, [['steam', '#f4f4f4'], ['exhaust', '#9aa7ad'], ['water', '#3f76e4'], ['heat', '#ff8a5c'], ['rot', '#f29b38'], ['hv', '#ffe14d'], ['lv', '#ff6a2f']].map(function (s) {
      return h('span', null, h('i', { style: { background: s[1] } }), (T[lang].flowNames || {})[s[0]]);
    }));
    function tog(label, key, fn) {
      var c = h('input', { type: 'checkbox', checked: true });
      c.addEventListener('change', function () { show[key] = c.checked; fn(c.checked); });
      return h('label', null, c, label);
    }
    var tabs = h('div', { class: 'row' }, [1, 2, 3].map(function (k) { return h('a', { class: 'btn' + ('mk' + k === mk ? ' on' : ''), href: '#/centrale/mk' + k }, 'MK' + k); }));
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, NRI.icon(MODID + ':turbine_' + mk, 28), t('plant') + ' · ' + mk.toUpperCase()),
      h('p', { class: 'dim' }, t('plantSub')),
      h('div', { class: 'row' }, tabs, h('span', { class: 'grow' }),
        tog(t('flows'), 'flows', function (v) { if (api) api.showFlows(v); }), tog(t('labelsT'), 'labels', function (v) { if (api) api.showLabels(v); })),
      h('div', { style: { height: '10px' } }), box, swatches));
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, t('stepsT')), legend,
      h('a', { class: 'btn wood', href: '#/c/power' }, chapter('power') ? chapter('power').title : 'power')));
  }

  // ------------------------------------------------------------------ salle des machines
  var FAMILIES = ['crusher', 'leacher', 'converter', 'centrifuge', 'sinter', 'pool', 'purex', 'distiller', 'mixer', 'foundry'];
  /** Chaîne du Nébrium : le chapitre la décrit en texte (valeurs recopiées du manuel), pas en schéma. page = page du chapitre. */
  var EXTRA_PROCS = [
    { p: { 'in': [MODID + ':raw_nebrium'], machine: MODID + ':crusher_mk1', out: [MODID + ':nebrium_dust*2'] }, c: 'nebrium', page: 2 },
    { p: { 'in': [MODID + ':nebrium_dust'], machine: MODID + ':foundry_mk1', out: [MODID + ':molten_nebrium_bucket|250 mB'] }, c: 'nebrium', page: 2 },
    { p: { 'in': [MODID + ':molten_nebrium_bucket|1000 mB'], machine: MODID + ':centrifuge_mk3', out: [MODID + ':enriched_nebrium_bucket|100 mB', MODID + ':depleted_nebrium_bucket|900 mB'] }, c: 'nebrium', page: 2 },
    { p: { 'in': [MODID + ':demineralized_water_bucket|1000 mB', MODID + ':depleted_nebrium_bucket|1000 mB'], machine: MODID + ':mixer_mk1', out: [MODID + ':boric_acid_bucket|1000 mB'] }, c: 'nebrium', page: 3 },
  ];
  function famName(f) { return nm(MODID + ':' + f + '_mk1').replace(/\s*MK ?1\s*$/i, ''); }
  function processesOf(family) {
    var out = [];
    manual().chapters.forEach(function (c) {
      var page = 1;
      c.entries.forEach(function (e) {
        if (e.pagebreak) page++;
        if (e.process && bare(e.process.machine).replace(/_mk\d$/, '') === family) out.push({ p: e.process, c: c.id, page: page });
      });
    });
    EXTRA_PROCS.forEach(function (x) { if (bare(x.p.machine).replace(/_mk\d$/, '') === family) out.push(x); });
    return out;
  }

  function pageMachines(sel) {
    var cur = /^([a-z]+)_mk([123])$/.exec(sel || '') || [null, 'crusher', '1'];
    var cells = [], labels = [];
    FAMILIES.forEach(function (f, i) {
      var cx = (2 - i % 3) * 6, cz = (2 - Math.floor(i / 3)) * 4.5;
      [1, 2, 3].forEach(function (k) {
        cells.push({ block: f + '_mk' + k, props: { active: 'true', facing: 'north' }, pos: [cx + (3 - k) * 1.6, 0, cz], fam: f, tier: k });
        labels.push({ pos: [cx + (3 - k) * 1.6 + 0.5, 1.05, cz + 0.5], html: String(k), cls: 'tier mk' + k });
      });
      labels.push({ pos: [cx + 2.1, 1.75, cz + 0.5], html: esc(famName(f)), cls: 'name' });
    });
    var box = h('div', { class: 'stage big' });
    var side = h('div', { class: 'machine-side' });
    var api = null;
    function select(f, k) {
      cur = [null, f, String(k)];
      var id = MODID + ':' + f + '_mk' + k;
      side.innerHTML = '';
      side.appendChild(h('div', { class: 'row' }, NRI.icon(id, 48), h('div', null, h('h2', { style: { margin: 0 } }, nm(id)), h('span', { class: 'tag mk' + k }, 'MK' + k), ' ', h('a', { href: objHref(id) }, t('open3d') + ' →'))));
      side.appendChild(h('div', { class: 'row', style: { margin: '10px 0' } }, [1, 2, 3].map(function (n) {
        return h('button', { class: 'btn small' + (n === +k ? ' on' : ''), onclick: function () { select(f, n); hl(f, n); } }, 'MK' + n);
      })));
      side.appendChild(h('h3', null, t('craftedBy')));
      side.appendChild(h('div', { class: 'recipes' }, recipesFor(id).map(craftGrid)));
      var ps = processesOf(f);
      if (ps.length) {
        side.appendChild(h('h3', null, t('processes')));
        ps.forEach(function (x) { side.appendChild(processFlow(x.p)); side.appendChild(h('a', { class: 'dim small-link', href: '#/c/' + x.c + '/' + x.page }, '↳ ' + chapter(x.c).title + ' · ' + t('page') + ' ' + x.page)); });
      }
      if (NR.gui.indexOf(f + '.png') >= 0) {
        side.appendChild(h('h3', null, t('gui')));
        side.appendChild(h('img', { class: 'gui-shot', src: 'img/gui/' + f + '.png', alt: famName(f) }));
      }
      try { history.replaceState(null, '', '#/machines/' + f + '_mk' + k); } catch (e) { /* file:// */ }
    }
    function hl(f, k) { for (var i = 0; i < cells.length; i++) if (cells[i].fam === f && cells[i].tier === +k) { if (api) api.select(i); return; } }
    mount3d(box, function (el) {
      return V.createSceneViewer(el, { cells: cells, labels: labels, az: 160, elev: 40, auto: false, frame: 9.4, floor: [-1.5, -6.5, 17.2, 11.5], onHover: hover3d(box), onPick: function (c) { select(c.fam, c.tier); } });
    }).then(function (v) { api = v; hl(cur[1], cur[2]); });
    var cards = h('div', { class: 'cards' }, FAMILIES.map(function (f) {
      return h('a', { class: 'card', href: '#/machines/' + f + '_mk1', onclick: function (e) { e.preventDefault(); select(f, 1); hl(f, 1); window.scrollTo({ top: 0, behavior: 'smooth' }); } }, NRI.icon(MODID + ':' + f + '_mk1', 40), h('span', { class: 'nm' }, famName(f), h('small', null, processesOf(f).length + ' ' + t('processes').toLowerCase())));
    }));
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, NRI.icon(MODID + ':centrifuge_mk2', 28), t('machinesT')), h('p', { class: 'dim' }, t('machinesSub')),
      h('div', { class: 'machines-layout' }, box, side)));
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, t('families')), cards));
    select(cur[1], cur[2]);
  }

  // ------------------------------------------------------------------ crafts
  function pageCrafts(cat) {
    var input = h('input', { class: 'filter', type: 'search', placeholder: t('filterCraft') });
    var list = h('div', { class: 'recipes' }), count = h('span', { class: 'dim' });
    var cats = CAT_ORDER.filter(function (c) { return NR.recipes.some(function (r) { var it = NR.items[r.out.id]; return it && it.cat === c; }); });
    function paint() {
      var q = fold(input.value);
      var rs = NR.recipes.filter(function (r) {
        var it = NR.items[r.out.id] || {};
        if (cat && it.cat !== cat) return false;
        if (!q) return true;
        var txt = nm(r.out.id) + ' ' + r.grid.filter(Boolean).map(function (c) { return c.alt.map(nm).join(' ') + ' ' + (c.ore || ''); }).join(' ');
        return fold(txt).indexOf(q) >= 0;
      });
      list.innerHTML = '';
      rs.forEach(function (r) { list.appendChild(craftGrid(r)); });
      count.textContent = rs.length + ' / ' + NR.recipes.length;
    }
    input.addEventListener('input', paint);
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, NRI.icon('minecraft:crafting_table', 28), t('crafts')),
      h('p', { class: 'dim' }, t('craftsSub')),
      h('div', { class: 'chips' }, h('a', { class: 'btn small' + (!cat ? ' on' : ''), href: '#/crafts' }, t('all')),
        cats.map(function (c) { return h('a', { class: 'btn small' + (cat === c ? ' on' : ''), href: '#/crafts/' + c }, t('cats')[c]); })),
      h('div', { class: 'row' }, input, count), h('div', { style: { height: '10px' } }), list));
    paint();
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
      else if (e.text && e.link) el = linkRow(e.text, e.link);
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

  function linkRow(text, link) {
    var m = /^(\d+)\.\s*(.*)$/.exec(text), ch = chapter(link);
    return h('a', { class: 'lrow', href: '#/c/' + link }, m ? h('span', { class: 'n' }, m[1]) : h('span', { class: 'n' }, ch ? NRI.icon(ch.icon, 28) : null),
      m && ch ? NRI.icon(ch.icon, 32) : null, h('span', { class: 't' }, m ? m[2] : text));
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
    var toc = h('details', { class: 'toc panel' }, h('summary', null, t('summary')), chs.map(function (x, i) {
      return h('a', { href: '#/c/' + x.id, class: x === c ? 'on' : '', 'aria-current': x === c ? 'page' : null }, NRI.icon(x.icon, 24), h('span', { class: 'k' }, pad2(i + 1)), x.title);
    }));
    toc.open = !(window.matchMedia && window.matchMedia('(max-width:900px)').matches);
    var head = h('header', { class: 'chead' }, h('span', { class: 'ibox' }, NRI.icon(c.icon, 48)),
      h('div', { style: { minWidth: 0 } }, h('div', { class: 'eyebrow' }, t('chapterN') + ' ' + pad2(idx + 1) + ' / ' + chs.length), h('h1', null, dg(c.title))));
    var pager = h('nav', { class: 'pager' },
      idx > 0 ? h('a', { href: '#/c/' + chs[idx - 1].id }, h('small', null, t('prevCh')), chs[idx - 1].title) : h('a', { href: '#/' }, h('small', null, '← ' + t('backHome')), 'New Reactors'),
      idx < chs.length - 1 ? h('a', { class: 'nx', href: '#/c/' + chs[idx + 1].id }, h('small', null, t('nextCh')), chs[idx + 1].title) : null);
    var body = h('article', { style: { minWidth: 0 } }, head, renderEntries(c, c.entries), pager);
    app.appendChild(h('div', { class: 'layout' }, toc, body));
    if (pg > 1) setTimeout(function () { var p = document.getElementById('p' + pg); if (p) p.scrollIntoView(); }, 60);
  }
  function pad2(n) { return (n < 10 ? '0' : '') + n; }

  // ------------------------------------------------------------------ accueil
  var TIER_KIND = { fr: { mk1: 'Graphite-eau', mk2: 'REB', mk3: 'EPR' }, en: { mk1: 'Graphite-water', mk2: 'BWR', mk3: 'EPR' } };
  var CHAIN = [['uranium_ore', 0], ['crusher_mk1', 0], ['leacher_mk1', 0], ['converter_mk1', 0], ['centrifuge_mk1', 0], ['sinter_mk1', 0], ['uo2_fuel_assembly', 0],
    ['reactor_controller_mk1', 1], ['turbine_mk1', 1], ['alternator_copper', 1], ['substation', 1]];
  var CH_COLOR = { start: 'var(--cu-hi)', reactor_mk1: 'var(--mk1)', reactor_mk2: 'var(--mk2)', reactor_mk3: 'var(--mk3)', nebrium: 'var(--nebrium)' };

  function pageHome() {
    var m = manual(), items = Object.keys(NR.items).map(function (k) { return NR.items[k]; });
    var count = function (f) { return items.filter(f).length; };

    // héros : texte + aperçu des paliers
    var cur = 'mk1', shot = h('img', { alt: '' }), meta = h('div', { class: 'tmeta' }), tabs = h('div', { class: 'ttabs', role: 'tablist' });
    function showTier(mk) {
      cur = mk;
      var r = NR.rules.tiers[mk];
      shot.src = 'img/renders/reactor_' + mk + '.png'; shot.alt = mk.toUpperCase();
      meta.className = 'tmeta ' + mk; meta.innerHTML = '';
      add(meta, [h('b', null, dg(mk.toUpperCase() + ' · ' + TIER_KIND[lang][mk])), h('span', null, t('interior') + ' ' + r.maxDim + '³ · ' + fmt(r.minRf) + '–' + fmt(r.maxRf) + ' RF/t')]);
      [].forEach.call(tabs.children, function (b) { var on = b.getAttribute('data-mk') === mk; b.classList.toggle('on', on); b.setAttribute('aria-selected', on); });
      link.href = '#/reacteur/' + mk;
    }
    ['mk1', 'mk2', 'mk3'].forEach(function (mk) { tabs.appendChild(h('button', { class: 'ttab ' + mk, role: 'tab', 'data-mk': mk, onclick: function () { showTier(mk); } }, dg(mk.toUpperCase()))); });
    var link = h('a', { class: 'btn small', style: { marginTop: '12px' } }, t('explore3d') + ' →');
    var hero = h('section', { class: 'hero' },
      h('div', { class: 'hero-txt' },
        h('div', { class: 'row', style: { gap: '8px' } }, h('span', { class: 'pill cu' }, 'Forge 1.10.2'), h('span', { class: 'pill' }, 'FR · EN')),
        h('h1', null, m.title),
        h('p', { class: 'lead' }, m.intro + ' ' + t('heroSub')),
        h('div', { class: 'row' }, h('a', { class: 'btn wood', href: '#/c/' + m.chapters[0].id }, t('openManual') + ' →'), h('a', { class: 'btn', href: '#/guide' }, t('guide')), h('a', { class: 'btn', href: '#/objets' }, t('allObjects'))),
        h('div', { class: 'stats' },
          stat(count(function (i) { return i.cat === 'ores' && i.kind === 'block'; }), t('stOres')),
          stat(FAMILIES.length + '×3', t('stMach')), stat(3, t('stReact')), stat(count(function (i) { return i.kind === 'fluid'; }), t('stFluids')))),
      h('div', { class: 'hero-vis' }, h('div', { class: 'screen' }, h('div', { class: 'in' }, tabs, h('div', { class: 'tshot' }, shot), meta, link))));
    showTier(cur);
    app.appendChild(hero);
    app.appendChild(h('a', { class: 'cta', href: '#/guide' }, NRI.icon(MODID + ':engineer_manual', 48), h('span', null, h('b', null, t('guideCta')), h('small', null, t('guideSub'))), h('span', { class: 'go' }, '▶')));

    // premier démarrage : liens numérotés du chapitre 1
    var start = m.chapters[0], links = [];
    for (var i = 0; i < start.entries.length && !start.entries[i].pagebreak; i++) if (start.entries[i].link) links.push(start.entries[i]);
    var intro = start.entries.filter(function (e) { return e.text && !e.link; })[0];
    if (links.length) app.appendChild(h('section', { class: 'sec' },
      h('div', { class: 'sec-hd' }, h('div', null, h('div', { class: 'eyebrow' }, start.title), h('h2', null, dg((start.entries[0].h || t('firstMk1'))))), intro ? h('p', null, intro.text) : null),
      h('ol', { class: 'steps5' }, links.map(function (e) {
        var mm = /^(\d+)\.\s*(.*)$/.exec(e.text), ch = chapter(e.link);
        return h('li', null, h('a', { href: '#/c/' + e.link }, h('span', { class: 'row', style: { justifyContent: 'space-between' } }, h('span', { class: 'n' }, pad2(mm ? +mm[1] : 0)), ch ? NRI.icon(ch.icon, 32) : null), h('span', { class: 't' }, mm ? mm[2] : e.text)));
      }))));

    // chaîne de production
    var pc = h('div', { class: 'pchain' });
    CHAIN.forEach(function (c, i) {
      var id = MODID + ':' + c[0]; if (!NR.items[id]) return;
      if (pc.children.length) pc.appendChild(h('span', { class: 'parr', 'aria-hidden': 'true' }));
      pc.appendChild(h('a', { class: 'pnode' + (c[1] ? ' en' : ''), href: objHref(id), 'data-tip': tipOf(id) }, NRI.icon(id, 48), nm(id).replace(/\s*MK ?1$/, '')));
    });
    app.appendChild(h('section', { class: 'sec' }, h('div', { class: 'sec-hd' }, h('div', null, h('div', { class: 'eyebrow' }, t('chains')), h('h2', null, t('pipeT')))),
      h('div', { class: 'panel', style: { marginBottom: 0 } }, pc, h('div', { class: 'plegend' }, h('span', null, h('i'), t('fuelL')), h('span', null, h('i', { class: 'en' }), t('energyL')), h('span', null, t('pipeSub'))))));

    app.appendChild(h('section', { class: 'sec' }, h('div', { class: 'sec-hd' }, h('div', null, h('div', { class: 'eyebrow' }, t('explore')), h('h2', null, t('quick')))), exploreCards(true)));

    // sommaire
    app.appendChild(h('section', { class: 'sec' }, h('div', { class: 'sec-hd' }, h('div', null, h('div', { class: 'eyebrow' }, t('sections')), h('h2', null, dg(m.chapters.length + ' ' + t('chaptersN'))))),
      h('div', { class: 'cards' }, m.chapters.map(function (c, i) {
        return h('a', { class: 'card chcard', href: '#/c/' + c.id, style: { '--c': CH_COLOR[c.id] || 'var(--line2)' } }, h('span', { class: 'ibox', style: { width: '40px', height: '40px' } }, NRI.icon(c.icon, 32)),
          h('span', { class: 'nm' }, h('span', { class: 'k' }, t('chapterN') + ' ' + pad2(i + 1)), c.title));
      }))));

    // comparatif des paliers
    var G = GUIDE[lang], pur = { mk1: ['85 %', '2 %'], mk2: ['98 %', '5 %'], mk3: ['99,99 %', '20 %'] }, rows = G.tiersRows;
    var MKS = ['mk1', 'mk2', 'mk3'];
    function trow(label, f, num) { return h('tr', null, h('th', { scope: 'row' }, label), MKS.map(function (mk) { return h('td', { class: num ? 'num' : null }, f(mk)); })); }
    app.appendChild(h('section', { class: 'sec', id: 'paliers' }, h('div', { class: 'sec-hd' }, h('div', null, h('div', { class: 'eyebrow' }, t('tiers')), h('h2', null, dg(t('compare'))))),
      h('div', { class: 'tbl' }, h('table', { class: 'cmp' },
        h('thead', null, h('tr', null, h('th', { scope: 'col', style: { width: '22%' } }), MKS.map(function (mk) { return h('th', { scope: 'col', class: mk, style: { width: '26%' } }, h('a', { href: '#/reacteur/' + mk, style: { color: 'inherit' } }, dg(mk.toUpperCase()))); }))),
        h('tbody', null,
          trow(lang === 'fr' ? 'Filière' : 'Type', function (mk) { return TIER_KIND[lang][mk]; }),
          trow(rows[1], function (mk) { var d = NR.rules.tiers[mk].maxDim; return d + ' × ' + d + ' × ' + d; }, true),
          trow(rows[2], function (mk) { var r = NR.rules.tiers[mk]; return fmt(r.minRf) + ' – ' + fmt(r.maxRf); }, true),
          trow(rows[3], function (mk) { return lang === 'fr' ? pur[mk][0] : pur[mk][0].replace(',', '.'); }, true),
          trow(rows[4], function (mk) { return pur[mk][1]; }, true))))));

    // Nébrium
    var nc = chapter('nebrium'), nt = nc && nc.entries.filter(function (e) { return e.text && !e.link; })[0];
    if (nc) app.appendChild(h('section', { class: 'sec' }, h('div', { class: 'neb' },
      h('div', { class: 'ics' }, ['nebrium_ingot', 'nebrium_tank'].map(function (n) { var id = MODID + ':' + n; return NR.items[id] ? h('a', { href: objHref(id), 'data-tip': tipOf(id) }, h('span', { class: 'nb' }, NRI.icon(id, 56))) : null; })),
      h('div', { class: 'tx' }, h('div', { class: 'eyebrow' }, t('nebEyebrow')), h('h2', null, nc.title), nt ? h('p', null, nt.text) : null),
      h('a', { class: 'btn red', href: '#/c/nebrium' }, t('readCh')))));

    app.appendChild(guiGallery());
  }
  function stat(v, label) { return h('div', null, h('b', null, String(v)), h('span', null, label)); }

  function heroPlant() {
    var sc = plantScene('mk1');
    var box = h('div', { class: 'stage hero-stage' });
    mount3d(box, function (el) { return V.createSceneViewer(el, { cells: sc.cells, flows: sc.flows, floor: sc.floor, az: 150, elev: 34, speed: 7, frame: 7.4, onHover: hover3d(box), onPick: pick3d }); });
    return h('div', null, box, h('a', { class: 'btn small', href: '#/centrale/mk1', style: { marginTop: '8px' } }, t('plant') + ' →'));
  }

  function exploreCards(bare) {
    var cards = [
      ['#/guide', t('guide'), t('guideSub'), MODID + ':engineer_manual'],
      ['#/centrale/mk1', t('plant'), t('plantSub'), MODID + ':turbine_mk2'],
      ['#/machines', t('machinesT'), t('machinesSub'), MODID + ':centrifuge_mk3'],
      ['#/reacteur/mk2', t('reactors'), t('reactorsSub'), MODID + ':reactor_controller_mk2'],
      ['#/crafts', t('crafts'), t('craftsSub'), 'minecraft:crafting_table'],
    ];
    var grid = h('div', { class: 'explore' }, cards.map(function (c) {
      return h('a', { class: 'xcard', href: c[0] }, NRI.icon(c[3], 64), h('div', null, h('h3', null, c[1]), h('p', { class: 'dim' }, c[2])));
    }));
    return bare ? grid : h('section', { class: 'panel' }, h('div', { class: 'band' }, t('explore')), grid);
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
    var list = h('div', { class: 'ogrid' });
    var counter = h('span', { class: 'dim', style: { fontSize: '14px' } });
    var input = h('input', { class: 'filter', type: 'search', placeholder: t('filter'), value: q || '' });
    function paint() {
      var fq = fold(input.value);
      var rows = ids.filter(function (id) { var it = NR.items[id]; return (!cat || it.cat === cat) && (!fq || fold(it.fr + ' ' + it.en + ' ' + id).indexOf(fq) >= 0); })
        .sort(function (a, b) { return CAT_ORDER.indexOf(NR.items[a].cat) - CAT_ORDER.indexOf(NR.items[b].cat) || NR.items[a][lang].localeCompare(NR.items[b][lang], lang); });
      list.innerHTML = '';
      rows.forEach(function (id) {
        var it = NR.items[id], pg = (NR.appears[id] || [])[0];
        list.appendChild(h('a', { class: 'ocard', href: objHref(id), title: pg ? chapter(pg[0]).title + ' · ' + t('page') + ' ' + pg[1] : null }, h('span', { class: 'slot' }, NRI.icon(id, 48)),
          it[lang], h('small', null, t('cats')[it.cat] + (recipesFor(id).length ? ' · ' + t('crafting') : ''))));
      });
      counter.textContent = rows.length + ' ' + t('objectsCount');
    }
    var nOf = function (c) { return ids.filter(function (i) { return NR.items[i].cat === c; }).length; };
    var chips = h('div', { class: 'chips' }, h('a', { class: 'btn small' + (!cat ? ' on' : ''), href: '#/objets' }, t('all') + ' ', h('small', null, String(ids.length))),
      cats.map(function (c) { return h('a', { class: 'btn small' + (cat === c ? ' on' : ''), href: '#/objets/' + c }, t('cats')[c] + ' ', h('small', null, String(nOf(c)))); }));
    app.appendChild(h('section', null, h('div', { class: 'sec-hd' }, h('div', null, h('div', { class: 'eyebrow' }, 'Index'), h('h2', null, t('allObjects'))), h('div', { class: 'row', style: { flex: '0 1 420px' } }, input, counter)), chips, list));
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
    var tree = howTree(id);
    if (tree) { info.appendChild(h('h3', null, t('howGet'))); info.appendChild(tree); }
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
    var st = { tier: mk, dims: [3, 3, 3], explode: 0, cut: 'none', ports: true, glass: true, rods: true, insertion: 0.5, water: 0.6, steam: true, build: 5, layer: 99 };
    var stage = h('div', { class: 'stage big' });
    var apiP = null;
    var stats = h('dl', { class: 'kv' });
    var stepInfo = h('div', { class: 'callout' });
    var layerOut = null, layerIn = null;
    function upd(p) { Object.assign(st, p); if (apiP) apiP.update(p); paintStats(); }
    function paintStats() {
      var W = st.dims[0] + 2, H = st.dims[1] + 2, D = st.dims[2] + 2;
      var cas = W * H * D - st.dims[0] * st.dims[1] * st.dims[2];
      stats.innerHTML = '';
      [[t('dims'), st.dims.join(' × ')], ['Ext.', W + ' × ' + H + ' × ' + D], [t('positions'), cas], [t('cavity'), st.dims[0] * st.dims[1] * st.dims[2]],
        [t('limit'), r.maxDim], [t('range'), fmt(r.minRf) + ' – ' + fmt(r.maxRf) + ' RF/t']].forEach(function (kv) { stats.appendChild(h('dt', null, kv[0])); stats.appendChild(h('dd', null, String(kv[1]))); });
      stepInfo.textContent = (T[lang].buildSteps || [])[st.build] || '';
      if (layerIn) { layerIn.max = H - 1; if (st.layer > H - 1) { layerIn.value = H - 1; } layerOut.textContent = st.layer >= H - 1 ? t('allLayers') : 'Y ≤ ' + st.layer; }
    }
    function slider(label, min, max, step, val, fn, show) {
      var out = h('span', { class: 'dim' }, show ? show(val) : String(val));
      var i = h('input', { type: 'range', min: min, max: max, step: step, value: val });
      i.addEventListener('input', function () { var v = +i.value; out.textContent = show ? show(v) : String(v); fn(v); });
      var l = h('label', null, label, i, out);
      l.__in = i; l.__out = out;
      return l;
    }
    function toggle(label, key, on) {
      var c = h('input', { type: 'checkbox', checked: !!on });
      c.addEventListener('change', function () { var p = {}; p[key] = c.checked; upd(p); });
      return h('label', null, c, label);
    }
    var pct = function (v) { return Math.round(v * 100) + ' %'; };
    var tabs = h('div', { class: 'row' }, [1, 2, 3].map(function (k) { return h('a', { class: 'btn' + ('mk' + k === mk ? ' on' : ''), href: '#/reacteur/mk' + k }, 'MK' + k); }));
    var dimsCtl = h('div', { class: 'ctl' }, ['X', 'Y', 'Z'].map(function (ax, i) {
      return slider(ax, 1, r.maxDim, 1, 3, function (v) { var d = st.dims.slice(); d[i] = v; upd({ dims: d, layer: 99 }); if (layerIn) layerIn.value = layerIn.max; });
    }));
    var cutSel = h('select', null, [['none', t('cutNone')], ['x', 'X'], ['y', 'Y'], ['z', 'Z']].map(function (o) { return h('option', { value: o[0] }, o[1]); }));
    cutSel.addEventListener('change', function () { upd({ cut: cutSel.value }); });
    var buildSl = slider(t('buildT'), 0, 5, 1, 5, function (v) { upd({ build: v }); }, function (v) { return (v + 1) + ' / 6'; });
    var layerSl = slider(t('layers'), 0, 4, 1, 4, function (v) { upd({ layer: v }); }, function () { return ''; });
    layerIn = layerSl.__in; layerOut = layerSl.__out;
    var play = h('button', { class: 'btn small wood' }, '▶ ' + t('animate'));
    play.addEventListener('click', function () {
      var k = 0;
      (function step() {
        if (!document.body.contains(play)) return;
        buildSl.__in.value = k; buildSl.__out.textContent = (k + 1) + ' / 6'; upd({ build: k });
        if (k++ < 5) setTimeout(step, 1100);
      })();
    });
    var panel = h('div', null,
      tabs,
      h('h3', null, t('buildT')), h('div', { class: 'ctl' }, buildSl, play), stepInfo,
      h('h3', null, t('dims')), dimsCtl,
      h('h3', null, t('viewT')),
      h('div', { class: 'ctl' }, slider(t('explode'), 0, 1, 0.01, 0, function (v) { upd({ explode: v }); }, pct), h('label', null, t('cut'), cutSel)),
      h('div', { class: 'ctl' }, layerSl),
      h('div', { class: 'ctl' }, toggle(t('ports'), 'ports', true), toggle(t('glass'), 'glass', true), toggle(t('rods'), 'rods', true), toggle(t('steam'), 'steam', true)),
      h('div', { class: 'ctl' }, slider(t('water'), 0, 1, 0.05, 0.6, function (v) { upd({ water: v }); }, pct), slider(t('insertion'), 0, 1, 0.05, 0.5, function (v) { upd({ insertion: v }); }, pct)),
      stats, h('p', { class: 'dim' }, t('illus')),
      h('div', { class: 'row' }, ['reactor_controller_' + mk, 'reactor_casing', 'reactor_water_port', 'reactor_steam_port', 'reactor_power_port', 'reactor_access_port', 'reactor_fuel_input_port', 'reactor_fuel_output_port', 'reactor_glass']
        .concat(mk === 'mk3' ? ['reactor_nebrium_port', 'reactor_nebrium_output_port'] : []).concat(NR.rules.topAux[mk] ? [NR.rules.topAux[mk]] : []).concat(mk === NR.rules.coreCatcher ? ['core_catcher'] : []).map(function (n) { return slot(MODID + ':' + n); })));
    app.appendChild(h('div', { class: 'panel' }, h('div', { class: 'band' }, NRI.icon(MODID + ':reactor_controller_' + mk, 28), t('reactors') + ' · ' + mk.toUpperCase()), h('div', { class: 'objhead' }, h('div', null, stage, h('p', { class: 'dim' }, t('hoverHelp'))), panel)));
    mount3d(stage, function (el) { return V.createReactorViewer(el, Object.assign({}, st, { onHover: hover3d(stage), onPick: pick3d })); }).then(function (v) { apiP = v; });
    paintStats();
    var ch = chapter('reactor_' + mk);
    if (ch) app.appendChild(h('div', { class: 'row' }, h('a', { class: 'btn wood', href: '#/c/' + ch.id }, ch.title), h('a', { class: 'btn', href: '#/centrale/' + mk }, t('plant') + ' ' + mk.toUpperCase())));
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

  // ------------------------------------------------------------------ arbre « comment l'obtenir »
  var PROD = null;
  function allProcesses() {
    var seen = {}, out = [];
    manual().chapters.forEach(function (c) { c.entries.forEach(function (e) { if (!e.process) return; var k = JSON.stringify([e.process['in'], e.process.machine, e.process.out]); if (!seen[k]) { seen[k] = 1; out.push({ p: e.process, c: c.id }); } }); });
    EXTRA_PROCS.forEach(function (x) { out.push({ p: x.p, c: x.c }); });
    return out;
  }
  function producers(id) {
    if (!PROD || PROD.lang !== lang) {
      PROD = { lang: lang, map: {} };
      var push = function (k, v) { (PROD.map[k] = PROD.map[k] || []).push(v); };
      allProcesses().forEach(function (x) { x.p.out.forEach(function (o) { push(parseRef(o).id, { kind: 'proc', p: x.p }); }); });
      NR.recipes.forEach(function (r) { push(r.out.id, { kind: r.type === 'smelting' ? 'smelt' : 'craft', r: r }); });
      var rank = { proc: 0, smelt: 1, craft: 2 };
      Object.keys(PROD.map).forEach(function (k) { PROD.map[k].sort(function (a, b) { return rank[a.kind] - rank[b.kind] || (a.r && b.r ? a.r.out.n - b.r.out.n : 0); }); });
    }
    return PROD.map[id] || [];
  }
  function ingredientsOf(pr) {
    if (pr.kind === 'proc') return pr.p['in'].map(function (x) { var r = parseRef(x); return { id: r.id, n: r.n, label: r.label }; });
    var acc = {}, order = [];
    pr.r.grid.forEach(function (c) { if (!c) return; var id = c.alt[0]; if (!acc[id]) { acc[id] = { id: id, n: 0, alt: c.alt }; order.push(id); } acc[id].n++; });
    return order.map(function (k) { return acc[k]; });
  }
  function leafKind(id) {
    if (id.indexOf('minecraft:') === 0) return 'vanilla';
    if (id === MODID + ':spent_fuel_hot') return 'reactor';
    var it = NR.items[id], ap = NR.appears[id] || [];
    if ((it && it.cat === 'ores') || /^raw_/.test(bare(id)) || ap.some(function (a) { return a[0] === 'ores'; })) return 'mine';
    return 'other';
  }
  function howTree(rootId) {
    var leaves = {}, leafOrder = [];
    var nodes = 0;
    function how(pr) {
      if (pr.kind === 'proc') { var mh = objHref(pr.p.machine); return h(mh ? 'a' : 'span', { class: 'how', href: mh, 'data-tip': tipOf(pr.p.machine) }, NRI.icon(pr.p.machine, 20), nm(pr.p.machine)); }
      return h('span', { class: 'how' }, NRI.icon(pr.kind === 'smelt' ? 'minecraft:furnace' : 'minecraft:crafting_table', 20), pr.kind === 'smelt' ? t('smelt') : t('crafting'), pr.r.out.n > 1 ? ' → ×' + pr.r.out.n : '');
    }
    function node(id, n, label, path) {
      nodes++;
      var prods = producers(id).filter(function (pr) { return ingredientsOf(pr).every(function (g) { return path.indexOf(g.id) < 0 && g.id !== id; }); });
      var href = objHref(id), fl = fluidOf(id);
      var head = h('span', { class: 'tn' }, h(href ? 'a' : 'span', { class: 'slot', href: href, 'data-tip': tipOf(id) }, NRI.icon(id, 32)),
        h('span', { class: 'nmx' }, fl ? fl.name : nm(id), label ? h('small', null, ' ' + label.replace('mB', t('mb'))) : (n > 1 ? h('small', null, ' ×' + n) : null)));
      if (!prods.length || path.length > 12 || nodes > 600) {
        var lk = leafKind(id);
        if (!leaves[id]) { leaves[id] = lk; leafOrder.push(id); }
        head.appendChild(h('span', { class: 'leaf ' + lk }, t('leaf')[lk]));
        return h('li', { class: 'tl' }, head);
      }
      var idx = 0, kids = h('ul'), howBox = h('span', { class: 'howbox' });
      var det = h('details', null, h('summary', null, head, howBox), kids);
      det.__built = false;
      function paint() {
        kids.innerHTML = ''; howBox.innerHTML = '';
        var pr = prods[idx];
        howBox.appendChild(how(pr));
        if (prods.length > 1) howBox.appendChild(h('button', { class: 'alt', title: t('otherWay'), onclick: function (e) { e.preventDefault(); e.stopPropagation(); idx = (idx + 1) % prods.length; paint(); if (!det.open) det.open = true; } }, '⇄ ' + (idx + 1) + '/' + prods.length));
        ingredientsOf(pr).forEach(function (g) { kids.appendChild(node(g.id, g.n, g.label, path.concat(id))); });
        det.__built = true;
      }
      det.__build = function () { if (!det.__built) paint(); };
      // en-tête « comment » visible même replié ; enfants construits à l'ouverture
      howBox.appendChild(how(prods[0]));
      if (prods.length > 1) howBox.appendChild(h('span', { class: 'alt dim' }, '⇄ ' + prods.length));
      det.addEventListener('toggle', function () { if (det.open) det.__build(); });
      return h('li', null, det);
    }
    var ul = h('ul', { class: 'tree' }, node(rootId, 1, '', []));
    var root = ul.querySelector('details');
    function openAll() {
      for (var guard = 0; guard < 40; guard++) {
        var closed = [].filter.call(ul.querySelectorAll('details'), function (d) { return !d.open; });
        if (!closed.length) break;
        closed.forEach(function (d) { d.__build(); d.open = true; });
      }
      paintLeaves();
    }
    var leafBox = h('div', { class: 'row leaves' });
    function paintLeaves() {
      leafBox.innerHTML = '';
      leafOrder.forEach(function (id) { var s = slot(id, 0); s.appendChild(h('span', { class: 'lk ' + leaves[id] })); leafBox.appendChild(s); });
    }
    if (root) { root.__build(); root.open = true; }
    var wrap = h('div', { class: 'treebox' },
      h('div', { class: 'row' }, h('button', { class: 'btn small wood', onclick: openAll }, t('expandAll')), h('button', { class: 'btn small', onclick: function () { [].forEach.call(ul.querySelectorAll('details'), function (d) { if (d !== root) d.open = false; }); } }, t('collapseAll'))),
      ul, h('p', { class: 'dim' }, t('basics')), leafBox);
    // matières de base : on déplie tout en mémoire pour lister les feuilles
    (function collect() {
      var tmpLeaves = {};
      (function walk(id, path) {
        if (path.length > 12) return;
        var prods = producers(id).filter(function (pr) { return ingredientsOf(pr).every(function (g) { return path.indexOf(g.id) < 0 && g.id !== id; }); });
        if (!prods.length) { if (!leaves[id]) { leaves[id] = leafKind(id); leafOrder.push(id); } return; }
        if (tmpLeaves[id]) return; tmpLeaves[id] = 1;
        ingredientsOf(prods[0]).forEach(function (g) { walk(g.id, path.concat(id)); });
      })(rootId, []);
      paintLeaves();
    })();
    return producers(rootId).length ? wrap : null;
  }

  // ------------------------------------------------------------------ guide du débutant
  var GUIDE = {
    fr: {
      title: 'Guide du débutant', intro: 'Le mod en 13 étapes, dans l’ordre où tu vas les jouer. Fais défiler : la vue 3D suit ta lecture. Chaque craft et chaque procédé s’anime ; survole-les pour les figer.',
      next: 'Et ensuite ?', bookLink: 'Chapitre du manuel',
      tiersRows: ['Palier', 'Intérieur max', 'Puissance (RF/t)', 'Pureté min.', 'U-235 max.'],
      steps: {
        tools: { t: 'Les outils de départ', lead: 'Avant de miner : le manuel (ce site, en jeu), la clé d’ingénieur et de quoi mesurer la radioactivité.', b: ['Clé d’ingénieur : accroupi + clic droit démonte un bloc du mod avec son contenu.', 'Compteur Geiger : ton débit de dose actuel. Dosimètre : la dose cumulée.', 'Les machines consomment de l’énergie FE (affichée en RF/t). Prévois une source FE pour démarrer, avant d’avoir ta propre centrale.'] },
        mine: { t: 'Miner', lead: 'Tout part du sous-sol. Quatre minerais comptent dès le début.', b: ['Uraninite (Y 5 à 40) : le combustible.', 'Zircon (Y 0 à 64) : le Zircaloy des gaines.', 'Soufre et fluorite : les acides de la chimie.', 'Fer + charbon : l’acier, présent dans presque toutes les recettes. Le graphite se cuit au four à partir du charbon.', 'Uraninite, zircon et plomb tombent bruts ; soufre, fluorite, bore et baryte tombent en poudre (Fortune augmente la quantité).'] },
        machines: { t: 'Les premières machines', lead: 'Chaque machine existe en MK1, MK2 et MK3. On commence en MK1.', b: ['Branche une source FE. Solides dans le slot de gauche, produits à droite.', 'Les boutons Entrée / Sortie choisissent les faces ouvertes aux tuyaux et aux trémies.', 'Palier supérieur : plus rapide (×1,6 puis ×2,5), plus pur (88 → 98 → 99,99 %), moins de pertes, mais plus de FE par tick.'] },
        chem: { t: 'Eau et acides', lead: 'La chimie de l’uranium se fait avec des fluides, mesurés en mB (1 seau = 1 000 mB).', b: ['Distillateur : eau → eau déminéralisée. Elle sert au mélangeur et refroidit le réacteur.', 'Mélangeur : eau déminéralisée + soufre → acide sulfurique ; acide sulfurique + fluorite → acide fluorhydrique.', 'Les fluides se déplacent au tuyau ou au seau.', 'Une sortie MK1 de 850 mB passe à 950 mB en MK2 et 999 mB en MK3.'] },
        fuel: { t: 'Fabriquer le combustible', lead: 'La grande chaîne du mod : du minerai à l’assemblage, en 7 étapes.', b: ['Concasser → lixivier (yellowcake) → convertir en UF₆ → enrichir à la centrifugeuse → reconvertir en poudre UO₂ → fritter en pastilles.', 'La centrifugeuse traite des lots de 1 000 mB et a deux sorties : vide-les toutes les deux.', 'Assemblage = tube de Zircaloy + 6 pastilles + 2 lingots d’acier. Son infobulle donne pureté et enrichissement.', 'Un MK1 accepte une pureté ≥ 85 % et un U-235 ≤ 2 %.'] },
        build: { t: 'Monter le réacteur', lead: 'Le réacteur est une boîte fermée, vide à l’intérieur. Le plan du manuel fait 5×5×5 (3×3×3 d’air dedans).', b: ['Les 8 coins et les 12 arêtes : blocs de coque obligatoires.', 'Remplace un bloc de coque d’une face par le contrôleur.', 'Verre, port d’eau, port de vapeur : sur les faces, à l’intérieur du cadre.', 'L’interface du contrôleur doit afficher « Structure : OK ». La coque prend alors la couleur du palier.'] },
        run: { t: 'Refroidir et démarrer', lead: 'Sans eau, pas de refroidissement. Sans combustible, pas de puissance.', b: ['Envoie l’eau déminéralisée au port d’eau, au tuyau ou au seau.', 'Pose un assemblage neuf : le réacteur l’utilise dès qu’il est actif et valide.', 'Chaleur : 50 % alerte, 80 % production divisée par 2, 100 % fusion du cœur.', 'SCRAM (arrêt d’urgence) : insère les barres à fond. Un signal redstone sur le contrôleur le déclenche aussi.'] },
        power: { t: 'Produire du courant', lead: 'La vapeur fait tourner la turbine, l’alternateur fait l’électricité.', b: ['Port de vapeur → tuyau → turbine → arbre → alternateur → câble HT → sous-station → câble BT → machines.', 'Respecte l’ordre : un câble BT branché sur l’alternateur ne reçoit rien.', 'Turbine MK1 : 1 000 mB/t de vapeur, 2 000 RF/t au maximum.', 'Variante : un port électrique sur la cuve remplace arbre + alternateur (la turbine reste obligatoire).'] },
        water: { t: 'Recycler l’eau', lead: 'Le condenseur ferme la boucle : la vapeur redevient de l’eau pour le réacteur.', b: ['Vapeur détendue de la turbine → condenseur → eau déminéralisée → port d’eau.', '1 mB d’eau pour 1 000 mB de vapeur : exactement ce que consomme le réacteur.', 'Refroidis le condenseur : sources d’eau collées, blocs de tour reliés, ou eau par tuyau. En MK1, une source d’eau suffit.'] },
        safety: { t: 'Se protéger', lead: 'La dose se cumule. Hors exposition, elle baisse de 0,5 mSv par minute.', b: ['250 mSv : nausées. 1 000 mSv : wither.', 'Tenue NRBC complète : dose à 10 %. Avec la cartouche HEPA : 2 %. L’iode la divise encore par 2.', 'Plomb et béton baryté réduisent l’exposition. Éloigne-toi des sources.'] },
        waste: { t: 'Combustible usé et déchets', lead: 'Un assemblage épuisé sort chaud et très radioactif.', b: ['Piscine de refroidissement : 5 min en MK1, obligatoire avant le retraitement.', 'PUREX + solvant TBP : 7 lingots d’uranium retraité (8 en MK2 / MK3), poudre de PuO₂ et déchets vitrifiés.', 'La poudre de PuO₂ donne le combustible MOX (fritteuse MK2).', 'Les déchets vitrifiés vont dans un fût de plomb scellé : plus aucun rayonnement.'] },
        nebrium: { t: 'Le Nébrium (MK3)', lead: 'Un métal rare de l’End : le Nébrium enrichi booste la production du MK3.', b: ['Le minerai ne se trouve que dans la pierre de l’End (pioche en diamant) et donne du Nébrium brut.', 'Brut au four : lingot (outils, armure). Brut au concasseur : 2 poussières.', 'Poussière à la fonderie à induction : 250 mB de Nébrium fondu. À la centrifugeuse MK3 : 1 000 mB donnent 100 mB d’enrichi et 900 mB d’appauvri.', 'Seul le tuyau Nébrium transporte le Nébrium (l’acier le refuse) ; les réservoirs l’acceptent.', 'L’enrichi entre par le port Nébrium du MK3. L’appauvri sort par le port de sortie, ou devient de l’acide borique au mélangeur.', 'Attention : à ×3, il faut trois fois plus de refroidissement et de turbines, et le combustible s’use plus vite.'] },
        tiers: { t: 'Monter en palier', lead: 'Plus grand, plus pur, plus puissant.', b: ['MK2 : séparateur de vapeur juste au-dessus du contrôleur.', 'MK3 : pressuriseur au-dessus (1 000 RF/t), récupérateur de corium en dessous, acide borique pour freiner la réaction.', 'Les machines MK2 / MK3 donnent la pureté exigée par les gros réacteurs.'] },
      },
    },
    en: {
      title: 'Beginner’s guide', intro: 'The mod in 13 steps, in the order you will play them. Scroll: the 3D view follows your reading. Every recipe and process is animated; hover to freeze it.',
      next: 'What next?', bookLink: 'Manual chapter',
      tiersRows: ['Tier', 'Max interior', 'Output (RF/t)', 'Min purity', 'Max U-235'],
      steps: {
        tools: { t: 'Starting tools', lead: 'Before mining: the manual (this site, in game), the engineer wrench and something to measure radiation.', b: ['Engineer wrench: sneak + right-click removes a mod block with its contents.', 'Geiger counter: your current dose rate. Dosimeter: your total dose.', 'Machines run on FE (shown as RF/t). Bring an FE source to start, before you own a plant.'] },
        mine: { t: 'Mining', lead: 'Everything starts underground. Four ores matter from day one.', b: ['Uraninite (Y 5 to 40): the fuel.', 'Zircon (Y 0 to 64): Zircaloy for the cladding.', 'Sulfur and fluorite: acids for chemistry.', 'Iron + coal: steel, used in almost every recipe. Graphite is smelted from coal.', 'Uraninite, zircon and lead drop raw; sulfur, fluorite, boron and baryte drop as dust (Fortune adds more).'] },
        machines: { t: 'First machines', lead: 'Every machine comes in MK1, MK2 and MK3. Start with MK1.', b: ['Connect an FE source. Solids go in the left slot, products come out on the right.', 'The Input / Output buttons pick which faces pipes and hoppers can use.', 'Higher tier: faster (×1.6 then ×2.5), purer (88 → 98 → 99.99 %), fewer losses, but more FE per tick.'] },
        chem: { t: 'Water and acids', lead: 'Uranium chemistry uses fluids, measured in mB (1 bucket = 1,000 mB).', b: ['Distiller: water → demineralized water. Feeds the mixer and cools the reactor.', 'Mixer: demineralized water + sulfur → sulfuric acid; sulfuric acid + fluorite → hydrofluoric acid.', 'Move fluids with pipes or buckets.', 'An MK1 output of 850 mB becomes 950 mB in MK2 and 999 mB in MK3.'] },
        fuel: { t: 'Making fuel', lead: 'The mod’s main chain: from ore to fuel assembly in 7 steps.', b: ['Crush → leach (yellowcake) → convert to UF₆ → enrich in the centrifuge → convert back to UO₂ powder → sinter into pellets.', 'The centrifuge works in 1,000 mB batches and has two outputs: empty both.', 'Assembly = Zircaloy tube + 6 pellets + 2 steel ingots. Its tooltip shows purity and enrichment.', 'An MK1 accepts purity ≥ 85 % and U-235 ≤ 2 %.'] },
        build: { t: 'Building the reactor', lead: 'The reactor is a closed box, empty inside. The manual layout is 5×5×5 (3×3×3 of air inside).', b: ['All 8 corners and 12 edges: casing blocks only.', 'Replace one casing block of a face with the controller.', 'Glass, water port, steam port: on the faces, inside the frame.', 'The controller screen must read “Structure: OK”. The casing then takes the tier colour.'] },
        run: { t: 'Cooling and start-up', lead: 'No water, no cooling. No fuel, no power.', b: ['Send demineralized water to the water port, by pipe or bucket.', 'Insert a fresh assembly: the reactor uses it as soon as it is active and valid.', 'Heat: 50 % warning, 80 % output halved, 100 % core meltdown.', 'SCRAM (emergency stop): fully inserts the rods. A redstone signal on the controller triggers it too.'] },
        power: { t: 'Making power', lead: 'Steam spins the turbine, the alternator makes electricity.', b: ['Steam port → pipe → turbine → shaft → alternator → HV cable → substation → LV cable → machines.', 'Keep the order: an LV cable on the alternator gets nothing.', 'MK1 turbine: 1,000 mB/t of steam, 2,000 RF/t max.', 'Alternative: a power port on the vessel replaces shaft + alternator (the turbine is still required).'] },
        water: { t: 'Recycling water', lead: 'The condenser closes the loop: steam turns back into water for the reactor.', b: ['Exhaust steam from the turbine → condenser → demineralized water → water port.', '1 mB of water per 1,000 mB of steam: exactly what the reactor uses.', 'Cool the condenser: adjacent water sources, linked tower blocks, or water by pipe. In MK1 one water source is enough.'] },
        safety: { t: 'Staying safe', lead: 'Dose adds up. Away from sources it drops by 0.5 mSv per minute.', b: ['250 mSv: nausea. 1,000 mSv: wither.', 'Full hazmat suit: dose at 10 %. With the HEPA cartridge: 2 %. Iodine halves it again.', 'Lead and baryte concrete reduce exposure. Keep your distance.'] },
        waste: { t: 'Spent fuel and waste', lead: 'A spent assembly comes out hot and highly radioactive.', b: ['Cooling pool: 5 min in MK1, required before reprocessing.', 'PUREX + TBP solvent: 7 reprocessed uranium ingots (8 in MK2 / MK3), PuO₂ powder and vitrified waste.', 'PuO₂ powder makes MOX fuel (MK2 sinter).', 'Vitrified waste goes into a sealed lead cask: no more radiation.'] },
        nebrium: { t: 'Nebrium (MK3)', lead: 'A rare End metal: enriched Nebrium boosts MK3 output.', b: ['The ore only generates in End stone (diamond pickaxe) and drops raw Nebrium.', 'Raw in the furnace: ingot (tools, armor). Raw in the crusher: 2 dust.', 'Dust in the induction foundry: 250 mB of molten Nebrium. In the MK3 centrifuge: 1,000 mB gives 100 mB enriched and 900 mB depleted.', 'Only the Nebrium pipe carries Nebrium (steel refuses it); tanks accept it.', 'Enriched goes in through the MK3 Nebrium port. Depleted leaves through the output port, or becomes boric acid in the mixer.', 'Careful: at ×3 you need three times the cooling and turbines, and fuel wears faster.'] },
        tiers: { t: 'Going up a tier', lead: 'Bigger, purer, more powerful.', b: ['MK2: steam separator right above the controller.', 'MK3: pressurizer above (1,000 RF/t), core catcher below, boric acid to slow the reaction.', 'MK2 / MK3 machines reach the purity big reactors require.'] },
      },
    },
  };
  function procsWhere(fn) { return allProcesses().filter(function (x) { return fn(x.p, x.c); }).map(function (x) { return x.p; }); }
  var GSTEPS = [
    { k: 'tools', ic: 'engineer_manual', items: ['engineer_manual', 'reactor_wrench', 'geiger_counter', 'dosimeter'], crafts: ['engineer_manual', 'reactor_wrench'], scene: 'workshop', sel: -1, ch: 'start' },
    { k: 'mine', ic: 'raw_uraninite', items: ['raw_uraninite', 'raw_zircon', 'raw_lead', 'sulfur_dust', 'fluorite_dust', 'boron_dust', 'baryte_dust'], crafts: ['graphite', 'steel_ingot', 'zirconium_ingot'], scene: 'ores', sel: 'uranium_ore', ch: 'ores' },
    { k: 'machines', ic: 'crusher_mk1', crafts: ['crusher_mk1', 'lv_cable'], procs: function () { return procsWhere(function (p) { return /crusher/.test(p.machine); }); }, scene: 'first', sel: 'crusher_mk1', ch: 'machines' },
    { k: 'chem', ic: 'distiller_mk1', crafts: ['distiller_mk1', 'mixer_mk1', 'fluid_pipe'], procs: function () { return procsWhere(function (p, c) { return c === 'chemistry' && !/boric|tbp/.test(p.out.join()); }); }, scene: 'chem', sel: 'distiller_mk1', ch: 'chemistry' },
    { k: 'fuel', ic: 'uo2_fuel_assembly', crafts: ['zircaloy_tube', 'uo2_fuel_assembly'], procs: function () { return procsWhere(function (p, c) { return c === 'fuel' && !/mox/.test(p.out.join()); }); }, scene: 'fuel', sel: 'centrifuge_mk1', ch: 'fuel' },
    { k: 'build', ic: 'reactor_controller_mk1', crafts: ['reactor_casing', 'reactor_controller_mk1', 'reactor_glass', 'reactor_water_port', 'reactor_steam_port'], scene: 'reactor', sel: 'reactor_controller_mk1', ch: 'reactor' },
    { k: 'run', ic: 'reactor_water_port', items: ['demineralized_water_bucket', 'uo2_fuel_assembly'], scene: 'cooling', sel: 'reactor_water_port', ch: 'reactor' },
    { k: 'power', ic: 'turbine_mk1', crafts: ['turbine_mk1', 'drive_shaft', 'alternator_copper', 'substation', 'hv_cable'], scene: 'plant', sel: 'turbine_mk1', ch: 'power' },
    { k: 'water', ic: 'condenser', crafts: ['condenser', 'cooling_tower'], scene: 'plantW', sel: 'condenser', ch: 'power' },
    { k: 'safety', ic: 'geiger_counter', items: ['geiger_counter', 'dosimeter', 'hazmat_helmet', 'hazmat_chestplate', 'hazmat_leggings', 'hazmat_boots', 'filter_hepa', 'filter_iodine', 'potassium_iodide'], crafts: ['hazmat_helmet', 'baryte_concrete'], scene: 'bunker', sel: 'lead_block', ch: 'safety' },
    { k: 'waste', ic: 'spent_fuel_hot', crafts: ['pool_mk1', 'purex_mk1', 'lead_cask_empty'], procs: function () { return procsWhere(function (p, c) { return c === 'waste'; }).concat(procsWhere(function (p) { return /mox/.test(p.out.join()); })); }, scene: 'waste', sel: 'pool_mk1', ch: 'waste' },
    { k: 'tiers', ic: 'reactor_controller_mk3', table: true, scene: 'tiers', sel: 'reactor_controller_mk3', ch: 'reactor' },
    { k: 'nebrium', ic: 'nebrium_ingot', items: ['nebrium_ore', 'raw_nebrium', 'nebrium_dust', 'nebrium_ingot'], crafts: ['foundry_mk1', 'nebrium_pipe', 'nebrium_tank', 'reactor_nebrium_port'], procs: function () { return procsWhere(function (p, c) { return c === 'nebrium'; }); }, scene: 'nebrium', sel: 'foundry_mk1', ch: 'nebrium' },
  ];

  /** Petit constructeur de scène : C() pose un bloc, L() une étiquette au-dessus. */
  function SB() {
    var sc = { cells: [], labels: [], flows: [] };
    sc.C = function (block, x, y, z, extra) { sc.cells.push(Object.assign({ block: block, pos: [x, y, z] }, extra || {})); return sc.cells.length - 1; };
    sc.V = function (vid, x, y, z) { var it = NR.items[vid]; sc.cells.push({ block: vid, id: vid, cube: it && it.icon && it.icon.cube, pos: [x, y, z] }); return sc.cells.length - 1; };
    sc.L = function (i, txt, dy, cl) { var p = sc.cells[i].pos; sc.labels.push({ pos: [p[0] + 0.5, p[1] + (dy || 1.3), p[2] + 0.5], html: esc(txt != null ? txt : nm(sc.cells[i].id || MODID + ':' + sc.cells[i].block)), cls: cl || 'name' }); return i; };
    sc.F = function (k, path, color, speed) { sc.flows.push({ k: k, path: path, color: color, speed: speed || 1.2 }); };
    sc.R = function (mk, ox, oz, opts) { var Ly = V.reactorLayout(mk, [3, 3, 3], opts || { ports: 'plant', glass: true }); Ly.cells.forEach(function (c) { sc.C(c.block, c.x + (ox || 0), c.y, c.z + (oz || 0), { props: c.props }); }); return Ly; };
    sc.idx = function (block) { for (var i = 0; i < sc.cells.length; i++) if (sc.cells[i].block === block) return i; return -1; };
    return sc;
  }
  var ON = { active: 'true', facing: 'south' };
  function plantLbl(list) {
    var p = plantScene('mk1'), s = SB(); s.az = 150; s.zoom = 1.7;
    s.cells = p.cells; s.flows = p.flows;
    list.forEach(function (b) { var i = s.idx(b); if (i >= 0) s.L(i, null, b === 'cooling_tower' ? 3.4 : 1.25); });
    return s;
  }
  var SCENES = {
    workshop: function () {
      var s = SB(); s.az = 35;
      s.L(s.V('minecraft:crafting_table', 0, 0, 0)); s.L(s.V('minecraft:furnace', 2, 0, 0));
      s.L(s.C('crusher_mk1', 4, 0, 0, { props: ON }));
      s.C('lv_cable', 4, 0, -1, { link: ['south'] }); s.C('lv_cable', 5, 0, -1); s.L(s.C('battery', 6, 0, -1));
      s.F('lv', [[6.5, 0.5, -0.5], [4.5, 0.5, -0.5], [4.5, 0.5, 0.5]], 0xff6a2f, 1.2);
      return s;
    },
    ores: function () {
      var s = SB(); s.az = 35;
      ['uranium_ore', 'zircon_ore', 'sulfur_ore', 'fluorite_ore'].forEach(function (o, i) { s.L(s.C(o, i * 1.5, 0, 0)); });
      ['lead_ore', 'boron_ore', 'baryte_ore', 'copper_ore', 'nickel_ore', 'tin_ore', 'chromium_ore', 'silver_ore', 'titanium_ore'].forEach(function (o, i) { s.C(o, (i % 5) * 1.1 - 0.2, Math.floor(i / 5), -2); });
      return s;
    },
    first: function () {
      var s = SB(); s.az = 35;
      s.L(s.C('creative_battery', 0, 0, -1));
      for (var x = 1; x <= 7; x++) s.C('lv_cable', x, 0, -1, { link: x % 3 === 1 ? ['south'] : [] });
      [1, 2, 3].forEach(function (k, i) { s.L(s.C('crusher_mk' + k, 1 + i * 3, 0, 0, { props: ON }), 'MK' + k, 1.15, 'tier mk' + k); });
      s.F('lv', [[0.5, 0.5, -0.5], [7.5, 0.5, -0.5]], 0xff6a2f, 1.8);
      [1, 4, 7].forEach(function (x) { s.F('lv', [[x + 0.5, 0.5, -0.5], [x + 0.5, 0.5, 0.5]], 0xff6a2f, 0.8); });
      return s;
    },
    chem: function () {
      var s = SB(); s.az = 35;
      s.L(s.C('distiller_mk1', 0, 0, 0, { props: ON }));
      s.C('fluid_pipe', 1, 0, 0, { link: ['west', 'east'] });
      s.L(s.C('mixer_mk1', 2, 0, 0, { props: ON }), 'H₂SO₄');
      s.C('fluid_pipe', 3, 0, 0, { link: ['west', 'east'] });
      s.L(s.C('mixer_mk1', 4, 0, 0, { props: ON }), 'HF');
      s.F('water', [[0.5, 0.5, 0.5], [2.5, 0.5, 0.5]], 0x3f76e4, 1);
      s.F('acid', [[2.5, 0.5, 0.5], [4.5, 0.5, 0.5]], 0xe5d23c, 1);
      return s;
    },
    fuel: function () {
      var s = SB(); s.az = 35;
      // chaîne en U : 1 concasseur → 2 lixiviation → 3 conversion → 4 centrifugeuse → 5 reconversion → 6 frittage
      var M = [['crusher_mk1', 0, 2], ['leacher_mk1', 2, 2], ['converter_mk1', 4, 2], ['centrifuge_mk1', 4, 0], ['converter_mk1', 2, 0], ['sinter_mk1', 0, 0]];
      M.forEach(function (m, i) { s.C(m[0], m[1], 0, m[2], { props: ON }); s.labels.push({ pos: [m[1] + 0.5, 1.35, m[2] + 0.5], html: '<b>' + (i + 1) + '</b>', cls: 'num', tip: nm(MODID + ':' + m[0]) }); });
      s.C('item_cable', 1, 0, 2, { link: ['west', 'east'] }); s.C('item_cable', 3, 0, 2, { link: ['west', 'east'] });
      s.C('fluid_pipe', 4, 0, 1, { link: ['north', 'south'] }); s.C('fluid_pipe', 3, 0, 0, { link: ['west', 'east'] }); s.C('item_cable', 1, 0, 0, { link: ['west', 'east'] });
      s.F('a', [[0.5, 0.5, 2.5], [2.5, 0.5, 2.5]], 0xb8a27a); s.F('b', [[2.5, 0.5, 2.5], [4.5, 0.5, 2.5]], 0xe5d23c);
      s.F('c', [[4.5, 0.5, 2.5], [4.5, 0.5, 0.5]], 0xc4e274); s.F('d', [[4.5, 0.5, 0.5], [2.5, 0.5, 0.5]], 0xb0d856); s.F('e', [[2.5, 0.5, 0.5], [0.5, 0.5, 0.5]], 0x6b5a48);
      return s;
    },
    reactor: function () {
      var s = SB(); s.az = 145; s.R('mk1', 0, 0);
      ['reactor_controller_mk1', 'reactor_water_port', 'reactor_steam_port', 'reactor_glass'].forEach(function (b) { var i = s.idx(b); if (i >= 0) s.L(i, null, 1.0); });
      return s;
    },
    cooling: function () {
      var s = SB(); s.az = 145; s.R('mk1', 0, 0);
      s.L(s.idx('reactor_water_port'), null, 1.0);
      s.L(s.C('distiller_mk1', 7, 0, 3, { props: { active: 'true', facing: 'west' } }));
      s.C('fluid_pipe', 6, 0, 3, { link: ['east'] }); s.C('fluid_pipe', 5, 0, 3); s.C('fluid_pipe', 5, 1, 3, { link: ['west'] });
      s.F('water', [[7.5, 0.5, 3.5], [5.5, 0.5, 3.5], [5.5, 1.5, 3.5], [4.5, 1.5, 3.5]], 0x3f76e4, 1);
      return s;
    },
    plant: function () { return plantLbl(['reactor_steam_port', 'turbine_mk1', 'alternator_copper', 'substation', 'battery']); },
    plantW: function () { return plantLbl(['condenser', 'cooling_tower']); },
    bunker: function () {
      var s = SB(); s.az = 35;
      for (var x = 0; x < 6; x++) for (var y = 0; y < 2; y++) s.C('baryte_concrete', x, y, 0);
      for (var z = 1; z < 4; z++) for (var y2 = 0; y2 < 2; y2++) s.C('baryte_concrete', 0, y2, z);
      s.L(s.C('pool_mk1', 2, 0, 1, { props: ON }));
      s.L(s.C('lead_block', 4, 0, 1)); s.C('lead_block', 4, 1, 1); s.C('lead_block', 4, 0, 2);
      s.L(2, nm(MODID + ':baryte_concrete'), 2.3);
      return s;
    },
    waste: function () {
      var s = SB(); s.az = 35;
      for (var x = -1; x < 6; x++) s.C('baryte_concrete', x, 0, -1);
      s.L(s.C('pool_mk1', 0, 0, 0, { props: ON }));
      s.C('item_cable', 1, 0, 0, { link: ['west', 'east'] });
      s.L(s.C('purex_mk1', 2, 0, 0, { props: ON }));
      s.C('item_cable', 3, 0, 0, { link: ['west', 'east'] });
      s.L(s.C('sinter_mk2', 4, 0, 0, { props: ON }), 'MOX');
      s.F('spent', [[0.5, 0.5, 0.5], [2.5, 0.5, 0.5]], 0x8fe07a, 1); s.F('pu', [[2.5, 0.5, 0.5], [4.5, 0.5, 0.5]], 0xc06ad8, 1);
      return s;
    },
    nebrium: function () {
      var s = SB(); s.az = 35;
      s.L(s.C('foundry_mk1', 0, 0, 0, { props: ON }));
      s.C('nebrium_pipe', 1, 0, 0, { link: ['west', 'east'] });
      s.L(s.C('centrifuge_mk3', 2, 0, 0, { props: ON }));
      s.C('nebrium_pipe', 3, 0, 0, { link: ['west', 'east'] });
      s.L(s.C('nebrium_tank', 4, 0, 0));
      s.F('neb', [[0.5, 0.5, 0.5], [2.5, 0.5, 0.5]], 0xd8342e, 1); s.F('neb2', [[2.5, 0.5, 0.5], [4.5, 0.5, 0.5]], 0xff7a66, 1);
      return s;
    },
    tiers: function () {
      var s = SB(); s.az = 145;
      ['mk1', 'mk2', 'mk3'].forEach(function (mk, i) { var ox = (2 - i) * 7; s.R(mk, ox, 0, { glass: true }); s.labels.push({ pos: [ox + 2.5, 6.2, 2.5], html: mk.toUpperCase(), cls: 'tier ' + mk }); });
      return s;
    },
  };

  function tiersTable() {
    var G = GUIDE[lang], pur = { mk1: ['85 %', '2 %'], mk2: ['98 %', '5 %'], mk3: ['99,99 %', '20 %'] };
    return h('table', { class: 'gt' }, h('tr', null, G.tiersRows.map(function (c) { return h('th', null, c); })), ['mk1', 'mk2', 'mk3'].map(function (mk) {
      var r = NR.rules.tiers[mk];
      return h('tr', null, h('td', null, h('a', { class: 'tag ' + mk, href: '#/reacteur/' + mk }, mk.toUpperCase())), h('td', null, r.maxDim + '³'), h('td', null, fmt(r.minRf) + ' – ' + fmt(r.maxRf)), h('td', null, lang === 'fr' ? pur[mk][0] : pur[mk][0].replace(',', '.')), h('td', null, pur[mk][1]));
    }));
  }

  function pageGuide(start) {
    var G = GUIDE[lang];
    var stage = h('div', { class: 'stage guide-stage' });
    var cap = h('div', { class: 'gcap' });
    var dots = h('nav', { class: 'gdots' });
    var col = h('div', { class: 'gsteps' });
    var api = null, curScene = null, cur = -1, built = {};
    var secs = GSTEPS.map(function (s, i) {
      var g = G.steps[s.k];
      var sec = h('section', { class: 'gstep panel', id: 'g-' + s.k, 'data-i': i },
        h('div', { class: 'ghd' }, h('span', { class: 'gnum' }, String(i + 1)), NRI.icon(MODID + ':' + s.ic, 40), h('h2', null, g.t)),
        h('p', { class: 'lead' }, g.lead),
        h('ul', { class: 'gl' }, g.b.map(function (x) { return h('li', null, x); })));
      if (s.items) sec.appendChild(h('div', { class: 'row' }, s.items.filter(function (n) { return NR.items[MODID + ':' + n]; }).map(function (n) { return slot(MODID + ':' + n); })));
      if (s.table) sec.appendChild(tiersTable());
      var ps = s.procs ? s.procs() : [];
      if (ps.length) { sec.appendChild(h('h3', null, t('processes'))); ps.forEach(function (p) { sec.appendChild(processFlow(p)); }); }
      var cr = (s.crafts || []).map(function (n) { return recipesFor(MODID + ':' + n)[0]; }).filter(Boolean);
      if (cr.length) { sec.appendChild(h('h3', null, t('crafts'))); sec.appendChild(h('div', { class: 'recipes' }, cr.map(craftGrid))); }
      var ch = chapter(s.ch);
      sec.appendChild(h('div', { class: 'row gfoot' },
        ch ? h('a', { class: 'btn small wood', href: '#/c/' + s.ch }, G.bookLink + ' : ' + ch.title) : null,
        i + 1 < GSTEPS.length ? h('button', { class: 'btn small', onclick: function () { secs[i + 1].scrollIntoView({ behavior: 'smooth', block: 'start' }); } }, t('next')) : null));
      col.appendChild(sec);
      dots.appendChild(h('button', { class: 'gdot', title: g.t, 'data-tip': (i + 1) + '. ' + g.t, onclick: function () { sec.scrollIntoView({ behavior: 'smooth', block: 'start' }); } }, String(i + 1)));
      return sec;
    });
    function sceneOf(k) { if (!built[k + lang]) built[k + lang] = SCENES[k](); return built[k + lang]; }
    function activate(i) {
      if (i === cur && api) return;
      cur = i;
      secs.forEach(function (s, k) { s.classList.toggle('on', k === i); });
      [].forEach.call(dots.children, function (d, k) { d.classList.toggle('on', k === i); d.classList.toggle('past', k < i); });
      var s = GSTEPS[i];
      cap.innerHTML = '';
      cap.appendChild(h('b', null, (i + 1) + ' / ' + GSTEPS.length));
      cap.appendChild(document.createTextNode(' ' + G.steps[s.k].t));
      if (!api) return;
      var sc = sceneOf(s.scene);
      if (curScene !== s.scene) {
        curScene = s.scene;
        api.update({ cells: sc.cells, flows: sc.flows, labels: sc.labels, floor: sc.floor || null, frame: null, fit: true, az: sc.az || 145, zoom: sc.zoom || 1 });
        api.reset();
      }
      api.select(typeof s.sel === 'string' ? sc.idx(s.sel) : -1);
    }
    var io = 'IntersectionObserver' in window ? new IntersectionObserver(function (es) {
      es.forEach(function (e) { if (e.isIntersecting) activate(+e.target.getAttribute('data-i')); });
    }, { rootMargin: matchMedia('(max-width:900px)').matches ? '-62% 0px -33% 0px' : '-35% 0px -60% 0px' }) : null;
    if (io) { secs.forEach(function (s) { io.observe(s); }); viewers.push({ dispose: function () { io.disconnect(); } }); }
    app.appendChild(h('section', { class: 'panel ghead' }, h('div', { class: 'band' }, NRI.icon(MODID + ':engineer_manual', 28), G.title), h('p', { class: 'prose' }, G.intro), dots));
    app.appendChild(h('div', { class: 'guide' }, col, h('div', { class: 'gside' }, h('div', { class: 'gsticky' }, stage, cap))));
    app.appendChild(h('section', { class: 'panel' }, h('div', { class: 'band' }, G.next), exploreCards(true)));
    var first = Math.max(0, GSTEPS.map(function (s) { return s.k; }).indexOf(start));
    var sc0 = sceneOf(GSTEPS[first].scene);
    mount3d(stage, function (el) {
      return V.createSceneViewer(el, { cells: sc0.cells, flows: sc0.flows, labels: sc0.labels, floor: sc0.floor, fit: true, az: sc0.az || 145, zoom: sc0.zoom || 1, elev: 30, speed: 5, onHover: hover3d(stage), onPick: pick3d });
    }).then(function (v) { api = v; curScene = GSTEPS[first].scene; var c = cur < 0 ? first : cur; cur = -1; activate(c); });
    activate(first);
    if (start && first > 0) setTimeout(function () { secs[first].scrollIntoView(); }, 50);
  }

  // ------------------------------------------------------------------ routage
  function renderNav(active) {
    var nav = $('#nav'); nav.innerHTML = '';
    [['#/', t('home'), 'home'], ['#/guide', t('guide'), 'guide'], ['#/c/' + manual().chapters[0].id, t('manual'), 'c'], ['#/centrale/mk1', t('plant'), 'centrale'], ['#/machines', t('machinesT'), 'machines'], ['#/reacteur/mk1', t('reactors'), 'reacteur'], ['#/crafts', t('crafts'), 'crafts'], ['#/objets', t('objects'), 'objets'], ['#/interfaces', t('interfaces'), 'interfaces']].forEach(function (n) {
      nav.appendChild(h('a', { href: n[0], class: n[2] === active ? 'on' : '', 'aria-current': n[2] === active ? 'page' : null }, n[1]));
    });
  }
  function setMenu(open) { $('#top').classList.toggle('open', open); $('#menu').setAttribute('aria-expanded', open); }
  $('#menu').addEventListener('click', function () { setMenu(!$('#top').classList.contains('open')); });
  document.addEventListener('keydown', function (e) { if (e.key === 'Escape') setMenu(false); });
  function setHdr() { var tp = $('.top'); if (tp) document.documentElement.style.setProperty('--hdr', (getComputedStyle(tp).position === 'sticky' ? tp.offsetHeight + 8 : 0) + 'px'); }
  window.addEventListener('resize', setHdr);
  function route() {
    disposeViewers();
    var parts = (location.hash || '#/').replace(/^#\/?/, '').split('?')[0].split('/');
    var r = parts[0] || 'home';
    app.innerHTML = '';
    document.title = 'New Reactors — ' + manual().title;
    renderNav(r);
    setHdr();
    qIn.placeholder = t('search');
    $('#lang').textContent = lang === 'fr' ? 'EN' : 'FR';
    setMenu(false);
    var ft = $('#foot'); ft.innerHTML = '';
    ft.appendChild(h('div', { class: 'foot-in' }, h('span', null, h('b', null, 'New Reactors'), ' · Forge 1.10.2'), h('span', null, t('foot'))));
    try {
      if (r === 'c') pageChapter(parts[1] || manual().chapters[0].id, +parts[2] || 1);
      else if (r === 'objets') pageObjects(parts[1]);
      else if (r === 'o') pageObject(parts[1]);
      else if (r === 'reacteur') pageReactor(parts[1]);
      else if (r === 'interfaces') pageGui();
      else if (r === 'centrale') pageCentrale(parts[1]);
      else if (r === 'machines') pageMachines(parts[1]);
      else if (r === 'crafts') pageCrafts(parts[1]);
      else if (r === 'guide') pageGuide(parts[1]);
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
