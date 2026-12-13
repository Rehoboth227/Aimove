/* Rehoflames: page behaviour (nav, before/after, accordion, venom buttons, liquid river, forms). */
(() => {
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const reduce = matchMedia('(prefers-reduced-motion: reduce)').matches;
  const yr = $('#yr'); if (yr) yr.textContent = new Date().getFullYear();

  /* ---- nav ---- */
  const nav = $('#nav'), menu = $('#menu');
  if (nav) {
    const solid = () => nav.classList.toggle('solid', scrollY > 40 || !$('.hero'));
    addEventListener('scroll', solid, { passive: true }); solid();
    menu?.addEventListener('click', () => {
      const open = nav.classList.toggle('open'); menu.setAttribute('aria-expanded', open);
    });
    $$('#links a').forEach(a => a.addEventListener('click', () => { nav.classList.remove('open'); menu?.setAttribute('aria-expanded', 'false'); }));
  }

  /* ---- reveal on scroll ---- */
  const io = new IntersectionObserver(es => es.forEach(e => { if (e.isIntersecting) { e.target.classList.add('in'); io.unobserve(e.target); } }), { rootMargin: '0px 0px -8% 0px' });
  $$('.rv').forEach(el => io.observe(el));

  /* ---- 2. before/after hero ---- */
  const ba = $('#ba'), range = $('#baRange');
  if (ba && range) {
    const set = v => ba.style.setProperty('--pos', v + '%');
    range.addEventListener('input', () => set(range.value));
    // gentle intro sweep so people discover the slider
    if (!reduce) {
      let t0 = null;
      const sweep = t => {
        if (!t0) t0 = t;
        const k = Math.min(1, (t - t0) / 2200), e = 1 - Math.pow(1 - k, 3);
        const v = 56 + Math.sin(e * Math.PI * 2) * 18 * (1 - k);
        set(v); range.value = v;
        if (k < 1) requestAnimationFrame(sweep);
      };
      setTimeout(() => requestAnimationFrame(sweep), 700);
    }
  }

  /* ---- 7. image accordion ---- */
  const acc = $('#acc');
  if (acc) {
    const panels = $$('.panel', acc);
    const open = p => panels.forEach(x => { const on = x === p; x.classList.toggle('open', on); x.setAttribute('aria-expanded', on); });
    panels.forEach(p => {
      p.addEventListener('click', () => open(p));
      if (matchMedia('(hover:hover)').matches) p.addEventListener('mouseenter', () => open(p));
    });
  }

  /* ---- 4. venom buttons: dark goo floods from the cursor and throws tendrils ---- */
  const venom = btn => {
    const goo = document.createElement('span'); goo.className = 'v-goo'; goo.setAttribute('aria-hidden', 'true');
    goo.innerHTML = '<span class="v-base"></span><span class="v-core"></span>';
    btn.prepend(goo);
    const core = goo.querySelector('.v-core');
    let raf = 0, blobs = [], active = false;

    const spawn = (x, y, w, h) => {
      // tendrils: blobs launched outward from a point on the button's edge
      const n = 7;
      for (let i = 0; i < n; i++) {
        const el = document.createElement('span'); el.className = 'v-blob';
        const r = 6 + Math.random() * 10;
        el.style.width = el.style.height = r * 2 + 'px';
        goo.appendChild(el);
        const edgeX = 40 + Math.random() * w, edgeY = Math.random() < .5 ? 40 : 40 + h;
        const ang = Math.atan2(edgeY - (40 + y), edgeX - (40 + x)) + (Math.random() - .5) * .9;
        const reach = 14 + Math.random() * 26;
        blobs.push({ el, x: edgeX, y: edgeY, ang, reach, t: 0, life: 900 + Math.random() * 600, r });
      }
    };
    const tick = () => {
      const now = performance.now();
      blobs = blobs.filter(b => {
        if (!b.start) b.start = now;
        const k = (now - b.start) / b.life;
        if (k >= 1) { b.el.remove(); return false; }
        const out = Math.sin(k * Math.PI);            // stretch out then retract
        const d = b.reach * out;
        b.el.style.left = (b.x + Math.cos(b.ang) * d) + 'px';
        b.el.style.top = (b.y + Math.sin(b.ang) * d) + 'px';
        b.el.style.transform = `translate(-50%,-50%) scale(${.5 + out * .8})`;
        return true;
      });
      if (blobs.length || active) raf = requestAnimationFrame(tick); else raf = 0;
    };
    const point = e => {
      const r = btn.getBoundingClientRect();
      const x = (e.clientX ?? r.left + r.width / 2) - r.left, y = (e.clientY ?? r.top + r.height / 2) - r.top;
      core.style.setProperty('--vx', x + 'px'); core.style.setProperty('--vy', y + 'px');
      return { x, y, w: r.width, h: r.height };
    };
    const enter = e => {
      if (reduce) return;
      active = true; const p = point(e); spawn(p.x, p.y, p.w, p.h);
      if (!raf) raf = requestAnimationFrame(tick);
    };
    let last = 0;
    btn.addEventListener('pointerenter', enter);
    btn.addEventListener('focus', enter);
    btn.addEventListener('pointermove', e => {
      const p = point(e);
      if (!reduce && performance.now() - last > 260) { last = performance.now(); spawn(p.x, p.y, p.w, p.h); if (!raf) raf = requestAnimationFrame(tick); }
    });
    btn.addEventListener('pointerleave', () => { active = false; });
    btn.addEventListener('blur', () => { active = false; });
  };
  $$('.venom').forEach(venom);

  /* ---- 3. liquid distortion on the river ---- */
  const river = $('#river'), turb = $('#liqT'), disp = $('#liqD');
  if (river && turb && disp) {
    let amp = 12, target = 12, t = 0, run = false, vis = false;
    const frame = () => {
      t += 0.004; amp += (target - amp) * 0.06; target += (12 - target) * 0.02;
      turb.setAttribute('baseFrequency', `${(0.008 + Math.sin(t) * 0.002).toFixed(4)} ${(0.03 + Math.cos(t * 1.3) * 0.006).toFixed(4)}`);
      disp.setAttribute('scale', amp.toFixed(1));
      if (vis && !reduce) requestAnimationFrame(frame); else run = false;
    };
    const start = () => { if (!run && !reduce) { run = true; requestAnimationFrame(frame); } };
    new IntersectionObserver(([e]) => { vis = e.isIntersecting; if (vis) start(); }).observe(river);
    let lx = 0, ly = 0;
    river.addEventListener('pointermove', e => {
      const v = Math.hypot(e.clientX - lx, e.clientY - ly); lx = e.clientX; ly = e.clientY;
      target = Math.min(70, target + v * 0.6); start();
    });
    river.addEventListener('pointerdown', () => { target = 70; start(); });
    if (reduce) disp.setAttribute('scale', '6');
  }

  /* ---- forms (progressive: work without JS too) ---- */
  $$('form[data-ajax]').forEach(form => {
    const msg = form.querySelector('.msg') || form.nextElementSibling;
    form.addEventListener('submit', async e => {
      e.preventDefault();
      if (!form.reportValidity()) return;
      const btn = form.querySelector('[type=submit]'); btn.disabled = true;
      if (msg) { msg.className = 'msg'; msg.textContent = 'Sending…'; }
      try {
        const res = await fetch(form.action, { method: 'POST', body: new FormData(form), headers: { Accept: 'application/json' } });
        const data = await res.json().catch(() => ({}));
        if (!res.ok || !data.ok) throw new Error(data.error || 'Something went wrong. Please try again.');
        if (msg) { msg.className = 'msg ok'; msg.textContent = data.message || 'Received. Thank you.'; }
        form.reset();
        form.dispatchEvent(new CustomEvent('rf:sent', { detail: data }));
      } catch (err) {
        if (msg) { msg.className = 'msg bad'; msg.textContent = err.message === 'Failed to fetch' ? 'Could not reach the server. Check your connection and try again.' : err.message; }
      } finally { btn.disabled = false; }
    });
  });

  /* ---- copy buttons ---- */
  $$('[data-copy]').forEach(b => b.addEventListener('click', async () => {
    const old = b.textContent;
    try { await navigator.clipboard.writeText(b.dataset.copy); b.textContent = 'Copied'; } catch { b.textContent = 'Copy failed'; }
    setTimeout(() => (b.textContent = old), 1800);
  }));
})();
