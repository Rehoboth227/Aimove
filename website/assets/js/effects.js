/* Rehoflames: scroll and canvas effects.
   1 exploded view · 5 spiral gallery · 9 3D parallax · 10 dither explosion · 6 particle portrait · 8 ASCII fire */
(() => {
  const $ = s => document.querySelector(s);
  const reduce = matchMedia('(prefers-reduced-motion: reduce)').matches;
  const clamp = (v, a = 0, b = 1) => Math.min(b, Math.max(a, v));
  const DPR = Math.min(2, devicePixelRatio || 1);

  // progress 0..1 of a tall sticky section
  const progress = el => { const r = el.getBoundingClientRect(); return clamp(-r.top / (r.height - innerHeight)); };

  // run a draw loop only while an element is on screen
  const whenVisible = (el, loop) => {
    let on = false, raf = 0;
    const step = t => { loop(t); if (on) raf = requestAnimationFrame(step); };
    new IntersectionObserver(([e]) => {
      on = e.isIntersecting;
      if (on && !raf) raf = requestAnimationFrame(step);
      if (!on) { cancelAnimationFrame(raf); raf = 0; }
    }, { rootMargin: '100px' }).observe(el);
  };

  /* ---------- 1. exploded view ---------- */
  const ex = $('#structure'), plates = [...document.querySelectorAll('#stack .plate')], layers = [...document.querySelectorAll('#layers li')];
  if (ex && plates.length) {
    const draw = () => {
      const p = reduce ? 1 : progress(ex);
      const e = p < .15 ? 0 : clamp((p - .15) / .6);           // explode between 15% and 75% of the scroll
      const ease = 1 - Math.pow(1 - e, 3);
      const gap = Math.min(innerWidth, 900) * 0.13;
      plates.forEach((pl, i) => {
        const z = (i - (plates.length - 1) / 2) * gap * ease * 1.15 + i * 4;   // closed: thin stack; open: spread apart
        pl.style.transform = `translateZ(${z}px)`;
        const on = ease > (i + .2) / plates.length;
        pl.classList.toggle('on', on);
        layers[i]?.classList.toggle('on', on);
      });
    };
    addEventListener('scroll', draw, { passive: true }); addEventListener('resize', draw); draw();
  }

  /* ---------- 5. spiral gallery ---------- */
  const TOPICS = ['The Gospel of Christ: the doorway to a journey', 'Repentance from dead works', 'Renewing the mind', 'Walking in faith', 'Faith in God',
    'Baptism of the Spirit', 'Evidence and purpose of tongues', 'Types of baptism', 'Faith and impartation', 'Faith, anointing and impartation',
    'Resurrection of the dead', 'Eternal judgement', 'Called for a purpose', 'Callings and offices', 'Evangelism'];
  const sp = $('#teaching'), helix = $('#helix');
  if (sp && helix) {
    const step = 34, rise = 46;                                 // degrees and px between cards
    const cards = TOPICS.map((t, i) => {
      const c = document.createElement('div'); c.className = 'tcard';
      c.innerHTML = `<span class="num">${String(i + 1).padStart(2, '0')}</span><span class="m">Month ${Math.floor(i / 5) + 1}</span><b></b>`;
      c.querySelector('b').textContent = t;
      helix.appendChild(c); return c;
    });
    const draw = () => {
      const p = reduce ? .5 : progress(sp);
      const small = innerWidth < 700, R = small ? 190 : Math.min(380, innerWidth * .36);
      const turn = p * (TOPICS.length - 1);                     // which card faces front
      cards.forEach((c, i) => {
        const a = (i - turn) * (small ? 42 : step);
        const y = (i - turn) * (small ? 64 : rise);
        const front = Math.cos(a * Math.PI / 180);
        c.style.transform = `rotateY(${a}deg) translateZ(${R}px) translateY(${y}px)`;
        c.style.opacity = clamp(.15 + front * .9 - Math.abs(y) / 900, 0, 1).toFixed(2);
        c.style.zIndex = Math.round(front * 100);
      });
      helix.style.transform = `translateZ(${-R}px) rotateX(-8deg)`;
    };
    addEventListener('scroll', draw, { passive: true }); addEventListener('resize', draw); draw();
  }

  /* ---------- 9. 3D parallax ---------- */
  const scene = $('#scene'), world = $('#world');
  if (scene && world) {
    const layersEl = [...world.querySelectorAll('.layer')];
    layersEl.forEach(l => { const z = +l.dataset.z; const s = 1 + (-z) / 900; l.style.transform = `translateZ(${z}px) scale(${s.toFixed(3)})`; });
    let mx = 0, my = 0, tx = 0, ty = 0;
    scene.addEventListener('pointermove', e => {
      const r = scene.getBoundingClientRect();
      tx = ((e.clientX - r.left) / r.width - .5) * 2; ty = ((e.clientY - r.top) / r.height - .5) * 2;
    });
    scene.addEventListener('pointerleave', () => { tx = 0; ty = 0; });
    if (!reduce) whenVisible(scene, () => {
      const r = scene.getBoundingClientRect();
      const sc = clamp(1 - (r.top + r.height / 2) / innerHeight, 0, 1) - .5;   // scroll tilt
      mx += (tx - mx) * .07; my += (ty - my) * .07;
      world.style.transform = `rotateY(${mx * 7}deg) rotateX(${(-my * 5 + sc * 8).toFixed(2)}deg)`;
    });
  }

  /* ---------- 10. dither explosion + prayer clock ---------- */
  const dEl = $('#dither'), dc = $('#ditherCanvas');
  const timeEl = $('#clockTime'), watchEl = $('#clockWatch'), bars = [...document.querySelectorAll('#watch i')];
  const lagos = () => {
    const parts = new Intl.DateTimeFormat('en-GB', { timeZone: 'Africa/Lagos', hour: '2-digit', minute: '2-digit', hour12: false }).formatToParts(new Date());
    const h = +parts.find(p => p.type === 'hour').value % 24, m = +parts.find(p => p.type === 'minute').value;
    return { h, m };
  };
  const tickClock = () => {
    if (!timeEl) return;
    const { h, m } = lagos(), w = Math.floor(h / 3), live = h % 3 === 0 && m < 30;
    const nx = (w + 1) % 8, nh = nx * 3, lbl = `${nh % 12 || 12} ${nh < 12 ? 'AM' : 'PM'}`;
    timeEl.textContent = String(h).padStart(2, '0') + ':' + String(m).padStart(2, '0');
    watchEl.textContent = live ? `Watch ${w + 1} of 8 is praying now` : `Next watch: ${lbl}`;
    bars.forEach((b, i) => b.classList.toggle('on', i === w));  // the current 3-hour watch
  };
  tickClock(); setInterval(tickClock, 15000);

  if (dEl && dc) {
    const ctx = dc.getContext('2d');
    const BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]].map(r => r.map(v => (v + .5) / 16));
    let pts = [], W = 0, boom = 0;
    const build = () => {
      const s = dEl.clientWidth; W = s; dc.width = s * DPR; dc.height = s * DPR; ctx.setTransform(DPR, 0, 0, DPR, 0, 0);
      const step = Math.max(4, Math.round(s / 110)), c = s / 2; pts = [];
      for (let y = 0, gy = 0; y < s; y += step, gy++) for (let x = 0, gx = 0; x < s; x += step, gx++) {
        const r = Math.hypot(x - c, y - c) / c;               // 0 centre .. 1 edge
        // a ring of light around the dark centre, fading out to the edges
        const ring = Math.exp(-Math.pow((r - .5) / .2, 2)) * 1.05 + Math.max(0, .3 - Math.abs(r - .78)) * .5;
        const d = r < .37 ? 0 : ring;
        if (d > BAYER[gy % 4][gx % 4]) {
          const a = Math.atan2(y - c, x - c);
          pts.push({ hx: x, hy: y, x, y, vx: 0, vy: 0, a, r, warm: Math.random() < .22 });
        }
      }
    };
    const explode = (k = 1) => {
      pts.forEach(p => { const f = (8 + Math.random() * 18) * k * (1.2 - p.r * .4); p.vx += Math.cos(p.a) * f; p.vy += Math.sin(p.a) * f; });
      boom = 1;
    };
    build(); addEventListener('resize', build);
    dEl.addEventListener('click', () => explode(1.2));
    let fired = false;
    new IntersectionObserver(([e]) => { if (e.isIntersecting && !fired && !reduce) { fired = true; pts.forEach(p => { p.x = W / 2 + Math.cos(p.a) * 4; p.y = W / 2 + Math.sin(p.a) * 4; }); explode(1.6); } }, { threshold: .4 }).observe(dEl);
    const dot = Math.max(1.4, W / 260);
    const draw = t => {
      ctx.clearRect(0, 0, W, W);
      const breathe = reduce ? 0 : Math.sin(t / 900) * .6;
      for (const p of pts) {
        p.vx += (p.hx - p.x) * .035; p.vy += (p.hy - p.y) * .035;      // spring home
        p.vx *= .86; p.vy *= .86; p.x += p.vx; p.y += p.vy;
        ctx.fillStyle = p.warm ? '#E0662B' : '#EFE7DA';
        const s = dot + (p.warm ? .4 : 0);
        ctx.fillRect(p.x + Math.cos(p.a) * breathe - s / 2, p.y + Math.sin(p.a) * breathe - s / 2, s, s);
      }
      boom *= .95;
    };
    if (reduce) draw(0); else whenVisible(dEl, draw);
  }

  /* ---------- 6. particle portrait ---------- */
  const pc = $('#portrait');
  if (pc) {
    const ctx = pc.getContext('2d');
    let P = [], W = 0, H = 0, mouse = { x: -999, y: -999, down: false };
    const figure = (g, w, h) => {
      // a figure with arms raised: head, robe, arms (drawn in unit space)
      g.save(); g.scale(w, h); g.fillStyle = '#fff'; g.strokeStyle = '#fff'; g.lineCap = 'round';
      g.beginPath(); g.arc(.5, .26, .065, 0, Math.PI * 2); g.fill();
      g.beginPath(); g.moveTo(.42, .35); g.quadraticCurveTo(.5, .32, .58, .35); g.lineTo(.66, .92); g.lineTo(.34, .92); g.closePath(); g.fill();
      g.lineWidth = .05; g.beginPath(); g.moveTo(.44, .38); g.quadraticCurveTo(.33, .28, .27, .1); g.moveTo(.56, .38); g.quadraticCurveTo(.67, .28, .73, .1); g.stroke();
      g.beginPath(); g.arc(.27, .09, .03, 0, Math.PI * 2); g.arc(.73, .09, .03, 0, Math.PI * 2); g.fill();
      g.restore();
    };
    const build = () => {
      W = pc.clientWidth; H = pc.clientHeight; pc.width = W * DPR; pc.height = H * DPR; ctx.setTransform(DPR, 0, 0, DPR, 0, 0);
      const off = document.createElement('canvas'); off.width = W; off.height = H;
      const g = off.getContext('2d'); figure(g, W, H);
      const data = g.getImageData(0, 0, W, H).data, gap = Math.max(4, Math.round(W / 95));
      P = [];
      for (let y = 0; y < H; y += gap) for (let x = 0; x < W; x += gap) {
        if (data[(y * W + x) * 4 + 3] > 128) {
          const heat = 1 - y / H;
          P.push({ hx: x, hy: y, x: Math.random() * W, y: H + Math.random() * 200, vx: 0, vy: 0, c: heat > .7 ? '#E9A54B' : heat > .4 ? '#E0662B' : '#B8441E', s: 1.2 + Math.random() * 1.6, f: Math.random() * 6.28 });
        }
      }
      if (reduce) P.forEach(p => { p.x = p.hx; p.y = p.hy; });
    };
    build(); addEventListener('resize', build);
    const pos = e => { const r = pc.getBoundingClientRect(); mouse.x = e.clientX - r.left; mouse.y = e.clientY - r.top; };
    pc.addEventListener('pointermove', pos);
    pc.addEventListener('pointerdown', e => { pos(e); mouse.down = true; });
    addEventListener('pointerup', () => (mouse.down = false));
    pc.addEventListener('pointerleave', () => { mouse.x = mouse.y = -999; mouse.down = false; });
    const draw = t => {
      ctx.clearRect(0, 0, W, H);
      const R = mouse.down ? 140 : 80;
      for (const p of P) {
        const dx = p.x - mouse.x, dy = p.y - mouse.y, d2 = dx * dx + dy * dy;
        if (d2 < R * R) { const d = Math.sqrt(d2) || 1, f = (R - d) / R * (mouse.down ? 9 : 5); p.vx += dx / d * f; p.vy += dy / d * f; }
        p.vx += (p.hx - p.x) * .02; p.vy += (p.hy - p.y) * .02;
        p.vx *= .88; p.vy *= .88; p.x += p.vx; p.y += p.vy;
        const flick = reduce ? 0 : Math.sin(t / 300 + p.f) * .6;
        ctx.globalAlpha = .75 + flick * .25; ctx.fillStyle = p.c;
        ctx.beginPath(); ctx.arc(p.x, p.y + flick, p.s, 0, 6.283); ctx.fill();
      }
      ctx.globalAlpha = 1;
    };
    if (reduce) draw(0); else whenVisible(pc, draw);
  }

  /* ---------- 8. ASCII fire ---------- */
  const ac = $('#ascii');
  if (ac) {
    const ctx = ac.getContext('2d');
    const CH = ' .,:;=+*xX#%@';
    const COL = ['#2a1208', '#4a1c0c', '#7A2E14', '#9a3a17', '#B8441E', '#cc5322', '#E0662B', '#e88a3e', '#E9A54B', '#f3c27a', '#fbe3b4', '#fff2d8', '#ffffff'];
    let cols = 0, rows = 0, cw = 0, chh = 0, fire = [], W = 0, H = 0, last = 0;
    const build = () => {
      W = ac.clientWidth; H = ac.clientHeight; ac.width = W * DPR; ac.height = H * DPR; ctx.setTransform(DPR, 0, 0, DPR, 0, 0);
      const fs = W < 600 ? 10 : 13; ctx.font = `${fs}px ui-monospace, Menlo, Consolas, monospace`; ctx.textBaseline = 'top';
      cw = ctx.measureText('M').width; chh = fs * 1.05;
      cols = Math.ceil(W / cw); rows = Math.ceil(H / chh); fire = new Array(cols * rows).fill(0);
    };
    build(); addEventListener('resize', build);
    const MAX = CH.length - 1;
    const stepFire = () => {
      for (let x = 0; x < cols; x++) {                          // fuel the bottom row, hotter in the middle
        const mid = 1 - Math.abs(x / cols - .5) * 1.3;
        fire[(rows - 1) * cols + x] = Math.random() < .9 ? Math.round(MAX * clamp(mid + .25)) : 0;
      }
      for (let y = 0; y < rows - 1; y++) for (let x = 0; x < cols; x++) {
        const src = (y + 1) * cols + x, decay = Math.random() < .8 ? 1 : 0;
        const wind = Math.round(Math.random() * 2 - 1);
        const dst = y * cols + clamp(x + wind, 0, cols - 1);
        fire[dst] = Math.max(0, fire[src] - decay);
      }
    };
    const render = () => {
      ctx.clearRect(0, 0, W, H);
      for (let y = 0; y < rows; y++) for (let x = 0; x < cols; x++) {
        const v = fire[y * cols + x]; if (!v) continue;
        ctx.fillStyle = COL[v]; ctx.fillText(CH[v], x * cw, y * chh);
      }
    };
    if (reduce) { for (let i = 0; i < rows * 2; i++) stepFire(); render(); }
    else whenVisible(ac, t => { if (t - last > 55) { last = t; stepFire(); render(); } });
  }
})();
