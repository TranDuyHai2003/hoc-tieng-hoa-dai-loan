/* Tiện ích pinyin: số thanh -> dấu thanh, pinyin -> chú âm (ㄅㄆㄇㄈ), tách âm tiết, so khớp phát âm */
(function (global) {
  'use strict';
  var TONE_MARKS = {
    a: ['a', 'ā', 'á', 'ǎ', 'à'], e: ['e', 'ē', 'é', 'ě', 'è'], i: ['i', 'ī', 'í', 'ǐ', 'ì'],
    o: ['o', 'ō', 'ó', 'ǒ', 'ò'], u: ['u', 'ū', 'ú', 'ǔ', 'ù'], 'ü': ['ü', 'ǖ', 'ǘ', 'ǚ', 'ǜ']
  };
  var INITIALS = ['zh', 'ch', 'sh', 'b', 'p', 'm', 'f', 'd', 't', 'n', 'l', 'g', 'k', 'h', 'j', 'q', 'x', 'r', 'z', 'c', 's'];
  var ZY_INIT = { b: 'ㄅ', p: 'ㄆ', m: 'ㄇ', f: 'ㄈ', d: 'ㄉ', t: 'ㄊ', n: 'ㄋ', l: 'ㄌ', g: 'ㄍ', k: 'ㄎ', h: 'ㄏ',
    j: 'ㄐ', q: 'ㄑ', x: 'ㄒ', zh: 'ㄓ', ch: 'ㄔ', sh: 'ㄕ', r: 'ㄖ', z: 'ㄗ', c: 'ㄘ', s: 'ㄙ' };
  var ZY_FINAL = { a: 'ㄚ', o: 'ㄛ', e: 'ㄜ', 'ê': 'ㄝ', i: 'ㄧ', u: 'ㄨ', 'ü': 'ㄩ', ai: 'ㄞ', ei: 'ㄟ', ao: 'ㄠ', ou: 'ㄡ',
    an: 'ㄢ', en: 'ㄣ', ang: 'ㄤ', eng: 'ㄥ', er: 'ㄦ',
    ia: 'ㄧㄚ', ie: 'ㄧㄝ', iao: 'ㄧㄠ', iu: 'ㄧㄡ', iou: 'ㄧㄡ', ian: 'ㄧㄢ', in: 'ㄧㄣ', iang: 'ㄧㄤ', ing: 'ㄧㄥ', iong: 'ㄩㄥ',
    ua: 'ㄨㄚ', uo: 'ㄨㄛ', uai: 'ㄨㄞ', ui: 'ㄨㄟ', uei: 'ㄨㄟ', uan: 'ㄨㄢ', un: 'ㄨㄣ', uen: 'ㄨㄣ', uang: 'ㄨㄤ', ueng: 'ㄨㄥ', ong: 'ㄨㄥ',
    'üe': 'ㄩㄝ', 'üan': 'ㄩㄢ', 'ün': 'ㄩㄣ' };
  var ZY_TONE = ['', '', 'ˊ', 'ˇ', 'ˋ'];

  /* "ni3" -> {init:'n', fin:'i', tone:3, base:'ni'} ; chuẩn hoá u->ü sau j q x y, v -> ü */
  function parse(syl) {
    syl = syl.toLowerCase().replace(/v/g, 'ü').replace(/u:/g, 'ü');
    var m = syl.match(/^([a-zü]+?)([0-5])?$/);
    if (!m) return null;
    var base = m[1], tone = m[2] ? parseInt(m[2], 10) : 5;
    if (tone === 0) tone = 5;
    var spell = base;
    var init = '', fin = base;
    for (var i = 0; i < INITIALS.length; i++) {
      if (base.indexOf(INITIALS[i]) === 0) { init = INITIALS[i]; fin = base.slice(init.length); break; }
    }
    if (!init) {
      /* y / w */
      if (fin.indexOf('y') === 0) {
        fin = fin.slice(1);
        if (fin === 'u' || fin === 'ue' || fin === 'uan' || fin === 'un') fin = 'ü' + fin.slice(1);
        else if (fin === 'ong') fin = 'iong';
        else if (fin === 'i' || fin === 'in' || fin === 'ing') { /* yi yin ying */ }
        else if (fin === 'ou') fin = 'iu';
        else if (fin === 'e') fin = 'ie';
        else if (fin[0] !== 'i') fin = 'i' + fin; /* ya yao yan yang -> ia iao ian iang */
      } else if (fin.indexOf('w') === 0) {
        fin = fin.slice(1);
        if (fin === 'u') { /* wu */ }
        else if (fin === 'ei') fin = 'ui';
        else if (fin === 'en') fin = 'un';
        else if (fin === 'eng') fin = 'ueng';
        else fin = 'u' + fin; /* wa wo wai wan wang */
      }
    }
    if ((init === 'j' || init === 'q' || init === 'x') && fin[0] === 'u') fin = 'ü' + fin.slice(1);
    if ((init === 'l' || init === 'n') && fin === 'ue') fin = 'üe';
    return { init: init, fin: fin, tone: tone, base: init + fin, spell: spell };
  }

  function toMark(syl) {
    var p = parse(syl); if (!p) return syl;
    var s = p.spell, t = p.tone;
    if (t === 5) return s;
    var target;
    if (s.indexOf('a') >= 0) target = 'a';
    else if (s.indexOf('e') >= 0) target = 'e';
    else if (s.indexOf('ou') >= 0) target = 'o';
    else {
      var vowels = 'aeiouü', last = -1;
      for (var i = 0; i < s.length; i++) if (vowels.indexOf(s[i]) >= 0) last = i;
      if (last < 0) return s;
      target = s[last];
      return s.slice(0, last) + TONE_MARKS[target][t] + s.slice(last + 1);
    }
    return s.replace(target, TONE_MARKS[target][t]);
  }

  function toZhuyin(syl) {
    var p = parse(syl); if (!p) return syl;
    var zy = '';
    var init = p.init, fin = p.fin;
    if (fin === 'i' && ['zh', 'ch', 'sh', 'r', 'z', 'c', 's'].indexOf(init) >= 0) fin = '';
    zy = (ZY_INIT[init] || '') + (fin ? (ZY_FINAL[fin] || '?') : '');
    if (p.tone === 5) return '˙' + zy;
    return zy + ZY_TONE[p.tone];
  }

  /* "ni3 hao3" -> ["ni3","hao3"] */
  function split(pin) { return pin.trim().split(/[\s'-]+/).filter(Boolean); }
  function marks(pin) { return split(pin).map(toMark).join(' '); }
  function zhuyin(pin) { return split(pin).map(toZhuyin).join(' '); }

  /* Lấy các chữ Hán (bỏ dấu câu) */
  function hanChars(str) { return (str.match(/[\u3007\u3400-\u9fff]/g) || []); }

  /* Khoảng cách chỉnh sửa trên mảng. cost(x, y) trả 0 (khớp), 0.5 (gần đúng) hoặc 1 (sai) */
  function editDistance(a, b, eq, cost) {
    cost = cost || function (x, y) { return eq(x, y) ? 0 : 1; };
    var m = a.length, n = b.length, dp = [], i, j;
    for (i = 0; i <= m; i++) { dp[i] = [i]; }
    for (j = 1; j <= n; j++) dp[0][j] = j;
    for (i = 1; i <= m; i++) for (j = 1; j <= n; j++) {
      dp[i][j] = Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost(a[i - 1], b[j - 1]));
    }
    /* truy vết để biết âm tiết nào của a được khớp, và khớp với âm tiết nào của b */
    var matched = new Array(m).fill(false), near = new Array(m).fill(false), toneOk = new Array(m).fill(false), pair = new Array(m).fill(-1);
    i = m; j = n;
    while (i > 0 && j > 0) {
      var c = cost(a[i - 1], b[j - 1]);
      if (dp[i][j] === dp[i - 1][j - 1] + c && c < 1) { if (c === 0) matched[i - 1] = true; else near[i - 1] = true; toneOk[i - 1] = a[i - 1].tone === b[j - 1].tone || a[i - 1].tone === 5 || a[i - 1].ch === b[j - 1].ch; pair[i - 1] = j - 1; i--; j--; }
      else if (dp[i][j] === dp[i - 1][j - 1] + 1) { pair[i - 1] = j - 1; i--; j--; }
      else if (dp[i][j] === dp[i - 1][j] + 1) i--;
      else j--;
    }
    return { dist: dp[m][n], matched: matched, near: near, toneOk: toneOk, pair: pair };
  }

  /* Cặp âm người Việt hay lẫn: máy nghe ra âm "gần đúng" thì vẫn cho nửa điểm */
  var NEAR_INIT = { zh: 'z', z: 'zh', ch: 'c', c: 'ch', sh: 's', s: 'sh', n: 'l', l: 'n' };
  var NEAR_FIN = { an: 'ang', ang: 'an', en: 'eng', eng: 'en', in: 'ing', ing: 'in', ian: 'iang', iang: 'ian', uan: 'uang', uang: 'uan', 'ü': 'u', u: 'ü' };
  function nearBase(x, y) {
    if (!x.fin || !y.fin) return false;
    if (x.fin === y.fin && NEAR_INIT[x.init] === y.init) return true;
    if (x.init === y.init && NEAR_FIN[x.fin] === y.fin) return true;
    return false;
  }

  /* Số Ả Rập trong kết quả nhận dạng → chữ Hán (máy hay trả "3個" thay vì "三個") */
  var DIG = '零一二三四五六七八九';
  function numHan(n) {
    if (n < 10) return DIG[n];
    if (n < 20) return '十' + (n % 10 ? DIG[n % 10] : '');
    if (n < 100) return DIG[Math.floor(n / 10)] + '十' + (n % 10 ? DIG[n % 10] : '');
    if (n < 1000) { var r = n % 100; return DIG[Math.floor(n / 100)] + '百' + (r ? (r < 10 ? '零' + DIG[r] : (r < 20 ? '一' : '') + numHan(r)) : ''); }
    if (n < 10000) { var q = n % 1000; return DIG[Math.floor(n / 1000)] + '千' + (q ? (q < 100 ? '零' : '') + numHan(q) : ''); }
    return String(n).split('').map(function (d) { return DIG[+d]; }).join('');
  }
  function normHeard(heard, targetHanzi) {
    var t = targetHanzi || '';
    return String(heard || '')
      .replace(/(\d{1,2})[:：](\d{2})/g, function (_, h, m) { return numHan(+h) + '點' + (+m === 30 && t.indexOf('半') >= 0 ? '半' : +m ? numHan(+m) + (t.indexOf('分') >= 0 ? '分' : '') : ''); })
      .replace(/(\d{4})年/g, function (_, y) { return y.split('').map(function (x) { return DIG[+x]; }).join('') + '年'; })
      .replace(/\d+/g, function (d) { var s = d.length > 4 ? d.split('').map(function (x) { return DIG[+x]; }).join('') : numHan(+d); if (d === '2' && t.indexOf('兩') >= 0 && t.indexOf('二') < 0) s = '兩'; return s; });
  }

  /* Chấm điểm: target = {hanzi, pinyin}, heard = chuỗi nhận dạng, charmap = {chữ: 'pin1'}
     matched[i]: 2 đúng · 1 đúng âm sai thanh · 3 gần đúng (lẫn zh/z, -n/-ng…) · 0 sai/thiếu */
  function score(target, heard, charmap) {
    heard = normHeard(heard, target.hanzi);
    var tChars = hanChars(target.hanzi);
    var tSyl = split(target.pinyin).map(parse);
    if (tChars.length === tSyl.length) tSyl.forEach(function (p, i) { if (p) p.ch = tChars[i]; });
    var hChars = hanChars(heard);
    if (hChars.join('') === tChars.join('')) {
      return { score: 100, matched: tSyl.map(function () { return 2; }), heard: heard, heardPinyin: target.pinyin, heardAt: [] };
    }
    var hSyl = hChars.map(function (c) {
      var pin = charmap && charmap[c];
      if (!pin) return { base: c, tone: 0, raw: c, ch: c };
      var p = parse(pin); p.raw = pin; p.ch = c; return p;
    });
    tSyl = tSyl.map(function (p) { return p || { base: '?', tone: 0 }; });
    var eq = function (x, y) { return x.ch === y.ch || x.base === y.base; };
    var cost = function (x, y) { return eq(x, y) ? 0 : nearBase(x, y) ? 0.5 : 1; };
    var r = editDistance(tSyl, hSyl, eq, cost);
    var n = Math.max(tSyl.length, hSyl.length, 1);
    var baseHit = r.matched.filter(Boolean).length;
    var toneHit = r.toneOk.filter(function (ok, i) { return ok && r.matched[i]; }).length + 0.5 * r.toneOk.filter(function (ok, i) { return ok && r.near[i]; }).length;
    var sc = Math.round(70 * (1 - r.dist / n) + 30 * (toneHit / Math.max(1, tSyl.length)));
    if (sc < 0) sc = 0;
    return {
      score: sc, baseHit: baseHit, toneHit: toneHit, total: tSyl.length,
      matched: tSyl.map(function (_, i) { return r.matched[i] ? (r.toneOk[i] ? 2 : 1) : r.near[i] ? 3 : 0; }),
      heardAt: tSyl.map(function (_, i) { var j = r.pair[i]; return j >= 0 && hSyl[j] ? (hSyl[j].raw ? toMark(hSyl[j].raw) : hSyl[j].base) : ''; }),
      heard: heard, heardPinyin: hSyl.map(function (p) { return p.raw ? toMark(p.raw) : p.base; }).join(' ')
    };
  }

  /* Chuẩn hoá pinyin số thanh người dùng gõ để so sánh: thường, bỏ khoảng trắng, ü/u:/v → v, thanh nhẹ 5 → bỏ */
  function normNum(s) {
    return String(s || '').toLowerCase().replace(/ü/g, 'v').replace(/u:/g, 'v').replace(/[\s'\-·,.]+/g, '').replace(/5/g, '').replace(/0/g, '');
  }
  global.Pinyin = { parse: parse, toMark: toMark, toZhuyin: toZhuyin, split: split, marks: marks, zhuyin: zhuyin, hanChars: hanChars, score: score, editDistance: editDistance, normNum: normNum, normHeard: normHeard, numHan: numHan };
})(typeof window !== 'undefined' ? window : globalThis);
