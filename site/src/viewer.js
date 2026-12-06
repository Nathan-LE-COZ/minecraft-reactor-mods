// Moteur 3D du site : modèles JSON Minecraft (elements / faces / uv) -> three.js. Aucune lumière : ombrage de faces façon MC.
import * as THREE from 'three';

const NR = window.NR;
const MODID = 'newreactors';

// ------------------------------------------------------------------ textures
const images = {};
let readyPromise = null;

function loadImg(src) {
  return new Promise((res, rej) => { const i = new Image(); i.onload = () => res(i); i.onerror = rej; i.src = src; });
}

export function ready() {
  if (!readyPromise) {
    readyPromise = Promise.all([
      loadImg(NR.atlas).then(i => { images.mod = i; }),
      window.NRV ? loadImg(window.NRV.atlas).then(i => { images.van = i; }).catch(() => {}) : Promise.resolve(),
    ]);
  }
  return readyPromise;
}

const texCache = {};
const animated = [];

function placeholder() {
  const c = document.createElement('canvas'); c.width = c.height = 16;
  const g = c.getContext('2d');
  g.fillStyle = '#7d7d7d'; g.fillRect(0, 0, 16, 16);
  g.fillStyle = '#6a6a6a';
  for (let y = 0; y < 16; y += 4) for (let x = (y / 4 % 2) * 4; x < 16; x += 8) g.fillRect(x, y, 4, 4);
  return { canvas: c, w: 16, h: 16 };
}

function texCanvas(ref) {
  let r = NR.rects[ref], img = images.mod;
  if (window.NRV && window.NRV.rects[ref] && images.van) { r = window.NRV.rects[ref]; img = images.van; }
  if (!r || !img) return placeholder();
  const c = document.createElement('canvas'); c.width = r[2]; c.height = r[3];
  c.getContext('2d').drawImage(img, r[0], r[1], r[2], r[3], 0, 0, r[2], r[3]);
  return { canvas: c, w: r[2], h: r[3] };
}

export function getTex(ref) {
  if (texCache[ref]) return texCache[ref];
  const { canvas, w, h } = texCanvas(ref);
  const t = new THREE.CanvasTexture(canvas);
  t.magFilter = THREE.NearestFilter; t.minFilter = THREE.NearestFilter; t.generateMipmaps = false;
  t.flipY = false; t.colorSpace = THREE.SRGBColorSpace; t.wrapS = t.wrapT = THREE.RepeatWrapping;
  const frames = Math.max(1, Math.floor(h / w));
  if (frames > 1) {
    t.repeat.set(1, 1 / frames);
    animated.push({ t, frames, ft: ((NR.meta[ref] || {}).ft || 2) * 50 });
  }
  texCache[ref] = t;
  return t;
}

export function tickAnimations(ms) {
  for (const a of animated) a.t.offset.y = (Math.floor(ms / a.ft) % a.frames) / a.frames;
}

const matCache = {};
function material(ref, opts) {
  opts = opts || {};
  const key = ref + '|' + (opts.alpha || '');
  if (matCache[key]) return matCache[key];
  const m = new THREE.MeshBasicMaterial({ map: getTex(ref), vertexColors: true, transparent: true, alphaTest: opts.alpha ? 0 : 0.1 });
  if (opts.alpha) { m.opacity = opts.alpha; m.depthWrite = false; }
  matCache[key] = m;
  return m;
}

// ------------------------------------------------------------------ géométrie des modèles
// Sommets par face (x1,y1,z1 = from ; x2,y2,z2 = to), ordre de FaceBakery 1.10.2
const FACE_VERTS = {
  down:  [[0, 1, 5], [0, 1, 2], [3, 1, 2], [3, 1, 5]],
  up:    [[0, 4, 2], [0, 4, 5], [3, 4, 5], [3, 4, 2]],
  north: [[3, 4, 2], [3, 1, 2], [0, 1, 2], [0, 4, 2]],
  south: [[0, 4, 5], [0, 1, 5], [3, 1, 5], [3, 4, 5]],
  west:  [[0, 4, 2], [0, 1, 2], [0, 1, 5], [0, 4, 5]],
  east:  [[3, 4, 5], [3, 1, 5], [3, 1, 2], [3, 4, 2]],
};

function defaultUV(face, f, t) {
  switch (face) {
    case 'down': case 'up': return [f[0], f[2], t[0], t[2]];
    case 'north': case 'south': return [f[0], 16 - t[1], t[0], 16 - f[1]];
    default: return [f[2], 16 - t[1], t[2], 16 - f[1]];
  }
}

const AXIS = { x: [1, 0, 0], y: [0, 1, 0], z: [0, 0, 1] };

function rotAxis(p, axis, deg, origin) {
  const a = deg * Math.PI / 180, c = Math.cos(a), s = Math.sin(a);
  const x = p[0] - origin[0], y = p[1] - origin[1], z = p[2] - origin[2];
  let r;
  if (axis === 'x') r = [x, y * c - z * s, y * s + z * c];
  else if (axis === 'y') r = [x * c + z * s, y, -x * s + z * c];
  else r = [x * c - y * s, x * s + y * c, z];
  return [r[0] + origin[0], r[1] + origin[1], r[2] + origin[2]];
}


