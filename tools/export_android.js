/* Xuất dữ liệu giáo trình từ app/*.js (nguồn duy nhất) sang JSON cho app Android.
   Chạy: node tools/export_android.js   → android/app/src/main/assets/content/*.json */
const fs = require('fs'), path = require('path');
const ROOT = path.join(__dirname, '..'), APP = path.join(ROOT, 'app'), OUT = path.join(ROOT, 'android/app/src/main/assets/content');
global.window = global;
['pinyin', 'charmap', 'roadmap', 'tips', 'chardecomp', 'data_p0', 'data_p1a', 'data_p1b', 'data_p1x', 'data_p1y', 'data_p2', 'data_p2x', 'data_p3'].forEach(f => require(path.join(APP, f + '.js')));
fs.mkdirSync(OUT, { recursive: true });
const E = global.EXTRA || {};
const course = COURSE.map(ph => ({
  id: ph.id, short: ph.short, title: ph.title, desc: ph.desc,
  sessions: ph.sessions.map(s => {
    const e = E[s.id] || {};
    const reading = s.reading || e.reading;
    return {
      id: s.id, title: s.title, mins: s.mins || 30, goal: s.goal || '', focus: s.focus || '',
      theory: (s.theory || []).map(t => ({ t: t.t, b: t.b })),
      vocab: (s.vocab || []).map(v => ({ h: v[0], p: v[1], vi: v[2], hv: v[3] || '', note: v[4] || '' })),
      sentences: (s.sentences || []).map(v => ({ h: v[0], p: v[1], vi: v[2], note: v[3] || '' })),
      dialog: (s.dialog || []).map(d => ({ who: d[0], h: d[1], p: d[2], vi: d[3] })),
      dialog2: (s.dialog2 || e.dialog2 || []).map(d => ({ who: d[0], h: d[1], p: d[2], vi: d[3] })),
      reading: reading ? { title: reading.title, text: reading.text.map(v => ({ h: v[0], p: v[1], vi: v[2] })) } : null,
      drills: (s.drills || e.drills || []).map(d => ({ pattern: d[0], py: d[1], vi: d[2], slots: d[3].map(x => ({ h: x[0], p: x[1], vi: x[2] })) })),
      radicals: (s.radicals || []).map(r => ({ r: r[0], p: r[1], hv: r[2], vi: r[3], ex: r[4] })),
      selfUse: s.selfUse || '', toneDrill: !!s.toneDrill, milestone: !!s.milestone
    };
  })
}));
const w = (f, o) => { fs.writeFileSync(path.join(OUT, f), JSON.stringify(o)); console.log(f, (fs.statSync(path.join(OUT, f)).size / 1024).toFixed(0) + ' KB'); };
w('course.json', course);
w('tips.json', TIPS);
w('plan.json', PLAN);
w('decomp.json', { radicals: RADICALS, components: COMPONENTS, chars: CHARDECOMP });
fs.writeFileSync(path.join(OUT, 'charmap.txt'), global.CHARMAP_RAW); console.log('charmap.txt', (global.CHARMAP_RAW.length / 1024).toFixed(0) + ' KB');
let n = 0; course.forEach(p => p.sessions.forEach(s => n++)); console.log('sessions', n);
