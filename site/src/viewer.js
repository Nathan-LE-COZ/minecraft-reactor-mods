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

const SHADE = { down: 0.5, up: 1, north: 0.8, south: 0.8, east: 0.6, west: 0.6 };

/** Accumule des quads par référence de texture. */
export class Batch {
  constructor() { this.parts = {}; }
  quad(ref, verts, uvs, shade, extra) {
    const p = this.parts[ref] || (this.parts[ref] = { pos: [], uv: [], col: [], idx: [], extra });
    const o = p.pos.length / 3;
    for (let i = 0; i < 4; i++) {
      p.pos.push(verts[i][0], verts[i][1], verts[i][2]);
      p.uv.push(uvs[i][0], uvs[i][1]);
      const tn = extra && extra.tint;
      p.col.push(tn ? shade * tn[0] : shade, tn ? shade * tn[1] : shade, tn ? shade * tn[2] : shade);
    }
    p.idx.push(o, o + 1, o + 2, o, o + 2, o + 3);
  }
  build(group, order = 0) {
    for (const [ref, p] of Object.entries(this.parts)) {
      const g = new THREE.BufferGeometry();
      g.setAttribute('position', new THREE.Float32BufferAttribute(p.pos, 3));
      g.setAttribute('uv', new THREE.Float32BufferAttribute(p.uv, 2));
      g.setAttribute('color', new THREE.Float32BufferAttribute(p.col, 3));
      g.setIndex(p.idx);
      const mesh = new THREE.Mesh(g, material(ref, p.extra));
      mesh.renderOrder = order + (p.extra && p.extra.alpha ? 10 : 0);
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
    const pos = [xs, ys, zs];
    for (const [face, fd] of Object.entries(el.faces || {})) {
      if (opts.skipFaces && opts.skipFaces.includes(face)) continue;
      let ref = fd.texture;
      if (ref && ref[0] === '#') ref = tex[ref.slice(1)];
      if (!ref || ref[0] === '#') continue;
      const uv = fd.uv || defaultUV(face, f, t);
      const rot = (fd.rotation || 0) / 90;
      const verts = [], uvs = [];
      for (let i = 0; i < 4; i++) {
        const vi = FACE_VERTS[face][i];
        // indices 0..2 = x1,y1,z1 ; 3..5 = x2,y2,z2 -> (axe, bas/haut)
        let v = [xs[vi[0] === 3 ? 1 : 0], ys[vi[1] === 4 ? 1 : 0], zs[vi[2] === 5 ? 1 : 0]];
        if (el.rotation) {
          const r = el.rotation;
          v = rotAxis(v, r.axis, r.angle, r.origin);
          if (r.rescale) { /* rare : ignoré */ }
        }
        if (rotX) v = rotAxis(v, 'x', -rotX, [8, 8, 8]);
        if (rotY) v = rotAxis(v, 'y', -rotY, [8, 8, 8]);
        verts.push([v[0] / 16 + tx, v[1] / 16 + ty, v[2] / 16 + tz]);
        const j = (i + rot) % 4;
        uvs.push([(j < 2 ? uv[0] : uv[2]) / 16, ((j === 0 || j === 3) ? uv[1] : uv[3]) / 16]);
      }
      // normale pour l'ombrage
      const a = verts[0], b = verts[1], c = verts[2];
      const ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2], vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
      let nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
      const l = Math.hypot(nx, ny, nz) || 1; nx /= l; ny /= l; nz /= l;
      let shade = Math.abs(nz) * 0.8 + Math.abs(nx) * 0.6 + (ny > 0 ? ny : -ny * 0.5);
      if (opts.fullbright || /_front_on$/.test(ref)) shade = 1;
      batch.quad(ref, verts, uvs, Math.min(1, shade), opts.material);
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

/** -> [{model, x, y}] pour un bloc et des propriétés. */
export function resolveState(blockId, props = {}) {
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
    const v = Array.isArray(pick) ? pick[0] : pick;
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
  for (const s of resolveState(blockId, props)) {
    const m = NR.models[s.model];
    if (m) emitModel(batch, m, s.x, s.y, tx, ty, tz, opts);
  }
}

// ------------------------------------------------------------------ scène commune
class Stage {
  constructor(el, o = {}) {
    this.el = el;
    this.renderer = new THREE.WebGLRenderer({ antialias: false, alpha: true, preserveDrawingBuffer: !!o.preserve });
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    this.renderer.setClearColor(0x000000, 0);
    this.scene = new THREE.Scene();
    this.cam = new THREE.OrthographicCamera(-1, 1, 1, -1, -100, 100);
    this.az = o.az ?? 135; this.el_ = o.elev ?? 30; this.zoom = o.zoom ?? 1; this.target = new THREE.Vector3(0.5, 0.5, 0.5);
    this.auto = o.auto !== false; this.autoSpeed = o.speed ?? 18;
    this.dragging = false; this.last = performance.now();
    this.hooks = [];
    el.innerHTML = '';
    el.appendChild(this.renderer.domElement);
    this.canvas = this.renderer.domElement;
    this.canvas.style.touchAction = 'none';
    this.canvas.style.imageRendering = 'pixelated';
    if (!o.static) this.bind();
    this.resize();
    if (typeof ResizeObserver !== 'undefined') { this.ro = new ResizeObserver(() => this.resize()); this.ro.observe(el); }
    this.running = !o.static;
    if (this.running) this.loop = this.loop.bind(this), this.raf = requestAnimationFrame(this.loop);
  }
  bind() {
    const c = this.canvas; let px = 0, py = 0;
    c.addEventListener('pointerdown', e => { this.dragging = true; px = e.clientX; py = e.clientY; c.setPointerCapture(e.pointerId); });
    c.addEventListener('pointermove', e => {
      if (!this.dragging) return;
      this.az -= (e.clientX - px) * 0.6; this.el_ = Math.max(-10, Math.min(85, this.el_ + (e.clientY - py) * 0.4));
      px = e.clientX; py = e.clientY;
    });
    const up = () => { this.dragging = false; };
    c.addEventListener('pointerup', up); c.addEventListener('pointercancel', up);
    c.addEventListener('wheel', e => { e.preventDefault(); this.zoom = Math.max(0.4, Math.min(4, this.zoom * (e.deltaY > 0 ? 0.92 : 1.08))); }, { passive: false });
  }
  resize() {
    const w = Math.max(1, this.el.clientWidth), h = Math.max(1, this.el.clientHeight);
    this.renderer.setSize(w, h, false);
    this.canvas.style.width = '100%'; this.canvas.style.height = '100%';
    this.aspect = w / h;
  }
  place() {
    const a = this.az * Math.PI / 180, e = this.el_ * Math.PI / 180, d = 40;
    this.cam.position.set(this.target.x + d * Math.cos(e) * Math.sin(a), this.target.y + d * Math.sin(e), this.target.z + d * Math.cos(e) * Math.cos(a));
    this.cam.up.set(0, 1, 0);
    this.cam.lookAt(this.target);
    const hh = (this.frame || 1) / this.zoom;
    this.cam.left = -hh * this.aspect; this.cam.right = hh * this.aspect; this.cam.top = hh; this.cam.bottom = -hh;
    this.cam.updateProjectionMatrix();
  }
  render() { this.place(); this.renderer.render(this.scene, this.cam); }
  loop(now) {
    if (!this.running) return;
    const dt = Math.min(0.1, (now - this.last) / 1000); this.last = now;
    if (this.auto && !this.dragging) this.az += this.autoSpeed * dt;
    tickAnimations(now);
    for (const h of this.hooks) h(dt, now);
    this.render();
    this.raf = requestAnimationFrame(this.loop);
  }
  dispose() {
    this.running = false; cancelAnimationFrame(this.raf);
    if (this.ro) this.ro.disconnect();
    this.renderer.dispose();
    this.scene.traverse(o => { if (o.geometry) o.geometry.dispose(); });
    this.el.innerHTML = '';
  }
  clear() {
    for (const c of [...this.scene.children]) { this.scene.remove(c); c.traverse(o => { if (o.geometry) o.geometry.dispose(); }); }
  }
}

function edgesBox(x1, y1, z1, x2, y2, z2, color = 0xffffff) {
  const g = new THREE.BoxGeometry(x2 - x1, y2 - y1, z2 - z1);
  const l = new THREE.LineSegments(new THREE.EdgesGeometry(g), new THREE.LineBasicMaterial({ color, transparent: true, opacity: 0.55 }));
  l.position.set((x1 + x2) / 2, (y1 + y2) / 2, (z1 + z2) / 2);
  return l;
}

function boxBatch(batch, x1, y1, z1, x2, y2, z2, ref, extra) {
  const m = { t: { a: ref }, e: [{ from: [x1 * 16, y1 * 16, z1 * 16], to: [x2 * 16, y2 * 16, z2 * 16], faces: { down: { texture: '#a', uv: [0, 0, 16, 16] }, up: { texture: '#a', uv: [0, 0, 16, 16] }, north: { texture: '#a', uv: [0, 0, 16, 16] }, south: { texture: '#a', uv: [0, 0, 16, 16] }, east: { texture: '#a', uv: [0, 0, 16, 16] }, west: { texture: '#a', uv: [0, 0, 16, 16] } } }] };
  emitModel(batch, m, 0, 0, 0, 0, 0, { material: extra, fullbright: true });
}

// ------------------------------------------------------------------ visionneuse de bloc
/** Modèle de remplacement pour un cube vanilla {top, side, front | all}. */
function cubeModel(spec) {
  const all = spec.all;
  const t = { top: all || spec.top, front: all || spec.front || spec.side, side: all || spec.side };
  return { t, e: [{ from: [0, 0, 0], to: [16, 16, 16], faces: { down: { texture: '#top' }, up: { texture: '#top' }, north: { texture: '#front' }, south: { texture: '#side' }, east: { texture: '#side' }, west: { texture: '#side' } } }] };
}

export async function createBlockViewer(el, o) {
  await ready();
  const st = new Stage(el, { zoom: 1, elev: 28, az: 135, auto: o.auto !== false });
  st.frame = 0.95;
  const state = { id: o.id, props: Object.assign({}, o.props || {}), fluid: o.fluid || null };
  const api = {
    stage: st, state,
    set(newId, props) {
      if (newId) state.id = newId;
      if (props) Object.assign(state.props, props);
      draw();
    },
    setAuto(v) { st.auto = v; },
    reset() { st.az = 135; st.el_ = 28; st.zoom = 1; },
    dispose() { st.dispose(); },
  };
  function draw() {
    st.clear();
    const b = new Batch();
    const item = NR.items[state.id];
    const bare = state.id.split(':').pop();
    if (item && item.kind === 'fluid') {
      boxBatch(b, 0.04, 0.04, 0.04, 0.96, 0.92, 0.96, item.tex, { alpha: 0.8 });
      const g = new THREE.Group(); b.build(g, 1); st.scene.add(g);
      st.scene.add(edgesBox(0, 0, 0, 1, 1, 1, 0xffffff));
      return;
    }
    if (item && item.kind === 'vanilla' && item.icon && item.icon.cube) {
      emitModel(b, cubeModel(item.icon.cube), 0, 0, 0, 0, 0);
    } else if (item && item.id.startsWith(MODID + ':') && NR.blockstates[bare]) {
      emitBlock(b, bare, state.props, 0, 0, 0, {});
    } else if (item && item.model) {
      const m = NR.models[item.model.replace('block/', '')];
      if (m) emitModel(b, m, 0, 0, 0, 0, 0);
    }
    const g = new THREE.Group(); b.build(g, 0); st.scene.add(g);
    if (state.fluid) {
      const fb = new Batch();
      boxBatch(fb, 0.12, 0.12, 0.12, 0.88, 0.12 + 0.76 * state.fluid.level, 0.88, state.fluid.ref, { alpha: 0.75 });
      const fg = new THREE.Group(); fb.build(fg, 1); st.scene.add(fg);
    }
  }
  draw();
  return api;
}

// ------------------------------------------------------------------ réacteur
const CELL_PORTS = {
  water: 'reactor_water_port', steam: 'reactor_steam_port', access: 'reactor_access_port', power: 'reactor_power_port',
  fin: 'reactor_fuel_input_port', fout: 'reactor_fuel_output_port', glass: 'reactor_glass',
};

/** Disposition du gabarit : -> Map "x,y,z" -> {block, props}. */
export function reactorLayout(tier, dims, opts = {}) {
  const [dx, dy, dz] = dims;
  const W = dx + 2, H = dy + 2, D = dz + 2;
  const xc = Math.floor(W / 2), yc = Math.floor(H / 2), zc = Math.floor(D / 2);
  const cells = new Map();
  const put = (x, y, z, block, props = {}) => cells.set(x + ',' + y + ',' + z, { block, props, x, y, z });
  for (let x = 0; x < W; x++) for (let y = 0; y < H; y++) for (let z = 0; z < D; z++) {
    const bx = x === 0 || x === W - 1, by = y === 0 || y === H - 1, bz = z === 0 || z === D - 1;
    const n = bx + by + bz;
    if (!n) continue;
    let part = 'face';
    if (n === 3) part = 'corner';
    else if (n === 2) part = !bx ? 'frame_x' : !by ? 'frame_y' : 'frame_z';
    put(x, y, z, 'reactor_casing', { formed: tier, part });
  }
  put(xc, yc, 0, 'reactor_controller_' + tier);
  const aux = NR.rules.topAux[tier];
  if (aux && yc + 1 < H - 1) put(xc, yc + 1, 0, aux);
  if (tier === NR.rules.coreCatcher && yc - 1 > 0) put(xc, yc - 1, 0, 'core_catcher');
  if (opts.ports) {
    const P = (x, y, z, k) => put(x, y, z, CELL_PORTS[k], { formed: tier });
    if (dz >= 1) { P(W - 1, yc, zc, 'water'); P(0, yc, zc, 'steam'); }
    if (dx >= 1 && dz >= 1) { P(xc, H - 1, zc, 'access'); }
    if (dx >= 3 && dz >= 1) { P(xc - 1, H - 1, zc, 'fin'); P(xc + 1, H - 1, zc, 'fout'); }
    P(xc, yc, D - 1, 'power');
  }
  if (opts.glass) {
    if (dz >= 3) { put(W - 1, yc, zc + 1, 'reactor_glass'); put(W - 1, yc, zc - 1, 'reactor_glass'); }
    if (dx >= 3) { put(xc + 1, yc, D - 1, 'reactor_glass'); put(xc - 1, yc, D - 1, 'reactor_glass'); }
  }
  return { cells, W, H, D, xc, yc, zc };
}

export async function createReactorViewer(el, o) {
  await ready();
  const st = new Stage(el, { zoom: 1, elev: 28, az: 135, auto: o.auto !== false, speed: 14, preserve: !!o.preserve });
  const opt = Object.assign({ tier: 'mk1', dims: [3, 3, 3], explode: 0, cut: 'none', ports: true, glass: false, rods: true, insertion: 0.5, water: 0.6, steam: true, auto: true }, o);
  let stats = null;
  const dynamic = { groups: [] };

  function sign(c, max) { return c === 0 ? -1 : c === max - 1 ? 1 : 0; }

  function build() {
    st.clear();
    const L = reactorLayout(opt.tier, opt.dims, opt);
    const { W, H, D, cells } = L;
    const hidden = (x, y, z) => {
      if (opt.cut === 'x') return x > (W - 1) / 2;
      if (opt.cut === 'y') return y > (H - 1) / 2;
      if (opt.cut === 'z') return z < (D - 1) / 2;
      return false;
    };
    const groups = {};
    let visible = 0;
    for (const c of cells.values()) {
      if (hidden(c.x, c.y, c.z)) continue;
      const k = sign(c.x, W) + ',' + sign(c.y, H) + ',' + sign(c.z, D);
      (groups[k] || (groups[k] = { b: new Batch(), s: [sign(c.x, W), sign(c.y, H), sign(c.z, D)] }));
      emitBlock(groups[k].b, c.block, c.props, c.x, c.y, c.z, {});
      visible++;
    }
    dynamic.groups = [];
    const span = Math.max(W, H, D);
    for (const g of Object.values(groups)) {
      const grp = new THREE.Group();
      g.b.build(grp, 0);
      grp.userData.s = g.s;
      st.scene.add(grp);
      dynamic.groups.push(grp);
    }
    // intérieur : barres de combustible et de contrôle, eau / vapeur
    const inner = new THREE.Group();
    const ib = new Batch();
    const iw = W - 2, ih = H - 2, id = D - 2;
    const clipX = opt.cut === 'x' ? Math.floor((W - 1) / 2) : 99;
    if (opt.rods) {
      const cols = [];
      for (let x = 0; x < iw; x += 2) for (let z = 0; z < id; z += 2) cols.push([x, z]);
      for (const [x, z] of cols) {
        if (opt.cut === 'x' && 1 + x > clipX - 0.01) continue;
        if (opt.cut === 'z' && 1 + z < (D - 1) / 2) continue;
        const cx = 1 + x + 0.5, cz = 1 + z + 0.5;
        boxBatch(ib, cx - 0.2, 1.02, cz - 0.2, cx + 0.2, 1 + ih * 0.96, cz + 0.2, 'newreactors:models/fuel_rod', null);
        const down = 1 + ih * 0.96 - Math.max(0.02, opt.insertion) * ih * 0.96;
        boxBatch(ib, cx - 0.12, down, cz - 0.12, cx + 0.12, 1 + ih, cz + 0.12, 'newreactors:models/control_rod', null);
      }
    }
    ib.build(inner, 2);
    st.scene.add(inner);
    const fb = new Batch();
    const wl = 1 + ih * opt.water;
    const x2 = opt.cut === 'x' ? Math.min(W - 1, Math.floor((W - 1) / 2) + 0.0) : W - 1;
    const z1 = opt.cut === 'z' ? Math.ceil((D - 1) / 2) : 1;
    const y2 = opt.cut === 'y' ? Math.min(wl, Math.floor((H - 1) / 2) + 1) : wl;
    if (opt.water > 0 && x2 > 1 && y2 > 1 && z1 < D - 1) boxBatch(fb, 1, 1, z1, x2, y2, D - 1, 'newreactors:models/reactor_water', { alpha: 0.7, tint: [0.25, 0.46, 0.89] });
    if (opt.steam) {
      const ys = Math.max(wl, 1), ye = opt.cut === 'y' ? Math.min(H - 1, Math.floor((H - 1) / 2) + 1) : H - 1;
      if (ye > ys && x2 > 1 && z1 < D - 1) boxBatch(fb, 1, ys, z1, x2, ye, D - 1, 'newreactors:models/reactor_steam', { alpha: 0.55 });
    }
    const fg = new THREE.Group(); fb.build(fg, 3); st.scene.add(fg);
    st.target.set(W / 2, H / 2, D / 2);
    st.frame = Math.max(W, H, D) * 0.78 + opt.explode * 1.6;
    stats = { positions: cells.size, visible, W, H, D, interior: iw * ih * id };
    applyExplode();
  }

  function applyExplode() {
    const e = opt.explode * 2.2;
    for (const g of dynamic.groups) g.position.set(g.userData.s[0] * e, g.userData.s[1] * e, g.userData.s[2] * e);
    const L = opt.dims; st.frame = Math.max(L[0], L[1], L[2]) * 0.9 + 2.2 + opt.explode * 3.5;
  }

  build();
  return {
    stage: st,
    update(patch) {
      const rebuild = ['tier', 'dims', 'cut', 'ports', 'glass', 'rods', 'insertion', 'water', 'steam'].some(k => k in patch && JSON.stringify(patch[k]) !== JSON.stringify(opt[k]));
      Object.assign(opt, patch);
      if (rebuild) build(); else applyExplode();
      if ('auto' in patch) st.auto = patch.auto;
    },
    stats: () => stats,
    reset() { st.az = 135; st.el_ = 28; st.zoom = 1; },
    dispose() { st.dispose(); },
  };
}

// ------------------------------------------------------------------ icônes (rendu hors écran)
export async function renderIcons(specs, size = 128) {
  await ready();
  const holder = document.createElement('div');
  holder.style.cssText = 'position:fixed;left:-9999px;top:0;width:%spx;height:%spx'.replace(/%s/g, size);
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