/** Accumule des quads par référence de texture ; chaque quad garde son propriétaire (index de bloc) pour la sélection. */
export class Batch {
  constructor() { this.parts = {}; }
  quad(ref, verts, uvs, shade, extra, owner) {
    const key = ref + '|' + ((extra && extra.alpha) || '');
    const p = this.parts[key] || (this.parts[key] = { ref, pos: [], uv: [], col: [], idx: [], own: [], extra });
    const o = p.pos.length / 3;
    const tn = extra && extra.tint;
    for (let i = 0; i < 4; i++) {
      p.pos.push(verts[i][0], verts[i][1], verts[i][2]);
      p.uv.push(uvs[i][0], uvs[i][1]);
      p.col.push(tn ? shade * tn[0] : shade, tn ? shade * tn[1] : shade, tn ? shade * tn[2] : shade);
    }
    p.idx.push(o, o + 1, o + 2, o, o + 2, o + 3);
    p.own.push(owner == null ? -1 : owner);
  }
  build(group, order = 0) {
    for (const p of Object.values(this.parts)) {
      const g = new THREE.BufferGeometry();
      g.setAttribute('position', new THREE.Float32BufferAttribute(p.pos, 3));
      g.setAttribute('uv', new THREE.Float32BufferAttribute(p.uv, 2));
      g.setAttribute('color', new THREE.Float32BufferAttribute(p.col, 3));
      g.setIndex(p.idx);
      g.computeBoundingSphere();
      const mesh = new THREE.Mesh(g, material(p.ref, p.extra));
      const alpha = p.extra && p.extra.alpha;
      mesh.renderOrder = order + (alpha ? 10 : 0);
      mesh.userData.owners = p.own;
      mesh.userData.nopick = !!alpha || p.own.every(x => x < 0);
      group.add(mesh);
    }
    return group;
  }
}

/** Émet un modèle dans un lot. rotX / rotY = rotations blockstate (degrés MC), (tx,ty,tz) en blocs. */
export function emitModel(batch, model, rotX, rotY, tx, ty, tz, opts = {}) {
  const tex = model.t;
  for (const el of model.e) {
    const f = el.from, t = el.to;
    const xs = [f[0], t[0]], ys = [f[1], t[1]], zs = [f[2], t[2]];
    for (const [face, fd] of Object.entries(el.faces || {})) {
      let ref = fd.texture;
      if (ref && ref[0] === '#') ref = tex[ref.slice(1)];
      if (!ref || ref[0] === '#') continue;
      const uv = fd.uv || defaultUV(face, f, t);
      const rot = (fd.rotation || 0) / 90;
      const verts = [], uvs = [];
      for (let i = 0; i < 4; i++) {
        const vi = FACE_VERTS[face][i];
        let v = [xs[vi[0] === 3 ? 1 : 0], ys[vi[1] === 4 ? 1 : 0], zs[vi[2] === 5 ? 1 : 0]];
        if (el.rotation) v = rotAxis(v, el.rotation.axis, el.rotation.angle, el.rotation.origin);
        if (rotX) v = rotAxis(v, 'x', -rotX, [8, 8, 8]);
        if (rotY) v = rotAxis(v, 'y', -rotY, [8, 8, 8]);
        verts.push([v[0] / 16 + tx, v[1] / 16 + ty, v[2] / 16 + tz]);
        const j = (i + rot) % 4;
        uvs.push([(j < 2 ? uv[0] : uv[2]) / 16, ((j === 0 || j === 3) ? uv[1] : uv[3]) / 16]);
      }
      const a = verts[0], b = verts[1], c = verts[2];
      const ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2], vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
      let nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
      const l = Math.hypot(nx, ny, nz) || 1; nx /= l; ny /= l; nz /= l;
      let shade = Math.abs(nz) * 0.8 + Math.abs(nx) * 0.6 + (ny > 0 ? ny : -ny * 0.5);
      if (opts.fullbright || /_front_on$/.test(ref)) shade = 1;
      batch.quad(ref, verts, uvs, Math.min(1, shade), opts.material, opts.owner);
    }
  }
}

// ------------------------------------------------------------------ blockstates
function parseKey(k) {
  const o = {};
  if (!k || k === 'normal') return o;
  for (const kv of k.split(',')) { const [a, b] = kv.split('='); o[a] = b; }
  return o;
}

const DEFAULT_PROPS = { facing: 'north', active: 'false', formed: 'none', part: 'face' };
export const CONDUITS = ['fluid_pipe', 'drive_shaft', 'hv_cable', 'lv_cable', 'item_cable'];
const DIRS = { north: [0, 0, -1], south: [0, 0, 1], east: [1, 0, 0], west: [-1, 0, 0], up: [0, 1, 0], down: [0, -1, 0] };

/** -> [{model, x, y}] pour un bloc et des propriétés. */
export function resolveState(blockId, props = {}, seed) {
  const bs = NR.blockstates[blockId];
  if (!bs) return [];
  const p = Object.assign({}, DEFAULT_PROPS, props);
  const out = [];
  if (bs.variants) {
    let pick = null;
    for (const [k, v] of Object.entries(bs.variants)) {
      const kv = parseKey(k);
      if (Object.entries(kv).every(([a, b]) => String(p[a]) === b)) { pick = v; break; }
    }
    if (!pick) pick = Object.values(bs.variants)[0];
    let v = pick;
    if (Array.isArray(pick)) {
      v = pick[0];
      if (seed !== undefined && pick.length > 1) { // variantes pondérées comme en jeu, tirage stable par position
        const tot = pick.reduce((a, b) => a + (b.weight || 1), 0);
        let r = (Math.imul(seed ^ (seed >>> 15), 0x2c1b3c6d) >>> 0) % tot;
        for (const c of pick) { r -= (c.weight || 1); if (r < 0) { v = c; break; } }
      }
    }
    out.push({ model: v.model.split(':').pop(), x: v.x || 0, y: v.y || 0 });
  }
  for (const part of bs.multipart || []) {
    const w = part.when;
    let ok = true;
    if (w) {
      const conds = w.OR || [w];
      ok = conds.some(c => Object.entries(c).every(([a, b]) => String(b).split('|').includes(String(p[a]))));
    }
    if (ok) { const v = part.apply; out.push({ model: v.model.split(':').pop(), x: v.x || 0, y: v.y || 0 }); }
  }
  return out;
}

