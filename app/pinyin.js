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

  /* Khoảng cách chỉnh sửa trên mảng */
  function editDistance(a, b, eq) {
    var m = a.length, n = b.length, dp = [], i, j;
    for (i = 0; i <= m; i++) { dp[i] = [i]; }
    for (j = 1; j <= n; j++) dp[0][j] = j;
    for (i = 1; i <= m; i++) for (j = 1; j <= n; j++) {
      dp[i][j] = Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + (eq(a[i - 1], b[j - 1]) ? 0 : 1));
    }
    /* truy vết để biết âm tiết nào của a được khớp */
    var matched = new Array(m).fill(false), toneOk = new Array(m).fill(false);
    i = m; j = n;
    while (i > 0 && j > 0) {
      if (eq(a[i - 1], b[j - 1]) && dp[i][j] === dp[i - 1][j - 1]) { matched[i - 1] = true; toneOk[i - 1] = a[i - 1].tone === b[j - 1].tone; i--; j--; }
      else if (dp[i][j] === dp[i - 1][j - 1] + 1) { i--; j--; }
      else if (dp[i][j] === dp[i - 1][j] + 1) i--;
      else j--;
    }
    return { dist: dp[m][n], matched: matched, toneOk: toneOk };
  }

  /* Chấm điểm: target = {hanzi, pinyin}, heard = chuỗi nhận dạng, charmap = {chữ: 'pin1'} */
  function score(target, heard, charmap) {
    var tChars = hanChars(target.hanzi);
    var tSyl = split(target.pinyin).map(parse);
    var hChars = hanChars(heard);
    if (hChars.join('') === tChars.join('')) {
      return { score: 100, matched: tSyl.map(function () { return 2; }), heard: heard, heardPinyin: target.pinyin };
    }
    var hSyl = hChars.map(function (c) {
      var pin = charmap && charmap[c];
      if (!pin) return { base: c, tone: 0, raw: c };
      var p = parse(pin); p.raw = pin; return p;
    });
    var eq = function (x, y) { return x.base === y.base; };
    var r = editDistance(tSyl, hSyl, eq);
    var n = Math.max(tSyl.length, hSyl.length, 1);
    var baseHit = r.matched.filter(Boolean).length;
    var toneHit = r.toneOk.filter(Boolean).length;
    var sc = Math.round(70 * (1 - r.dist / n) + 30 * (toneHit / tSyl.length));
    if (sc < 0) sc = 0;
    return {
      score: sc, baseHit: baseHit, toneHit: toneHit, total: tSyl.length,
      matched: tSyl.map(function (_, i) { return r.matched[i] ? (r.toneOk[i] ? 2 : 1) : 0; }),
      heard: heard, heardPinyin: hSyl.map(function (p) { return p.raw ? toMark(p.raw) : p.base; }).join(' ')
    };
  }

  /* Chuẩn hoá pinyin số thanh người dùng gõ để so sánh: thường, bỏ khoảng trắng, ü/u:/v → v, thanh nhẹ 5 → bỏ */
  function normNum(s) {
    return String(s || '').toLowerCase().replace(/ü/g, 'v').replace(/u:/g, 'v').replace(/[\s'\-·,.]+/g, '').replace(/5/g, '').replace(/0/g, '');
  }
  global.Pinyin = { parse: parse, toMark: toMark, toZhuyin: toZhuyin, split: split, marks: marks, zhuyin: zhuyin, hanChars: hanChars, score: score, editDistance: editDistance, normNum: normNum };
})(typeof window !== 'undefined' ? window : globalThis);
