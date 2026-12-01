/* Ứng dụng học tiếng Hoa Đài Loan cho người Việt · không phụ thuộc thư viện ngoài */
(function () {
  'use strict';
  var P = window.Pinyin;
  var $ = function (sel, root) { return (root || document).querySelector(sel); };
  var $$ = function (sel, root) { return Array.prototype.slice.call((root || document).querySelectorAll(sel)); };
  var esc = function (s) { return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); };
  var DAY = 86400000;

  /* ---------- Bảng chữ -> pinyin (giải nén) ---------- */
  var CHARMAP = {};
  (function () {
    var raw = window.CHARMAP_RAW || '';
    raw.split(';').forEach(function (grp) {
      var i = grp.indexOf(':'); if (i < 0) return;
      var pin = grp.slice(0, i), chars = grp.slice(i + 1);
      for (var k = 0; k < chars.length; k++) CHARMAP[chars[k]] = pin;
    });
    /* ưu tiên cách đọc trong giáo trình (đúng ngữ cảnh) */
    COURSE.forEach(function (ph) { ph.sessions.forEach(function (s) {
      var all = (s.vocab || []).concat(s.sentences || [], (s.reading ? s.reading.text : []), (s.dialog || []).map(function (d) { return [d[1], d[2]]; }));
      all.forEach(function (it) {
        var chars = P.hanChars(it[0]), syl = P.split(it[1]);
        if (chars.length !== syl.length) return;
        chars.forEach(function (c, i) { if (!CHARMAP[c]) CHARMAP[c] = syl[i]; });
      });
    }); });
  })();

  /* ---------- Danh sách buổi phẳng ---------- */
  var SESSIONS = []; var SESSION_BY_ID = {};
  COURSE.forEach(function (ph) { ph.sessions.forEach(function (s, i) { s.phase = ph; s.index = SESSIONS.length; s.no = i + 1; SESSIONS.push(s); SESSION_BY_ID[s.id] = s; }); });
  Object.keys(window.EXTRA || {}).forEach(function (id) { var s = SESSION_BY_ID[id], e = EXTRA[id]; if (!s) return; if (e.dialog2) s.dialog2 = e.dialog2; if (e.reading && !s.reading) s.reading = e.reading; if (e.drills) s.drills = e.drills; });

  /* ---------- Trạng thái lưu trong localStorage ---------- */
  var KEY = 'twlearn_v1';
  var DEFAULT_STATE = { settings: { rate: 0.9, slowRate: 0.6, hidePinyin: false, showZhuyin: true, voice: '', strict: true, speakPass: 70, quizPass: 80 },
    sessions: {}, srs: {}, log: {}, current: null };
  var S;
  function load() {
    try { S = JSON.parse(localStorage.getItem(KEY)) || null; } catch (e) { S = null; }
    if (!S) S = JSON.parse(JSON.stringify(DEFAULT_STATE));
    S.settings = Object.assign({}, DEFAULT_STATE.settings, S.settings || {});
    S.sessions = S.sessions || {}; S.srs = S.srs || {}; S.log = S.log || {}; S.custom = S.custom || [];
    if (typeof registerCustom === 'function') registerCustom();
  }
  function save() { try { localStorage.setItem(KEY, JSON.stringify(S)); } catch (e) { toast('Không lưu được tiến độ: ' + e.message); } }
  function sess(id) { if (!S.sessions[id]) S.sessions[id] = { speak: {}, manual: {}, passed: false, days: {} }; var st = S.sessions[id]; st.speak = st.speak || {}; st.manual = st.manual || {}; st.days = st.days || {}; return st; }
  function today() { var d = new Date(); return d.getFullYear() + '-' + (d.getMonth() + 1) + '-' + d.getDate(); }
  function logActivity() { var t = today(); if (!S.log[t]) { S.log[t] = 1; save(); updateStreak(); } }
  function streak() {
    var n = 0, d = new Date();
    if (!S.log[today()]) d = new Date(d.getTime() - DAY);
    while (true) { var k = d.getFullYear() + '-' + (d.getMonth() + 1) + '-' + d.getDate(); if (!S.log[k]) break; n++; d = new Date(d.getTime() - DAY); }
    return n;
  }
  function updateStreak() { var n = streak(); $('#streak').textContent = n ? '🔥 ' + n + ' ngày' : ''; }

  /* ---------- Thẻ nhớ (SRS kiểu SM-2 rút gọn) ---------- */
  function cardsOf(s) {
    var cards = [];
    (s.vocab || []).forEach(function (v, i) { cards.push({ id: s.id + ':v' + i, front: v[0], pinyin: v[1], back: v[2], hv: v[3], note: v[4], sid: s.id, type: 'v' }); });
    (s.radicals || []).forEach(function (r, i) { cards.push({ id: s.id + ':r' + i, front: r[0], pinyin: r[1], back: r[2] + ' · ' + r[3], note: 'Ví dụ: ' + r[4], sid: s.id, type: 'r' }); });
    return cards;
  }
  var ALL_CARDS = {}; SESSIONS.forEach(function (s) { cardsOf(s).forEach(function (c) { ALL_CARDS[c.id] = c; }); });
  function registerCustom() { (S.custom || []).forEach(function (c) { ALL_CARDS[c.id] = { id: c.id, front: c.front, pinyin: c.pinyin, back: c.back, hv: c.hv, note: c.note, type: 'c', sid: 'custom' }; }); }
  /* Bài (unit) trong lộ trình chứa buổi này */
  var UNIT_OF = {}; var PLAN = window.PLAN || { phases: [], week: [] };
  PLAN.phases.forEach(function (ph) { ph.units.forEach(function (u, i) { u.phaseId = ph.id; u.no = i + 1; u.s.forEach(function (sid) { UNIT_OF[sid] = u; }); }); });
  function srsOf(id) { if (!S.srs[id]) S.srs[id] = { ease: 2.5, iv: 0, due: 0, reps: 0, lapses: 0 }; return S.srs[id]; }
  function grade(id, g) { /* 0 quên, 1 khó, 2 tốt, 3 dễ */
    var c = srsOf(id), now = Date.now();
    if (g === 0) { c.iv = 0; c.lapses++; c.ease = Math.max(1.3, c.ease - 0.2); c.due = now + 10 * 60000; }
    else if (g === 1) { c.iv = Math.max(1, Math.round(c.iv * 1.2)); c.ease = Math.max(1.3, c.ease - 0.15); c.due = now + c.iv * DAY; }
    else if (g === 2) { c.iv = c.iv === 0 ? 1 : Math.round(c.iv * c.ease); c.due = now + c.iv * DAY; }
    else { c.iv = c.iv === 0 ? 3 : Math.round(c.iv * c.ease * 1.3); c.ease += 0.15; c.due = now + c.iv * DAY; }
    c.reps++; c.last = now; save();
  }
  function dueCards() { var now = Date.now(); return Object.keys(S.srs).filter(function (id) { return ALL_CARDS[id] && S.srs[id].due <= now; }).map(function (id) { return ALL_CARDS[id]; }); }
  function retention() { var ids = Object.keys(S.srs); var good = 0, tot = 0; ids.forEach(function (id) { var c = S.srs[id]; tot += c.reps; good += c.reps - c.lapses; }); return tot ? Math.round(100 * good / tot) : null; }

  /* ---------- Giọng đọc (TTS) ---------- */
  var voices = [];
  function loadVoices() { voices = (window.speechSynthesis ? speechSynthesis.getVoices() : []).filter(function (v) { return /^zh|cmn|yue/i.test(v.lang) || /chinese|中文|國語|台灣|粵/i.test(v.name); }); }
  if (window.speechSynthesis) { loadVoices(); speechSynthesis.onvoiceschanged = loadVoices; }
  function pickVoice() {
    if (!voices.length) loadVoices();
    if (S.settings.voice) { var v = voices.filter(function (x) { return x.name === S.settings.voice; })[0]; if (v) return v; }
    return voices.filter(function (v) { return /zh[-_]TW/i.test(v.lang); })[0] || voices.filter(function (v) { return /zh[-_]HK|yue/i.test(v.lang); })[0] && null || voices.filter(function (v) { return /^zh|cmn/i.test(v.lang); })[0] || null;
  }
  var speakQueue = null;
  function speak(text, slow, cb) {
    if (!window.speechSynthesis) { toast('Trình duyệt không hỗ trợ đọc văn bản.'); if (cb) cb(); return; }
    speechSynthesis.cancel();
    var u = new SpeechSynthesisUtterance(text);
    var v = pickVoice(); if (v) u.voice = v; u.lang = (v && v.lang) || 'zh-TW';
    u.rate = slow ? S.settings.slowRate : S.settings.rate; u.pitch = 1;
    u.onend = function () { if (cb) cb(); }; u.onerror = function () { if (cb) cb(); };
    /* Android Chrome đôi khi không gọi onend: dự phòng theo độ dài */
    var guard = setTimeout(function () { if (cb) { var f = cb; cb = null; f(); } }, 1500 + text.length * 450 / (u.rate || 1));
    u.onend = function () { clearTimeout(guard); if (cb) { var f = cb; cb = null; f(); } };
    speechSynthesis.speak(u);
  }
  function ttsOk() { return !!window.speechSynthesis; }

  /* ---------- Nhận dạng giọng nói ---------- */
  var SR = window.SpeechRecognition || window.webkitSpeechRecognition || null;
  function srOk() { return !!SR; }
  var activeRec = null;
  function listen(opts) { /* opts: onStart, onResult(alternatives[]), onError(msg), onEnd */
    if (!SR) { opts.onError('Trình duyệt này không hỗ trợ nhận dạng giọng nói. Hãy dùng Chrome trên Android hoặc máy tính.'); return; }
    if (activeRec) { try { activeRec.abort(); } catch (e) { } }
    if (window.speechSynthesis) speechSynthesis.cancel();
    var r = new SR(); activeRec = r;
    r.lang = 'zh-TW'; r.interimResults = false; r.maxAlternatives = 5; r.continuous = false;
    var got = false;
    r.onstart = function () { if (opts.onStart) opts.onStart(); };
    r.onresult = function (e) {
      got = true; var alts = [];
      for (var i = 0; i < e.results[0].length; i++) alts.push(e.results[0][i].transcript);
      opts.onResult(alts);
    };
    r.onerror = function (e) {
      var m = { 'not-allowed': 'Chưa cho phép dùng micro. Hãy bấm biểu tượng khoá/micro trên thanh địa chỉ và cho phép.',
        'no-speech': 'Không nghe thấy gì. Hãy bấm lại và đọc to ngay khi thấy chữ "Đang nghe".',
        'network': 'Nhận dạng giọng nói cần kết nối mạng (Google). Hãy kiểm tra internet.',
        'audio-capture': 'Không tìm thấy micro.', 'aborted': 'Đã huỷ.' }[e.error] || ('Lỗi: ' + e.error);
      opts.onError(m);
    };
    r.onend = function () { activeRec = null; if (!got && opts.onEnd) opts.onEnd(); };
    try { r.start(); } catch (e) { opts.onError('Không khởi động được micro: ' + e.message); }
  }
  function stopListen() { if (activeRec) { try { activeRec.stop(); } catch (e) { } } }

  /* ---------- Ghi âm (MediaRecorder) + lưu IndexedDB ---------- */
  var DBP = null;
  function db() {
    if (DBP) return DBP;
    DBP = new Promise(function (res, rej) {
      if (!window.indexedDB) return rej(new Error('no idb'));
      var rq = indexedDB.open('twlearn', 1);
      rq.onupgradeneeded = function () { rq.result.createObjectStore('rec', { keyPath: 'id', autoIncrement: true }); };
      rq.onsuccess = function () { res(rq.result); }; rq.onerror = function () { rej(rq.error); };
    });
    return DBP;
  }
  function saveRecording(blob, label) {
    return db().then(function (d) { return new Promise(function (res, rej) {
      var tx = d.transaction('rec', 'readwrite'); tx.objectStore('rec').add({ blob: blob, label: label, at: Date.now(), type: blob.type });
      tx.oncomplete = function () { res(); }; tx.onerror = function () { rej(tx.error); };
    }); });
  }
  function listRecordings() {
    return db().then(function (d) { return new Promise(function (res) {
      var out = []; var rq = d.transaction('rec').objectStore('rec').openCursor();
      rq.onsuccess = function () { var c = rq.result; if (c) { out.push(c.value); c.continue(); } else res(out.reverse()); };
      rq.onerror = function () { res([]); };
    }); }).catch(function () { return []; });
  }
  function deleteRecording(id) { return db().then(function (d) { d.transaction('rec', 'readwrite').objectStore('rec').delete(id); }); }

  var recorder = null, recChunks = [], recStream = null;
  function startRecord(cb) {
    if (!navigator.mediaDevices || !window.MediaRecorder) { toast('Trình duyệt không hỗ trợ ghi âm.'); return; }
    navigator.mediaDevices.getUserMedia({ audio: true }).then(function (stream) {
      recStream = stream; recChunks = [];
      recorder = new MediaRecorder(stream);
      recorder.ondataavailable = function (e) { if (e.data.size) recChunks.push(e.data); };
      recorder.onstop = function () {
        stream.getTracks().forEach(function (t) { t.stop(); });
        var blob = new Blob(recChunks, { type: recorder.mimeType || 'audio/webm' }); recorder = null; cb(blob);
      };
      recorder.start();
    }).catch(function (e) { toast('Không mở được micro: ' + e.message); });
  }
  function stopRecord() { if (recorder && recorder.state !== 'inactive') recorder.stop(); }

  /* ---------- Tiện ích hiển thị ---------- */
  var toastT;
  function toast(msg, ms) { var t = $('#toast'); t.textContent = msg; t.hidden = false; clearTimeout(toastT); toastT = setTimeout(function () { t.hidden = true; }, ms || 2500); }
  function pinyinHtml(pin, cls) {
    var html = '<div class="pinyin ' + (cls || '') + '">' + esc(P.marks(pin)) + '</div>';
    if (S.settings.showZhuyin) html += '<div class="zhuyin">' + esc(P.zhuyin(pin)) + '</div>';
    return html;
  }
  function speakerBtns(text) {
    return '<button class="speaker" data-say="' + esc(text) + '" title="Nghe">🔊</button><button class="speaker slow" data-say-slow="' + esc(text) + '" title="Nghe chậm">🐢</button>';
  }
  function shuffle(a) { a = a.slice(); for (var i = a.length - 1; i > 0; i--) { var j = Math.floor(Math.random() * (i + 1)); var t = a[i]; a[i] = a[j]; a[j] = t; } return a; }
  function pick(a, n) { return shuffle(a).slice(0, n); }

  /* ---------- Phân tích mặt chữ: bộ thủ, thành phần, gợi ý nhớ, thứ tự nét ---------- */
  var RAD = window.RADICALS || {}, COMP = window.COMPONENTS || {}, DECOMP = window.CHARDECOMP || {};
  var RAD_BY_VARIANT = {}; Object.keys(RAD).forEach(function (r) { (RAD[r][2] || '').split('').forEach(function (v) { if (v && !RAD_BY_VARIANT[v]) RAD_BY_VARIANT[v] = r; }); });
  var COMMON_RADS = '人口女子水火木土金日月心手足目言糸衣辵艸宀广門雨食馬鳥魚貝車刀力田竹米肉示石禾穴立耳虫見走足阜邑酉頁犬玉'.split('');
  function compInfo(ch) {
    var base = RAD[ch] ? ch : RAD_BY_VARIANT[ch], r = base && RAD[base];
    if (r) return { ch: ch, hv: r[0], vi: r[1], py: CHARMAP[base] || '', rad: true };
    var c = COMP[ch]; if (c) return { ch: ch, hv: c[0], vi: c[1], py: c[2] || CHARMAP[ch] || '' };
    return { ch: ch, hv: '', vi: '', py: CHARMAP[ch] || '' };
  }
  function charInfo(ch) {
    var d = DECOMP[ch]; if (!d) return null;
    var rad = RAD[d[0]] ? { ch: d[0], hv: RAD[d[0]][0], vi: RAD[d[0]][1], variants: RAD[d[0]][2] || '' } : null;
    var comps = d[1] ? d[1].split('+').map(function (x) { var ph = /\*$/.test(x); var c = compInfo(x.replace('*', '')); c.phonetic = ph; return c; }) : [];
    return { ch: ch, rad: rad, comps: comps, hint: d[2] || '', py: CHARMAP[ch] || '', phonetic: comps.some(function (c) { return c.phonetic; }) };
  }
  function charPanelHtml(word, hv, curIndex) {
    var chars = P.hanChars(word), hvs = (hv || '').trim().split(/\s+/);
    if (hvs.length !== chars.length) hvs = [];
    if (!chars.length) return '<p class="muted">Không có chữ Hán để phân tích.</p>';
    /* đọc theo đúng ngữ cảnh của từ (便 trong 便宜 là pián) */
    var ent = ALL_VOCAB.filter(function (v) { return v.h.split(/[\s\/(]/)[0] === word; })[0], syl = ent ? P.split(ent.p) : [];
    if (syl.length !== chars.length) syl = [];
    var html = '<p class="muted" style="margin:0 0 4px">Bộ thủ gợi <b>nghĩa</b>; phần tô vàng 🔊 gợi <b>âm</b> (chữ hình thanh). Nhớ chữ như ghép hình, không nhớ từng nét.</p>';
    chars.forEach(function (ch, i) {
      var inf = charInfo(ch), py = syl[i] || CHAR_PY[ch] || (inf && inf.py) || CHARMAP[ch] || '', hvc = (hvs[i] && !/[\/()]/.test(hvs[i]) ? hvs[i].toLowerCase() : '') || CHAR_HV[ch] || '', rule = hvRule(hvc, py);
      html += '<div class="cp-char"><div class="row"><div class="hanzi big" style="min-width:52px;text-align:center">' + esc(ch) + '</div><div class="grow"><div class="pinyin show">' + esc(P.marks(py)) + '</div>' + (hvc ? '<div class="hv">Hán Việt: ' + esc(hvc) + '</div>' : '') + '</div><button class="btn sm" data-strokes="' + esc(ch) + '">✍️ Thứ tự nét</button></div>' +
        (rule ? '<div class="note">📏 Quy luật Hán Việt: ' + esc(rule) + '</div>' : '');
      if (inf) {
        if (inf.rad) html += '<div><b>Bộ thủ:</b> <span class="comp"><span class="hanzi" style="font-size:19px">' + esc(inf.rad.ch) + '</span> ' + esc(inf.rad.hv) + ' (' + esc(inf.rad.vi) + ')</span>' + (inf.rad.variants && inf.rad.variants !== inf.rad.ch ? ' <span class="muted">viết trong chữ: ' + esc(inf.rad.variants) + '</span>' : '') + '</div>';
        if (inf.comps.length) html += '<div style="margin-top:4px"><b>Ghép từ:</b> ' + inf.comps.map(function (c) { return '<span class="comp' + (c.phonetic ? ' ph' : '') + '"><span class="hanzi" style="font-size:19px">' + esc(c.ch) + '</span>' + (c.hv ? ' ' + esc(c.hv) : '') + (c.vi ? ' <span class="muted">(' + esc(c.vi) + ')</span>' : '') + (c.phonetic ? ' 🔊' : '') + '</span>'; }).join(' + ') + '</div>';
        if (inf.hint) html += '<div class="note" style="margin-top:4px">💡 ' + esc(inf.hint) + '</div>';
      } else html += '<div class="note">Chưa có phân tích cho chữ này.</div>';
      var rel = ALL_VOCAB.filter(function (v) { return v.h !== word && P.hanChars(v.h).indexOf(ch) >= 0; });
      rel.sort(function (a, b) { return SESSION_BY_ID[a.sid].index - SESSION_BY_ID[b.sid].index; });
      if (rel.length) html += '<div class="note" style="margin-top:4px">Cũng có trong: ' + rel.slice(0, 6).map(function (v) { var later = curIndex != null && SESSION_BY_ID[v.sid].index > curIndex; return '<span class="rel" data-say="' + esc(v.h) + '">' + esc(v.h) + '</span> <span class="muted">' + esc(v.vi) + (later ? ' (học sau)' : '') + '</span>'; }).join(' · ') + '</div>';
      html += '<div class="strokes" hidden></div></div>';
    });
    return html;
  }
  function charPanelBtn(word, hv, idx, curIndex) {
    var id = 'cp-' + idx;
    return '<button class="btn sm" data-cp="' + id + '" data-word="' + esc(word) + '" data-hv="' + esc(hv || '') + '" data-cur="' + (curIndex == null ? '' : curIndex) + '">🔍 Mặt chữ</button><div class="cp" id="' + id + '" hidden></div>';
  }
  /* Âm Hán Việt của từng chữ (lấy từ cột Hán Việt của từ vựng) và chữ mới của mỗi tuần (lần đầu xuất hiện) */
  var CHAR_HV = {}, NEW_CHARS = {}, CHAR_FIRST = {}, CHAR_PY = {};
  (function () {
    var seen = {};
    SESSIONS.forEach(function (s) {
      var vs = s.vocab || [], half = Math.ceil(vs.length / 2), nc = { A: [], B: [] };
      vs.forEach(function (v, i) {
        var chars = P.hanChars(v[0].split(/[\s\/(]/)[0]), hv = (v[3] || '').trim().split(/\s+/);
        var syl = P.split(v[1]); if (syl.length === chars.length) chars.forEach(function (c, k) { if (!CHAR_PY[c]) CHAR_PY[c] = syl[k]; });
        if (hv.length === chars.length) chars.forEach(function (c, k) { if (!CHAR_HV[c] && hv[k] && !/[\/()]/.test(hv[k])) CHAR_HV[c] = hv[k].toLowerCase(); });
        chars.forEach(function (c) { if (!seen[c]) { seen[c] = 1; CHAR_FIRST[c] = { sid: s.id, word: v[0], vi: v[2] }; nc[i < half ? 'A' : 'B'].push(c); } });
      });
      NEW_CHARS[s.id] = nc;
    });
  })();
  /* Quy luật Hán Việt → pinyin (tab Mẹo, mục 3) áp vào từng chữ cụ thể */
  function hvRule(hv, pin) {
    if (!hv || !pin) return '';
    var p = P.parse(pin); if (!p || !p.tone) return '';
    var d = hv.normalize('NFD'), tone = /̀/.test(d) ? 'huyền' : /̉/.test(d) ? 'hỏi' : /̃/.test(d) ? 'ngã' : /́/.test(d) ? 'sắc' : /̣/.test(d) ? 'nặng' : 'ngang';
    var stop = /(p|t|c|ch)$/.test(hv.normalize('NFD').replace(/[̀-ͯ]/g, ''));
    var plain0 = d.replace(/[\u0300\u0301\u0303\u0309\u0323]/g, '').normalize('NFC').toLowerCase(), sonor = /^(m|n|l|v|d)/.test(plain0) && !/^đ/.test(plain0);
    var expect = tone === 'ngang' ? (sonor ? [2] : [1]) : tone === 'huyền' ? [2] : (tone === 'hỏi' || tone === 'ngã') ? [3] : stop ? [2, 4] : [4];
    var out = 'Dấu ' + tone + (tone === 'ngang' && sonor ? ' với phụ âm m/n/nh/ng/l/v/d' : '') + (stop ? ' (vần -p/-t/-c)' : '') + ' → thường thanh ' + expect.join(' hoặc ') + '; chữ này thanh ' + p.tone + (expect.indexOf(p.tone) >= 0 ? ' ✓ đúng quy luật.' : ' ✗ ngoại lệ, nhớ riêng.');
    /* phụ âm đầu Hán Việt: bỏ dấu thanh nhưng giữ chữ đ */
    var plain = d.replace(/[̣̀́̃̉]/g, '').normalize('NFC').toLowerCase();
    var m = plain.match(/^(ngh|ng|nh|ph|kh|th|tr|ch|gi|qu|đ|[bcdghklmnprstvx])/), hvInit = m ? m[1] : '';
    var rule = ((window.TIPS && TIPS.hanviet.initials) || []).filter(function (r) { return r[0].replace(/\s*\(.*\)/, '') === hvInit; })[0];
    if (rule) {
      var allowed = rule[1].split('/').map(function (x) { return x.trim(); }), init = p.init || (/^[wy]/.test(pin) ? pin[0] : '');
      if (allowed.indexOf(init) >= 0) out += ' Phụ âm HV "' + hvInit + '" → pinyin ' + rule[1] + ' ✓.';
    }
    return out;
  }
  /* Nhóm chữ: cùng bộ thủ trong một tập chữ, và "họ chữ" cùng phần gợi âm với chữ đã học trước đó */
  function charFamilies(chars, uptoIndex) {
    var byRad = {}, fam = [];
    chars.forEach(function (c) { var d = DECOMP[c]; if (d && RAD[d[0]]) (byRad[d[0]] = byRad[d[0]] || []).push(c); });
    var radGroups = Object.keys(byRad).filter(function (r) { return byRad[r].length >= 2; }).map(function (r) { return { r: r, chars: byRad[r] }; });
    chars.forEach(function (c) {
      var d = DECOMP[c]; if (!d || !d[1]) return;
      d[1].split('+').forEach(function (x) {
        if (!/\*$/.test(x)) return; var ph = x.replace('*', '');
        var kin = Object.keys(DECOMP).filter(function (o) { if (o === c) return false; var f = CHAR_FIRST[o]; if (uptoIndex != null && f && SESSION_BY_ID[f.sid].index > uptoIndex) return false; return (DECOMP[o][1] || '').split('+').some(function (y) { return y.replace('*', '') === ph; }) || o === ph; });
        if (kin.length) fam.push({ c: c, ph: ph, kin: kin.slice(0, 5) });
      });
    });
    return { rad: radGroups, fam: fam };
  }
  function familiesHtml(chars, uptoIndex) {
    var f = charFamilies(chars, uptoIndex), h = '';
    if (f.rad.length) h += '<p><b>Cùng bộ thủ:</b> ' + f.rad.map(function (g) { return '<span class="comp">bộ ' + esc(g.r) + ' ' + esc(RAD[g.r][0]) + ' (' + esc(RAD[g.r][1]) + '): <span class="hanzi" style="font-size:19px">' + esc(g.chars.join(' ')) + '</span></span>'; }).join(' ') + '</p>';
    if (f.fam.length) h += '<p><b>Họ chữ cùng phần âm</b> (nối chữ mới với chữ đã biết): ' + f.fam.map(function (x) { return '<span class="comp ph"><span class="hanzi" style="font-size:19px">' + esc(x.c) + '</span> ← ' + esc(x.ph) + ' → <span class="hanzi" style="font-size:19px">' + esc(x.kin.join(' ')) + '</span></span>'; }).join(' ') + '</p>';
    return h;
  }
  function familyTip(s) {
    var chars = NEW_CHARS[s.id].A.concat(NEW_CHARS[s.id].B), f = charFamilies(chars, s.index);
    if (f.fam.length) { var x = f.fam[0]; return 'Chữ ' + x.c + ' có phần gợi âm ' + x.ph + ', giống ' + x.kin.join(', ') + ' bạn đã gặp. Nhớ theo "họ chữ" như vậy, mỗi chữ mới chỉ còn là một bộ thủ ghép vào.'; }
    if (f.rad.length) { var g = f.rad[0]; return 'Tuần này có ' + g.chars.length + ' chữ cùng bộ ' + g.r + ' ' + RAD[g.r][0] + ' (' + RAD[g.r][1] + '): ' + g.chars.join(' ') + '. Nhìn bộ là đoán được nhóm nghĩa.'; }
    return null;
  }
  var charWrittenHook = null;
  var hwLoading = null;
  function loadHanziWriter() {
    if (window.HanziWriter) return Promise.resolve();
    if (hwLoading) return hwLoading;
    hwLoading = new Promise(function (res, rej) { var sc = document.createElement('script'); sc.src = 'https://cdn.jsdelivr.net/npm/hanzi-writer@3.7.0/dist/hanzi-writer.min.js'; sc.onload = res; sc.onerror = function () { hwLoading = null; rej(new Error('load')); }; document.head.appendChild(sc); });
    return hwLoading;
  }
  function showStrokes(ch, btn) {
    var box = btn.closest('.cp-char') && $('.strokes', btn.closest('.cp-char')); if (!box) return;
    if (!box.hidden) { box.hidden = true; box.innerHTML = ''; return; }
    box.hidden = false; box.innerHTML = '<p class="muted">Đang tải dữ liệu nét (cần mạng)…</p>';
    loadHanziWriter().then(function () {
      box.innerHTML = '<div class="hw"></div><div class="col"><button class="btn sm" data-hw="anim">▶ Xem lại</button><button class="btn sm primary" data-hw="quiz">✍️ Tập viết</button><div class="muted" id="hw-msg" style="font-size:13px;max-width:150px">Nhìn thứ tự nét, rồi bấm "Tập viết" và vẽ bằng ngón tay.</div></div>';
      var w = HanziWriter.create($('.hw', box), ch, { width: 170, height: 170, padding: 6, showOutline: true, strokeAnimationSpeed: 1, delayBetweenStrokes: 250, strokeColor: '#1d4ed8', outlineColor: '#d6dbe6', drawingColor: '#16a34a', showHintAfterMisses: 2,
        onLoadCharDataError: function () { box.innerHTML = '<p class="muted">Không tải được dữ liệu nét cho chữ ' + esc(ch) + ' (kiểm tra mạng).</p>'; } });
      w.animateCharacter();
      $$('[data-hw]', box).forEach(function (b) { b.addEventListener('click', function () {
        var msg = $('#hw-msg', box);
        if (b.dataset.hw === 'anim') { w.cancelQuiz(); w.animateCharacter(); msg.textContent = 'Xem kỹ hướng và thứ tự từng nét.'; }
        else { msg.textContent = 'Vẽ từng nét theo đúng thứ tự. Sai 2 lần máy sẽ gợi ý.'; w.quiz({ onMistake: function (d) { msg.textContent = 'Nét ' + (d.strokeNum + 1) + ' chưa đúng, thử lại.'; }, onCorrectStroke: function (d) { msg.textContent = 'Đúng nét ' + (d.strokeNum + 1) + '/' + (d.strokeNum + 1 + d.strokesRemaining) + '.'; }, onComplete: function (d) { msg.textContent = '🎉 Viết xong chữ ' + ch + ' với ' + d.totalMistakes + ' lỗi. Viết lại 2 lần nữa để nhớ tay.'; if (charWrittenHook) charWrittenHook(ch); } }); }
      }); });
    }).catch(function () { box.innerHTML = '<p class="muted">Không tải được thư viện vẽ nét. Cần kết nối mạng lần đầu.</p>'; });
  }

  /* ---------- Tuần học = 7 ngày, mỗi ngày một danh sách nhiệm vụ ---------- */
  function dayState(s, d) { var st = sess(s.id); st.days = st.days || {}; if (!st.days[d]) st.days[d] = { speak: {}, manual: {}, quiz: 0, listen: 0, tone: 0, rad: 0, self: false, seen: false, shadow: 0, listenAll: 0, review: false, weak: false, chars: {}, charq: 0, pairs: 0 }; st.days[d].chars = st.days[d].chars || {}; return st.days[d]; }
  function itemsOf(s, kind) {
    var items = [];
    var vocab = (s.vocab || []).map(function (x, i) { return { key: 'v' + i, hanzi: x[0], pinyin: x[1], vi: x[2], hv: x[3], note: x[4] }; });
    var half = Math.ceil(vocab.length / 2);
    if (kind === 'dlg' || kind === 'all') (s.dialog || []).forEach(function (d, i) { items.push({ key: 'd' + i, hanzi: d[1], pinyin: d[2], vi: d[3], who: d[0] }); });
    if (kind === 'dlg2' || kind === 'all') (s.dialog2 || []).forEach(function (d, i) { items.push({ key: 'e' + i, hanzi: d[1], pinyin: d[2], vi: d[3], who: d[0] }); });
    if (kind === 'drill' || kind === 'all') (s.drills || []).forEach(function (d, i) { d[3].forEach(function (slot, k) { var parts = slot[0].split('，'), pp = slot[1].split('，'), h = d[0], p = d[1], vi = d[2]; parts.forEach(function (x, j) { h = h.replace('{}', x); p = p.replace('{}', (pp[j] || '').trim()); vi = vi.replace('___', slot[2].split(', ')[j] || slot[2]); }); items.push({ key: 'x' + i + '_' + k, hanzi: h, pinyin: p, vi: vi, note: 'Mẫu: ' + d[0] + ' (' + d[2] + ')' }); }); });
    if (kind === 'sent' || kind === 'all') (s.sentences || []).forEach(function (x, i) { items.push({ key: 's' + i, hanzi: x[0], pinyin: x[1], vi: x[2], note: x[3] }); });
    if (kind === 'read' || kind === 'all') (s.reading ? s.reading.text : []).forEach(function (x, i) { items.push({ key: 'r' + i, hanzi: x[0], pinyin: x[1], vi: x[2] }); });
    if (kind === 'vocA') items = vocab.slice(0, half);
    if (kind === 'vocB') items = vocab.slice(half);
    if (kind === 'voc' || kind === 'all') items = items.concat(vocab);
    return items;
  }
  function cardsPart(s, part) { var cards = cardsOf(s).filter(function (c) { return c.type === 'v'; }); var half = Math.ceil(cards.length / 2); var rads = cardsOf(s).filter(function (c) { return c.type === 'r'; }); return part === 'A' ? cards.slice(0, half).concat(rads.slice(0, Math.ceil(rads.length / 2))) : cards.slice(half).concat(rads.slice(Math.ceil(rads.length / 2))); }
  function speakCount(ds, items, min) { return items.filter(function (it) { return (ds.speak[it.key] || 0) >= min || ds.manual[it.key]; }).length; }
  var DAY_NAMES = ['', 'Ngày 1', 'Ngày 2', 'Ngày 3', 'Ngày 4', 'Ngày 5', 'Thứ 7', 'Chủ nhật'];
  function daySpec(s, d) {
    var ds = dayState(s, d), due = dueCards().length, sp = S.settings.speakPass, qp = S.settings.quizPass, T = [];
    function review() { T.push({ id: 'review', label: due ? 'Ôn ' + due + ' thẻ đến hạn' : 'Ôn thẻ đến hạn (hôm nay không có thẻ nào)', prog: ds.review || !due ? 1 : 0, target: 1, block: 'cards', arg: { mode: 'due' } }); }
    function learn(part) { var cs = cardsPart(s, part); var done = cs.filter(function (c) { return S.srs[c.id] && S.srs[c.id].reps > 0; }).length; if (cs.length) T.push({ id: 'learn' + part, label: 'Học ' + cs.length + ' từ mới bằng thẻ (phần ' + (part === 'A' ? '1' : '2') + '): lật, nghe, đọc to, xem mặt chữ', prog: done, target: cs.length, block: 'cards', arg: { mode: 'new', part: part } }); }
    function speak(kind, label, ratio, min, fixed) { var items = itemsOf(s, kind); if (!items.length) return false; var target = fixed || Math.max(1, Math.ceil(items.length * ratio)); T.push({ id: 'speak' + kind, label: label.replace('{n}', items.length).replace('{t}', target).replace('{p}', min), prog: Math.min(target, speakCount(ds, items, min)), target: target, block: 'speak', arg: { kind: kind, min: min, target: target } }); return true; }
    function quiz(mode, n, label, field, min) { T.push({ id: 'quiz' + mode, label: label + ' (cao nhất: ' + (ds[field] || 0) + '%)', prog: (ds[field] || 0) >= min ? 1 : 0, target: 1, block: 'quiz', arg: { mode: mode, n: n, field: field, min: min } }); }
    function chars(part) { var cs = NEW_CHARS[s.id][part]; if (!cs.length) return; var done = cs.filter(function (c) { return ds.chars[c]; }).length; T.push({ id: 'chars' + part, label: 'Mặt chữ: phân tích ' + cs.length + ' chữ mới (bộ thủ, phần gợi âm, quy luật Hán Việt) và tập viết từng chữ', prog: done, target: cs.length, block: 'chars', arg: { part: part } }); }
    function charQuiz() { if (s.radicals || s.index < 6 || charQuizPool(s).length < 4) return; quiz('chars', 8, 'Kiểm tra mặt chữ 8 câu (bộ thủ, phần gợi âm, chữ theo bộ), đạt ≥ 75%', 'charq', 75); }
    function pairs() { if (s.phase.id !== 'p0' && s.phase.id !== 'p1') return; T.push({ id: 'pairs', label: 'Nghe phân biệt 10 cặp âm người Việt hay lẫn (ưu tiên cặp của tuần này), đúng ≥ 8/10 (cao nhất: ' + (ds.pairs || 0) + '/10)', prog: (ds.pairs || 0) >= 8 ? 1 : 0, target: 1, block: 'pairs', arg: {} }); }
    var title, mins;
    if (d === 1) { title = 'Từ mới phần 1 và mẫu câu'; mins = 30; review(); T.push({ id: 'seen', label: 'Đọc mẹo tuần này cho người Việt, lý thuyết, nghe hết từ vựng phần 1 và mẫu câu', prog: ds.seen ? 1 : 0, target: 1, block: 'learn', arg: { part: 'A' } }); learn('A'); chars('A'); speak('sent', 'Nghe & nhại {n} mẫu câu, chấm điểm ≥{p} cho ít nhất {t} câu', 0.6, sp); T.push({ id: 'self', label: 'Nói 1 câu của riêng bạn với từ vừa học (ghi âm hoặc nhận dạng)', prog: ds.self ? 1 : 0, target: 1, block: 'self', arg: { short: true } }); }
    else if (d === 2) { title = 'Từ mới phần 2 và hội thoại'; mins = 30; review(); T.push({ id: 'seen', label: 'Nghe hết từ vựng phần 2' + (s.dialog ? ' và hội thoại' : s.reading ? ' và bài đọc' : ''), prog: ds.seen ? 1 : 0, target: 1, block: 'learn', arg: { part: 'B' } }); learn('B'); chars('B');
      if (!speak('dlg', 'Nghe & nhại {n} câu hội thoại, ≥{p} điểm cho ít nhất {t} câu', 0.6, sp)) if (!speak('read', 'Nghe & nhại {n} câu bài đọc, ≥{p} điểm cho ít nhất {t} câu', 0.6, sp)) speak('voc', 'Đọc {n} từ vựng, chấm ≥{p} cho ít nhất {t} từ', 0.6, sp);
      if (s.dialog) T.push({ id: 'shadow', label: 'Nhại cả hội thoại 1 lượt (máy đọc, bạn nhại trong chỗ nghỉ)', prog: Math.min(1, ds.shadow), target: 1, block: 'speak', arg: { kind: 'dlg', min: sp, target: 0 } }); }
    else if (d === 3) { title = 'Ngữ pháp và mẫu câu'; mins = 25; review(); quiz('vocab', 10, 'Kiểm tra 10 câu từ vựng, đạt ≥ ' + qp + '%', 'quiz', qp); if (!speak('drill', 'Luyện mẫu câu thay thế: đọc {n} câu, ≥{p} điểm cho ít nhất {t} câu', 0.6, sp)) speak('all', 'Chấm điểm ≥{p} cho {t} câu bất kỳ trong bài', 0, 80, 3); if (s.toneDrill) T.push({ id: 'tone', label: 'Nghe đoán thanh điệu 10 lần, đúng ≥ 70% (cao nhất: ' + (ds.tone || 0) + '%)', prog: (ds.tone || 0) >= 70 ? 1 : 0, target: 1, block: 'tone', arg: {} }); }
    else if (d === 4) { title = 'Nghe hiểu và đọc'; mins = 25; review();
      if (s.dialog2 || s.reading) T.push({ id: 'seen2', label: 'Nghe hết ' + (s.dialog2 ? 'hội thoại 2' : '') + (s.dialog2 && s.reading ? ' và ' : '') + (s.reading ? 'bài đọc' : '') + ' (nghe trước, đọc chữ sau)', prog: ds.seen ? 1 : 0, target: 1, block: 'learn', arg: { part: 'C' } });
      quiz('listen', 10, 'Nghe hiểu 10 câu (nghe rồi chọn nghĩa), đạt ≥ ' + qp + '%', 'listen', qp);
      if (!speak('dlg2', 'Nghe & nhại {n} câu hội thoại 2, ≥{p} điểm cho ít nhất {t} câu', 0.6, sp)) if (!speak('read', 'Đọc to {n} câu bài đọc, ≥{p} điểm cho ít nhất {t} câu', 0.6, sp)) speak('voc', 'Đọc lại {n} từ vựng, ≥{p} điểm cho ít nhất {t} từ', 0.6, sp);
      if (s.radicals) quiz('rad', 10, 'Kiểm tra 10 bộ thủ, đạt ≥ ' + qp + '%', 'rad', qp); charQuiz(); }
    else if (d === 5) { title = 'Tổng kết tuần'; mins = 30; review(); quiz('final', 15, 'Kiểm tra tổng hợp 15 câu, đạt ≥ ' + qp + '%', 'quiz', qp); speak('sent', 'Đọc lại {n} mẫu câu, ≥{p} điểm cho ít nhất {t} câu', 0.8, sp); T.push({ id: 'self', label: 'Tự dùng: ghi âm 1 phút theo đề bài tuần này', prog: ds.self ? 1 : 0, target: 1, block: 'self', arg: { short: false } }); }
    else if (d === 6) { title = 'Ôn cả tuần'; mins = 20; review(); T.push({ id: 'weak', label: 'Ôn lại toàn bộ ' + cardsOf(s).length + ' thẻ của tuần + 15 thẻ hay quên nhất', prog: ds.weak ? 1 : 0, target: 1, block: 'cards', arg: { mode: 'weak' } }); speak('all', 'Đọc to lại, chấm ≥{p} cho {t} câu bất kỳ', 0, sp, 5); T.push({ id: 'listenAll', label: 'Nghe cả hội thoại / bài đọc 1 lượt không nhìn chữ', prog: Math.min(1, ds.listenAll), target: 1, block: 'listenAll', arg: {} }); pairs(); }
    else { title = 'Nhẹ nhàng, 5 phút'; mins = 5; review(); T.push({ id: 'listenAll', label: 'Nghe cả bài 2 lượt cho quen tai (không cần nhìn chữ)', prog: Math.min(2, ds.listenAll), target: 2, block: 'listenAll', arg: {} }); }
    T.forEach(function (t) { t.done = t.prog >= t.target; });
    return { d: d, title: title, mins: mins, tasks: T, done: T.every(function (t) { return t.done; }) };
  }
  function dayDone(s, d) { return daySpec(s, d).done; }
  function currentDay(s) { for (var d = 1; d <= 7; d++) if (!dayDone(s, d)) return d; return 7; }
  function isPassed(s) { var st = sess(s.id); if (st.passed) return true; for (var d = 1; d <= 7; d++) if (!dayDone(s, d)) return false; st.passed = true; st.passedAt = Date.now(); save(); return true; }
  function recheckPass(s) { var st = sess(s.id); if (!st.passed && isPassed(s)) toast('🎉 Bạn đã hoàn thành tuần "' + s.title + '"! Tuần tiếp theo đã mở.', 4000); }
  function isUnlocked(s) { if (!S.settings.strict) return true; if (s.index === 0) return true; return isPassed(SESSIONS[s.index - 1]); }
  function isDayUnlocked(s, d) { if (!S.settings.strict) return true; if (d === 1) return true; return dayDone(s, d - 1); }
  function nextSession() { for (var i = 0; i < SESSIONS.length; i++) if (!isPassed(SESSIONS[i])) return SESSIONS[i]; return SESSIONS[SESSIONS.length - 1]; }

  /* ---------- Điều hướng ---------- */
  var VIEW = $('#view'); var currentTab = 'home'; var stopShadow = null;
  function setTitle(t) { $('#title').textContent = t; }
  function go(tab, arg) {
    if (stopShadow) { stopShadow(); stopShadow = null; }
    stopListen(); if (window.speechSynthesis) speechSynthesis.cancel(); charWrittenHook = null;
    currentTab = tab;
    $$('#nav button').forEach(function (b) { b.classList.toggle('active', b.dataset.tab === tab); });
    $('#btn-back').hidden = true;
    window.scrollTo(0, 0);
    VIEW.className = S.settings.hidePinyin ? 'hide-pinyin' : '';
    ({ home: renderHome, session: renderSession, review: renderReview, pinyin: renderPinyin, tips: renderTips, more: renderMore })[tab](arg);
  }
  $$('#nav button').forEach(function (b) { b.addEventListener('click', function () { go(b.dataset.tab); }); });
  $('#btn-back').addEventListener('click', function () { go('home'); });

  /* Sự kiện chung: loa, ẩn/hiện pinyin */
  VIEW.addEventListener('click', function (e) {
    var t = e.target.closest('[data-say],[data-say-slow]');
    if (t) { speak(t.dataset.say || t.dataset.saySlow, !!t.dataset.saySlow); return; }
    var cp = e.target.closest('[data-cp]');
    if (cp) { var box = $('#' + cp.dataset.cp); if (!box) return; if (box.hidden) { if (!box.innerHTML) box.innerHTML = charPanelHtml(cp.dataset.word, cp.dataset.hv, cp.dataset.cur === '' ? null : +cp.dataset.cur); box.hidden = false; cp.textContent = '🔍 Ẩn mặt chữ'; } else { box.hidden = true; cp.textContent = '🔍 Mặt chữ'; } return; }
    var st = e.target.closest('[data-strokes]');
    if (st) { showStrokes(st.dataset.strokes, st); return; }
    var p = e.target.closest('.pinyin,.zhuyin');
    if (p && S.settings.hidePinyin) { p.classList.toggle('show'); }
  });

  /* ================= LỘ TRÌNH ================= */
  function renderHome() {
    setTitle('Lộ trình học');
    var nxt = nextSession(), due = dueCards().length, passed = SESSIONS.filter(isPassed).length, ret = retention();
    var totalWeeks = PLAN.phases.reduce(function (a, p) { return a + p.weeks; }, 0), totalHours = PLAN.phases.reduce(function (a, p) { return a + p.hours; }, 0);
    var html = '';
    html += '<div class="card"><div class="row"><div class="grow"><b>Hôm nay</b><div class="muted">' + (due ? due + ' thẻ đến hạn ôn' : 'Không có thẻ đến hạn') + ' · Đã xong ' + passed + '/' + SESSIONS.length + ' tuần trong app' + (ret !== null ? ' · Nhớ ' + ret + '%' : '') + '</div></div></div>';
    html += '<div class="progress"><div style="width:' + Math.round(100 * passed / SESSIONS.length) + '%"></div></div>';
    if (due) html += '<button class="btn block" data-go="review">🃏 Ôn ' + due + ' thẻ đến hạn trước (5–7 phút)</button>';
    var cd = currentDay(nxt), spec = daySpec(nxt, cd);
    html += '<div style="margin-top:8px"><b>Hôm nay · Tuần ' + nxt.no + ' · ' + DAY_NAMES[cd] + ': ' + esc(spec.title) + '</b> <span class="muted">(~' + spec.mins + ' phút)</span></div>';
    spec.tasks.forEach(function (t) { html += '<div class="check" style="padding:4px 0"><div class="mark" style="font-size:18px">' + (t.done ? '✅' : '⬜') + '</div><div class="grow" style="font-size:15px">' + esc(t.label) + (t.target > 1 ? ' <span class="badge">' + t.prog + '/' + t.target + '</span>' : '') + '</div></div>'; });
    html += '<button class="btn primary block" data-open="' + nxt.id + '">▶ ' + (isPassed(nxt) ? 'Ôn lại' : 'Bắt đầu') + ' ' + DAY_NAMES[cd] + ' · ' + esc(nxt.phase.short + ' · Tuần ' + nxt.no) + '</button></div>';
    if (window.TIPS) html += '<div class="card" style="border-left:4px solid var(--warn)">💡 <b>Mẹo hôm nay:</b> ' + esc(TIPS.daily[(new Date().getDate() + nxt.index) % TIPS.daily.length]) + ' <button class="btn sm" data-go="tips" style="margin-left:6px">Xem tất cả mẹo</button></div>';
    /* Tổng quan lộ trình thật */
    html += '<details class="card" open><summary>Lộ trình đầy đủ: ' + totalWeeks + ' tuần · ~' + totalHours + ' giờ (30 phút/tối)</summary>' +
      '<p class="muted">Một bài của giáo trình học trong 2–3 tuần. Mỗi tuần trong app có 7 ngày với nhiệm vụ cụ thể (ôn thẻ, học từ mới, nhại, kiểm tra). Bài có sách 當代中文課程 thì học thêm hội thoại 2 và bài tập vào ngày 3–4. Số giờ tính cho người đang sống ở Đài Loan; học ở Việt Nam cần gấp rưỡi đến gấp đôi.</p>' +
      '<table class="pt"><tr><th>Giai đoạn</th><th>Tuần · giờ</th><th>Mục tiêu</th><th>Trong app</th></tr>';
    PLAN.phases.forEach(function (p) { var ph = COURSE.filter(function (x) { return x.id === p.id; })[0]; var have = p.units.reduce(function (a, u) { return a + u.s.length; }, 0);
      html += '<tr><td><b>' + esc(ph ? ph.short : p.id) + '</b><br><small>' + esc(p.level) + '</small></td><td>' + p.weeks + ' tuần<br><small>' + p.hours + ' giờ</small></td><td><small>' + esc(p.words) + '</small></td><td><small>' + have + ' tuần có sẵn / ' + p.units.length + ' bài</small></td></tr>'; });
    html += '</table><h3>Kế hoạch mỗi tuần</h3><table class="pt">' + PLAN.week.map(function (w) { return '<tr><td style="white-space:nowrap"><b>' + esc(w[0]) + '</b></td><td>' + esc(w[1]) + '</td></tr>'; }).join('') + '</table>' +
      '<p class="muted">Quy tắc vàng: không bỏ 2 ngày liên tiếp; ngày bận chỉ ôn thẻ 5 phút. Nghỉ hơn một tuần thì quay lại bằng một tuần chỉ ôn.</p></details>';
    html += '<details class="card"><summary>Cách học hiệu quả (đọc 1 lần)</summary><div class="theory">' +
      '<b>Mỗi buổi 20–30 phút, 4 khối cố định:</b>\n1) Ôn thẻ đến hạn (5–7 phút) · 2) Học mới (10–13 phút) · 3) Nghe & nhại (4–6 phút) · 4) Tự dùng (1–4 phút), rồi Kiểm tra.\n\n' +
      '<b>Năm nguyên tắc:</b>\n• Đều đặn hơn dài: 20 phút mỗi ngày tốt hơn 2 tiếng cuối tuần.\n• Ôn trước, học mới sau.\n• Hán Việt là đòn bẩy: mỗi từ đều ghi âm Hán Việt, hãy đọc nó trước.\n• Tai đi trước miệng: nghe mẫu, nhại theo cả ngữ điệu, rồi mới chấm điểm.\n• Chỉ sang bài sau khi đạt đủ điều kiện pass.\n\n' +
      '<b>Chấm điểm phát âm:</b> cần Chrome và internet (nhận dạng giọng nói Google, tiếng Hoa Đài Loan). Điểm mang tính tham khảo: máy "nghe" ra chữ nào thì so với câu mẫu theo âm và thanh. Nếu máy nghe sai hoài, hãy nghe mẫu chậm và đọc chậm, rõ từng âm tiết.</div></details>';
    PLAN.phases.forEach(function (p) {
      var ph = COURSE.filter(function (x) { return x.id === p.id; })[0]; if (!ph) return;
      var done = ph.sessions.filter(isPassed).length;
      html += '<div class="card"><h2 style="margin-top:0">' + esc(ph.title) + ' <span class="badge">' + done + '/' + ph.sessions.length + '</span></h2><p class="muted">' + esc(ph.desc) + '</p>' +
        '<p class="muted"><b>Sách:</b> ' + esc(p.textbook) + '<br><b>Điều kiện qua giai đoạn:</b> ' + esc(p.milestone) + '</p>';
      p.units.forEach(function (u) {
        html += '<div style="margin-top:10px"><b>' + esc(u.t) + '</b> <span class="muted">· ' + u.weeks + ' tuần' + (u.book ? ' · ' + esc(u.book) : '') + '</span>' + (u.note ? '<div class="note muted">' + esc(u.note) + '</div>' : '') + (u.extra ? '<div class="note muted">' + esc(u.extra) + '</div>' : '') + '</div>';
        u.s.forEach(function (sid) { var s = SESSION_BY_ID[sid]; if (!s) return;
          var st = isPassed(s) ? '✅' : (isUnlocked(s) ? '▶️' : '🔒');
          var dd = isPassed(s) ? 7 : currentDay(s) - 1;
          html += '<div class="session-row" data-open="' + s.id + '"><div class="st">' + st + '</div><div class="t">Tuần ' + s.no + ': ' + esc(s.title) + '<small>' + (isPassed(s) ? 'hoàn thành' : dd + '/7 ngày xong') + ' · ' + esc(s.goal) + '</small></div></div>'; });
        if (!u.s.length) html += '<div class="session-row" style="cursor:default;opacity:.7"><div class="st">📘</div><div class="t">Học theo sách<small>Thêm từ mới của bài vào "Thẻ của tôi" (tab Ôn thẻ) và dán câu mẫu vào Luyện âm.</small></div></div>';
      });
      html += '</div>';
    });
    VIEW.innerHTML = html;
    $$('[data-open]', VIEW).forEach(function (el) { el.addEventListener('click', function () { openSession(el.dataset.open); }); });
    $$('[data-go]', VIEW).forEach(function (el) { el.addEventListener('click', function () { go(el.dataset.go); }); });
  }
  function openSession(id) {
    var s = SESSION_BY_ID[id];
    if (!isUnlocked(s)) { toast('🔒 Tuần này chưa mở. Hãy hoàn thành tuần trước (hoặc tắt "chế độ nghiêm ngặt" trong Thêm).', 3500); return; }
    S.current = id; save(); go('session');
  }

  /* ================= TUẦN HỌC: ngày + nhiệm vụ + khối thực hành ================= */
  var dayNow = 1;
  function renderSession(day, block, arg) {
    charWrittenHook = null;
    var s = S.current ? SESSION_BY_ID[S.current] : null;
    if (!s) { s = nextSession(); S.current = s.id; save(); }
    if (day) dayNow = day; else dayNow = currentDay(s);
    setTitle(s.phase.short + ' · Tuần ' + s.no + ': ' + s.title);
    $('#btn-back').hidden = false;
    var spec = daySpec(s, dayNow);
    var html = '<div class="steps">';
    for (var d = 1; d <= 7; d++) { var dn = dayDone(s, d), un = isDayUnlocked(s, d); html += '<button data-day="' + d + '" class="' + (d === dayNow ? 'active' : '') + (dn ? ' done' : '') + '" ' + (un ? '' : 'disabled') + '>' + (dn ? '✓ ' : (un ? '' : '🔒 ')) + DAY_NAMES[d] + '</button>'; }
    html += '</div>';
    var doneN = spec.tasks.filter(function (t) { return t.done; }).length;
    html += '<div class="card' + (spec.done ? ' ok' : '') + '"><div class="row"><div class="grow"><b>' + DAY_NAMES[dayNow] + ' · ' + esc(spec.title) + '</b><div class="muted">~' + spec.mins + ' phút · ' + doneN + '/' + spec.tasks.length + ' nhiệm vụ xong</div></div></div><div class="progress"><div style="width:' + Math.round(100 * doneN / spec.tasks.length) + '%"></div></div>';
    spec.tasks.forEach(function (t, i) {
      html += '<div class="check"><div class="mark">' + (t.done ? '✅' : (i === 0 || spec.tasks[i - 1].done ? '👉' : '⬜')) + '</div><div class="grow">' + esc(t.label) + (t.target > 1 ? ' <span class="badge ' + (t.done ? 'ok' : '') + '">' + t.prog + '/' + t.target + '</span>' : '') + '</div>' + (t.done ? '' : '<button class="btn sm primary" data-task="' + i + '">Làm</button>') + '</div>';
    });
    if (spec.done) {
      if (dayNow < 7) html += '<button class="btn primary block" data-day-go="' + (dayNow + 1) + '" style="margin-top:10px">Xong! Sang ' + DAY_NAMES[dayNow + 1] + ' →</button><p class="muted">Lời khuyên: để mai hãy làm ngày tiếp theo. Hôm nay còn thời gian thì ôn thêm thẻ.</p>';
      else { var nx = SESSIONS[s.index + 1]; html += nx ? '<button class="btn primary block" data-open-next="' + nx.id + '" style="margin-top:10px">🎉 Tuần hoàn thành · Sang tuần ' + nx.no + ': ' + esc(nx.title) + ' →</button>' : '<p>🏆 Bạn đã đi hết nội dung trong app. Tiếp tục ôn thẻ mỗi ngày và theo lộ trình với sách.</p>'; }
    }
    html += '</div>';
    if (window.TIPS) {
      var tipIdx = (s.index * 7 + dayNow) % TIPS.daily.length, ftip = dayNow === 2 ? familyTip(s) : null, wtip = TIPS.week && TIPS.week[s.id];
      if (dayNow !== 1) html += '<div class="card" style="border-left:4px solid var(--warn)">💡 <b>Mẹo hôm nay:</b> ' + esc(ftip || TIPS.daily[tipIdx]) + (wtip ? '<details style="margin-top:6px"><summary>Mẹo tuần này cho người Việt</summary><p>' + esc(wtip) + '</p></details>' : '') + ' <span class="muted">(xem thêm ở tab Mẹo)</span></div>';
    }
    var u = UNIT_OF[s.id];
    if (u) html += '<details class="card"><summary>' + esc(u.t) + (u.book ? ' · ' + esc(u.book) : '') + '</summary><p class="muted">Tuần này trong app gồm 7 ngày như thanh trên. ' + (u.extra ? esc(u.extra) : s.dialog2 || s.drills ? 'App đã có đủ hội thoại 2, bài đọc và luyện mẫu câu cho tuần này. Nếu có sách 當代中文課程, làm thêm bài tập của bài tương ứng và thêm từ mới ngoài app vào "Thẻ của tôi".' : 'Nếu có sách 當代中文課程, học thêm hội thoại 2 và bài tập của bài tương ứng vào ngày 3–4, thêm từ mới vào "Thẻ của tôi".') + '</p></details>';
    html += '<div id="step"></div>';
    VIEW.innerHTML = html;
    $$('[data-day]', VIEW).forEach(function (b) { b.addEventListener('click', function () { renderSession(+b.dataset.day); }); });
    $$('[data-day-go]', VIEW).forEach(function (b) { b.addEventListener('click', function () { renderSession(+b.dataset.dayGo); }); });
    $$('[data-open-next]', VIEW).forEach(function (b) { b.addEventListener('click', function () { openSession(b.dataset.openNext); }); });
    $$('[data-task]', VIEW).forEach(function (b) { b.addEventListener('click', function () { var t = spec.tasks[+b.dataset.task]; renderSession(dayNow, t.block, t.arg); }); });
    if (block) { ({ cards: blockCards, learn: blockLearn, speak: blockSpeak, quiz: blockQuiz, tone: blockTone, self: blockSelf, listenAll: blockListenAll, chars: blockChars, pairs: blockPairs })[block](s, $('#step'), arg || {}); setTimeout(function () { var el = $('#step'); if (el) window.scrollTo(0, el.offsetTop - 70); }, 50); }
  }
  function backToList(root) { root.insertAdjacentHTML('beforeend', '<div class="card"><button class="btn block" data-back-list>↑ Về danh sách nhiệm vụ</button></div>'); $$('[data-back-list]', root).forEach(function (b) { b.addEventListener('click', function () { renderSession(dayNow); }); }); }

  /* ---- Khối thẻ nhớ: đến hạn / từ mới / ôn tuần ---- */
  function blockCards(s, root, arg) {
    var ds = dayState(s, dayNow), queue, intro;
    if (arg.mode === 'due') { queue = dueCards(); intro = '<b>Ôn thẻ đến hạn (' + queue.length + ')</b><p class="muted">Nhìn mặt trước, đọc to pinyin và nghĩa, bấm lật rồi tự chấm thật lòng.</p>'; }
    else if (arg.mode === 'weak') { var ids = Object.keys(S.srs).filter(function (id) { return ALL_CARDS[id]; }).sort(function (a, b) { return (S.srs[b].lapses - S.srs[a].lapses) || (S.srs[a].ease - S.srs[b].ease); }).slice(0, 15); var own = cardsOf(s); queue = own.concat(ids.map(function (id) { return ALL_CARDS[id]; }).filter(function (c) { return own.indexOf(c) < 0; })); intro = '<b>Ôn cả tuần: ' + queue.length + ' thẻ</b><p class="muted">Toàn bộ thẻ của tuần này cộng 15 thẻ bạn hay quên nhất.</p>'; }
    else { queue = cardsPart(s, arg.part); intro = '<b>Học ' + queue.length + ' từ mới (phần ' + (arg.part === 'A' ? '1' : '2') + ')</b><p class="muted">Thẻ mới: lật xem, nghe, đọc to 2 lần rồi chấm. Chấm "Quên" nếu chưa chắc để thẻ quay lại ngay.</p>'; }
    intro += '<p class="muted">Thang chấm: <b>Quên</b> = không nhớ · <b>Khó</b> = nhớ sau khi nghĩ lâu · <b>Tốt</b> = nhớ trong 3 giây · <b>Dễ</b> = nhớ ngay.</p>';
    if (!queue.length) { root.innerHTML = '<div class="card ok">' + intro + '✅ Không có thẻ nào cần làm.</div>'; if (arg.mode === 'due') { ds.review = true; save(); } backToList(root); return; }
    root.innerHTML = '<div class="card">' + intro + '</div><div id="flash"></div>';
    runFlashcards(queue, $('#flash'), function () { if (arg.mode === 'due') ds.review = true; if (arg.mode === 'weak') ds.weak = true; save(); logActivity(); recheckPass(s); renderSession(dayNow); });
  }

  function runFlashcards(queue, root, onDone) {
    var i = 0, flipped = false, again = [];
    function show() {
      if (i >= queue.length) {
        if (again.length) { queue = again; again = []; i = 0; toast('Ôn lại ' + queue.length + ' thẻ bạn chưa nhớ'); }
        else { root.innerHTML = '<div class="card ok">🎉 Xong lượt thẻ này! <button class="btn primary block" id="fl-done">Tiếp tục →</button></div>'; $('#fl-done').addEventListener('click', onDone); return; }
      }
      var c = queue[i]; flipped = false;
      var reverse = c.type === 'v' && (S.srs[c.id] && S.srs[c.id].reps > 2) && Math.random() < 0.4;
      root.innerHTML = '<div class="card"><div class="muted">Thẻ ' + (i + 1) + '/' + queue.length + (reverse ? ' · Nghĩa → chữ' : '') + '</div>' +
        '<div class="flash" id="fl-face">' + (reverse ? '<div class="meaning" style="font-size:22px">' + esc(c.back) + '</div>' + (c.hv ? '<div class="hv">Hán Việt: ' + esc(c.hv) + '</div>' : '') : '<div class="hanzi big">' + esc(c.front) + '</div>') + '<div class="muted">(chạm để lật)</div></div>' +
        '<div id="fl-back" hidden></div></div>';
      $('#fl-face').addEventListener('click', flip);
      function flip() {
        if (flipped) return; flipped = true;
        var word = c.front.split(/[\s\/(]/)[0];
        $('#fl-face').innerHTML = '<div class="hanzi big">' + esc(c.front) + '</div>' + pinyinHtml(c.pinyin) + (c.hv ? '<div class="hv">Hán Việt: ' + esc(c.hv) + '</div>' : '') + '<div class="meaning" style="font-size:20px;margin-top:6px">' + esc(c.back) + '</div>' + (c.note ? '<div class="note muted">' + esc(c.note) + '</div>' : '') +
          '<div class="row" style="justify-content:center;margin-top:8px">' + speakerBtns(word) + '</div>';
        var b = $('#fl-back'); b.hidden = false;
        b.innerHTML = '<div class="grades"><button data-g="0">Quên<small>10 phút</small></button><button data-g="1">Khó<small>' + ivLabel(c.id, 1) + '</small></button><button data-g="2">Tốt<small>' + ivLabel(c.id, 2) + '</small></button><button data-g="3">Dễ<small>' + ivLabel(c.id, 3) + '</small></button></div>' +
          (c.type !== 'r' ? '<div style="margin-top:8px">' + charPanelBtn(word, c.hv, 'fl', c.sid && SESSION_BY_ID[c.sid] ? SESSION_BY_ID[c.sid].index : null) + '</div>' : '');
        speak(word);
        $$('[data-g]', b).forEach(function (g) { g.addEventListener('click', function () { var gg = +g.dataset.g; grade(c.id, gg); if (gg === 0) again.push(c); i++; show(); }); });
      }
    }
    show();
  }
  function ivLabel(id, g) { var c = S.srs[id] || { ease: 2.5, iv: 0 }; var iv = g === 1 ? Math.max(1, Math.round(c.iv * 1.2)) : g === 2 ? (c.iv === 0 ? 1 : Math.round(c.iv * c.ease)) : (c.iv === 0 ? 3 : Math.round(c.iv * c.ease * 1.3)); return iv + ' ngày'; }

  /* ---- Khối học mới: lý thuyết + từ vựng (một phần) + câu/hội thoại/bài đọc ---- */
  function blockLearn(s, root, arg) {
    var ds = dayState(s, dayNow), part = arg.part || 'A';
    if (part === 'C') {
      var hc = '<div class="card"><b>Hội thoại 2 và bài đọc</b><p class="muted">Bấm "Nghe cả đoạn" và nghe 1 lượt KHÔNG nhìn chữ, đoán ý. Sau đó mở từng câu, nghe lại và đọc theo.</p></div>';
      var d2 = itemsOf(s, 'dlg2'), rd = itemsOf(s, 'read');
      if (d2.length) { hc += '<div class="card dialog"><h3 style="margin-top:0">Hội thoại 2</h3><div class="row"><button class="btn sm" data-say="' + esc(s.dialog2.map(function (d) { return d[1]; }).join('。')) + '">🔊 Nghe cả đoạn</button></div>'; d2.forEach(function (x) { hc += '<div class="item row"><div class="grow"><div class="who">' + esc(x.who) + '</div><div class="hanzi" style="font-size:23px">' + esc(x.hanzi) + '</div>' + pinyinHtml(x.pinyin) + '<div class="meaning">' + esc(x.vi) + '</div></div><div>' + speakerBtns(x.hanzi) + '</div></div>'; }); hc += '</div>'; }
      if (rd.length) { hc += '<div class="card"><h3 style="margin-top:0">Bài đọc: ' + esc(s.reading.title) + '</h3><div class="row"><button class="btn sm" data-say="' + esc(s.reading.text.map(function (d) { return d[0]; }).join('')) + '">🔊 Nghe cả bài</button></div>'; rd.forEach(function (x) { hc += '<div class="item row"><div class="grow"><div class="hanzi" style="font-size:22px">' + esc(x.hanzi) + '</div>' + pinyinHtml(x.pinyin) + '<div class="meaning">' + esc(x.vi) + '</div></div><div>' + speakerBtns(x.hanzi) + '</div></div>'; }); hc += '</div>'; }
      hc += '<div class="card">' + (ds.seen ? '<p>✅ Đã xác nhận nghe xong.</p>' : '<button class="btn ok block" id="seen">✓ Tôi đã nghe và đọc hết phần này</button>') + '</div>';
      root.innerHTML = hc; var bc = $('#seen'); if (bc) bc.addEventListener('click', function () { ds.seen = true; save(); logActivity(); recheckPass(s); renderSession(dayNow); });
      backToList(root); return;
    }
    var html = '<div class="card"><b>Học mới · phần ' + (part === 'A' ? '1' : '2') + '</b><p><b>Mục tiêu tuần:</b> ' + esc(s.goal) + '</p><p><b>Phát âm trọng tâm:</b> ' + esc(s.focus) + '</p></div>';
    if (part === 'A' && window.TIPS) {
      var wt = TIPS.week && TIPS.week[s.id], wp = weekPairs(s);
      if (wt || wp.length) html += '<div class="card" style="border-left:4px solid var(--warn)"><h3 style="margin-top:0">💡 Mẹo tuần này cho người Việt</h3>' + (wt ? '<p>' + esc(wt) + '</p>' : '') +
        (wp.length ? '<p class="muted">Cặp âm dễ lẫn có trong tuần này (bấm để nghe, Thứ 7 sẽ kiểm tra):</p>' + wp.map(function (p) { return '<div class="row" style="margin:4px 0"><span class="rel hanzi" style="font-size:20px" data-say="' + esc(p[0]) + '">' + esc(p[0]) + '</span> <span class="pinyin show">' + esc(p[1]) + '</span> / <span class="rel hanzi" style="font-size:20px" data-say="' + esc(p[2]) + '">' + esc(p[2]) + '</span> <span class="pinyin show">' + esc(p[3]) + '</span> <span class="muted">' + esc(p[4]) + '</span></div>'; }).join('') : '') + '</div>';
    }
    if (part === 'A') (s.theory || []).forEach(function (t) { html += '<div class="card"><h3 style="margin-top:0">' + esc(t.t) + '</h3><div class="theory">' + esc(t.b) + '</div></div>'; });
    else html += '<details class="card"><summary>Xem lại lý thuyết</summary>' + (s.theory || []).map(function (t) { return '<h3>' + esc(t.t) + '</h3><div class="theory">' + esc(t.b) + '</div>'; }).join('') + '</details>';
    if (s.radicals) {
      var rads = s.radicals, half = Math.ceil(rads.length / 2), rs = part === 'A' ? rads.slice(0, half) : rads.slice(half);
      html += '<div class="card"><h3 style="margin-top:0">Bộ thủ phần ' + (part === 'A' ? '1' : '2') + ' (' + rs.length + ')</h3><table class="pt"><tr><th>Bộ</th><th>Âm · Hán Việt</th><th>Nghĩa</th><th>Chữ có bộ này</th></tr>';
      rs.forEach(function (r) { html += '<tr><td class="hanzi" style="font-size:26px">' + esc(r[0]) + '</td><td>' + esc(P.marks(r[1])) + '<br><span class="hv">' + esc(r[2]) + '</span></td><td>' + esc(r[3]) + '</td><td class="hanzi" style="font-size:20px">' + esc(r[4]) + '</td></tr>'; });
      html += '</table></div>';
    }
    var vs = itemsOf(s, part === 'A' ? 'vocA' : 'vocB');
    html += '<div class="card"><h3 style="margin-top:0">Từ vựng phần ' + (part === 'A' ? '1' : '2') + ' (' + vs.length + ')</h3><p class="muted">Với mỗi từ: đọc Hán Việt trước, nghe mẫu, đọc to theo 2 lần, rồi bấm <b>🔍 Mặt chữ</b> xem bộ thủ và cách ghép để nhớ cách viết (có thể xem thứ tự nét và tập viết bằng ngón tay).</p>';
    vs.forEach(function (v, i) { html += '<div class="item"><div class="row"><div class="grow"><div class="hanzi">' + esc(v.hanzi) + '</div>' + pinyinHtml(v.pinyin) + '<div class="meaning">' + esc(v.vi) + (v.hv ? ' <span class="hv">· HV: ' + esc(v.hv) + '</span>' : '') + '</div>' + (v.note ? '<div class="note">' + esc(v.note) + '</div>' : '') + '</div><div>' + speakerBtns(v.hanzi) + '</div></div>' + charPanelBtn(v.hanzi.split(/[\s\/(]/)[0], v.hv, part + i, s.index) + '</div>'; });
    html += '</div>';
    function list(title, items, allText) {
      if (!items.length) return '';
      var h = '<div class="card dialog"><h3 style="margin-top:0">' + title + '</h3>' + (allText ? '<div class="row"><button class="btn sm" data-say="' + esc(allText) + '">🔊 Nghe cả đoạn</button></div>' : '');
      items.forEach(function (x) { h += '<div class="item row"><div class="grow">' + (x.who ? '<div class="who">' + esc(x.who) + '</div>' : '') + '<div class="hanzi" style="font-size:23px">' + esc(x.hanzi) + '</div>' + pinyinHtml(x.pinyin) + '<div class="meaning">' + esc(x.vi) + '</div>' + (x.note ? '<div class="note">' + esc(x.note) + '</div>' : '') + '</div><div>' + speakerBtns(x.hanzi) + '</div></div>'; });
      return h + '</div>';
    }
    if (part === 'A') html += list('Mẫu câu', itemsOf(s, 'sent'));
    else { html += list('Hội thoại', itemsOf(s, 'dlg'), (s.dialog || []).map(function (d) { return d[1]; }).join('。')); html += list('Bài đọc' + (s.reading ? ': ' + esc(s.reading.title) : ''), itemsOf(s, 'read'), s.reading ? s.reading.text.map(function (d) { return d[0]; }).join('') : ''); if (!s.dialog && !s.reading) html += list('Mẫu câu (ôn lại)', itemsOf(s, 'sent')); }
    html += '<div class="card">' + (ds.seen ? '<p>✅ Đã xác nhận học xong phần này.</p>' : '<button class="btn ok block" id="seen">✓ Tôi đã đọc và nghe hết phần này</button>') + '</div>';
    root.innerHTML = html;
    var b = $('#seen'); if (b) b.addEventListener('click', function () { ds.seen = true; save(); logActivity(); recheckPass(s); renderSession(dayNow); });
    backToList(root);
  }

  /* ---- Cặp âm dễ lẫn có trong nội dung tuần ---- */
  function weekPairs(s) {
    if (!window.TIPS) return [];
    var txt = JSON.stringify([s.vocab, s.sentences, s.dialog, s.dialog2, s.reading, s.drills]);
    return TIPS.pairs.filter(function (p) { return txt.indexOf(p[0]) >= 0 || txt.indexOf(p[2]) >= 0; });
  }

  /* ---- Khối mặt chữ: phân tích từng chữ mới + tập viết ---- */
  function blockChars(s, root, arg) {
    var ds = dayState(s, dayNow), cs = NEW_CHARS[s.id][arg.part] || [];
    function doneCount() { return cs.filter(function (c) { return ds.chars[c]; }).length; }
    var html = '<div class="card"><b>Mặt chữ phần ' + (arg.part === 'A' ? '1' : '2') + ': ' + cs.length + ' chữ mới</b>' +
      '<p class="muted">Với mỗi chữ: 1) nhìn <b>bộ thủ</b> để đoán nhóm nghĩa; 2) tìm <b>phần gợi âm</b> (tô vàng 🔊) và so với chữ đã biết; 3) đọc quy luật Hán Việt và gợi ý nhớ; 4) bấm <b>✍️ Thứ tự nét</b> rồi <b>Tập viết</b> bằng ngón tay. Viết xong chữ sẽ tự đánh dấu; không có mạng thì viết ra giấy 3 lần rồi bấm "✓ Đã nhớ chữ này".</p>' +
      '<p>Đã xong: <b id="ch-ok">' + doneCount() + '</b>/' + cs.length + '</p>' + familiesHtml(cs, s.index) + '</div>';
    cs.forEach(function (c, i) {
      var f = CHAR_FIRST[c] || {};
      html += '<div class="card" data-ch="' + esc(c) + '"><div class="muted">Chữ ' + (i + 1) + '/' + cs.length + (f.word ? ' · trong từ <span class="rel hanzi" style="font-size:18px" data-say="' + esc(f.word) + '">' + esc(f.word) + '</span> (' + esc(f.vi) + ')' : '') + '</div>' +
        '<div class="cp" style="border-top:0;margin-top:0">' + charPanelHtml(c, CHAR_HV[c] || '', s.index) + '</div>' +
        '<button class="btn sm ' + (ds.chars[c] ? 'ok' : '') + '" data-chdone="' + esc(c) + '">' + (ds.chars[c] ? '✅ Đã nhớ' : '✓ Đã nhớ chữ này') + '</button></div>';
    });
    root.innerHTML = html;
    function mark(c) {
      if (cs.indexOf(c) < 0 || ds.chars[c]) return;
      ds.chars[c] = true; save(); logActivity(); recheckPass(s);
      var b = $('[data-chdone="' + c + '"]', root); if (b) { b.textContent = '✅ Đã nhớ'; b.classList.add('ok'); }
      var ok = $('#ch-ok', root); if (ok) ok.textContent = doneCount();
      if (doneCount() === cs.length) toast('🎉 Xong phần mặt chữ hôm nay!');
    }
    charWrittenHook = mark;
    $$('[data-chdone]', root).forEach(function (b) { b.addEventListener('click', function () { mark(b.dataset.chdone); }); });
    backToList(root);
  }

  /* ---- Khối nghe phân biệt cặp âm ---- */
  function blockPairs(s, root) {
    var ds = dayState(s, dayNow), wp = weekPairs(s);
    root.innerHTML = '<div class="card"><b>Nghe phân biệt cặp âm dễ lẫn</b><p class="muted">Máy đọc một trong hai chữ, bạn chọn chữ nghe được. ' + (wp.length ? wp.length + ' cặp đầu lấy từ nội dung tuần này, còn lại chọn ngẫu nhiên.' : 'Các cặp chọn ngẫu nhiên.') + ' Cần đúng ≥ 8/10. Cao nhất hôm nay: <b>' + (ds.pairs || 0) + '/10</b>.</p><button class="btn primary block" id="pr-start">▶ Bắt đầu 10 câu</button><div id="pr-area"></div></div>';
    $('#pr-start').addEventListener('click', function () { this.hidden = true; runPairDrill($('#pr-area'), wp, function (c) { if (c > (ds.pairs || 0)) { ds.pairs = c; save(); } recheckPass(s); }); });
    backToList(root);
  }

  /* ---- Kiểm tra mặt chữ ---- */
  function charQuizPool(s) {
    var ok = function (c) { return DECOMP[c] && RAD[DECOMP[c][0]]; }, pool = NEW_CHARS[s.id].A.concat(NEW_CHARS[s.id].B).filter(ok);
    if (pool.length < 8) (s.vocab || []).forEach(function (v) { P.hanChars(v[0]).forEach(function (c) { if (ok(c) && pool.indexOf(c) < 0) pool.push(c); }); });
    if (pool.length < 8 && s.index > 0) { var pr = SESSIONS[s.index - 1]; NEW_CHARS[pr.id].A.concat(NEW_CHARS[pr.id].B).forEach(function (c) { if (ok(c) && pool.indexOf(c) < 0) pool.push(c); }); }
    return pool;
  }
  function makeCharQuiz(s, n) {
    var pool = shuffle(charQuizPool(s)), qs = [], learned = Object.keys(CHAR_FIRST).filter(function (c) { return SESSION_BY_ID[CHAR_FIRST[c].sid].index <= s.index && DECOMP[c] && RAD[DECOMP[c][0]]; });
    var radObj = function (r) { return { h: r, p: CHARMAP[r] || '', vi: 'bộ ' + RAD[r][0] + ' (' + RAD[r][1] + ')' }; };
    for (var i = 0; i < n && pool.length; i++) {
      var c = pool[i % pool.length], d = DECOMP[c], rid = d[0], f = CHAR_FIRST[c] || {}, word = { h: c, vi: f.word ? 'trong từ ' + f.word + ' (' + f.vi + ')' : '' };
      var comps = (d[1] || '').split('+').filter(Boolean), ph = comps.filter(function (x) { return /\*$/.test(x); })[0];
      var types = rid === c ? [] : ['crad', 'cwhich']; if (ph && comps.length >= 2 && compInfo(ph.replace('*', '')).hv) types.push('cphon', 'cphon');
      if (!types.length) { n++; if (n > 40) break; continue; }
      var type = types[Math.floor(Math.random() * types.length)];
      if (type === 'crad') {
        qs.push({ type: type, it: radObj(rid), word: word, opts: shuffle([radObj(rid)].concat(pick(COMMON_RADS.filter(function (r) { return r !== rid && RAD[r]; }), 3).map(radObj))), prompt: '<div class="hanzi big">' + esc(c) + '</div><p class="muted">Chữ ' + esc(c) + ' thuộc bộ thủ nào?</p>', label: function (o) { return o.h + ' · ' + o.vi; } });
      } else if (type === 'cwhich') {
        var it = { h: c, p: CHAR_PY[c] || CHARMAP[c] || '', vi: 'bộ ' + rid + ' ' + RAD[rid][0] + ' (' + RAD[rid][1] + ')' };
        var others = pick(learned.filter(function (o) { return DECOMP[o][0] !== rid && o !== c; }), 3).map(function (o) { return { h: o, p: CHAR_PY[o] || CHARMAP[o] || '', vi: '' }; });
        qs.push({ type: type, it: it, word: word, opts: shuffle([it].concat(others)), prompt: '<p style="font-size:20px">Chữ nào thuộc <b>bộ <span class="hanzi" style="font-size:26px">' + esc(rid) + '</span> ' + esc(RAD[rid][0]) + '</b>?</p><p class="muted">Nghĩa của bộ: ' + esc(RAD[rid][1]) + '</p>', label: function (o) { return o.h; } });
      } else {
        var mkc = function (x) { var ci = compInfo(x); return { h: x, p: ci.py || '', vi: (ci.hv || '') + (ci.vi ? ' (' + ci.vi + ')' : '') }; };
        var phc = ph.replace('*', ''), good = mkc(phc), wrong = comps.filter(function (x) { return x !== ph; }).map(function (x) { return x.replace('*', ''); });
        var extra = pick(Object.keys(COMP).filter(function (x) { return x !== phc && wrong.indexOf(x) < 0 && COMP[x][0]; }), 3 - Math.min(3, wrong.length));
        var opts = [good].concat(wrong.slice(0, 3).concat(extra).map(mkc)).slice(0, 4);
        good.vi += ' → gợi âm cho ' + c;
        qs.push({ type: type, it: good, word: word, opts: shuffle(opts), prompt: '<div class="hanzi big">' + esc(c) + '</div><div class="pinyin show">' + esc(P.marks(CHAR_PY[c] || CHARMAP[c] || '')) + (CHAR_HV[c] ? ' · HV: ' + esc(CHAR_HV[c]) : '') + '</div><p class="muted">Phần nào trong chữ này gợi <b>âm đọc</b>?</p>', label: function (o) { return o.h + ' · ' + o.vi.split(' → ')[0]; } });
      }
    }
    return qs;
  }

  /* ---- Khối nghe & nhại + chấm điểm ---- */
  function blockSpeak(s, root, arg) {
    var ds = dayState(s, dayNow), items = itemsOf(s, arg.kind || 'all'), min = arg.min || S.settings.speakPass;
    var ok = speakCount(ds, items, min);
    var html = '<div class="card"><b>' + (arg.kind === 'drill' ? 'Luyện mẫu câu thay thế' : 'Nghe & nhại, chấm điểm') + '</b>' + (arg.kind === 'drill' ? '<p class="muted">Cùng một mẫu câu, thay phần gạch dưới bằng từ khác. Đọc trôi chảy cả câu rồi chấm điểm; đây là cách nhanh nhất để mẫu câu "vào miệng".</p>' : '') + '<p class="muted">Với mỗi câu: 🔊 nghe → nhại ngay, bắt chước cả ngữ điệu → 🎤 chấm điểm và đọc to khi thấy "Đang nghe". ' + (arg.target ? 'Mục tiêu hôm nay: <b>' + arg.target + '</b> mục đạt ≥ ' + min + ' điểm. Hiện có: <b id="sp-ok">' + ok + '</b>.' : '') + '</p>' +
      (srOk() ? '' : '<p class="listen-status">Trình duyệt này không có nhận dạng giọng nói. Hãy dùng Chrome. Tạm thời tự đánh giá bằng nút "Tôi đã đọc theo được".</p>') +
      (s.dialog && (arg.kind === 'dlg' || arg.kind === 'all') ? '<button class="btn sm" id="shadow">▶ Nhại cả hội thoại (máy đọc từng câu, bạn nhại trong chỗ nghỉ) · đã làm ' + ds.shadow + ' lượt</button>' : '') + '</div>';
    items.forEach(function (it) {
      var best = ds.speak[it.key] || 0, cls = best >= min ? 'ok' : (best ? 'warn' : '');
      html += '<div class="card item" data-key="' + it.key + '"><div class="row"><div class="grow">' + (it.who ? '<div class="who" style="color:var(--primary);font-size:13px;font-weight:700">' + esc(it.who) + '</div>' : '') +
        '<div class="hanzi" style="font-size:' + (it.hanzi.length > 10 ? 22 : 28) + 'px">' + esc(it.hanzi) + '</div>' + pinyinHtml(it.pinyin) + '<div class="meaning">' + esc(it.vi) + '</div>' + (it.note ? '<div class="note">' + esc(it.note) + '</div>' : '') + '</div>' +
        '<div style="text-align:center"><span class="badge ' + cls + '">' + (best ? best + ' đ' : '–') + '</span></div></div>' +
        '<div class="row" style="margin-top:8px">' + speakerBtns(it.hanzi) + '<button class="btn primary sm" data-mic="' + it.key + '" ' + (srOk() ? '' : 'disabled') + '>🎤 Chấm điểm</button><button class="btn sm" data-rec="' + it.key + '">⏺ Ghi & nghe lại</button>' + (srOk() ? '' : '<button class="btn sm" data-manual="' + it.key + '">' + (ds.manual[it.key] ? '✓ Đã đọc theo' : 'Tôi đã đọc theo được') + '</button>') + '</div>' +
        '<div class="result" id="res-' + it.key + '"></div></div>';
    });
    root.innerHTML = html;
    $$('[data-mic]', root).forEach(function (b) { b.addEventListener('click', function () { scoreItem(s, items.filter(function (x) { return x.key === b.dataset.mic; })[0], b, min, items); }); });
    $$('[data-rec]', root).forEach(function (b) { b.addEventListener('click', function () { quickRecord(b, $('#res-' + b.dataset.rec)); }); });
    $$('[data-manual]', root).forEach(function (b) { b.addEventListener('click', function () { ds.manual[b.dataset.manual] = true; save(); logActivity(); recheckPass(s); renderSession(dayNow, 'speak', arg); }); });
    var sh = $('#shadow'); if (sh) sh.addEventListener('click', function () { shadowDialog(s, sh, function () { ds.shadow++; save(); logActivity(); }); });
    backToList(root);
  }
  function scoreItem(s, it, btn, min, items) {
    var ds = dayState(s, dayNow), st = sess(s.id), res = $('#res-' + it.key);
    res.innerHTML = '<p class="muted">Đang chuẩn bị micro…</p>'; btn.disabled = true;
    listen({
      onStart: function () { res.innerHTML = '<p class="listen-status">🎙️ Đang nghe… hãy đọc to: ' + esc(it.hanzi) + '</p>'; },
      onResult: function (alts) {
        var best = null;
        alts.forEach(function (a) { var r = P.score({ hanzi: it.hanzi, pinyin: it.pinyin }, a, CHARMAP); if (!best || r.score > best.score) best = r; });
        showScore(res, it, best);
        if (best.score > (ds.speak[it.key] || 0)) ds.speak[it.key] = best.score;
        if (best.score > (st.speak[it.key] || 0)) st.speak[it.key] = best.score;
        save(); logActivity(); recheckPass(s);
        var badge = $('[data-key="' + it.key + '"] .badge'); if (badge) { badge.textContent = ds.speak[it.key] + ' đ'; badge.className = 'badge ' + (ds.speak[it.key] >= min ? 'ok' : 'warn'); }
        var okEl = $('#sp-ok'); if (okEl) okEl.textContent = speakCount(ds, items, min);
        btn.disabled = false;
      },
      onError: function (m) { res.innerHTML = '<p class="listen-status">' + esc(m) + '</p>'; btn.disabled = false; },
      onEnd: function () { if (!res.querySelector('.score')) res.innerHTML = '<p class="muted">Không nhận được gì. Thử lại, đọc to và rõ hơn.</p>'; btn.disabled = false; }
    });
  }
  function showScore(res, it, r) {
    var cls = r.score >= 85 ? 'good' : r.score >= 60 ? 'mid' : 'low';
    var syls = P.split(it.pinyin);
    var html = '<div class="row"><div class="score ' + cls + '">' + r.score + '</div><div class="grow">' + syls.map(function (sy, i) { return '<span class="syl s' + r.matched[i] + '">' + esc(P.toMark(sy)) + '</span>'; }).join('') + '</div></div>';
    html += '<div class="muted">Máy nghe thấy: <b>' + esc(r.heard) + '</b>' + (r.heardPinyin ? ' (' + esc(r.heardPinyin) + ')' : '') + '</div>';
    var tips = [];
    if (r.score === 100) tips.push('Tuyệt vời, máy nghe ra đúng y câu mẫu.');
    else {
      var wrong = syls.filter(function (_, i) { return r.matched[i] === 0; }), tone = syls.filter(function (_, i) { return r.matched[i] === 1; });
      if (wrong.length) tips.push('Âm chưa rõ: ' + wrong.map(P.toMark).join(', ') + ' → nghe chậm (🐢) rồi đọc tách từng âm tiết.');
      if (tone.length) tips.push('Sai thanh điệu: ' + tone.map(P.toMark).join(', ') + ' → cường điệu thanh hơn một chút.');
      if (!wrong.length && !tone.length) tips.push('Có âm thừa/thiếu hoặc máy nghe nhầm chữ đồng âm. Thử lại, nói liền mạch.');
    }
    html += '<div class="note muted">' + esc(tips.join(' ')) + '</div>';
    res.innerHTML = html;
  }
  function quickRecord(btn, box) {
    if (recorder) { stopRecord(); return; }
    btn.textContent = '⏹ Dừng'; btn.classList.add('rec');
    startRecord(function (blob) {
      btn.textContent = '⏺ Ghi & nghe lại'; btn.classList.remove('rec');
      var url = URL.createObjectURL(blob);
      box.innerHTML = '<div class="row" style="margin-top:6px"><audio controls src="' + url + '" style="max-width:100%"></audio></div><div class="note muted">So với mẫu: thanh 1 đủ cao chưa? thanh 4 rơi đủ mạnh chưa? b/d/g có bị rung như tiếng Việt không?</div>';
    });
  }
  function shadowDialog(s, btn, onComplete) {
    if (stopShadow) { stopShadow(); stopShadow = null; btn.textContent = '▶ Nhại cả hội thoại'; return; }
    var lines = s.dialog.map(function (d) { return d[1]; }), i = 0, stopped = false;
    btn.textContent = '⏹ Dừng nhại';
    stopShadow = function () { stopped = true; speechSynthesis.cancel(); btn.textContent = '▶ Nhại cả hội thoại'; };
    function next() {
      if (stopped) { stopShadow = null; return; }
      if (i >= lines.length) { stopShadow = null; if (onComplete) onComplete(); btn.textContent = '▶ Nhại cả hội thoại · xong 1 lượt ✓'; toast('Xong một lượt nhại. Bấm lại để nhại lần nữa.'); return; }
      var line = lines[i++]; toast('Nghe: ' + line, 2000);
      speak(line, false, function () { toast('Nhại theo: ' + line, 2500); setTimeout(next, 800 + line.length * 350); });
    }
    next();
  }

  /* ---- Khối kiểm tra ---- */
  var ALL_VOCAB = []; SESSIONS.forEach(function (s) { (s.vocab || []).forEach(function (v) { ALL_VOCAB.push({ h: v[0], p: v[1], vi: v[2], sid: s.id }); }); });
  function makeQuiz(s, mode, n) {
    if (mode === 'chars') return makeCharQuiz(s, n);
    var own = (s.vocab || []).map(function (v) { return { h: v[0], p: v[1], vi: v[2] }; });
    var rads = (s.radicals || []).map(function (r) { return { h: r[0].split(/[\s\/(]/)[0], p: r[1], vi: r[2] + ' · ' + r[3], rad: true }; });
    var pool = mode === 'rad' ? rads : (mode === 'final' ? own.concat(rads) : own);
    var others = ALL_VOCAB.filter(function (v) { return v.sid !== s.id; });
    return pick(pool, Math.min(n, pool.length)).map(function (it) {
      var types = it.rad ? ['h2vi'] : (mode === 'listen' ? ['listen'] : ['h2vi', 'vi2h', 'listen', 'py2h', 'typepy']);
      if (!ttsOk()) types = types.map(function (t) { return t === 'listen' ? 'h2vi' : t; });
      var radChar = null; if (!it.rad && (mode === 'final' || mode === 'vocab') && s.index >= 8) { radChar = P.hanChars(it.h).filter(function (c) { return DECOMP[c] && RAD[DECOMP[c][0]]; })[0] || null; if (radChar) types.push('radical'); }
      var type = types[Math.floor(Math.random() * types.length)];
      if (type === 'typepy') { return { type: type, it: it, input: true, prompt: '<div class="hanzi big">' + esc(it.h) + '</div><div class="muted">' + esc(it.vi) + '</div><p class="muted">Gõ pinyin kèm số thanh, ví dụ <b>ni3 hao3</b> (ü gõ là v). Tự nhớ ra âm đọc khó hơn chọn đáp án, nhưng nhớ lâu hơn nhiều.</p>' }; }
      if (type === 'radical') {
        var rid = DECOMP[radChar][0], mk = function (r) { return { h: r, p: CHARMAP[r] || '', vi: 'bộ ' + RAD[r][0] + ' (' + RAD[r][1] + ')', r: r }; };
        var good = mk(rid), dis = pick(COMMON_RADS.filter(function (r) { return r !== rid && RAD[r]; }), 3).map(mk);
        return { type: type, it: good, word: it, opts: shuffle([good].concat(dis)), prompt: '<div class="hanzi big">' + esc(radChar) + '</div><p class="muted">Chữ ' + esc(radChar) + ' (trong từ ' + esc(it.h) + ') thuộc bộ thủ nào?</p>', label: function (o) { return o.h + ' · ' + o.vi; } };
      }
      var distract = pick((it.rad ? rads : own).filter(function (x) { return x.h !== it.h && x.vi !== it.vi; }), 3);
      if (distract.length < 3) distract = distract.concat(pick(others.filter(function (x) { return x.h !== it.h; }), 3 - distract.length));
      var q = { type: type, it: it, opts: shuffle([it].concat(distract)) };
      if (type === 'h2vi') { q.prompt = '<div class="hanzi big">' + esc(it.h) + '</div><p class="muted">Nghĩa là gì?</p>'; q.label = function (o) { return o.vi; }; }
      else if (type === 'vi2h') { q.prompt = '<div style="font-size:22px"><b>' + esc(it.vi) + '</b></div><p class="muted">Chữ nào?</p>'; q.label = function (o) { return o.h; }; }
      else if (type === 'py2h') { q.prompt = '<div class="pinyin show" style="font-size:26px">' + esc(P.marks(it.p)) + '</div><p class="muted">Pinyin này là chữ nào?</p>'; q.label = function (o) { return o.h + ' · ' + o.vi; }; }
      else { q.prompt = '<button class="btn primary" data-say="' + esc(it.h) + '">🔊 Nghe lại</button><p class="muted">Bạn nghe thấy từ nào?</p>'; q.label = function (o) { return mode === 'listen' ? o.vi : o.h + ' · ' + o.vi; }; q.auto = it.h; }
      return q;
    });
  }
  function blockQuiz(s, root, arg) {
    var ds = dayState(s, dayNow), names = { vocab: 'Kiểm tra từ vựng', listen: 'Nghe hiểu', final: 'Kiểm tra tổng hợp', rad: 'Kiểm tra bộ thủ', chars: 'Kiểm tra mặt chữ' };
    root.innerHTML = '<div class="card"><b>' + names[arg.mode] + ' · ' + arg.n + ' câu</b><p class="muted">Cần ≥ ' + arg.min + '%. Cao nhất hôm nay: <b>' + (ds[arg.field] || 0) + '%</b>. ' + (arg.mode === 'listen' ? 'Nghe rồi chọn nghĩa, không nhìn chữ.' : 'Làm lại bao nhiêu lần cũng được.') + '</p><button class="btn primary block" id="q-start">Bắt đầu</button></div><div id="q-area"></div>';
    $('#q-start').addEventListener('click', function () { runQuiz(s, $('#q-area'), arg); });
    backToList(root);
  }
  function runQuiz(s, root, arg) {
    var qs = makeQuiz(s, arg.mode, arg.n), i = 0, correct = 0, ds = dayState(s, dayNow);
    function show() {
      if (i >= qs.length) {
        var pct = Math.round(100 * correct / qs.length), ok = pct >= arg.min; if (pct > (ds[arg.field] || 0)) ds[arg.field] = pct; save(); logActivity(); recheckPass(s);
        root.innerHTML = '<div class="card ' + (ok ? 'ok' : '') + '"><div class="score ' + (ok ? 'good' : 'low') + '">' + pct + '% (' + correct + '/' + qs.length + ')</div><p>' + (ok ? '✅ Đạt yêu cầu.' : '❌ Chưa đạt. Xem lại từ vựng rồi làm lại.') + '</p><div class="row"><button class="btn" id="q-again">Làm lại</button><button class="btn primary" id="q-back">Về danh sách nhiệm vụ</button></div></div>';
        $('#q-again').addEventListener('click', function () { runQuiz(s, root, arg); }); $('#q-back').addEventListener('click', function () { renderSession(dayNow); }); return;
      }
      var q = qs[i];
      root.innerHTML = '<div class="card"><div class="muted">Câu ' + (i + 1) + '/' + qs.length + '</div>' + q.prompt + (q.input ? '<input type="text" id="q-in" autocomplete="off" autocapitalize="off" spellcheck="false" placeholder="ni3 hao3" style="margin-top:8px"><button class="btn primary block" id="q-check">Kiểm tra</button>' : '<div class="options">' + q.opts.map(function (o, k) { return '<button data-k="' + k + '">' + esc(q.label(o)) + '</button>'; }).join('') + '</div>') + '</div>';
      if (q.auto) speak(q.auto);
      var answered = false;
      function finish(ok, extra) {
        if (ok) correct++;
        var cpBtn = q.word ? charPanelBtn(q.word.h, '', 'q' + i, s.index) : (q.type === 'typepy' || q.type === 'h2vi' || q.type === 'py2h' ? charPanelBtn(q.it.h, '', 'q' + i, s.index) : '');
        var fb = document.createElement('div'); fb.className = 'card' + (ok ? ' ok' : ''); fb.innerHTML = (extra || '') + '<div class="hanzi">' + esc(q.it.h) + '</div>' + pinyinHtml(q.it.p) + '<div>' + esc(q.it.vi) + '</div>' + (q.word ? '<div class="muted">Từ: ' + esc(q.word.h) + ' · ' + esc(q.word.vi) + '</div>' : '') + (cpBtn ? '<div style="margin-top:6px">' + cpBtn + '</div>' : '') + '<button class="btn primary block" id="q-next">' + (i + 1 < qs.length ? 'Câu tiếp' : 'Xem điểm') + '</button>';
        root.appendChild(fb); $('.pinyin', fb).classList.add('show'); if (!q.auto) speak(q.word ? q.word.h : q.it.h);
        $('#q-next').addEventListener('click', function () { i++; show(); });
      }
      if (q.input) {
        var inp = $('#q-in', root); setTimeout(function () { inp.focus(); }, 50);
        var check = function () { if (answered) return; answered = true; var a = P.normNum(inp.value), r = P.normNum(q.it.p), ok = a === r; inp.disabled = true; inp.style.borderColor = ok ? 'var(--ok)' : 'var(--bad)'; finish(ok, ok ? '<p>✅ Đúng.</p>' : (a.replace(/[1-5]/g, '') === r.replace(/[1-5]/g, '') ? '<p>❌ Đúng âm nhưng sai thanh điệu. Thanh điệu quyết định nghĩa, nghe lại và đọc to theo.</p>' : '<p>❌ Chưa đúng. Bạn gõ: ' + esc(inp.value || '(trống)') + '</p>')); };
        $('#q-check', root).addEventListener('click', check); inp.addEventListener('keydown', function (e) { if (e.key === 'Enter') check(); });
        return;
      }
      $$('[data-k]', root).forEach(function (b) { b.addEventListener('click', function () {
        if (answered) return; answered = true;
        var o = q.opts[+b.dataset.k], ok = o === q.it;
        b.classList.add(ok ? 'correct' : 'wrong');
        $$('[data-k]', root).forEach(function (x) { if (q.opts[+x.dataset.k] === q.it) x.classList.add('correct'); });
        finish(ok);
      }); });
    }
    show();
  }
  function blockTone(s, root) {
    var ds = dayState(s, dayNow);
    root.innerHTML = '<div class="card"><b>Nghe đoán thanh điệu · 10 lần</b><p class="muted">Cần ≥ 70%. Cao nhất hôm nay: <b>' + (ds.tone || 0) + '%</b>.</p><button class="btn primary block" id="t-start">Bắt đầu</button></div><div id="q-area"></div>';
    $('#t-start').addEventListener('click', function () { runToneDrill(s, $('#q-area')); });
    backToList(root);
  }
  function runToneDrill(s, root) {
    var chars = [];
    itemsOf(s, 'all').forEach(function (it) { var cs = P.hanChars(it.hanzi), sy = P.split(it.pinyin); cs.forEach(function (c, k) { var p = P.parse(sy[k] || ''); if (p && p.tone >= 1 && p.tone <= 4) chars.push({ c: c, p: sy[k], tone: p.tone }); }); });
    var seen = {}; chars = chars.filter(function (x) { if (seen[x.c]) return false; seen[x.c] = 1; return true; });
    var qs = pick(chars, 10), i = 0, correct = 0, ds = dayState(s, dayNow);
    function show() {
      if (i >= qs.length) {
        var pct = Math.round(100 * correct / qs.length); if (pct > (ds.tone || 0)) ds.tone = pct; save(); logActivity(); recheckPass(s);
        root.innerHTML = '<div class="card ' + (pct >= 70 ? 'ok' : '') + '"><div class="score ' + (pct >= 70 ? 'good' : 'low') + '">' + pct + '% (' + correct + '/' + qs.length + ')</div><p>' + (pct >= 70 ? '✅ Tai bạn đã nghe ra thanh điệu.' : '❌ Chưa đạt. Nghe lại bài thanh điệu rồi thử lại.') + '</p><div class="row"><button class="btn" id="t-again">Làm lại</button><button class="btn primary" id="t-back">Về danh sách nhiệm vụ</button></div></div>';
        $('#t-again').addEventListener('click', function () { runToneDrill(s, root); }); $('#t-back').addEventListener('click', function () { renderSession(dayNow); }); return;
      }
      var q = qs[i];
      root.innerHTML = '<div class="card"><div class="muted">Nghe ' + (i + 1) + '/' + qs.length + '</div><button class="btn primary" data-say="' + esc(q.c) + '">🔊 Nghe lại</button><p class="muted">Chữ vừa nghe mang thanh mấy?</p><div class="options" style="grid-template-columns:repeat(4,1fr)">' + [1, 2, 3, 4].map(function (t) { return '<button data-t="' + t + '" style="text-align:center">' + t + '<br><small>' + ['ā cao đều', 'á đi lên', 'ǎ xuống lên', 'à rơi mạnh'][t - 1] + '</small></button>'; }).join('') + '</div></div>';
      speak(q.c);
      var answered = false;
      $$('[data-t]', root).forEach(function (b) { b.addEventListener('click', function () {
        if (answered) return; answered = true; var ok = +b.dataset.t === q.tone; if (ok) correct++;
        b.classList.add(ok ? 'correct' : 'wrong'); $('[data-t="' + q.tone + '"]', root).classList.add('correct');
        var fb = document.createElement('div'); fb.className = 'card'; fb.innerHTML = '<div class="hanzi">' + esc(q.c) + '</div><div class="pinyin show">' + esc(P.toMark(q.p)) + '</div><button class="btn primary block" id="t-next">Tiếp</button>';
        root.appendChild(fb); $('#t-next').addEventListener('click', function () { i++; show(); });
      }); });
    }
    show();
  }

  /* ---- Khối tự dùng ---- */
  function blockSelf(s, root, arg) {
    var ds = dayState(s, dayNow);
    var prompt = arg.short ? 'Nói to 1–2 câu về chính bạn, dùng ít nhất một từ vừa học hôm nay. Ví dụ: ' + esc((s.sentences || [['']])[0][0]) + ' → thay bằng thông tin thật.' : esc(s.selfUse);
    root.innerHTML = '<div class="card"><b>Tự dùng</b><p>' + prompt + '</p><p class="muted">Không cần đúng hết, cần dùng được từ vừa học. Ghi âm để sau 3 tháng nghe lại thấy tiến bộ.</p>' +
      '<div class="row"><button class="btn primary" id="self-rec">⏺ Ghi âm</button><button class="btn" id="self-sr" ' + (srOk() ? '' : 'disabled') + '>🎤 Nói và xem máy nghe ra gì</button></div><div id="self-out"></div>' +
      (ds.self ? '<p>✅ Đã làm.</p>' : '<button class="btn ok block" id="self-done" style="margin-top:10px">✓ Tôi đã nói xong</button>') + '</div>';
    var out = $('#self-out');
    $('#self-rec').addEventListener('click', function () {
      var b = this; if (recorder) { stopRecord(); return; }
      b.textContent = '⏹ Dừng ghi'; b.classList.add('rec');
      startRecord(function (blob) {
        b.textContent = '⏺ Ghi âm'; b.classList.remove('rec');
        var url = URL.createObjectURL(blob);
        out.innerHTML = '<div class="row" style="margin-top:8px"><audio controls src="' + url + '"></audio><button class="btn sm" id="self-save">💾 Lưu vào hồ sơ</button></div>';
        $('#self-save').addEventListener('click', function () { saveRecording(blob, s.phase.short + ' Tuần ' + s.no + ' ' + DAY_NAMES[dayNow] + (s.milestone && !arg.short ? ' · MỐC' : '')).then(function () { toast('Đã lưu. Xem lại trong Thêm → Hồ sơ ghi âm.'); }).catch(function () { toast('Không lưu được.'); }); });
        ds.self = true; save(); logActivity(); recheckPass(s);
      });
    });
    $('#self-sr').addEventListener('click', function () {
      var b = this; b.disabled = true;
      listen({ onStart: function () { out.innerHTML = '<p class="listen-status">🎙️ Đang nghe… nói đi!</p>'; },
        onResult: function (alts) { var t = alts[0]; var pin = P.hanChars(t).map(function (c) { return CHARMAP[c] ? P.toMark(CHARMAP[c]) : c; }).join(' '); out.innerHTML = '<div class="card"><div class="hanzi" style="font-size:22px">' + esc(t) + '</div><div class="pinyin">' + esc(pin) + '</div><div class="note muted">Nếu máy nghe ra đúng ý bạn, người Đài cũng hiểu. Nếu sai, nói chậm và rõ thanh điệu hơn.</div></div>'; ds.self = true; save(); logActivity(); recheckPass(s); b.disabled = false; },
        onError: function (m) { out.innerHTML = '<p class="listen-status">' + esc(m) + '</p>'; b.disabled = false; }, onEnd: function () { b.disabled = false; } });
    });
    var d = $('#self-done'); if (d) d.addEventListener('click', function () { ds.self = true; save(); logActivity(); recheckPass(s); renderSession(dayNow); });
    backToList(root);
  }

  /* ---- Khối nghe cả bài (không nhìn chữ) ---- */
  function blockListenAll(s, root) {
    var ds = dayState(s, dayNow);
    var text = s.dialog ? s.dialog.map(function (d) { return d[1]; }).join('。') : (s.reading ? s.reading.text.map(function (d) { return d[0]; }).join('') : (s.sentences || []).map(function (x) { return x[0]; }).join(''));
    root.innerHTML = '<div class="card"><b>Nghe cả bài</b><p class="muted">Nhắm mắt hoặc không nhìn chữ, nghe hết một lượt và cố hiểu. Đã nghe: <b id="la-n">' + ds.listenAll + '</b> lượt.</p><div class="row"><button class="btn primary" id="la-play">🔊 Nghe một lượt</button><button class="btn" id="la-slow">🐢 Nghe chậm</button></div><details style="margin-top:8px"><summary>Xem chữ (nếu cần)</summary><div class="hanzi" style="font-size:20px">' + esc(text) + '</div></details></div>';
    function play(slow) { speak(text, slow, function () { ds.listenAll++; save(); logActivity(); recheckPass(s); $('#la-n').textContent = ds.listenAll; toast('Đã nghe xong một lượt.'); }); }
    $('#la-play').addEventListener('click', function () { play(false); }); $('#la-slow').addEventListener('click', function () { play(true); });
    backToList(root);
  }

  /* ================= ÔN THẺ (toàn khoá) ================= */
  function renderReview() {
    setTitle('Ôn thẻ nhớ');
    var due = dueCards(), total = Object.keys(S.srs).filter(function (id) { return ALL_CARDS[id]; }).length, ret = retention();
    var html = '<div class="card"><b>Thẻ đến hạn: ' + due.length + '</b> · Tổng thẻ đang học: ' + total + (ret !== null ? ' · Tỉ lệ nhớ: ' + ret + '%' : '') + '<p class="muted">Thẻ mới chỉ được thêm khi bạn học buổi mới (10–20 thẻ/buổi). Ôn hết thẻ đến hạn mỗi ngày, kể cả ngày bận.</p>' +
      (due.length ? '<button class="btn primary block" id="rv-start">Ôn ' + due.length + ' thẻ</button>' : '<p>✅ Hôm nay không còn thẻ đến hạn.</p>') +
      '<button class="btn block" id="rv-weak">Ôn 15 thẻ hay quên nhất</button><button class="btn block" id="rv-browse">Xem danh sách thẻ</button></div>' +
      '<details class="card"><summary>➕ Thẻ của tôi (từ sách giáo trình) · ' + (S.custom || []).length + ' thẻ</summary><p class="muted">Thêm từ mới của sách 當代中文課程 / HelloChinese vào đây để ôn cùng hệ thống thẻ của app. Pinyin tự điền, bạn sửa nếu sai (viết số thanh: ni3 hao3).</p>' +
      '<input type="text" id="c-h" placeholder="Chữ Hán, ví dụ: 水果" style="margin-bottom:6px"><input type="text" id="c-p" placeholder="Pinyin số thanh (tự điền)" style="margin-bottom:6px"><input type="text" id="c-vi" placeholder="Nghĩa tiếng Việt" style="margin-bottom:6px"><input type="text" id="c-hv" placeholder="Hán Việt (tuỳ chọn)" style="margin-bottom:6px">' +
      '<div class="row"><button class="btn primary" id="c-add">Thêm thẻ</button><button class="btn" id="c-list">Xem thẻ của tôi</button></div><div id="c-out"></div></details><div id="rv"></div>';
    VIEW.innerHTML = html;
    $('#c-h').addEventListener('input', function () { var chars = P.hanChars(this.value); $('#c-p').value = chars.map(function (c) { return CHARMAP[c] || ''; }).join(' ').trim(); });
    $('#c-add').addEventListener('click', function () {
      var h = $('#c-h').value.trim(), p = $('#c-p').value.trim(), vi = $('#c-vi').value.trim(), hv = $('#c-hv').value.trim();
      if (!P.hanChars(h).length || !vi) { toast('Cần chữ Hán và nghĩa.'); return; }
      if (P.split(p).length !== P.hanChars(h).length) { toast('Số âm tiết pinyin phải bằng số chữ Hán.'); return; }
      var id = 'c' + Date.now(); S.custom.push({ id: id, front: h, pinyin: p, back: vi, hv: hv }); registerCustom(); srsOf(id); save();
      $('#c-h').value = $('#c-p').value = $('#c-vi').value = $('#c-hv').value = ''; toast('Đã thêm thẻ: ' + h + '. Thẻ sẽ xuất hiện trong lượt ôn.'); logActivity();
    });
    $('#c-list').addEventListener('click', function () {
      var out = $('#c-out'); out.innerHTML = S.custom.length ? S.custom.map(function (c) { return '<div class="item row"><div class="grow"><span class="hanzi" style="font-size:22px">' + esc(c.front) + '</span> <span class="pinyin">' + esc(P.marks(c.pinyin)) + '</span> ' + esc(c.back) + '</div><button class="btn sm" data-cdel="' + c.id + '">Xoá</button></div>'; }).join('') : '<p class="muted">Chưa có thẻ nào.</p>';
      $$('[data-cdel]', out).forEach(function (b) { b.addEventListener('click', function () { S.custom = S.custom.filter(function (c) { return c.id !== b.dataset.cdel; }); delete ALL_CARDS[b.dataset.cdel]; delete S.srs[b.dataset.cdel]; save(); go('review'); }); });
    });
    var b = $('#rv-start'); if (b) b.addEventListener('click', function () { runFlashcards(shuffle(due), $('#rv'), function () { logActivity(); go('review'); }); });
    $('#rv-weak').addEventListener('click', function () {
      var ids = Object.keys(S.srs).filter(function (id) { return ALL_CARDS[id]; }).sort(function (a, b) { return (S.srs[b].lapses - S.srs[a].lapses) || (S.srs[a].ease - S.srs[b].ease); }).slice(0, 15);
      if (!ids.length) { toast('Chưa có thẻ nào.'); return; }
      runFlashcards(ids.map(function (id) { return ALL_CARDS[id]; }), $('#rv'), function () { logActivity(); go('review'); });
    });
    $('#rv-browse').addEventListener('click', function () {
      var ids = Object.keys(S.srs).filter(function (id) { return ALL_CARDS[id]; }).sort(function (a, b) { return S.srs[a].due - S.srs[b].due; });
      $('#rv').innerHTML = '<div class="card">' + (ids.length ? ids.map(function (id) { var c = ALL_CARDS[id], r = S.srs[id]; var d = Math.ceil((r.due - Date.now()) / DAY); return '<div class="item row"><div class="grow"><span class="hanzi" style="font-size:22px">' + esc(c.front) + '</span> <span class="pinyin">' + esc(P.marks(c.pinyin)) + '</span> ' + esc(c.back) + '<div class="note">' + (d <= 0 ? 'đến hạn' : 'còn ' + d + ' ngày') + ' · quên ' + r.lapses + ' lần</div></div>' + speakerBtns(c.front.split(/[\s\/(]/)[0]) + '</div>'; }).join('') : 'Chưa có thẻ.') + '</div>';
    });
  }

  /* ================= LUYỆN ÂM ================= */
  var INITIALS = [['b', '八', 'bā', '≈ p tiếng Việt'], ['p', '怕', 'pà', 'p + bật hơi'], ['m', '媽', 'mā', 'm'], ['f', '飯', 'fàn', 'ph'], ['d', '大', 'dà', '≈ t tiếng Việt'], ['t', '他', 'tā', '≈ th'], ['n', '你', 'nǐ', 'n'], ['l', '來', 'lái', 'l'], ['g', '哥', 'gē', '≈ c/k'], ['k', '可', 'kě', 'c + bật hơi'], ['h', '好', 'hǎo', 'kh nhẹ'], ['j', '雞', 'jī', 'ch mềm'], ['q', '七', 'qī', 'ch + bật hơi'], ['x', '西', 'xī', 'x'], ['zh', '知', 'zhī', 'tr cong lưỡi'], ['ch', '吃', 'chī', 'tr + bật hơi'], ['sh', '是', 'shì', 's cong lưỡi'], ['r', '日', 'rì', 'r cong lưỡi'], ['z', '字', 'zì', 'ch lưỡi phẳng (tz)'], ['c', '次', 'cì', 'ts bật hơi'], ['s', '四', 'sì', 'x']];
  var FINALS = [['a', '八', 'bā'], ['o', '我', 'wǒ'], ['e', '餓', 'è'], ['i', '一', 'yī'], ['u', '五', 'wǔ'], ['ü', '魚', 'yú'], ['ai', '愛', 'ài'], ['ei', '黑', 'hēi'], ['ao', '好', 'hǎo'], ['ou', '口', 'kǒu'], ['an', '安', 'ān'], ['en', '很', 'hěn'], ['ang', '忙', 'máng'], ['eng', '冷', 'lěng'], ['er', '二', 'èr'], ['ia', '家', 'jiā'], ['ie', '謝', 'xiè'], ['iao', '小', 'xiǎo'], ['iu', '六', 'liù'], ['ian', '天', 'tiān'], ['in', '新', 'xīn'], ['iang', '想', 'xiǎng'], ['ing', '英', 'yīng'], ['iong', '用', 'yòng'], ['ua', '花', 'huā'], ['uo', '說', 'shuō'], ['uai', '快', 'kuài'], ['ui', '對', 'duì'], ['uan', '關', 'guān'], ['un', '春', 'chūn'], ['uang', '黃', 'huáng'], ['ong', '中', 'zhōng'], ['üe', '月', 'yuè'], ['üan', '遠', 'yuǎn'], ['ün', '雲', 'yún']];
  function renderPinyin() {
    setTitle('Luyện âm');
    var html = '<div class="card"><b>Luyện tự do</b><p class="muted">Dán bất kỳ câu tiếng Hoa nào (tin nhắn của sếp, biển hiệu, lời bài hát). Máy đọc mẫu, bạn đọc theo và chấm điểm.</p><textarea id="free" rows="3" placeholder="Ví dụ: 我今天很忙，但是很開心。"></textarea>' +
      '<div class="row" style="margin-top:8px"><button class="btn" id="free-say">🔊 Nghe</button><button class="btn" id="free-slow">🐢 Chậm</button><button class="btn primary" id="free-mic" ' + (srOk() ? '' : 'disabled') + '>🎤 Chấm điểm</button></div><div id="free-pin" class="pinyin show" style="margin-top:6px"></div><div id="free-res"></div></div>';
    html += '<div class="card"><b>Thanh điệu</b><div class="grid">' + ['媽 mā', '麻 má', '馬 mǎ', '罵 mà', '媽 ma'].map(function (x, i) { var h = x.split(' ')[0]; return '<button data-say="' + h + '"><b>' + x.split(' ')[1] + '</b><small>' + (i < 4 ? 'thanh ' + (i + 1) : 'nhẹ') + '</small></button>'; }).join('') + '</div></div>';
    html += '<div class="card"><b>Thanh mẫu (phụ âm đầu)</b><p class="muted">Bấm để nghe. Ghi chú so với tiếng Việt.</p><div class="grid">' + INITIALS.map(function (x) { return '<button data-say="' + x[1] + '" title="' + esc(x[3]) + '"><b>' + x[0] + '</b><small>' + x[1] + ' ' + x[2] + '</small></button>'; }).join('') + '</div><p class="muted" style="margin-top:8px">' + INITIALS.map(function (x) { return '<b>' + x[0] + '</b> ' + x[3]; }).join(' · ') + '</p></div>';
    html += '<div class="card"><b>Vận mẫu (vần)</b><div class="grid">' + FINALS.map(function (x) { return '<button data-say="' + x[1] + '"><b>' + x[0] + '</b><small>' + x[1] + ' ' + x[2] + '</small></button>'; }).join('') + '</div></div>';
    html += '<div class="card"><b>Lỗi người Việt hay mắc</b><div class="theory">• b, d, g đọc thành b, đ rung của tiếng Việt → phải đọc như p, t, c không rung.\n• shi đọc thành si → cong lưỡi lên.\n• Thanh 1 không đủ cao; thanh 4 rơi chưa đủ mạnh.\n• e đọc thành "e" tiếng Việt → phải là "ơ".\n• ü không chu môi → thành u.\n• -n và -ng lẫn nhau (an/ang, en/eng, in/ing).</div></div>';
    VIEW.innerHTML = html;
    var ta = $('#free'); try { ta.value = localStorage.getItem('twlearn_free') || ''; } catch (e) { }
    function upd() { try { localStorage.setItem('twlearn_free', ta.value); } catch (e) { } $('#free-pin').textContent = P.hanChars(ta.value).map(function (c) { return CHARMAP[c] ? P.toMark(CHARMAP[c]) : c; }).join(' '); }
    ta.addEventListener('input', upd); upd();
    $('#free-say').addEventListener('click', function () { if (ta.value.trim()) speak(ta.value); });
    $('#free-slow').addEventListener('click', function () { if (ta.value.trim()) speak(ta.value, true); });
    $('#free-mic').addEventListener('click', function () {
      var text = ta.value.trim(); if (!P.hanChars(text).length) { toast('Hãy nhập câu tiếng Hoa trước.'); return; }
      var pin = P.hanChars(text).map(function (c) { return CHARMAP[c] || 'x5'; }).join(' ');
      var it = { key: 'free', hanzi: text, pinyin: pin }, res = $('#free-res'), b = this; b.disabled = true;
      listen({ onStart: function () { res.innerHTML = '<p class="listen-status">🎙️ Đang nghe… đọc đi!</p>'; },
        onResult: function (alts) { var best = null; alts.forEach(function (a) { var r = P.score({ hanzi: text, pinyin: pin }, a, CHARMAP); if (!best || r.score > best.score) best = r; }); showScore(res, it, best); logActivity(); b.disabled = false; },
        onError: function (m) { res.innerHTML = '<p class="listen-status">' + esc(m) + '</p>'; b.disabled = false; }, onEnd: function () { b.disabled = false; } });
    });
  }

  /* ================= MẸO CHO NGƯỜI VIỆT ================= */
  function renderTips() {
    setTitle('Mẹo cho người Việt');
    var T = window.TIPS; if (!T) { VIEW.innerHTML = '<div class="card">Chưa có dữ liệu mẹo.</div>'; return; }
    var html = '<div class="card"><b>Mẹo phát âm và học tập dành riêng cho người Việt</b><p class="muted">Đọc mỗi phần một lần, rồi quay lại khi gặp lỗi. Bấm vào chữ Hán có loa để nghe.</p>' +
      '<div class="row">' + ['pron:Phát âm', 'pairs:Nghe phân biệt', 'hv:Hán Việt', 'tw:Đài Loan', 'study:Cách học', 'week:Từng tuần'].map(function (x) { var p = x.split(':'); return '<button class="btn sm" data-jump="tp-' + p[0] + '">' + p[1] + '</button>'; }).join('') + '</div></div>';
    /* 0. Tra mặt chữ */
    html += '<div class="card"><b>🔍 Tra mặt chữ</b><p class="muted">Gõ hoặc dán chữ Hán bất kỳ (' + Object.keys(DECOMP).length + ' chữ trong giáo trình có phân tích đầy đủ): bộ thủ, cách ghép, gợi ý nhớ, thứ tự nét và tập viết.</p><div class="row"><input type="text" id="cp-in" placeholder="Ví dụ: 謝謝" style="flex:1" autocomplete="off"><button class="btn primary" id="cp-go">Tra</button></div><div id="cp-out"></div></div>';
    /* 1. Phát âm */
    html += '<h2 id="tp-pron">1 · Phát âm: đối chiếu với tiếng Việt</h2>';
    T.pron.forEach(function (sec) {
      html += '<details class="card" open><summary>' + esc(sec.t) + '</summary><table class="pt">';
      sec.rows.forEach(function (r) { html += '<tr><td style="white-space:nowrap"><b>' + esc(r[0]) + '</b></td><td>' + esc(r[1]) + '<div class="hanzi" style="font-size:18px;margin-top:4px">' + r[2].split(' · ').map(function (ex) { var h = (ex.match(/[㐀-鿿]+/) || [''])[0]; return h ? '<span data-say="' + esc(h) + '" style="cursor:pointer;border-bottom:1px dotted var(--primary)">' + esc(ex) + '</span>' : esc(ex); }).join(' · ') + '</div></td></tr>'; });
      html += '</table></details>';
    });
    /* 2. Nghe phân biệt */
    html += '<h2 id="tp-pairs">2 · Nghe phân biệt cặp âm dễ lẫn</h2><div class="card"><p class="muted">Máy đọc một trong hai chữ, bạn chọn chữ nghe được. Làm 10 lần, mục tiêu ≥ 8/10. Lặp lại hằng ngày trong tháng đầu.</p><button class="btn primary block" id="pair-start">▶ Bắt đầu 10 câu</button><div id="pair-area"></div>' +
      '<details style="margin-top:8px"><summary>Danh sách cặp (bấm để nghe)</summary>' + T.pairs.map(function (p) { return '<div class="item row"><span class="hanzi" style="font-size:22px" data-say="' + esc(p[0]) + '">' + esc(p[0]) + ' <span class="pinyin">' + esc(p[1]) + '</span></span><span class="muted">/</span><span class="hanzi" style="font-size:22px" data-say="' + esc(p[2]) + '">' + esc(p[2]) + ' <span class="pinyin">' + esc(p[3]) + '</span></span><span class="muted grow">' + esc(p[4]) + '</span></div>'; }).join('') + '</details></div>';
    /* 3. Hán Việt */
    html += '<h2 id="tp-hv">3 · Hán Việt → pinyin: quy luật gần đúng</h2><div class="card"><p>' + esc(T.hanviet.intro) + '</p>';
    html += '<h3>Phụ âm đầu</h3><table class="pt"><tr><th>Hán Việt</th><th>Pinyin</th><th>Ví dụ</th></tr>' + T.hanviet.initials.map(function (r) { return '<tr><td><b>' + esc(r[0]) + '</b></td><td>' + esc(r[1]) + '</td><td>' + esc(r[2]) + '</td></tr>'; }).join('') + '</table>';
    html += '<h3>Vần và âm cuối</h3><table class="pt"><tr><th>Hán Việt</th><th>Pinyin</th><th>Ví dụ</th></tr>' + T.hanviet.finals.map(function (r) { return '<tr><td><b>' + esc(r[0]) + '</b></td><td>' + esc(r[1]) + '</td><td>' + esc(r[2]) + '</td></tr>'; }).join('') + '</table>';
    html += '<h3>Dấu Hán Việt → thanh điệu</h3><table class="pt"><tr><th>Dấu HV</th><th>Thanh</th><th>Ví dụ</th></tr>' + T.hanviet.tones.map(function (r) { return '<tr><td><b>' + esc(r[0]) + '</b></td><td>' + esc(r[1]) + '</td><td>' + esc(r[2]) + '</td></tr>'; }).join('') + '</table>';
    html += '<h3>"Bạn giả" Hán Việt: nghĩa đã đổi</h3><table class="pt">' + T.hanviet.falseFriends.map(function (r) { return '<tr><td style="white-space:nowrap"><b>' + esc(r[0]) + '</b></td><td>' + esc(r[1]) + '</td></tr>'; }).join('') + '</table></div>';
    /* 4. Đài Loan */
    html += '<h2 id="tp-tw">4 · Tiếng Hoa Đài Loan khác đại lục</h2><div class="card"><p>' + esc(T.taiwan.intro) + '</p><table class="pt"><tr><th>Nghĩa</th><th>Đài Loan</th><th>Đại lục</th></tr>' + T.taiwan.words.map(function (r) { return '<tr><td>' + esc(r[0]) + '</td><td><b>' + esc(r[1]) + '</b></td><td class="muted">' + esc(r[2]) + '</td></tr>'; }).join('') + '</table><h3>Ứng xử</h3><ul>' + T.taiwan.manners.map(function (m) { return '<li>' + esc(m) + '</li>'; }).join('') + '</ul></div>';
    /* 5. Cách học */
    html += '<h2 id="tp-study">5 · Cách học hiệu quả</h2>';
    T.study.forEach(function (x) { html += '<div class="card"><h3 style="margin-top:0">' + esc(x.t) + '</h3><div class="theory">' + esc(x.b) + '</div></div>'; });
    /* 6. Mẹo từng tuần */
    if (T.week) { html += '<h2 id="tp-week">6 · Mẹo từng tuần</h2><div class="card"><p class="muted">Mẹo này hiện ở đầu Ngày 1 của mỗi tuần. Xem lại ở đây khi cần.</p>';
      SESSIONS.forEach(function (s) { if (T.week[s.id]) html += '<details><summary>' + esc(s.phase.short + ' · Tuần ' + s.no + ': ' + s.title) + '</summary><p>' + esc(T.week[s.id]) + '</p></details>'; });
      html += '</div>'; }
    VIEW.innerHTML = html;
    $$('[data-jump]', VIEW).forEach(function (b) { b.addEventListener('click', function () { var el = $('#' + b.dataset.jump); if (el) window.scrollTo(0, el.offsetTop - 60); }); });
    $('#pair-start').addEventListener('click', function () { runPairDrill($('#pair-area')); });
    var cpGo = function () { var w = $('#cp-in').value.trim(); if (!P.hanChars(w).length) { toast('Hãy gõ chữ Hán.'); return; } $('#cp-out').innerHTML = '<div class="cp" style="border-top:0">' + charPanelHtml(w, '', null) + '</div>'; };
    $('#cp-go').addEventListener('click', cpGo); $('#cp-in').addEventListener('keydown', function (e) { if (e.key === 'Enter') cpGo(); });
  }
  function runPairDrill(root, pref, onDone) {
    var T = window.TIPS, first = shuffle(pref || []).slice(0, 10), qs = first.concat(pick(T.pairs.filter(function (p) { return first.indexOf(p) < 0; }), 10 - first.length)), i = 0, correct = 0;
    function show() {
      if (i >= qs.length) { root.innerHTML = '<div class="card ' + (correct >= 8 ? 'ok' : '') + '"><div class="score ' + (correct >= 8 ? 'good' : 'low') + '">' + correct + '/10</div><p>' + (correct >= 8 ? '✅ Tai bạn phân biệt tốt.' : 'Chưa đạt 8/10. Nghe lại các cặp sai bằng nút loa rồi thử lại.') + '</p><button class="btn block" id="pair-again">Làm lại</button></div>'; $('#pair-again').addEventListener('click', function () { runPairDrill(root, pref, onDone); }); logActivity(); if (onDone) onDone(correct); return; }
      var p = qs[i], side = Math.random() < 0.5 ? 0 : 2, target = p[side];
      root.innerHTML = '<div class="card"><div class="muted">Câu ' + (i + 1) + '/10 · ' + esc(p[4]) + '</div><button class="btn primary" data-say="' + esc(target) + '">🔊 Nghe lại</button><p class="muted">Bạn nghe thấy chữ nào?</p><div class="options" style="grid-template-columns:1fr 1fr"><button data-side="0" style="text-align:center"><span class="hanzi">' + esc(p[0]) + '</span><br><span class="pinyin show">' + esc(p[1]) + '</span></button><button data-side="2" style="text-align:center"><span class="hanzi">' + esc(p[2]) + '</span><br><span class="pinyin show">' + esc(p[3]) + '</span></button></div></div>';
      speak(target);
      var answered = false;
      $$('[data-side]', root).forEach(function (b) { b.addEventListener('click', function () {
        if (answered) return; answered = true; var ok = +b.dataset.side === side; if (ok) correct++;
        b.classList.add(ok ? 'correct' : 'wrong'); $('[data-side="' + side + '"]', root).classList.add('correct');
        var fb = document.createElement('div'); fb.className = 'card'; fb.innerHTML = '<p>' + (ok ? '✅ Đúng.' : '❌ Máy đọc: ' + esc(target)) + ' Nghe lại cả hai: <button class="btn sm" data-say="' + esc(p[0]) + '">' + esc(p[0]) + '</button> <button class="btn sm" data-say="' + esc(p[2]) + '">' + esc(p[2]) + '</button></p><button class="btn primary block" id="pair-next">Tiếp</button>';
        root.appendChild(fb); $('#pair-next').addEventListener('click', function () { i++; show(); });
      }); });
    }
    show();
  }

  /* ================= THÊM: cài đặt, hồ sơ, hướng dẫn ================= */
  function renderMore() {
    setTitle('Cài đặt & hồ sơ');
    loadVoices();
    var st = S.settings;
    var html = '<div class="card"><h3 style="margin-top:0">Giọng đọc</h3><label>Giọng (nên chọn giọng zh-TW / 國語 Đài Loan)</label><select id="voice"><option value="">Tự động (ưu tiên zh-TW)</option>' + voices.map(function (v) { return '<option value="' + esc(v.name) + '" ' + (v.name === st.voice ? 'selected' : '') + '>' + esc(v.name + ' (' + v.lang + ')') + '</option>'; }).join('') + '</select>' +
      (voices.length ? '' : '<p class="listen-status">Máy chưa có giọng tiếng Hoa. Android: Cài đặt → Hệ thống → Ngôn ngữ → Chuyển văn bản sang giọng nói → Google → tải giọng "中文 (台灣)". Sau đó mở lại app.</p>') +
      '<label>Tốc độ thường: <span id="rate-v">' + st.rate + '</span></label><input type="range" id="rate" min="0.5" max="1.2" step="0.05" value="' + st.rate + '" style="width:100%">' +
      '<label>Tốc độ chậm: <span id="slow-v">' + st.slowRate + '</span></label><input type="range" id="slow" min="0.3" max="0.9" step="0.05" value="' + st.slowRate + '" style="width:100%">' +
      '<button class="btn sm" data-say="你好，我是你的中文老師。">🔊 Thử giọng</button></div>';
    html += '<div class="card"><h3 style="margin-top:0">Hiển thị & độ khó</h3>' +
      '<label class="row"><input type="checkbox" id="hidepy" ' + (st.hidePinyin ? 'checked' : '') + '> Ẩn pinyin (chạm vào để xem) — nên bật từ buổi 6 giai đoạn 1</label>' +
      '<label class="row"><input type="checkbox" id="zhuyin" ' + (st.showZhuyin ? 'checked' : '') + '> Hiện chú âm ㄅㄆㄇㄈ (Đài Loan dùng)</label>' +
      '<label class="row"><input type="checkbox" id="strict" ' + (st.strict ? 'checked' : '') + '> Chế độ nghiêm ngặt: phải xong ngày/tuần trước mới mở ngày/tuần sau</label>' +
      '<label>Điểm nói tối thiểu để tính đạt: <span id="sp-v">' + st.speakPass + '</span></label><input type="range" id="sp" min="50" max="90" step="5" value="' + st.speakPass + '" style="width:100%">' +
      '<label>Điểm kiểm tra tối thiểu (%): <span id="qp-v">' + st.quizPass + '</span></label><input type="range" id="qp" min="60" max="100" step="10" value="' + st.quizPass + '" style="width:100%"></div>';
    html += '<div class="card"><h3 style="margin-top:0">Hồ sơ ghi âm</h3><p class="muted">Các bản ghi "Tự dùng" bạn đã lưu. Cuối mỗi tháng, nghe lại bản cũ để thấy tiến bộ.</p><div id="recs">Đang tải…</div></div>';
    html += '<div class="card"><h3 style="margin-top:0">Sao lưu tiến độ</h3><p class="muted">Tiến độ lưu trên trình duyệt này. Xuất file để chuyển sang máy khác hoặc phòng mất dữ liệu.</p><div class="row"><button class="btn" id="exp">⬇ Xuất file</button><label class="btn">⬆ Nhập file<input type="file" id="imp" accept="application/json" hidden></label><button class="btn" id="reset" style="color:var(--bad)">Xoá toàn bộ tiến độ</button></div></div>';
    html += '<div class="card"><h3 style="margin-top:0">Cài lên điện thoại & lưu ý kỹ thuật</h3><div class="theory">' +
      '• <b>Android (Chrome):</b> menu ⋮ → "Thêm vào màn hình chính" / "Cài đặt ứng dụng". App chạy toàn màn hình như ứng dụng thật và dùng được offline (trừ chấm điểm nói).\n' +
      '• <b>Chấm điểm nói</b> dùng nhận dạng giọng nói của Chrome: cần internet và cho phép micro. Firefox/Safari cũ không hỗ trợ.\n' +
      '• <b>Giọng đọc</b> dùng bộ đọc của hệ thống. Nếu nghe giọng đại lục hoặc không có tiếng Hoa, cài giọng "中文 (台灣)" trong cài đặt chuyển văn bản sang giọng nói của Android.\n' +
      '• Web phải mở bằng https (hoặc localhost) thì micro mới hoạt động.</div></div>';
    html += '<p class="muted" style="text-align:center">Nội dung: ' + SESSIONS.length + ' tuần · ' + ALL_VOCAB.length + ' từ vựng · phồn thể, chuẩn Đài Loan, theo TOCFL.</p>';
    VIEW.innerHTML = html;
    $('#voice').addEventListener('change', function () { st.voice = this.value; save(); });
    $('#rate').addEventListener('input', function () { st.rate = +this.value; $('#rate-v').textContent = st.rate; save(); });
    $('#slow').addEventListener('input', function () { st.slowRate = +this.value; $('#slow-v').textContent = st.slowRate; save(); });
    $('#sp').addEventListener('input', function () { st.speakPass = +this.value; $('#sp-v').textContent = st.speakPass; save(); });
    $('#qp').addEventListener('input', function () { st.quizPass = +this.value; $('#qp-v').textContent = st.quizPass; save(); });
    $('#hidepy').addEventListener('change', function () { st.hidePinyin = this.checked; save(); VIEW.className = st.hidePinyin ? 'hide-pinyin' : ''; });
    $('#zhuyin').addEventListener('change', function () { st.showZhuyin = this.checked; save(); });
    $('#strict').addEventListener('change', function () { st.strict = this.checked; save(); });
    $('#exp').addEventListener('click', function () {
      var blob = new Blob([JSON.stringify(S)], { type: 'application/json' }); var a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = 'tiendo-tienghoa-' + today() + '.json'; document.body.appendChild(a); a.click(); a.remove();
    });
    $('#imp').addEventListener('change', function () {
      var f = this.files[0]; if (!f) return; var rd = new FileReader();
      rd.onload = function () { try { var d = JSON.parse(rd.result); if (!d.sessions || !d.srs) throw new Error('sai định dạng'); S = d; S.settings = Object.assign({}, DEFAULT_STATE.settings, S.settings || {}); save(); toast('Đã nhập tiến độ.'); go('home'); } catch (e) { toast('File không hợp lệ: ' + e.message); } };
      rd.readAsText(f);
    });
    $('#reset').addEventListener('click', function () { if (confirm('Xoá toàn bộ tiến độ, thẻ nhớ và điểm? Không thể hoàn tác.')) { localStorage.removeItem(KEY); load(); toast('Đã xoá.'); go('home'); } });
    listRecordings().then(function (list) {
      var box = $('#recs'); if (!box) return;
      if (!list.length) { box.innerHTML = '<p class="muted">Chưa có bản ghi nào.</p>'; return; }
      box.innerHTML = list.map(function (r) { return '<div class="item"><div class="row"><div class="grow"><b>' + esc(r.label) + '</b><div class="note muted">' + new Date(r.at).toLocaleString('vi-VN') + '</div></div><button class="btn sm" data-del="' + r.id + '">Xoá</button></div><audio controls src="' + URL.createObjectURL(r.blob) + '" style="width:100%;margin-top:6px"></audio></div>'; }).join('');
      $$('[data-del]', box).forEach(function (b) { b.addEventListener('click', function () { deleteRecording(+b.dataset.del).then(function () { renderMore(); }); }); });
    });
  }

  /* ================= Khởi động ================= */
  load(); registerCustom(); updateStreak();
  if ('serviceWorker' in navigator && location.protocol !== 'file:') { navigator.serviceWorker.register('sw.js').catch(function () { }); }
  go(S.current && !isPassed(SESSION_BY_ID[S.current] || {}) && SESSION_BY_ID[S.current] ? 'session' : 'home');
})();