function emitBlock(batch, blockId, props, tx, ty, tz, opts) {
  const seed = (Math.round(tx) * 3129871) ^ (Math.round(tz) * 116129781) ^ (Math.round(ty) * 987654323);
  for (const s of resolveState(blockId, props, seed)) {
    const m = NR.models[s.model];
    if (m) emitModel(batch, m, s.x, s.y, tx, ty, tz, opts);
  }
}

function cubeModel(spec) {
  const all = spec.all;
  const t = { top: all || spec.top, front: all || spec.front || spec.side, side: all || spec.side };
  return { t, e: [{ from: [0, 0, 0], to: [16, 16, 16], faces: { down: { texture: '#top' }, up: { texture: '#top' }, north: { texture: '#front' }, south: { texture: '#side' }, east: { texture: '#side' }, west: { texture: '#side' } } }] };
}

function boxBatch(batch, x1, y1, z1, x2, y2, z2, ref, extra, owner) {
  const fc = { texture: '#a', uv: [0, 0, 16, 16] };
  const m = { t: { a: ref }, e: [{ from: [x1 * 16, y1 * 16, z1 * 16], to: [x2 * 16, y2 * 16, z2 * 16], faces: { down: fc, up: fc, north: fc, south: fc, east: fc, west: fc } }] };
  emitModel(batch, m, 0, 0, 0, 0, 0, { material: extra, fullbright: true, owner });
}

