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
  function sess(id) { if (!S.sessions[id]) S.sessions[id] = { speak: {}, manual: {}, quiz: 0, tone: 0, seen: false, selfUse: false, passed: false }; return S.sessions[id]; }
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

  /* ---------- Điều kiện pass buổi ---------- */
  function speakItems(s) {
    var items = [];
    (s.dialog || []).forEach(function (d, i) { items.push({ key: 'd' + i, hanzi: d[1], pinyin: d[2], vi: d[3], who: d[0] }); });
    (s.sentences || []).forEach(function (x, i) { items.push({ key: 's' + i, hanzi: x[0], pinyin: x[1], vi: x[2], note: x[3] }); });
    (s.vocab || []).forEach(function (x, i) { items.push({ key: 'v' + i, hanzi: x[0], pinyin: x[1], vi: x[2], hv: x[3], note: x[4] }); });
    (s.reading ? s.reading.text : []).forEach(function (x, i) { items.push({ key: 'r' + i, hanzi: x[0], pinyin: x[1], vi: x[2] }); });
    return items;
  }
  function speakProgress(s) {
    var st = sess(s.id), items = speakItems(s), need = Math.ceil(items.length * 0.7), ok = 0;
    items.forEach(function (it) { if ((st.speak[it.key] || 0) >= S.settings.speakPass || st.manual[it.key]) ok++; });
    return { ok: ok, need: need, total: items.length, done: ok >= need };
  }
  function cardsProgress(s) { var cards = cardsOf(s), done = cards.filter(function (c) { return S.srs[c.id] && S.srs[c.id].reps > 0; }).length; return { done: done, total: cards.length, ok: cards.length === 0 || done >= cards.length }; }
  function criteria(s) {
    var st = sess(s.id), sp = speakProgress(s), cp = cardsProgress(s);
    var list = [
      { k: 'seen', label: 'Học mới: đã đọc lý thuyết, nghe hết từ vựng và mẫu câu', ok: !!st.seen, hint: 'Bấm "Tôi đã học xong phần này" ở bước Học mới.' },
      { k: 'cards', label: 'Thẻ nhớ: đã ôn hết thẻ mới của buổi (' + cp.done + '/' + cp.total + ')', ok: cp.ok, hint: 'Vào bước Thẻ nhớ, chấm từng thẻ ít nhất một lần.' },
      { k: 'speak', label: 'Nghe & nhại: ≥ 70% câu/từ đạt từ ' + S.settings.speakPass + ' điểm (' + sp.ok + '/' + sp.need + ')', ok: sp.done, hint: 'Bước Nghe & nhại: nghe mẫu, bấm mic, đọc theo. Mỗi câu lấy điểm cao nhất.' },
      { k: 'quiz', label: 'Kiểm tra: đạt ≥ ' + S.settings.quizPass + '% (cao nhất: ' + (st.quiz || 0) + '%)', ok: (st.quiz || 0) >= S.settings.quizPass, hint: 'Làm bài kiểm tra 10 câu ở bước Kiểm tra. Làm lại bao nhiêu lần cũng được.' },
      { k: 'self', label: 'Tự dùng: đã ghi âm hoặc nói 1–3 câu của riêng bạn', ok: !!st.selfUse, hint: 'Bước Tự dùng: bấm ghi âm, nói, rồi đánh dấu đã làm.' }
    ];
    if (s.toneDrill) list.splice(3, 0, { k: 'tone', label: 'Nghe thanh điệu: đoán đúng ≥ 70% (cao nhất: ' + (st.tone || 0) + '%)', ok: (st.tone || 0) >= 70, hint: 'Bước Kiểm tra có bài nghe đoán thanh điệu.' });
    return list;
  }
  function isPassed(s) { return !!sess(s.id).passed; }
  function recheckPass(s) {
    var st = sess(s.id);
    if (!st.passed && criteria(s).every(function (c) { return c.ok; })) { st.passed = true; st.passedAt = Date.now(); save(); toast('🎉 Bạn đã hoàn thành buổi "' + s.title + '"! Buổi tiếp theo đã mở.', 4000); }
  }
  function isUnlocked(s) { if (!S.settings.strict) return true; if (s.index === 0) return true; return isPassed(SESSIONS[s.index - 1]); }
  function nextSession() { for (var i = 0; i < SESSIONS.length; i++) if (!isPassed(SESSIONS[i])) return SESSIONS[i]; return SESSIONS[SESSIONS.length - 1]; }

  /* ---------- Điều hướng ---------- */
  var VIEW = $('#view'); var currentTab = 'home'; var stopShadow = null;
  function setTitle(t) { $('#title').textContent = t; }
  function go(tab, arg) {
    if (stopShadow) { stopShadow(); stopShadow = null; }
    stopListen(); if (window.speechSynthesis) speechSynthesis.cancel();
    currentTab = tab;
    $$('#nav button').forEach(function (b) { b.classList.toggle('active', b.dataset.tab === tab); });
    $('#btn-back').hidden = true;
    window.scrollTo(0, 0);
    VIEW.className = S.settings.hidePinyin ? 'hide-pinyin' : '';
    ({ home: renderHome, session: renderSession, review: renderReview, pinyin: renderPinyin, more: renderMore })[tab](arg);
  }
  $$('#nav button').forEach(function (b) { b.addEventListener('click', function () { go(b.dataset.tab); }); });
  $('#btn-back').addEventListener('click', function () { go('home'); });

  /* Sự kiện chung: loa, ẩn/hiện pinyin */
  VIEW.addEventListener('click', function (e) {
    var t = e.target.closest('[data-say],[data-say-slow]');
    if (t) { speak(t.dataset.say || t.dataset.saySlow, !!t.dataset.saySlow); return; }
    var p = e.target.closest('.pinyin,.zhuyin');
    if (p && S.settings.hidePinyin) { p.classList.toggle('show'); }
  });

  /* ================= LỘ TRÌNH ================= */
  function renderHome() {
    setTitle('Lộ trình học');
    var nxt = nextSession(), due = dueCards().length, passed = SESSIONS.filter(isPassed).length, ret = retention();
    var totalWeeks = PLAN.phases.reduce(function (a, p) { return a + p.weeks; }, 0), totalHours = PLAN.phases.reduce(function (a, p) { return a + p.hours; }, 0);
    var html = '';
    html += '<div class="card"><div class="row"><div class="grow"><b>Hôm nay</b><div class="muted">' + (due ? due + ' thẻ đến hạn ôn' : 'Không có thẻ đến hạn') + ' · Đã xong ' + passed + '/' + SESSIONS.length + ' buổi trong app' + (ret !== null ? ' · Nhớ ' + ret + '%' : '') + '</div></div></div>';
    html += '<div class="progress"><div style="width:' + Math.round(100 * passed / SESSIONS.length) + '%"></div></div>';
    if (due) html += '<button class="btn block" data-go="review">🃏 Ôn ' + due + ' thẻ đến hạn trước (5–7 phút)</button>';
    html += '<button class="btn primary block" data-open="' + nxt.id + '">▶ ' + (isPassed(nxt) ? 'Ôn lại' : 'Tiếp tục') + ': ' + esc(nxt.phase.short + ' · Buổi ' + nxt.no + ' · ' + nxt.title) + '</button></div>';
    /* Tổng quan lộ trình thật */
    html += '<details class="card" open><summary>Lộ trình đầy đủ: ' + totalWeeks + ' tuần · ~' + totalHours + ' giờ (30 phút/tối)</summary>' +
      '<p class="muted">Một bài của giáo trình học trong 2–3 tuần. Buổi trong app là <b>buổi mở đầu</b> của bài; các ngày còn lại học theo kế hoạch tuần bên dưới và sách 當代中文課程 (hoặc HelloChinese). Số giờ tính cho người đang sống ở Đài Loan; học ở Việt Nam cần gấp rưỡi đến gấp đôi.</p>' +
      '<table class="pt"><tr><th>Giai đoạn</th><th>Tuần · giờ</th><th>Mục tiêu</th><th>Trong app</th></tr>';
    PLAN.phases.forEach(function (p) { var ph = COURSE.filter(function (x) { return x.id === p.id; })[0]; var have = p.units.reduce(function (a, u) { return a + u.s.length; }, 0);
      html += '<tr><td><b>' + esc(ph ? ph.short : p.id) + '</b><br><small>' + esc(p.level) + '</small></td><td>' + p.weeks + ' tuần<br><small>' + p.hours + ' giờ</small></td><td><small>' + esc(p.words) + '</small></td><td><small>' + have + ' buổi mở đầu / ' + p.units.length + ' bài</small></td></tr>'; });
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
          html += '<div class="session-row" data-open="' + s.id + '"><div class="st">' + st + '</div><div class="t">Buổi ' + s.no + ': ' + esc(s.title) + '<small>' + s.mins + ' phút · ' + esc(s.goal) + '</small></div></div>'; });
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
    if (!isUnlocked(s)) { toast('🔒 Buổi này chưa mở. Hãy hoàn thành buổi trước (hoặc tắt "chế độ nghiêm ngặt" trong Thêm).', 3500); return; }
    S.current = id; save(); go('session');
  }

  /* ================= BUỔI HỌC ================= */
  var STEPS = [['cards', '1 · Ôn thẻ'], ['learn', '2 · Học mới'], ['speak', '3 · Nghe & nhại'], ['self', '4 · Tự dùng'], ['quiz', '5 · Kiểm tra'], ['result', '✓ Kết quả']];
  var stepNow = 'cards';
  function renderSession(step) {
    var s = S.current ? SESSION_BY_ID[S.current] : null;
    if (!s) { s = nextSession(); S.current = s.id; save(); }
    if (step) stepNow = step;
    setTitle(s.phase.short + ' · Buổi ' + s.no + ': ' + s.title);
    $('#btn-back').hidden = false;
    var st = sess(s.id);
    var html = '<div class="steps">' + STEPS.map(function (x) {
      var done = { cards: cardsProgress(s).ok, learn: st.seen, speak: speakProgress(s).done, self: st.selfUse, quiz: (st.quiz || 0) >= S.settings.quizPass && (!s.toneDrill || (st.tone || 0) >= 70), result: st.passed }[x[0]];
      return '<button data-step="' + x[0] + '" class="' + (x[0] === stepNow ? 'active' : '') + (done ? ' done' : '') + '">' + (done ? '✓ ' : '') + x[1] + '</button>';
    }).join('') + '</div>';
    var u = UNIT_OF[s.id];
    if (u) html += '<details class="card"><summary>' + esc(u.t) + ' · ' + u.weeks + ' tuần' + (u.book ? ' · ' + esc(u.book) : '') + '</summary><p class="muted">Buổi này là buổi mở đầu (Ngày 1). Kế hoạch các ngày còn lại trong tuần:</p><table class="pt">' + PLAN.week.map(function (w) { return '<tr><td style="white-space:nowrap"><b>' + esc(w[0]) + '</b></td><td>' + esc(w[1]) + '</td></tr>'; }).join('') + '</table>' + (u.extra ? '<p class="muted">' + esc(u.extra) + '</p>' : '') + '</details>';
    html += '<div id="step"></div>';
    VIEW.innerHTML = html;
    $$('[data-step]', VIEW).forEach(function (b) { b.addEventListener('click', function () { renderSession(b.dataset.step); }); });
    ({ cards: stepCards, learn: stepLearn, speak: stepSpeak, self: stepSelf, quiz: stepQuiz, result: stepResult })[stepNow](s, $('#step'));
  }
  function nextStepBtn(step, label) { return '<button class="btn primary block" data-next="' + step + '">' + (label || 'Bước tiếp theo') + ' →</button>'; }
  function bindNext(root) { $$('[data-next]', root).forEach(function (b) { b.addEventListener('click', function () { renderSession(b.dataset.next); }); }); }

  /* ---- Bước 1: Ôn thẻ (thẻ đến hạn + thẻ mới của buổi) ---- */
  function stepCards(s, root) {
    var cards = cardsOf(s), newCards = cards.filter(function (c) { return !S.srs[c.id] || S.srs[c.id].reps === 0; });
    var due = dueCards();
    var queue = due.concat(newCards.filter(function (c) { return due.indexOf(c) < 0; }));
    var intro = '<div class="card"><b>Khối 1 · Ôn thẻ (5–7 phút)</b><p class="muted">Ôn thẻ đến hạn trước (' + due.length + '), rồi học thẻ mới của buổi này (' + newCards.length + '). Nhìn mặt trước, tự đọc to pinyin và nghĩa, rồi bấm lật và tự chấm thật lòng.</p>' +
      '<p class="muted">Thang chấm: <b>Quên</b> = không nhớ gì · <b>Khó</b> = nhớ sau khi nghĩ lâu · <b>Tốt</b> = nhớ trong 3 giây · <b>Dễ</b> = nhớ ngay.</p></div>';
    if (!queue.length) { root.innerHTML = intro + '<div class="card ok">✅ Không còn thẻ cần ôn. ' + nextStepBtn('learn', 'Sang Học mới') + '</div>'; bindNext(root); return; }
    root.innerHTML = intro + '<div id="flash"></div>';
    runFlashcards(queue, $('#flash'), function () { renderSession('learn'); logActivity(); });
  }
  function runFlashcards(queue, root, onDone) {
    var i = 0, flipped = false, again = [];
    function show() {
      if (i >= queue.length) {
        if (again.length) { queue = again; again = []; i = 0; toast('Ôn lại ' + queue.length + ' thẻ bạn chưa nhớ'); }
        else { root.innerHTML = '<div class="card ok">🎉 Xong! ' + '<button class="btn primary block" id="fl-done">Tiếp tục →</button></div>'; $('#fl-done').addEventListener('click', onDone); return; }
      }
      var c = queue[i]; flipped = false;
      var reverse = c.type === 'v' && (S.srs[c.id] && S.srs[c.id].reps > 2) && Math.random() < 0.4; /* thỉnh thoảng hỏi ngược: nghĩa -> chữ */
      root.innerHTML = '<div class="card"><div class="muted">Thẻ ' + (i + 1) + '/' + queue.length + (reverse ? ' · Nghĩa → chữ' : '') + '</div>' +
        '<div class="flash" id="fl-face">' + (reverse ? '<div class="meaning" style="font-size:22px">' + esc(c.back) + '</div>' + (c.hv ? '<div class="hv">Hán Việt: ' + esc(c.hv) + '</div>' : '') : '<div class="hanzi big">' + esc(c.front) + '</div>') + '<div class="muted">(chạm để lật)</div></div>' +
        '<div id="fl-back" hidden></div></div>';
      $('#fl-face').addEventListener('click', flip);
      function flip() {
        if (flipped) return; flipped = true;
        $('#fl-face').innerHTML = '<div class="hanzi big">' + esc(c.front) + '</div>' + pinyinHtml(c.pinyin) + (c.hv ? '<div class="hv">Hán Việt: ' + esc(c.hv) + '</div>' : '') + '<div class="meaning" style="font-size:20px;margin-top:6px">' + esc(c.back) + '</div>' + (c.note ? '<div class="note muted">' + esc(c.note) + '</div>' : '') +
          '<div class="row" style="justify-content:center;margin-top:8px">' + speakerBtns(c.front.split(/[\s\/(]/)[0]) + '</div>';
        var b = $('#fl-back'); b.hidden = false;
        b.innerHTML = '<div class="grades"><button data-g="0">Quên<small>10 phút</small></button><button data-g="1">Khó<small>' + ivLabel(c.id, 1) + '</small></button><button data-g="2">Tốt<small>' + ivLabel(c.id, 2) + '</small></button><button data-g="3">Dễ<small>' + ivLabel(c.id, 3) + '</small></button></div>';
        speak(c.front.split(/[\s\/(]/)[0]);
        $$('[data-g]', b).forEach(function (g) { g.addEventListener('click', function () { var gg = +g.dataset.g; grade(c.id, gg); if (gg === 0) again.push(c); i++; show(); }); });
      }
    }
    show();
  }
  function ivLabel(id, g) { var c = S.srs[id] || { ease: 2.5, iv: 0 }; var iv = g === 1 ? Math.max(1, Math.round(c.iv * 1.2)) : g === 2 ? (c.iv === 0 ? 1 : Math.round(c.iv * c.ease)) : (c.iv === 0 ? 3 : Math.round(c.iv * c.ease * 1.3)); return iv + ' ngày'; }

  /* ---- Bước 2: Học mới ---- */
  function stepLearn(s, root) {
    var st = sess(s.id);
    var html = '<div class="card"><b>Khối 2 · Học mới (10–13 phút)</b><p><b>Mục tiêu:</b> ' + esc(s.goal) + '</p><p><b>Phát âm trọng tâm:</b> ' + esc(s.focus) + '</p></div>';
    (s.theory || []).forEach(function (t) { html += '<div class="card"><h3 style="margin-top:0">' + esc(t.t) + '</h3><div class="theory">' + esc(t.b) + '</div></div>'; });
    if (s.radicals) {
      html += '<div class="card"><h3 style="margin-top:0">Bộ thủ (' + s.radicals.length + ')</h3><table class="pt"><tr><th>Bộ</th><th>Âm · Hán Việt</th><th>Nghĩa</th><th>Chữ có bộ này</th></tr>';
      s.radicals.forEach(function (r) { html += '<tr><td class="hanzi" style="font-size:26px">' + esc(r[0]) + '</td><td>' + esc(P.marks(r[1])) + '<br><span class="hv">' + esc(r[2]) + '</span></td><td>' + esc(r[3]) + '</td><td class="hanzi" style="font-size:20px">' + esc(r[4]) + '</td></tr>'; });
      html += '</table></div>';
    }
    html += '<div class="card"><h3 style="margin-top:0">Từ vựng (' + s.vocab.length + ')</h3><p class="muted">Đọc Hán Việt trước, nghe mẫu, đọc to theo 2 lần.</p>';
    s.vocab.forEach(function (v) {
      html += '<div class="item row"><div class="grow"><div class="hanzi">' + esc(v[0]) + '</div>' + pinyinHtml(v[1]) + '<div class="meaning">' + esc(v[2]) + (v[3] ? ' <span class="hv">· HV: ' + esc(v[3]) + '</span>' : '') + '</div>' + (v[4] ? '<div class="note">' + esc(v[4]) + '</div>' : '') + '</div><div>' + speakerBtns(v[0]) + '</div></div>';
    });
    html += '</div>';
    if (s.sentences && s.sentences.length) {
      html += '<div class="card"><h3 style="margin-top:0">Mẫu câu (' + s.sentences.length + ')</h3>';
      s.sentences.forEach(function (x) {
        html += '<div class="item row"><div class="grow"><div class="hanzi" style="font-size:24px">' + esc(x[0]) + '</div>' + pinyinHtml(x[1]) + '<div class="meaning">' + esc(x[2]) + '</div>' + (x[3] ? '<div class="note">' + esc(x[3]) + '</div>' : '') + '</div><div>' + speakerBtns(x[0]) + '</div></div>';
      });
      html += '</div>';
    }
    if (s.dialog) {
      html += '<div class="card dialog"><h3 style="margin-top:0">Hội thoại</h3><div class="row"><button class="btn sm" data-say="' + esc(s.dialog.map(function (d) { return d[1]; }).join('。')) + '">🔊 Nghe cả đoạn</button></div>';
      s.dialog.forEach(function (d) { html += '<div class="item row"><div class="grow"><div class="who">' + esc(d[0]) + '</div><div class="hanzi" style="font-size:22px">' + esc(d[1]) + '</div>' + pinyinHtml(d[2]) + '<div class="meaning">' + esc(d[3]) + '</div></div><div>' + speakerBtns(d[1]) + '</div></div>'; });
      html += '</div>';
    }
    if (s.reading) {
      html += '<div class="card"><h3 style="margin-top:0">Bài đọc: ' + esc(s.reading.title) + '</h3><div class="row"><button class="btn sm" data-say="' + esc(s.reading.text.map(function (d) { return d[0]; }).join('')) + '">🔊 Nghe cả bài</button></div>';
      s.reading.text.forEach(function (d) { html += '<div class="item row"><div class="grow"><div class="hanzi" style="font-size:22px">' + esc(d[0]) + '</div>' + pinyinHtml(d[1]) + '<div class="meaning">' + esc(d[2]) + '</div></div><div>' + speakerBtns(d[0]) + '</div></div>'; });
      html += '</div>';
    }
    html += '<div class="card">' + (st.seen ? '<p>✅ Đã đánh dấu học xong phần này.</p>' : '<button class="btn ok block" id="seen">✓ Tôi đã đọc lý thuyết và nghe hết từ vựng, mẫu câu</button>') + nextStepBtn('speak', 'Sang Nghe & nhại') + '</div>';
    root.innerHTML = html; bindNext(root);
    var b = $('#seen'); if (b) b.addEventListener('click', function () { st.seen = true; save(); logActivity(); recheckPass(s); renderSession('learn'); });
  }

  /* ---- Bước 3: Nghe & nhại + chấm điểm ---- */
  function stepSpeak(s, root) {
    var st = sess(s.id), items = speakItems(s), sp = speakProgress(s);
    var html = '<div class="card"><b>Khối 3 · Nghe & nhại, chấm điểm (4–6 phút)</b><p class="muted">Với mỗi câu: 🔊 nghe → đọc nhại ngay, bắt chước cả ngữ điệu → 🎤 bấm chấm điểm và đọc to khi thấy "Đang nghe". Điều kiện pass: ' + sp.need + '/' + items.length + ' mục đạt ≥ ' + S.settings.speakPass + ' điểm. Hiện có: <b>' + sp.ok + '</b>.</p>' +
      (srOk() ? '' : '<p class="listen-status">Trình duyệt này không có nhận dạng giọng nói. Hãy dùng Chrome (Android/máy tính). Tạm thời bạn có thể tự đánh giá bằng nút "Tôi đã đọc theo được".</p>') +
      (s.dialog ? '<button class="btn sm" id="shadow">▶ Nhại cả hội thoại (máy đọc từng câu, bạn nhại theo trong chỗ nghỉ)</button>' : '') + '</div>';
    items.forEach(function (it) {
      var best = st.speak[it.key] || 0, cls = best >= S.settings.speakPass ? 'ok' : (best ? 'warn' : '');
      html += '<div class="card item" data-key="' + it.key + '"><div class="row"><div class="grow">' + (it.who ? '<div class="who" style="color:var(--primary);font-size:13px;font-weight:700">' + esc(it.who) + '</div>' : '') +
        '<div class="hanzi" style="font-size:' + (it.hanzi.length > 10 ? 22 : 28) + 'px">' + esc(it.hanzi) + '</div>' + pinyinHtml(it.pinyin) + '<div class="meaning">' + esc(it.vi) + '</div>' + (it.note ? '<div class="note">' + esc(it.note) + '</div>' : '') + '</div>' +
        '<div style="text-align:center"><span class="badge ' + cls + '">' + (best ? best + ' đ' : '–') + '</span></div></div>' +
        '<div class="row" style="margin-top:8px">' + speakerBtns(it.hanzi) + '<button class="btn primary sm" data-mic="' + it.key + '" ' + (srOk() ? '' : 'disabled') + '>🎤 Chấm điểm</button><button class="btn sm" data-rec="' + it.key + '">⏺ Ghi & nghe lại</button>' + (srOk() ? '' : '<button class="btn sm" data-manual="' + it.key + '">' + (st.manual[it.key] ? '✓ Đã đọc theo' : 'Tôi đã đọc theo được') + '</button>') + '</div>' +
        '<div class="result" id="res-' + it.key + '"></div></div>';
    });
    html += '<div class="card">' + nextStepBtn('self', 'Sang Tự dùng') + '</div>';
    root.innerHTML = html; bindNext(root);
    $$('[data-mic]', root).forEach(function (b) { b.addEventListener('click', function () { scoreItem(s, items.filter(function (x) { return x.key === b.dataset.mic; })[0], b); }); });
    $$('[data-rec]', root).forEach(function (b) { b.addEventListener('click', function () { quickRecord(b, $('#res-' + b.dataset.rec)); }); });
    $$('[data-manual]', root).forEach(function (b) { b.addEventListener('click', function () { st.manual[b.dataset.manual] = true; save(); logActivity(); recheckPass(s); renderSession('speak'); }); });
    var sh = $('#shadow'); if (sh) sh.addEventListener('click', function () { shadowDialog(s, sh); });
  }
  function scoreItem(s, it, btn) {
    var st = sess(s.id), res = $('#res-' + it.key);
    res.innerHTML = '<p class="muted">Đang chuẩn bị micro…</p>'; btn.disabled = true;
    listen({
      onStart: function () { res.innerHTML = '<p class="listen-status">🎙️ Đang nghe… hãy đọc to: ' + esc(it.hanzi) + '</p>'; },
      onResult: function (alts) {
        var best = null;
        alts.forEach(function (a) { var r = P.score({ hanzi: it.hanzi, pinyin: it.pinyin }, a, CHARMAP); if (!best || r.score > best.score) best = r; });
        showScore(res, it, best);
        if (best.score > (st.speak[it.key] || 0)) { st.speak[it.key] = best.score; save(); }
        logActivity(); recheckPass(s);
        var badge = $('[data-key="' + it.key + '"] .badge'); if (badge) { badge.textContent = (st.speak[it.key] || 0) + ' đ'; badge.className = 'badge ' + (st.speak[it.key] >= S.settings.speakPass ? 'ok' : 'warn'); }
        var sp = speakProgress(s); var p = $('#step .card p.muted b'); if (p) p.textContent = sp.ok;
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
      box.innerHTML = '<div class="row" style="margin-top:6px"><audio controls src="' + url + '" style="max-width:100%"></audio></div><div class="note muted">So sánh với mẫu: thanh 1 đủ cao chưa? thanh 4 rơi đủ mạnh chưa? b/d/g có bị rung như tiếng Việt không?</div>';
    });
  }
  function shadowDialog(s, btn) {
    if (stopShadow) { stopShadow(); stopShadow = null; btn.textContent = '▶ Nhại cả hội thoại'; return; }
    var lines = s.dialog.map(function (d) { return d[1]; }), i = 0, stopped = false;
    btn.textContent = '⏹ Dừng nhại';
    stopShadow = function () { stopped = true; speechSynthesis.cancel(); btn.textContent = '▶ Nhại cả hội thoại'; };
    function next() {
      if (stopped || i >= lines.length) { stopShadow = null; btn.textContent = '▶ Nhại cả hội thoại'; if (!stopped) toast('Xong một lượt. Bấm lại để nhại lần nữa.'); return; }
      var line = lines[i++]; toast('Nghe: ' + line, 2000);
      speak(line, false, function () { toast('Nhại theo: ' + line, 2500); setTimeout(next, 800 + line.length * 350); });
    }
    next();
  }

  /* ---- Bước 4: Tự dùng ---- */
  function stepSelf(s, root) {
    var st = sess(s.id);
    root.innerHTML = '<div class="card"><b>Khối 4 · Tự dùng (1–4 phút)</b><p>' + esc(s.selfUse) + '</p><p class="muted">Nói to về chính cuộc sống của bạn. Không cần đúng hết, cần dùng được từ vừa học. Ghi âm để sau 3 tháng nghe lại thấy tiến bộ.</p>' +
      '<div class="row"><button class="btn primary" id="self-rec">⏺ Ghi âm</button><button class="btn" id="self-sr" ' + (srOk() ? '' : 'disabled') + '>🎤 Nói và xem máy nghe ra gì</button></div><div id="self-out"></div>' +
      (st.selfUse ? '<p>✅ Đã làm.</p>' : '<button class="btn ok block" id="self-done" style="margin-top:10px">✓ Tôi đã nói / ghi âm xong</button>') + nextStepBtn('quiz', 'Sang Kiểm tra') + '</div>';
    bindNext(root);
    var out = $('#self-out');
    $('#self-rec').addEventListener('click', function () {
      var b = this;
      if (recorder) { stopRecord(); return; }
      b.textContent = '⏹ Dừng ghi'; b.classList.add('rec');
      startRecord(function (blob) {
        b.textContent = '⏺ Ghi âm'; b.classList.remove('rec');
        var url = URL.createObjectURL(blob);
        out.innerHTML = '<div class="row" style="margin-top:8px"><audio controls src="' + url + '"></audio><button class="btn sm" id="self-save">💾 Lưu vào hồ sơ</button></div>';
        $('#self-save').addEventListener('click', function () {
          saveRecording(blob, s.phase.short + ' Buổi ' + s.no + (s.milestone ? ' · MỐC' : '')).then(function () { toast('Đã lưu. Xem lại trong Thêm → Hồ sơ ghi âm.'); }).catch(function () { toast('Không lưu được.'); });
        });
        st.selfUse = true; save(); logActivity(); recheckPass(s);
      });
    });
    $('#self-sr').addEventListener('click', function () {
      var b = this; b.disabled = true;
      listen({ onStart: function () { out.innerHTML = '<p class="listen-status">🎙️ Đang nghe… nói đi!</p>'; },
        onResult: function (alts) { var t = alts[0]; var pin = P.hanChars(t).map(function (c) { return CHARMAP[c] ? P.toMark(CHARMAP[c]) : c; }).join(' '); out.innerHTML = '<div class="card"><div class="hanzi" style="font-size:22px">' + esc(t) + '</div><div class="pinyin">' + esc(pin) + '</div><div class="note muted">Nếu máy nghe ra đúng ý bạn, tức là người Đài cũng hiểu. Nếu sai, thử nói chậm và rõ thanh điệu hơn.</div></div>'; st.selfUse = true; save(); logActivity(); recheckPass(s); b.disabled = false; },
        onError: function (m) { out.innerHTML = '<p class="listen-status">' + esc(m) + '</p>'; b.disabled = false; }, onEnd: function () { b.disabled = false; } });
    });
    var d = $('#self-done'); if (d) d.addEventListener('click', function () { st.selfUse = true; save(); logActivity(); recheckPass(s); renderSession('self'); });
  }

  /* ---- Bước 5: Kiểm tra (trắc nghiệm + nghe thanh điệu) ---- */
  var ALL_VOCAB = []; SESSIONS.forEach(function (s) { (s.vocab || []).forEach(function (v) { ALL_VOCAB.push({ h: v[0], p: v[1], vi: v[2], sid: s.id }); }); });
  function makeQuiz(s) {
    var own = (s.vocab || []).map(function (v) { return { h: v[0], p: v[1], vi: v[2] }; });
    var rads = (s.radicals || []).map(function (r) { return { h: r[0].split(/[\s\/(]/)[0], p: r[1], vi: r[2] + ' · ' + r[3], rad: true }; });
    var pool = own.concat(rads);
    var others = ALL_VOCAB.filter(function (v) { return v.sid !== s.id; });
    var qs = pick(pool, Math.min(10, pool.length)).map(function (it) {
      var types = it.rad ? ['h2vi'] : ['h2vi', 'vi2h', 'listen', 'py2h'];
      if (!ttsOk()) types = types.filter(function (t) { return t !== 'listen'; });
      var type = types[Math.floor(Math.random() * types.length)];
      var distract = pick((it.rad ? rads : own).filter(function (x) { return x.h !== it.h && x.vi !== it.vi; }), 3);
      if (distract.length < 3) distract = distract.concat(pick(others.filter(function (x) { return x.h !== it.h; }), 3 - distract.length));
      var opts = shuffle([it].concat(distract));
      var q = { type: type, it: it, opts: opts };
      if (type === 'h2vi') { q.prompt = '<div class="hanzi big">' + esc(it.h) + '</div><p class="muted">Nghĩa là gì?</p>'; q.label = function (o) { return o.vi; }; }
      else if (type === 'vi2h') { q.prompt = '<div style="font-size:22px"><b>' + esc(it.vi) + '</b></div><p class="muted">Chữ nào?</p>'; q.label = function (o) { return o.h; }; }
      else if (type === 'py2h') { q.prompt = '<div class="pinyin show" style="font-size:26px">' + esc(P.marks(it.p)) + '</div><p class="muted">Pinyin này là chữ nào?</p>'; q.label = function (o) { return o.h + ' · ' + o.vi; }; }
      else { q.prompt = '<button class="btn primary" data-say="' + esc(it.h) + '">🔊 Nghe</button><p class="muted">Bạn nghe thấy từ nào?</p>'; q.label = function (o) { return o.h + ' · ' + o.vi; }; q.auto = it.h; }
      return q;
    });
    return qs;
  }
  function stepQuiz(s, root) {
    var st = sess(s.id);
    var html = '<div class="card"><b>Khối 5 · Kiểm tra</b><p class="muted">10 câu trắc nghiệm từ vựng' + (s.radicals ? ' và bộ thủ' : '') + '. Cần ≥ ' + S.settings.quizPass + '%. Cao nhất: <b>' + (st.quiz || 0) + '%</b>.</p><button class="btn primary block" id="q-start">Bắt đầu kiểm tra</button></div>';
    if (s.toneDrill) html += '<div class="card"><b>Nghe đoán thanh điệu</b><p class="muted">10 lần nghe một chữ, chọn thanh 1–4. Cần ≥ 70%. Cao nhất: <b>' + (st.tone || 0) + '%</b>.</p><button class="btn block" id="t-start">Bắt đầu nghe thanh điệu</button></div>';
    html += '<div id="q-area"></div><div class="card">' + nextStepBtn('result', 'Xem kết quả buổi') + '</div>';
    root.innerHTML = html; bindNext(root);
    $('#q-start').addEventListener('click', function () { runQuiz(s, $('#q-area')); });
    var t = $('#t-start'); if (t) t.addEventListener('click', function () { runToneDrill(s, $('#q-area')); });
  }
  function runQuiz(s, root) {
    var qs = makeQuiz(s), i = 0, correct = 0, st = sess(s.id);
    window.scrollTo(0, root.offsetTop - 60);
    function show() {
      if (i >= qs.length) {
        var pct = Math.round(100 * correct / qs.length); if (pct > (st.quiz || 0)) st.quiz = pct; save(); logActivity(); recheckPass(s);
        renderSession('quiz'); root = $('#q-area');
        root.innerHTML = '<div class="card ' + (pct >= S.settings.quizPass ? 'ok' : '') + '"><div class="score ' + (pct >= S.settings.quizPass ? 'good' : 'low') + '">' + pct + '% (' + correct + '/' + qs.length + ')</div><p>' + (pct >= S.settings.quizPass ? '✅ Đạt yêu cầu.' : '❌ Chưa đạt. Xem lại từ vựng rồi làm lại.') + '</p><button class="btn block" id="q-again">Làm lại</button></div>';
        $('#q-again').addEventListener('click', function () { runQuiz(s, root); }); return;
      }
      var q = qs[i];
      root.innerHTML = '<div class="card"><div class="muted">Câu ' + (i + 1) + '/' + qs.length + '</div>' + q.prompt + '<div class="options">' + q.opts.map(function (o, k) { return '<button data-k="' + k + '">' + esc(q.label(o)) + '</button>'; }).join('') + '</div></div>';
      if (q.auto) speak(q.auto);
      var answered = false;
      $$('[data-k]', root).forEach(function (b) { b.addEventListener('click', function () {
        if (answered) return; answered = true;
        var o = q.opts[+b.dataset.k], ok = o === q.it; if (ok) correct++;
        b.classList.add(ok ? 'correct' : 'wrong');
        $$('[data-k]', root).forEach(function (x) { if (q.opts[+x.dataset.k] === q.it) x.classList.add('correct'); });
        var fb = document.createElement('div'); fb.className = 'card'; fb.innerHTML = '<div class="hanzi">' + esc(q.it.h) + '</div>' + pinyinHtml(q.it.p) + '<div>' + esc(q.it.vi) + '</div>' + '<button class="btn primary block" id="q-next">' + (i + 1 < qs.length ? 'Câu tiếp' : 'Xem điểm') + '</button>';
        root.appendChild(fb); $('.pinyin', fb).classList.add('show'); if (!q.auto) speak(q.it.h);
        $('#q-next').addEventListener('click', function () { i++; show(); });
      }); });
    }
    show();
  }
  function runToneDrill(s, root) {
    var chars = [];
    speakItems(s).forEach(function (it) { var cs = P.hanChars(it.hanzi), sy = P.split(it.pinyin); cs.forEach(function (c, k) { var p = P.parse(sy[k] || ''); if (p && p.tone >= 1 && p.tone <= 4) chars.push({ c: c, p: sy[k], tone: p.tone }); }); });
    var seen = {}; chars = chars.filter(function (x) { if (seen[x.c]) return false; seen[x.c] = 1; return true; });
    var qs = pick(chars, 10), i = 0, correct = 0, st = sess(s.id);
    function show() {
      if (i >= qs.length) {
        var pct = Math.round(100 * correct / qs.length); if (pct > (st.tone || 0)) st.tone = pct; save(); logActivity(); recheckPass(s);
        renderSession('quiz'); root = $('#q-area');
        root.innerHTML = '<div class="card ' + (pct >= 70 ? 'ok' : '') + '"><div class="score ' + (pct >= 70 ? 'good' : 'low') + '">' + pct + '% (' + correct + '/' + qs.length + ')</div><p>' + (pct >= 70 ? '✅ Tai bạn đã nghe ra thanh điệu.' : '❌ Chưa đạt. Nghe lại bài thanh điệu rồi thử lại.') + '</p><button class="btn block" id="t-again">Làm lại</button></div>';
        $('#t-again').addEventListener('click', function () { runToneDrill(s, root); }); return;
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

  /* ---- Kết quả & điều kiện pass ---- */
  function stepResult(s, root) {
    var st = sess(s.id), list = criteria(s), all = list.every(function (c) { return c.ok; });
    var html = '<div class="card ' + (all ? 'ok' : '') + '"><h3 style="margin-top:0">' + (all ? '🎉 Buổi này đã hoàn thành' : 'Điều kiện pass buổi') + '</h3>';
    list.forEach(function (c) { html += '<div class="check"><div class="mark">' + (c.ok ? '✅' : '⬜') + '</div><div>' + esc(c.label) + (c.ok ? '' : '<div class="note muted">' + esc(c.hint) + '</div>') + '</div></div>'; });
    if (!all) html += '<p class="muted" style="margin-top:10px">Chưa đủ cũng không sao: học tiếp ngày mai, tiến độ được lưu trên máy này.</p>';
    html += '</div>';
    var nx = SESSIONS[s.index + 1];
    if (all && nx) html += '<div class="card"><button class="btn primary block" id="go-next">▶ Buổi ' + nx.no + ': ' + esc(nx.title) + '</button><p class="muted">Lời khuyên: để sang ngày mai hãy học buổi mới. Hôm nay chỉ cần ôn thẻ thêm nếu còn thời gian.</p></div>';
    if (all && !nx) html += '<div class="card ok">🏆 Bạn đã đi hết lộ trình trong app. Bước tiếp theo: đăng ký thi TOCFL, xem phim Đài Loan có phụ đề tiếng Trung, và tiếp tục ôn thẻ mỗi ngày.</div>';
    html += '<div class="card"><button class="btn block" id="reset-s">Làm lại buổi này từ đầu (xoá điểm của buổi)</button></div>';
    root.innerHTML = html;
    var g = $('#go-next'); if (g) g.addEventListener('click', function () { openSession(nx.id); });
    $('#reset-s').addEventListener('click', function () { if (confirm('Xoá điểm nói, điểm kiểm tra và trạng thái pass của buổi này?')) { S.sessions[s.id] = undefined; delete S.sessions[s.id]; save(); renderSession('cards'); } });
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
      '<label class="row"><input type="checkbox" id="strict" ' + (st.strict ? 'checked' : '') + '> Chế độ nghiêm ngặt: phải pass buổi trước mới mở buổi sau</label>' +
      '<label>Điểm nói tối thiểu để tính đạt: <span id="sp-v">' + st.speakPass + '</span></label><input type="range" id="sp" min="50" max="90" step="5" value="' + st.speakPass + '" style="width:100%">' +
      '<label>Điểm kiểm tra tối thiểu (%): <span id="qp-v">' + st.quizPass + '</span></label><input type="range" id="qp" min="60" max="100" step="10" value="' + st.quizPass + '" style="width:100%"></div>';
    html += '<div class="card"><h3 style="margin-top:0">Hồ sơ ghi âm</h3><p class="muted">Các bản ghi "Tự dùng" bạn đã lưu. Cuối mỗi tháng, nghe lại bản cũ để thấy tiến bộ.</p><div id="recs">Đang tải…</div></div>';
    html += '<div class="card"><h3 style="margin-top:0">Sao lưu tiến độ</h3><p class="muted">Tiến độ lưu trên trình duyệt này. Xuất file để chuyển sang máy khác hoặc phòng mất dữ liệu.</p><div class="row"><button class="btn" id="exp">⬇ Xuất file</button><label class="btn">⬆ Nhập file<input type="file" id="imp" accept="application/json" hidden></label><button class="btn" id="reset" style="color:var(--bad)">Xoá toàn bộ tiến độ</button></div></div>';
    html += '<div class="card"><h3 style="margin-top:0">Cài lên điện thoại & lưu ý kỹ thuật</h3><div class="theory">' +
      '• <b>Android (Chrome):</b> menu ⋮ → "Thêm vào màn hình chính" / "Cài đặt ứng dụng". App chạy toàn màn hình như ứng dụng thật và dùng được offline (trừ chấm điểm nói).\n' +
      '• <b>Chấm điểm nói</b> dùng nhận dạng giọng nói của Chrome: cần internet và cho phép micro. Firefox/Safari cũ không hỗ trợ.\n' +
      '• <b>Giọng đọc</b> dùng bộ đọc của hệ thống. Nếu nghe giọng đại lục hoặc không có tiếng Hoa, cài giọng "中文 (台灣)" trong cài đặt chuyển văn bản sang giọng nói của Android.\n' +
      '• Web phải mở bằng https (hoặc localhost) thì micro mới hoạt động.</div></div>';
    html += '<p class="muted" style="text-align:center">Nội dung: ' + SESSIONS.length + ' buổi · ' + ALL_VOCAB.length + ' từ vựng · phồn thể, chuẩn Đài Loan, theo TOCFL.</p>';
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
