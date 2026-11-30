// node tools/validate.js  -> in ra lỗi cấu trúc dữ liệu + xuất danh sách (hanzi, pinyin) để đối chiếu pypinyin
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
let nv = 0, ns = 0, nr = 0;
for (const ph of COURSE) for (const s of ph.sessions) {
  if (ids.has(s.id)) { errors++; console.log('[ID trùng]', s.id); } ids.add(s.id);
  (s.vocab || []).forEach((v, i) => { nv++; check(v[0], v[1], `${s.id} vocab#${i} ${v[2]}`); });
  (s.sentences || []).forEach((v, i) => { ns++; check(v[0], v[1], `${s.id} sent#${i}`); });
  (s.radicals || []).forEach((v, i) => { nr++; const chars = P.hanChars(v[0].split(/[\/ (]/)[0]); if (!P.parse(v[1])) { errors++; console.log('[RAD]', s.id, v); } });
  (s.reading || { text: [] }).text.forEach((v, i) => check(v[0], v[1], `${s.id} read#${i}`));
  (s.dialog || []).forEach((v, i) => check(v[1], v[2], `${s.id} dlg#${i}`));
}
console.log(`phases=${COURSE.length} sessions=${ids.size} vocab=${nv} sentences=${ns} radicals=${nr} errors=${errors}`);
fs.writeFileSync(path.join(__dirname, 'pairs.json'), JSON.stringify(pairs));
process.exit(errors ? 1 : 0);