// ------------------------------------------------------------------ scène : caméra, contrôles, sélection, étiquettes, flux
class Stage {
  constructor(el, o = {}) {
    this.el = el;
    this.o = o;
    this.renderer = new THREE.WebGLRenderer({ antialias: false, alpha: true, preserveDrawingBuffer: !!o.preserve });
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    this.renderer.setClearColor(0x000000, 0);
    this.scene = new THREE.Scene();
    this.cam = new THREE.OrthographicCamera(-1, 1, 1, -1, -500, 500);
    this.home = { az: o.az ?? 135, el: o.elev ?? 30, zoom: o.zoom ?? 1 };
    this.az = this.home.az; this.el_ = this.home.el; this.zoom = this.home.zoom;
    this.target = new THREE.Vector3(0.5, 0.5, 0.5); this.target0 = this.target.clone();
    this.auto = o.auto !== false; this.autoSpeed = o.speed ?? 16;
    this.drag = null; this.inside = false; this.last = performance.now();
    this.hooks = []; this.labels = []; this.flows = []; this.pickables = [];
    this.raycaster = new THREE.Raycaster();
    el.querySelectorAll('canvas,.lbl-layer').forEach(n => n.remove());
    el.appendChild(this.renderer.domElement);
    this.canvas = this.renderer.domElement;
    this.canvas.style.touchAction = 'none';
    this.canvas.style.imageRendering = 'pixelated';
    this.canvas.style.display = 'block';
    this.layer = document.createElement('div');
    this.layer.className = 'lbl-layer';
    el.appendChild(this.layer);
    // contour de sélection
    const hg = new THREE.EdgesGeometry(new THREE.BoxGeometry(1, 1, 1));
    this.hl = new THREE.LineSegments(hg, new THREE.LineBasicMaterial({ color: 0xffe066, depthTest: false, transparent: true }));
    this.hl.renderOrder = 100; this.hl.visible = false;
    if (!o.static) this.bind();
    this.resize();
    if (typeof ResizeObserver !== 'undefined') { this.ro = new ResizeObserver(() => this.resize()); this.ro.observe(el); }
    this.running = !o.static;
    if (this.running) { this.loop = this.loop.bind(this); this.raf = requestAnimationFrame(this.loop); }
  }
  bind() {
    const c = this.canvas, pts = new Map();
    let down = null, pinch = null;
    c.addEventListener('contextmenu', e => e.preventDefault());
    c.addEventListener('pointerenter', () => { this.inside = true; });
    c.addEventListener('pointerleave', () => { this.inside = false; this.setHover(-1); });
    c.addEventListener('pointerdown', e => {
      c.setPointerCapture(e.pointerId);
      pts.set(e.pointerId, { x: e.clientX, y: e.clientY });
      down = { x: e.clientX, y: e.clientY, t: performance.now(), moved: 0 };
      this.drag = (e.button === 2 || e.button === 1 || e.shiftKey || e.ctrlKey) ? 'pan' : 'rot';
      if (pts.size === 2) { const [a, b] = [...pts.values()]; pinch = { d: Math.hypot(a.x - b.x, a.y - b.y), mx: (a.x + b.x) / 2, my: (a.y + b.y) / 2 }; }
      if (this.onInteract) this.onInteract();
    });
    c.addEventListener('pointermove', e => {
      const prev = pts.get(e.pointerId);
      if (!prev) { this.hoverAt(e.clientX, e.clientY); return; }
      const dx = e.clientX - prev.x, dy = e.clientY - prev.y;
      prev.x = e.clientX; prev.y = e.clientY;
      if (down) down.moved += Math.abs(dx) + Math.abs(dy);
      if (pts.size >= 2 && pinch) {
        const [a, b] = [...pts.values()];
        const d = Math.hypot(a.x - b.x, a.y - b.y), mx = (a.x + b.x) / 2, my = (a.y + b.y) / 2;
        this.zoomBy(d / (pinch.d || d));
        this.pan(mx - pinch.mx, my - pinch.my);
        pinch = { d, mx, my };
        return;
      }
      if (this.drag === 'pan') this.pan(dx, dy);
      else { this.az -= dx * 0.5; this.el_ = Math.max(-85, Math.min(89, this.el_ + dy * 0.4)); }
    });
    const up = e => {
      pts.delete(e.pointerId);
      if (pts.size < 2) pinch = null;
      if (down && down.moved < 6 && e.type === 'pointerup' && e.button === 0) {
        const o = this.pickAt(e.clientX, e.clientY);
        if (o >= 0 && this.onPick) this.onPick(o);
      }
      if (!pts.size) { this.drag = null; down = null; }
    };
    c.addEventListener('pointerup', up); c.addEventListener('pointercancel', up);
    c.addEventListener('dblclick', () => this.reset());
    c.addEventListener('wheel', e => { e.preventDefault(); this.zoomBy(e.deltaY > 0 ? 0.9 : 1.11); }, { passive: false });
  }
  /** Demi-hauteur visible : frame est calé pour un cadre large ; un cadre étroit (portrait, mobile) élargit la vue. */
  halfH() {
    if (this.fit) return Math.max(this.fit.h, this.fit.w / (this.aspect || 1)) * 1.06 / this.zoom;
    return (this.frame || 1) / this.zoom * Math.max(1, 1.1 / (this.aspect || 1.1));
  }
  /** Cadre auto : demi-largeur / demi-hauteur max de la boîte vue sous 12 azimuts (rien n'est coupé en rotation). */
  fitBox(mn, mx) {
    const c = [(mn[0] + mx[0]) / 2, (mn[1] + mx[1]) / 2, (mn[2] + mx[2]) / 2];
    const e = this.home.el * Math.PI / 180;
    let w = 0, hh = 0;
    for (let k = 0; k < 12; k++) {
      const a = k * Math.PI / 6;
      const dir = new THREE.Vector3(Math.cos(e) * Math.sin(a), Math.sin(e), Math.cos(e) * Math.cos(a));
      const right = new THREE.Vector3(0, 1, 0).cross(dir).normalize();
      const up = dir.clone().cross(right).normalize();
      for (let i = 0; i < 8; i++) {
        const p = new THREE.Vector3((i & 1 ? mx : mn)[0] - c[0], (i & 2 ? mx : mn)[1] - c[1], (i & 4 ? mx : mn)[2] - c[2]);
        w = Math.max(w, Math.abs(p.dot(right))); hh = Math.max(hh, Math.abs(p.dot(up)));
      }
    }
    this.fit = { w, h: hh };
    this.setTarget(c[0], c[1], c[2]);
  }
  zoomBy(f) { this.zoom = Math.max(0.25, Math.min(12, this.zoom * f)); }
  pan(dx, dy) {
    const h = this.canvas.clientHeight || 1;
    const k = (2 * this.halfH()) / h;
    this.cam.updateMatrixWorld();
    const right = new THREE.Vector3().setFromMatrixColumn(this.cam.matrixWorld, 0);
    const upv = new THREE.Vector3().setFromMatrixColumn(this.cam.matrixWorld, 1);
    this.target.addScaledVector(right, -dx * k).addScaledVector(upv, dy * k);
  }
  reset() { this.az = this.home.az; this.el_ = this.home.el; this.zoom = this.home.zoom; this.target.copy(this.target0); }
  setTarget(x, y, z) { this.target.set(x, y, z); this.target0.copy(this.target); }
  resize() {
    const w = Math.max(1, this.el.clientWidth), h = Math.max(1, this.el.clientHeight);
    this.renderer.setSize(w, h, false);
    this.canvas.style.width = '100%'; this.canvas.style.height = '100%';
    this.aspect = w / h;
  }
  place() {
    const a = this.az * Math.PI / 180, e = this.el_ * Math.PI / 180, d = 200;
    this.cam.position.set(this.target.x + d * Math.cos(e) * Math.sin(a), this.target.y + d * Math.sin(e), this.target.z + d * Math.cos(e) * Math.cos(a));
    this.cam.up.set(0, 1, 0);
    this.cam.lookAt(this.target);
    const hh = this.halfH();
    this.cam.left = -hh * this.aspect; this.cam.right = hh * this.aspect; this.cam.top = hh; this.cam.bottom = -hh;
    this.cam.near = -500; this.cam.far = 1000;
    this.cam.updateProjectionMatrix();
    this.cam.updateMatrixWorld();
  }
  // --- sélection
  pickAt(cx, cy) {
    if (!this.pickables.length) return -1;
    const r = this.canvas.getBoundingClientRect();
    const ndc = new THREE.Vector2(((cx - r.left) / r.width) * 2 - 1, -((cy - r.top) / r.height) * 2 + 1);
    this.place();
    this.raycaster.setFromCamera(ndc, this.cam);
    const hits = this.raycaster.intersectObjects(this.pickables.filter(m => m.visible && m.parent && m.parent.visible), false);
    for (const h of hits) {
      const own = h.object.userData.owners[Math.floor(h.faceIndex / 2)];
      if (own >= 0) return own;
    }
    return -1;
  }
  hoverAt(cx, cy) { if (this.onHover || this.ownerBox) this.setHover(this.pickAt(cx, cy)); }
  setHover(o) {
    if (o === this.hovered) return;
    this.hovered = o;
    const b = o >= 0 && this.ownerBox ? this.ownerBox(o) : null;
    if (b) {
      this.hl.scale.set(b[3] - b[0] + 0.04, b[4] - b[1] + 0.04, b[5] - b[2] + 0.04);
      this.hl.position.set((b[0] + b[3]) / 2, (b[1] + b[4]) / 2, (b[2] + b[5]) / 2);
      this.hl.visible = true;
      if (!this.hl.parent) this.scene.add(this.hl);
    } else this.hl.visible = false;
    this.canvas.style.cursor = o >= 0 && this.onPick ? 'pointer' : '';
    if (this.onHover) this.onHover(o);
  }
  registerPickables(group) { group.traverse(m => { if (m.isMesh && !m.userData.nopick) this.pickables.push(m); }); }
  // --- étiquettes HTML ancrées en 3D
  setLabels(list) {
    this.layer.innerHTML = '';
    this.labels = list.map(l => {
      const d = document.createElement('div');
      d.className = 'lbl' + (l.cls ? ' ' + l.cls : '');
      d.innerHTML = l.html;
      if (l.onClick) { d.style.pointerEvents = 'auto'; d.addEventListener('click', l.onClick); }
      if (l.tip) d.setAttribute('data-tip', l.tip);
      this.layer.appendChild(d);
      return { el: d, pos: new THREE.Vector3(l.pos[0], l.pos[1], l.pos[2]) };
    });
  }
  showLabels(v) { this.layer.style.display = v ? '' : 'none'; }
  placeLabels() {
    if (!this.labels.length || this.layer.style.display === 'none') return;
    const w = this.canvas.clientWidth, h = this.canvas.clientHeight, v = new THREE.Vector3();
    for (const l of this.labels) {
      v.copy(l.pos).project(this.cam);
      const inside = v.x > -1.05 && v.x < 1.05 && v.y > -1.05 && v.y < 1.05;
      l.el.style.display = inside ? '' : 'none';
      l.el.style.transform = 'translate(' + ((v.x + 1) / 2 * w).toFixed(1) + 'px,' + ((1 - v.y) / 2 * h).toFixed(1) + 'px)';
    }
  }
  // --- flux animés (particules le long d'un chemin)
  addFlow(path, color, opts = {}) {
    const P = path.map(p => new THREE.Vector3(p[0], p[1], p[2]));
    const seg = [0];
    for (let i = 1; i < P.length; i++) seg.push(seg[i - 1] + P[i].distanceTo(P[i - 1]));
    const len = seg[seg.length - 1];
    const n = Math.max(2, Math.round(len * (opts.density || 2.2)));
    const g = new THREE.BufferGeometry();
    g.setAttribute('position', new THREE.Float32BufferAttribute(new Float32Array(n * 3), 3));
    const m = new THREE.PointsMaterial({ color, size: opts.size || 6, sizeAttenuation: false, depthTest: false, transparent: true, opacity: 0.95 });
    const pts = new THREE.Points(g, m);
    pts.renderOrder = 60; pts.frustumCulled = false;
    this.scene.add(pts);
    const f = { pts, P, seg, len, n, speed: opts.speed || 1.6, t: 0 };
    this.flows.push(f);
    return f;
  }
  tickFlows(dt) {
    for (const f of this.flows) {
      if (!f.pts.visible) continue;
      f.t = (f.t + dt * f.speed) % f.len;
      const a = f.pts.geometry.attributes.position.array;
      for (let i = 0; i < f.n; i++) {
        let d = (f.t + i * f.len / f.n) % f.len, k = 1;
        while (k < f.seg.length - 1 && f.seg[k] < d) k++;
        const s0 = f.seg[k - 1], s1 = f.seg[k], u = s1 > s0 ? (d - s0) / (s1 - s0) : 0;
        a[i * 3] = f.P[k - 1].x + (f.P[k].x - f.P[k - 1].x) * u;
        a[i * 3 + 1] = f.P[k - 1].y + (f.P[k].y - f.P[k - 1].y) * u;
        a[i * 3 + 2] = f.P[k - 1].z + (f.P[k].z - f.P[k - 1].z) * u;
      }
      f.pts.geometry.attributes.position.needsUpdate = true;
    }
  }
  showFlows(v) { for (const f of this.flows) f.pts.visible = v; }
  render() { this.place(); this.renderer.render(this.scene, this.cam); this.placeLabels(); }
  loop(now) {
    if (!this.running) return;
    const dt = Math.min(0.1, (now - this.last) / 1000); this.last = now;
    if (this.auto && !this.drag && !this.inside) this.az += this.autoSpeed * dt;
    tickAnimations(now);
    this.tickFlows(dt);
    for (const h of this.hooks) h(dt, now);
    this.render();
    this.raf = requestAnimationFrame(this.loop);
  }
  fullscreen() {
    const el = this.el;
    if (document.fullscreenElement) document.exitFullscreen();
    else if (el.requestFullscreen) el.requestFullscreen();
  }
  dispose() {
    this.running = false; cancelAnimationFrame(this.raf);
    if (this.ro) this.ro.disconnect();
    this.clear();
    this.renderer.dispose();
    this.canvas.remove(); this.layer.remove();
  }
  clear() {
    for (const c of [...this.scene.children]) { this.scene.remove(c); c.traverse(o => { if (o.geometry && o !== this.hl) o.geometry.dispose(); }); }
    this.pickables = []; this.flows = []; this.hovered = -2; this.hl.visible = false;
  }
}

