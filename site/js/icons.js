// Icônes partagées par le site et par la page de rendu (icons.html).
(function () {
  var NR = window.NR, MODID = 'newreactors';
  var atlas = { mod: null, van: null }; // {w, h, url}

  function img(src) { return new Promise(function (res) { var i = new Image(); i.onload = function () { res(i); }; i.onerror = function () { res(null); }; i.src = src; }); }

  function init() {
    return Promise.all([img(NR.atlas), window.NRV ? img(window.NRV.atlas) : Promise.resolve(null)]).then(function (r) {
      atlas.mod = r[0] && { w: r[0].naturalWidth, h: r[0].naturalHeight, url: NR.atlas };
      atlas.van = r[1] && { w: r[1].naturalWidth, h: r[1].naturalHeight, url: window.NRV.atlas };
      var st = document.createElement('style');
      st.textContent = '.sp{background-image:url(' + NR.atlas + ')}' + (atlas.van ? '.spv{background-image:url(' + window.NRV.atlas + ')}' : '');
      document.head.appendChild(st);
    });
  }

  /** Sprite 16x16 (1re image d'une bande) à la taille size. */
  function sprite(ref, size) {
    var r = NR.rects[ref], a = atlas.mod, cls = 'sp';
    if (window.NRV && window.NRV.rects[ref] && atlas.van) { r = window.NRV.rects[ref]; a = atlas.van; cls = 'spv'; }
    var s = document.createElement('span');
    if (!r || !a) { s.className = 'ico miss'; s.style.width = s.style.height = size + 'px'; s.textContent = '?'; return s; }
    var k = size / r[2];
    s.className = 'ico ' + cls;
    s.style.width = s.style.height = size + 'px';
    s.style.backgroundSize = (a.w * k) + 'px ' + (a.h * k) + 'px';
    s.style.backgroundPosition = (-r[0] * k) + 'px ' + (-r[1] * k) + 'px';
    return s;
  }

  function modelUsesVanilla(name) {
    var m = NR.models[name];
    return !!m && Object.keys(m.t).some(function (k) { return String(m.t[k]).indexOf('minecraft:') === 0; });
  }

  /** {key, dir, spec} pour chaque objet affichable en 3D (bloc mod ou cube vanilla). */
  function spec(item) {
    var bare = item.id.split(':').pop();
    if (item.kind === 'vanilla' && item.icon && item.icon.cube) return { key: 'minecraft_' + bare.replace('@', '_'), dir: 'vanilla', spec: { cube: item.icon.cube } };
    if (item.kind !== 'block') return null;
    var s, mname;
    if (item.iconModel) { mname = item.iconModel; s = { model: mname }; }
    else if (item.model) { mname = item.model.replace('block/', ''); s = { model: mname }; }
    else { s = { block: bare }; var bs = NR.blockstates[bare]; var v = bs && bs.variants && Object.values(bs.variants)[0]; mname = v && (Array.isArray(v) ? v[0] : v).model.split(':').pop(); }
    return { key: bare, dir: mname && modelUsesVanilla(mname) ? 'vanilla' : 'blocks', spec: s };
  }

  function specs() {
    var out = [];
    Object.keys(NR.items).forEach(function (id) { var sp = spec(NR.items[id]); if (sp) { sp.spec.key = sp.key; out.push(sp); } });
    return out;
  }

  function path(item) {
    var sp = spec(item);
    return sp ? 'img/' + sp.dir + '/' + sp.key + '.png' : null;
  }

  /** Élément icône à la taille size (px) pour n'importe quel id. */
  function icon(id, size) {
    var it = NR.items[id.split('|')[0]];
    size = size || 32;
    if (!it) { var m = document.createElement('span'); m.className = 'ico miss'; m.style.width = m.style.height = size + 'px'; return m; }
    var p = path(it);
    if (p) {
      var i = document.createElement('img');
      i.className = 'ico blk'; i.width = i.height = size; i.alt = ''; i.src = p;
      i.onerror = function () { var top = firstTexture(it); if (top) i.replaceWith(sprite(top, size)); };
      return i;
    }
    if (it.tex) return sprite(it.tex, size);
    if (it.icon && it.icon.flat) return sprite(it.icon.flat, size);
    var f = document.createElement('span'); f.className = 'ico miss'; f.style.width = f.style.height = size + 'px'; return f;
  }

  function firstTexture(it) {
    var name = it.iconModel || (it.model && it.model.replace('block/', '')) || null;
    if (!name) { var bs = NR.blockstates[it.id.split(':').pop()]; var v = bs && bs.variants && Object.values(bs.variants)[0]; name = v && (Array.isArray(v) ? v[0] : v).model.split(':').pop(); }
    var m = name && NR.models[name];
    if (!m) return null;
    var t = m.t.top || m.t.all || m.t.end || m.t.side || m.t.front || Object.values(m.t).find(function (x) { return x[0] !== '#'; });
    return t || null;
  }

  window.NRI = { init: init, sprite: sprite, icon: icon, specs: specs, path: path, spec: spec };
})();
