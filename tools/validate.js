// node tools/validate.js  -> kiểm tra dữ liệu (số chữ = số âm tiết, chú âm hợp lệ, id trùng) và xuất pairs.json cho check_pinyin.py
const fs = require('fs'); const path = require('path');
const app = path.join(__dirname, '..', 'app');
global.window = global;
require(path.join(app, 'pinyin.js'));
for (const f of fs.readdirSync(app).filter(f => /^data_.*\.js$/.test(f)).sort()) require(path.join(app, f));
const P = global.Pinyin; let errors = 0; const pairs = []; const ids = new Set();
function check(h, p, where) {
  const chars = P.hanChars(h), syls = P.split(p);
  if (chars.length !== syls.length) { errors++; console.log(`[COUNT] ${where}: "${h}" (${chars.length} chữ) vs "${p}" (${syls.length} âm)`); }
  for (const s of syls) { const z = P.toZhuyin(s); if (!P.parse(s) || z.includes('?') || !/[0-5]$/.test(s)) { errors++; console.log(`[SYL] ${where}: "${s}" trong "${p}"`); } }
  pairs.push([chars.join(''), syls.join(' '), where]);
}
let nv = 0, ns = 0, nr = 0, nx = 0;
for (const ph of COURSE) for (const s of ph.sessions) {
  if (ids.has(s.id)) { errors++; console.log('[ID trùng]', s.id); } ids.add(s.id);
  (s.vocab || []).forEach((v, i) => { nv++; check(v[0], v[1], `${s.id} vocab#${i} ${v[2]}`); });
  (s.sentences || []).forEach((v, i) => { ns++; check(v[0], v[1], `${s.id} sent#${i}`); });
  (s.radicals || []).forEach((v, i) => { nr++; if (!P.parse(v[1])) { errors++; console.log('[RAD]', s.id, v); } });
  (s.reading ? s.reading.text : []).forEach((v, i) => check(v[0], v[1], `${s.id} read#${i}`));
  (s.dialog || []).forEach((v, i) => check(v[1], v[2], `${s.id} dlg#${i}`));
}
Object.keys(global.EXTRA || {}).forEach(id => {
  const e = EXTRA[id];
  if (!ids.has(id)) { errors++; console.log('[EXTRA id lạ]', id); }
  (e.dialog2 || []).forEach((v, i) => { nx++; check(v[1], v[2], `${id} dlg2#${i}`); });
  (e.reading ? e.reading.text : []).forEach((v, i) => { nx++; check(v[0], v[1], `${id} xread#${i}`); });
  (e.drills || []).forEach((d, i) => { d[3].forEach((slot, k) => { nx++; const parts = slot[0].split('，'), pp = slot[1].split('，'); let h = d[0], p = d[1]; parts.forEach((x, j) => { h = h.replace('{}', x); p = p.replace('{}', (pp[j] || '').trim()); }); check(h, p, `${id} drill#${i}.${k}`); }); });
});
console.log(`phases=${COURSE.length} sessions=${ids.size} vocab=${nv} sentences=${ns} radicals=${nr} extra=${nx} errors=${errors}`);
fs.writeFileSync(path.join(__dirname, 'pairs.json'), JSON.stringify(pairs));
// Mọi chữ Hán trong giáo trình phải có phân tích mặt chữ (app/chardecomp.js, nguồn ở tools/decomp)
require(path.join(app, 'chardecomp.js'));
{
  const D = global.CHARDECOMP, R = global.RADICALS, C = global.COMPONENTS, han = /[㐀-鿿]/g, all = new Set();
  const variant = {}; Object.keys(R).forEach(r => (R[r][2] || '').split('').forEach(v => { if (v) variant[v] = r; }));
  JSON.stringify([COURSE, global.EXTRA]).replace(han, c => { all.add(c); return c; });
  const miss = [...all].filter(c => !D[c]);
  const comps = new Set(); Object.values(D).forEach(d => (d[1] || '').split('+').forEach(x => { x = x.replace('*', ''); if (x) comps.add(x); }));
  const noName = [...comps].filter(x => !R[x] && !variant[x] && !C[x] && !D[x]);
  const badRad = Object.keys(D).filter(c => D[c][0] && !R[D[c][0]]);
  if (miss.length) { errors++; console.log('[MẶT CHỮ] thiếu phân tích:', miss.join('')); }
  if (noName.length) { errors++; console.log('[MẶT CHỮ] thành phần chưa có tên:', noName.join(' ')); }
  if (badRad.length) { errors++; console.log('[MẶT CHỮ] bộ thủ không hợp lệ:', badRad.join('')); }
  console.log(`mặt chữ: ${Object.keys(D).length} chữ, ${all.size} chữ dùng trong giáo trình, errors=${errors}`);
}
process.exit(errors ? 1 : 0);