function addFloor(st, x1, z1, x2, z2, ref, y = 0) {
  const base = getTex(ref);
  const t = base.clone();
  t.wrapS = t.wrapT = THREE.RepeatWrapping;
  t.repeat.set(x2 - x1, z2 - z1);
  t.needsUpdate = true;
  const m = new THREE.MeshBasicMaterial({ map: t, color: 0x6c6c6c });
  const g = new THREE.PlaneGeometry(x2 - x1, z2 - z1);
  const mesh = new THREE.Mesh(g, m);
  mesh.rotation.x = -Math.PI / 2;
  mesh.position.set((x1 + x2) / 2, y - 0.002, (z1 + z2) / 2);
  mesh.renderOrder = -1;
  st.scene.add(mesh);
  // liseré cuivre autour du sol
  const edge = new THREE.LineSegments(new THREE.EdgesGeometry(new THREE.BoxGeometry(x2 - x1, 0.001, z2 - z1)), new THREE.LineBasicMaterial({ color: 0xa85929 }));
  edge.position.set((x1 + x2) / 2, y, (z1 + z2) / 2);
  st.scene.add(edge);
  return mesh;
}

// ------------------------------------------------------------------ visionneuse d'un bloc
export async function createBlockViewer(el, o) {
  await ready();
  const st = new Stage(el, { zoom: 1, elev: 28, az: 135, auto: o.auto !== false });
  st.frame = 0.95;
  st.setTarget(0.5, 0.5, 0.5);
  const state = { id: o.id, props: Object.assign({}, o.props || {}) };
  function draw() {
    st.clear();
    const b = new Batch();
    const item = NR.items[state.id];
    const bare = state.id.split(':').pop();
    if (item && item.kind === 'fluid') {
      boxBatch(b, 0.04, 0.04, 0.04, 0.96, 0.92, 0.96, item.tex, { alpha: 0.8 });
      const g = new THREE.Group(); b.build(g, 1); st.scene.add(g);
      const e = new THREE.LineSegments(new THREE.EdgesGeometry(new THREE.BoxGeometry(1, 1, 1)), new THREE.LineBasicMaterial({ color: 0xeeac70 }));
      e.position.set(0.5, 0.5, 0.5); st.scene.add(e);
      return;
    }
    if (item && item.kind === 'vanilla' && item.icon && item.icon.cube) emitModel(b, cubeModel(item.icon.cube), 0, 0, 0, 0, 0);
    else if (item && item.id.startsWith(MODID + ':') && NR.blockstates[bare]) emitBlock(b, bare, state.props, 0, 0, 0, {});
    else if (item && item.model) { const m = NR.models[item.model.replace('block/', '')]; if (m) emitModel(b, m, 0, 0, 0, 0, 0); }
    const g = new THREE.Group(); b.build(g, 0); st.scene.add(g);
    // petite dalle sous le bloc
    addFloor(st, -1, -1, 2, 2, MODID + ':blocks/baryte_concrete');
  }
  draw();
  return {
    stage: st, state,
    set(newId, props) { if (newId) state.id = newId; if (props) Object.assign(state.props, props); draw(); },
    setAuto(v) { st.auto = v; },
    reset() { st.reset(); },
    fullscreen() { st.fullscreen(); },
    dispose() { st.dispose(); },
  };
}

// ------------------------------------------------------------------ scène multi-blocs (centrale, salle des machines)
/**
 * cells : [{block, props, pos:[x,y,z], link:['west',..], cube, model}] ; les conduits se raccordent seuls au même type
 * et aux directions de `link`. flows : [{path, color, speed}] ; labels : [{pos, html, cls}] ; floor : [x1,z1,x2,z2].
 */
export async function createSceneViewer(el, o) {
  await ready();
  const st = new Stage(el, { zoom: o.zoom || 1, elev: o.elev ?? 32, az: o.az ?? 145, auto: o.auto !== false, speed: o.speed ?? 6, preserve: !!o.preserve });
  let cells = [];
  function build(conf) {
    st.clear();
    cells = conf.cells;
    const at = new Map(cells.map((c, i) => [c.pos.join(','), c]));
    const b = new Batch();
    let mn = [1e9, 1e9, 1e9], mx = [-1e9, -1e9, -1e9];
    cells.forEach((c, i) => {
      const [x, y, z] = c.pos;
      let props = Object.assign({}, c.props || {});
      if (CONDUITS.includes(c.block)) {
        for (const [d, v] of Object.entries(DIRS)) {
          const n = at.get((x + v[0]) + ',' + (y + v[1]) + ',' + (z + v[2]));
          if ((n && n.block === c.block && !(c.nolink || []).includes(d)) || (c.link || []).includes(d)) props[d] = 'true';
        }
      }
      if (c.cube) emitModel(b, cubeModel(c.cube), 0, 0, x, y, z, { owner: i });
      else if (c.model) emitModel(b, NR.models[c.model], 0, 0, x, y, z, { owner: i });
      else emitBlock(b, c.block, props, x, y, z, { owner: i });
      for (let k = 0; k < 3; k++) { mn[k] = Math.min(mn[k], c.pos[k]); mx[k] = Math.max(mx[k], c.pos[k] + 1); }
    });
    const g = new THREE.Group(); b.build(g, 0); st.scene.add(g);
    st.registerPickables(g);
    const fl = conf.floor || [mn[0] - 2, mn[2] - 2, mx[0] + 2, mx[2] + 2];
    addFloor(st, fl[0], fl[1], fl[2], fl[3], conf.floorTex || MODID + ':blocks/baryte_concrete', mn[1]);
    for (const f of conf.flows || []) st.addFlow(f.path, f.color, f);
    st.setLabels(conf.labels || []);
    const span = Math.max(mx[0] - mn[0], mx[2] - mn[2], (mx[1] - mn[1]) * 1.4);
    if (conf.az != null) st.home.az = conf.az;
    if (conf.zoom != null) st.home.zoom = conf.zoom;
    if (conf.elev != null) st.home.el = conf.elev;
    if (conf.fit) { st.fitBox(mn, [mx[0], mx[1] + (conf.labels && conf.labels.length ? 0.9 : 0), mx[2]]); }
    else {
      st.fit = null;
      st.frame = conf.frame || span * 0.36 + 1.2;
      st.setTarget((mn[0] + mx[0]) / 2, (mn[1] + mx[1]) / 2 * 0.8, (mn[2] + mx[2]) / 2);
    }
  }
  build(o);
  st.ownerBox = i => { const p = cells[i] && cells[i].pos; return p ? [p[0], p[1], p[2], p[0] + 1, p[1] + 1, p[2] + 1] : null; };
  st.onHover = i => { if (o.onHover) o.onHover(i >= 0 ? cells[i] : null, i); };
  st.onPick = i => { if (o.onPick) o.onPick(cells[i], i); };
  return {
    stage: st,
    update(conf) { build(Object.assign(o, conf)); },
    select(i) { st.hovered = -2; st.setHover(i); },
    setAuto(v) { st.auto = v; },
    showFlows(v) { st.showFlows(v); },
    showLabels(v) { st.showLabels(v); },
    reset() { st.reset(); },
    fullscreen() { st.fullscreen(); },
    dispose() { st.dispose(); },
  };
}

// ------------------------------------------------------------------ réacteur
const CELL_PORTS = {
  water: 'reactor_water_port', steam: 'reactor_steam_port', access: 'reactor_access_port', power: 'reactor_power_port',
  fin: 'reactor_fuel_input_port', fout: 'reactor_fuel_output_port',
};

/** Disposition du gabarit -> {cells: Map "x,y,z" -> {block, props, x, y, z, order}, W, H, D, ...}. Ordre de montage : 0 coins, 1 arêtes, 2 faces, 3 contrôleur, 4 équipements, 5 ports et verre. */
export function reactorLayout(tier, dims, opts = {}) {
  const [dx, dy, dz] = dims;
  const W = dx + 2, H = dy + 2, D = dz + 2;
  const xc = Math.floor(W / 2), yc = Math.floor(H / 2), zc = Math.floor(D / 2);
  const cells = new Map();
  const put = (x, y, z, block, props, order) => cells.set(x + ',' + y + ',' + z, { block, props: props || {}, x, y, z, order });
  for (let x = 0; x < W; x++) for (let y = 0; y < H; y++) for (let z = 0; z < D; z++) {
    const bx = x === 0 || x === W - 1, by = y === 0 || y === H - 1, bz = z === 0 || z === D - 1;
    const n = bx + by + bz;
    if (!n) continue;
    let part = 'face';
    if (n === 3) part = 'corner';
    else if (n === 2) part = !bx ? 'frame_x' : !by ? 'frame_y' : 'frame_z';
    put(x, y, z, 'reactor_casing', { formed: tier, part }, n === 3 ? 0 : n === 2 ? 1 : 2);
  }
  put(xc, yc, 0, 'reactor_controller_' + tier, {}, 3);
  const aux = NR.rules.topAux[tier];
  if (aux && yc + 1 < H - 1) put(xc, yc + 1, 0, aux, {}, 4);
  if (tier === NR.rules.coreCatcher && yc - 1 > 0) put(xc, yc - 1, 0, 'core_catcher', {}, 4);
  if (opts.ports) {
    const P = (x, y, z, k) => put(x, y, z, CELL_PORTS[k], { formed: tier }, 5);
    if (opts.ports === 'plant') {
      P(W - 1, 1, 1, 'steam'); P(W - 1, 1, D - 2, 'water');
    } else {
      if (dz >= 1) { P(W - 1, yc, zc, 'water'); P(0, yc, zc, 'steam'); }
      if (dx >= 1 && dz >= 1) P(xc, H - 1, zc, 'access');
      if (dx >= 3 && dz >= 1) { P(xc - 1, H - 1, zc, 'fin'); P(xc + 1, H - 1, zc, 'fout'); }
      P(xc, yc, D - 1, 'power');
    }
  }
  if (opts.glass) {
    if (opts.ports === 'plant') { if (dx >= 3) { put(xc - 1, yc, 0, 'reactor_glass', {}, 5); put(xc + 1, yc, 0, 'reactor_glass', {}, 5); } }
    else {
      if (dz >= 3) { put(W - 1, yc, zc + 1, 'reactor_glass', {}, 5); put(W - 1, yc, zc - 1, 'reactor_glass', {}, 5); }
      if (dx >= 3) { put(xc + 1, yc, D - 1, 'reactor_glass', {}, 5); put(xc - 1, yc, D - 1, 'reactor_glass', {}, 5); }
    }
  }
  return { cells, W, H, D, xc, yc, zc };
}

export async function createReactorViewer(el, o) {
  await ready();
  const st = new Stage(el, { zoom: 1, elev: 28, az: 135, auto: o.auto !== false, speed: 12, preserve: !!o.preserve });
  const opt = Object.assign({ tier: 'mk1', dims: [3, 3, 3], explode: 0, cut: 'none', ports: true, glass: false, rods: true, insertion: 0.5, water: 0.6, steam: true, build: 5, layer: 99 }, o);
  let stats = null, list = [], groups = [];
  const sign = (c, max) => (c === 0 ? -1 : c === max - 1 ? 1 : 0);

  function build() {
    st.clear();
    const L = reactorLayout(opt.tier, opt.dims, opt);
    const { W, H, D, cells } = L;
    const hidden = (x, y, z) => {
      if (opt.cut === 'x' && x > (W - 1) / 2) return true;
      if (opt.cut === 'y' && y > (H - 1) / 2) return true;
      if (opt.cut === 'z' && z < (D - 1) / 2) return true;
      return y > opt.layer;
    };
    const byGroup = {};
    list = [];
    let visible = 0;
    for (const c of cells.values()) {
      if (c.order > opt.build || hidden(c.x, c.y, c.z)) continue;
      const s = [sign(c.x, W), sign(c.y, H), sign(c.z, D)];
      const k = s.join(',');
      (byGroup[k] || (byGroup[k] = { b: new Batch(), s }));
      c.s = s;
      list.push(c);
      emitBlock(byGroup[k].b, c.block, c.props, c.x, c.y, c.z, { owner: list.length - 1 });
      visible++;
    }
    groups = [];
    for (const g of Object.values(byGroup)) {
      const grp = new THREE.Group();
      g.b.build(grp, 0);
      grp.userData.s = g.s;
      st.scene.add(grp);
      st.registerPickables(grp);
      groups.push(grp);
    }
    // intérieur : barres (colonnes RodLayout), eau, vapeur
    const iw = W - 2, ih = H - 2, id = D - 2;
    const ib = new Batch();
    const topY = Math.min(1 + ih, opt.layer + 1);
    if (opt.rods && opt.build >= 3) {
      for (let x = 0; x < iw; x += 2) for (let z = 0; z < id; z += 2) {
        if (opt.cut === 'x' && 1 + x > (W - 1) / 2) continue;
        if (opt.cut === 'z' && 1 + z < (D - 1) / 2) continue;
        const cx = 1 + x + 0.5, cz = 1 + z + 0.5;
        const fy = Math.min(1 + ih * 0.96, topY);
        if (fy > 1.05) boxBatch(ib, cx - 0.2, 1.02, cz - 0.2, cx + 0.2, fy, cz + 0.2, MODID + ':models/fuel_rod', null);
        const down = 1 + ih * 0.96 - Math.max(0.02, opt.insertion) * ih * 0.96;
        const cy2 = Math.min(1 + ih, topY);
        if (cy2 > down) boxBatch(ib, cx - 0.12, down, cz - 0.12, cx + 0.12, cy2, cz + 0.12, MODID + ':models/control_rod', null);
      }
    }
    const inner = new THREE.Group(); ib.build(inner, 2); st.scene.add(inner);
    const fb = new Batch();
    const x2 = opt.cut === 'x' ? Math.floor((W - 1) / 2) + 0.5 : W - 1;
    const z1 = opt.cut === 'z' ? Math.ceil((D - 1) / 2) - 0.5 : 1;
    const yMax = Math.min(opt.cut === 'y' ? Math.floor((H - 1) / 2) + 0.5 : H - 1, opt.layer + 1);
    const wl = Math.min(1 + ih * opt.water, yMax);
    if (opt.build >= 3) {
      if (opt.water > 0 && wl > 1) boxBatch(fb, 1, 1, z1, x2, wl, D - 1, MODID + ':models/reactor_water', { alpha: 0.7, tint: [0.25, 0.46, 0.89] });
      if (opt.steam && yMax > wl) boxBatch(fb, 1, Math.max(1, wl), z1, x2, yMax, D - 1, MODID + ':models/reactor_steam', { alpha: 0.5 });
    }
    const fg = new THREE.Group(); fb.build(fg, 3); st.scene.add(fg);
    addFloor(st, -3, -3, W + 3, D + 3, MODID + ':blocks/baryte_concrete');
    st.setTarget(W / 2, H / 2, D / 2);
    stats = { positions: cells.size, visible, W, H, D, interior: iw * ih * id };
    applyExplode();
  }

  function applyExplode() {
    const e = opt.explode * 2.2;
    for (const g of groups) g.position.set(g.userData.s[0] * e, g.userData.s[1] * e, g.userData.s[2] * e);
    const L = opt.dims;
    st.frame = Math.max(L[0], L[1], L[2]) * 0.9 + 2.2 + opt.explode * 3.5;
    st.hovered = -2; st.hl.visible = false;
  }
  st.ownerBox = i => {
    const c = list[i]; if (!c) return null;
    const e = opt.explode * 2.2;
    const ox = c.s[0] * e, oy = c.s[1] * e, oz = c.s[2] * e;
    return [c.x + ox, c.y + oy, c.z + oz, c.x + 1 + ox, c.y + 1 + oy, c.z + 1 + oz];
  };
  st.onHover = i => { if (o.onHover) o.onHover(i >= 0 ? list[i] : null); };
  st.onPick = i => { if (o.onPick) o.onPick(list[i]); };

  build();
  return {
    stage: st,
    update(patch) {
      const rebuild = ['tier', 'dims', 'cut', 'ports', 'glass', 'rods', 'insertion', 'water', 'steam', 'build', 'layer'].some(k => k in patch && JSON.stringify(patch[k]) !== JSON.stringify(opt[k]));
      Object.assign(opt, patch);
      if (rebuild) build(); else applyExplode();
      if ('auto' in patch) st.auto = patch.auto;
    },
    stats: () => stats,
    reset() { st.reset(); },
    fullscreen() { st.fullscreen(); },
    dispose() { st.dispose(); },
  };
}

// ------------------------------------------------------------------ icônes (rendu hors écran)
export async function renderIcons(specs, size = 128) {
  await ready();
  const holder = document.createElement('div');
  holder.style.cssText = 'position:fixed;left:-9999px;top:0;width:' + size + 'px;height:' + size + 'px';
  document.body.appendChild(holder);
  const st = new Stage(holder, { static: true, preserve: true, zoom: 1, elev: 30, az: 135 });
  st.renderer.setPixelRatio(1);
  st.renderer.setSize(size, size, false);
  st.aspect = 1; st.frame = 0.92;
  st.target.set(0.5, 0.5, 0.5);
  const out = {};
  for (const sp of specs) {
    st.clear();
    const b = new Batch();
    if (sp.cube) emitModel(b, cubeModel(sp.cube), 0, 0, 0, 0, 0);
    else if (sp.model) emitModel(b, NR.models[sp.model], 0, 0, 0, 0, 0);
    else emitBlock(b, sp.block, sp.props || {}, 0, 0, 0, {});
    const g = new THREE.Group(); b.build(g, 0); st.scene.add(g);
    st.render();
    out[sp.key] = st.canvas.toDataURL('image/png');
  }
  st.dispose(); holder.remove();
  return out;
}

export { THREE };
