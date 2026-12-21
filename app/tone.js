/* Chấm thanh điệu bằng đường cao độ (F0), chạy ngay trên máy, không cần Google.
   Dùng cho từ 1 âm tiết: nhận dạng giọng nói đoán chữ theo tần suất nên không nghe ra thanh của âm tiết đứng riêng
   (đọc má/mǎ/mà thì nó vẫn trả 媽 hoặc không trả gì). Ở đây đo cao độ bằng YIN, rồi so hình dạng với 4 thanh. */
(function (global) {
  'use strict';

  /* ---------- Đo cao độ (YIN) ---------- */
  function downsample(x, sr, target) {
    var f = Math.max(1, Math.floor(sr / target)), n = Math.floor(x.length / f), y = new Float32Array(n);
    for (var i = 0; i < n; i++) { var s = 0; for (var k = 0; k < f; k++) s += x[i * f + k]; y[i] = s / f; }
    return { x: y, sr: sr / f };
  }
  function params(fs) { return { W: Math.round(0.035 * fs), H: Math.round(0.01 * fs), minLag: Math.floor(fs / 480), maxLag: Math.ceil(fs / 65) }; }
  /* YIN cho một khung bắt đầu tại st */
  function yinAt(x, st, fs, q, diff, cm) {
    var W = q.W, minLag = q.minLag, maxLag = q.maxLag, e = 0, i, tau;
    for (i = 0; i < W; i++) e += x[st + i] * x[st + i];
    for (tau = 1; tau <= maxLag; tau++) { var s = 0; for (var j = 0; j < W; j++) { var v = x[st + j] - x[st + j + tau]; s += v * v; } diff[tau] = s; }
    var run = 0; cm[0] = 1;
    for (tau = 1; tau <= maxLag; tau++) { run += diff[tau]; cm[tau] = run > 0 ? diff[tau] * tau / run : 1; }
    var best = -1, bv = 1;
    for (tau = minLag; tau <= maxLag; tau++) if (cm[tau] < 0.15) { while (tau + 1 <= maxLag && cm[tau + 1] < cm[tau]) tau++; best = tau; bv = cm[tau]; break; }
    if (best < 0) for (tau = minLag; tau <= maxLag; tau++) if (cm[tau] < bv) { bv = cm[tau]; best = tau; }
    var f0 = 0;
    if (best > minLag && best < maxLag) { var a = cm[best - 1], b = cm[best], c = cm[best + 1], den = a - 2 * b + c; f0 = fs / (best + (den ? 0.5 * (a - c) / den : 0)); }
    return { f0: f0, ap: bv, rms: Math.sqrt(e / W) };
  }
  function track(samples, sr) {
    var d = downsample(samples, sr, 12000), x = d.x, fs = d.sr, q = params(fs);
    var diff = new Float32Array(q.maxLag + 1), cm = new Float32Array(q.maxLag + 1), frames = [];
    for (var st = 0; st + q.W + q.maxLag < x.length; st += q.H) frames.push(yinAt(x, st, fs, q, diff, cm));
    return frames;
  }
  /* Đo cao độ theo thời gian thực: đẩy từng khối âm thanh vào, nhận các điểm {t (ms), st (nửa cung so với 100 Hz) hoặc null} */
  function live(sr) {
    var f = Math.max(1, Math.floor(sr / 12000)), fs = sr / f, q = params(fs), diff = new Float32Array(q.maxLag + 1), cm = new Float32Array(q.maxLag + 1);
    var buf = new Float32Array(0), base = 0, pos = 0, rem = [], maxR = 0, prev = null;
    return function push(block) {
      var all = rem.concat(Array.prototype.slice.call(block)), n = Math.floor(all.length / f), y = new Float32Array(n);
      for (var i = 0; i < n; i++) { var s = 0; for (var k = 0; k < f; k++) s += all[i * f + k]; y[i] = s / f; }
      rem = all.slice(n * f);
      var nb = new Float32Array(buf.length + n); nb.set(buf); nb.set(y, buf.length); buf = nb;
      var out = [];
      while (pos - base + q.W + q.maxLag <= buf.length) {
        var fr = yinAt(buf, pos - base, fs, q, diff, cm); if (fr.rms > maxR) maxR = fr.rms;
        var st = null;
        if (fr.f0 >= 65 && fr.f0 <= 480 && fr.ap < 0.3 && fr.rms > Math.max(0.004, maxR * 0.15)) {
          st = 12 * Math.log(fr.f0 / 100) / Math.LN2;
          if (prev !== null && Math.abs(st - prev) > 7) { if (Math.abs(st - 12 - prev) < 4) st -= 12; else if (Math.abs(st + 12 - prev) < 4) st += 12; else st = null; }
        }
        prev = st; out.push({ t: pos / fs * 1000, st: st }); pos += q.H;
      }
      var drop = pos - base - 1; if (drop > 0) { buf = buf.slice(drop); base += drop; }
      return out;
    };
  }

  /* ---------- Lấy đoạn hữu thanh dài nhất, đổi sang nửa cung, làm mượt ---------- */
  function median(a) { var b = a.slice().sort(function (x, y) { return x - y; }); return b.length ? b[b.length >> 1] : 0; }
  function contour(frames) {
    var maxR = 0; frames.forEach(function (f) { if (f.rms > maxR) maxR = f.rms; });
    var voiced = frames.map(function (f) { return f.f0 >= 65 && f.f0 <= 480 && f.ap < 0.3 && f.rms > maxR * 0.12; });
    var bestS = -1, bestL = 0, s = -1, gap = 0;
    for (var i = 0; i <= voiced.length; i++) {
      if (i < voiced.length && voiced[i]) { if (s < 0) s = i; gap = 0; }
      else if (s >= 0) { gap++; if (gap > 4 || i === voiced.length) { var e = i - gap + 1; if (e - s > bestL) { bestL = e - s; bestS = s; } s = -1; gap = 0; } }
    }
    if (bestL < 10) return null;
    var seg = frames.slice(bestS, bestS + bestL).map(function (f, k) { return voiced[bestS + k] ? 12 * Math.log(f.f0 / 100) / Math.LN2 : null; });
    var med = median(seg.filter(function (v) { return v !== null; }));
    seg = seg.map(function (v) { if (v === null) return null; if (Math.abs(v - med) > 7) { if (Math.abs(v - 12 - med) < 4) return v - 12; if (Math.abs(v + 12 - med) < 4) return v + 12; return null; } return v; });
    /* nội suy chỗ trống */
    var last = null; for (i = 0; i < seg.length; i++) { if (seg[i] === null) { var nx = null; for (var k = i + 1; k < seg.length; k++) if (seg[k] !== null) { nx = seg[k]; break; } seg[i] = last !== null && nx !== null ? (last + nx) / 2 : (last !== null ? last : nx); } last = seg[i]; }
    /* trung vị trượt 5 điểm */
    var sm = seg.map(function (_, j) { return median(seg.slice(Math.max(0, j - 2), j + 3)); });
    /* bỏ 8% đầu và cuối (lúc bật âm và tắt âm cao độ dao động) */
    var cut = Math.floor(sm.length * 0.08); sm = sm.slice(cut, sm.length - cut);
    return { st: sm, ms: sm.length * 10, raw: seg };
  }
  function resample(a, n) { var out = []; for (var i = 0; i < n; i++) { var s = Math.floor(i * a.length / n), e = Math.max(s + 1, Math.floor((i + 1) * a.length / n)), t = 0; for (var k = s; k < e; k++) t += a[k]; out.push(t / (e - s)); } return out; }

  /* ---------- So với mẫu 4 thanh (nửa cung, đã trừ trung bình) ---------- */
  var TPL = {
    1: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
    2: [-2, -2.2, -2, -1.4, -0.6, 0.4, 1.4, 2.4, 3.2, 3.8],
    3: [-0.5, -1.5, -2.5, -3.2, -3.6, -3.6, -3, -1.8, -0.4, 1],
    '3b': [0, -0.6, -1.2, -1.8, -2.3, -2.7, -3, -3.2, -3.3, -3.3], /* thanh 3 nửa (Đài Loan hay đọc trầm xuống, không lên lại) */
    4: [3, 2.8, 2.3, 1.6, 0.6, -0.6, -2, -3.4, -4.8, -6]
  };
  Object.keys(TPL).forEach(function (k) { var t = TPL[k], m = t.reduce(function (a, b) { return a + b; }, 0) / t.length; TPL[k] = t.map(function (v) { return v - m; }); });
  function analyze(samples, sr, ref) {
    var c = contour(track(samples, sr));
    if (!c) return null;
    var pts = resample(c.st, 10), mean = pts.reduce(function (a, b) { return a + b; }, 0) / 10, shape = pts.map(function (v) { return v - mean; });
    var dist = {};
    /* co giãn mẫu theo biên độ giọng (người nói hẹp giọng vẫn được nhận đúng hướng), phạt nhẹ khi phải co nhỏ */
    Object.keys(TPL).forEach(function (k) {
      var t = TPL[k], tt = 0, st = 0, i; for (i = 0; i < 10; i++) { tt += t[i] * t[i]; st += shape[i] * t[i]; }
      var a = tt ? Math.max(0.55, Math.min(1.6, st / tt)) : 1, s = 0;
      for (i = 0; i < 10; i++) { var dd = shape[i] - a * t[i]; s += dd * dd; }
      dist[k] = Math.sqrt(s / 10) + (a < 1 ? (1 - a) * 0.4 : 0);
    });
    /* thanh 1 phải phẳng: dao động quá 1,5 nửa cung thì kém giống thanh 1; thanh 3 nửa rơi chậm dần, rơi nhanh dần ở cuối là kiểu thanh 4 */
    var rg = Math.max.apply(null, pts) - Math.min.apply(null, pts), early = pts[0] - pts[3], late = pts[6] - pts[9];
    dist[1] += Math.max(0, rg - 1.5) * 0.3;
    dist['3b'] += Math.max(0, late - early) * 0.3;
    /* độ cao so với giọng thường của người học (khi đã có đủ dữ liệu): thanh 1 phải cao, thanh 3 phải thấp */
    var rel = ref && ref.n >= 6 ? mean - ref.sum / ref.n : null;
    if (rel !== null) { if (rel < 0) dist[1] += -rel * 0.35; if (rel > 1.5) { dist[3] += (rel - 1.5) * 0.3; dist['3b'] += (rel - 1.5) * 0.3; } }
    var d = { 1: dist[1], 2: dist[2], 3: Math.min(dist[3], dist['3b']), 4: dist[4] };
    var tone = [1, 2, 3, 4].sort(function (a, b) { return d[a] - d[b]; })[0];
    var range = Math.max.apply(null, pts) - Math.min.apply(null, pts);
    return { tone: tone, dist: d, pts: pts, mean: mean, rel: rel, range: range, ms: c.ms };
  }
  /* gần đúng: đúng hướng nhưng chưa rõ (lên chưa đủ, rơi chưa đủ mạnh) → vẫn đạt 70, kèm lời sửa */
  function near(r, target) {
    if (r.tone === target || r.dist[target] - r.dist[r.tone] > 0.35) return false;
    var p = r.pts, mn = Math.min.apply(null, p), at = p.indexOf(mn) / 9, rg = Math.max.apply(null, p) - mn;
    if (target === 1) return rg < 2;
    if (target === 2) return p[9] - p[0] >= 1.5 && at < 0.5;
    if (target === 3) return p[0] - mn >= 1.5 && at > 0.2 && p[6] - p[9] < 1.2;
    return p[0] - p[9] >= 2.5 && at > 0.6;
  }
  function grade(r, target) {
    if (r.tone === target) return Math.max(75, Math.min(100, Math.round(100 - Math.max(0, r.dist[target] - 0.9) * 15)));
    if (near(r, target)) return 70;
    return Math.max(20, Math.min(65, Math.round(68 - (r.dist[target] - r.dist[r.tone]) * 18)));
  }
  var NAME = { 1: 'thanh 1 (cao, phẳng)', 2: 'thanh 2 (đi lên)', 3: 'thanh 3 (trầm xuống)', 4: 'thanh 4 (rơi mạnh)' };
  var FIX = {
    '1-2': 'Giọng đang đi lên. Thanh 1 giữ cao và phẳng như hát một nốt dài.',
    '1-3': 'Giọng đang trầm xuống, chưa đủ cao. Nâng giọng lên cao hơn ngang tiếng Việt và giữ phẳng.',
    '1-4': 'Giọng đang rơi xuống ở cuối. Giữ nguyên độ cao tới hết âm.',
    '2-1': 'Chưa đi lên đủ. Bắt đầu ở giữa rồi kéo lên như hỏi lại "hả?".',
    '2-3': 'Đang xuống rồi mới lên. Bắt đầu cao hơn một chút và đi lên thẳng.',
    '2-4': 'Giọng đang rơi. Thanh 2 phải đi lên như dấu sắc.',
    '3-1': 'Giọng đang phẳng. Thanh 3 hạ thấp, trầm xuống (hơi khàn), như dấu hỏi tiếng Việt nhưng thấp hơn.',
    '3-2': 'Giọng đang đi lên luôn (giống thanh 2). Thanh 3 phải trầm xuống trước.',
    '3-4': 'Bắt đầu quá cao và rơi mạnh (giống thanh 4). Thanh 3 bắt đầu thấp, trầm xuống.',
    '4-1': 'Chưa rơi. Bắt đầu cao rồi rơi mạnh, dứt khoát như quát "Đi!".',
    '4-2': 'Giọng đang đi lên. Thanh 4 phải rơi từ cao xuống thấp.',
    '4-3': 'Rơi chưa đủ mạnh hoặc bắt đầu chưa đủ cao. Bắt đầu thật cao, rơi một mạch xuống đáy.'
  };
  function feedback(r, target) {
    if (r.tone === target) {
      if (target === 1 && r.rel !== null && r.rel < 0.5) return 'Đúng hình thanh 1, nhưng chưa đủ cao so với giọng thường của bạn. Nâng cao hơn nữa.';
      if (target === 4 && r.range < 4) return 'Đúng hướng rơi. Rơi mạnh và sâu hơn nữa cho rõ.';
      return 'Đúng ' + NAME[target] + '.';
    }
    if (near(r, target)) return 'Gần đúng ' + NAME[target] + ' (đạt), nhưng còn hơi giống ' + NAME[r.tone] + '. ' + (FIX[target + '-' + r.tone] || '');
    return 'Máy nghe ra ' + NAME[r.tone] + '. ' + (FIX[target + '-' + r.tone] || '');
  }

  /* ---------- Ghi âm một lần đọc: tự dừng khi đã nói rồi im ~0,7 giây ---------- */
  function supported() { return !!(global.navigator && navigator.mediaDevices && navigator.mediaDevices.getUserMedia && (global.AudioContext || global.webkitAudioContext)); }
  function record(opts) {
    var done = false, ctl = { stop: function () { finish(); }, cancel: function () { done = true; cleanup(); } }, stream, ac, src, proc, chunks = [], sr = 48000;
    var lt = null, n = 0, floor = 0, voiceAt = -1, quietMs = 0, startT = Date.now(), maxMs = opts.maxMs || 5000;
    function cleanup() { try { proc && proc.disconnect(); src && src.disconnect(); } catch (e) { } if (stream) stream.getTracks().forEach(function (t) { t.stop(); }); if (ac && ac.state !== 'closed') ac.close(); }
    function finish(noVoice) {
      if (done) return; done = true; cleanup();
      var len = chunks.reduce(function (a, c) { return a + c.length; }, 0), all = new Float32Array(len), o = 0;
      chunks.forEach(function (c) { all.set(c, o); o += c.length; });
      opts.onDone(all, sr, { noVoice: noVoice || voiceAt < 0 });
    }
    navigator.mediaDevices.getUserMedia({ audio: { echoCancellation: true, noiseSuppression: true, autoGainControl: true } }).then(function (s) {
      if (done) { s.getTracks().forEach(function (t) { t.stop(); }); return; }
      stream = s; var AC = global.AudioContext || global.webkitAudioContext; ac = new AC(); sr = ac.sampleRate;
      if (ac.resume) ac.resume();
      src = ac.createMediaStreamSource(s); proc = ac.createScriptProcessor(2048, 1, 1); lt = live(sr);
      proc.onaudioprocess = function (e) {
        if (done) return;
        var x = e.inputBuffer.getChannelData(0), c = new Float32Array(x), sum = 0; for (var i = 0; i < c.length; i++) sum += c[i] * c[i];
        var rms = Math.sqrt(sum / c.length), blockMs = 1000 * c.length / sr; chunks.push(c); n++;
        var pts = lt(c); if (opts.onPitch && pts.length) opts.onPitch(pts);
        if (n <= 4) { floor = (floor * (n - 1) + rms) / n; if (opts.onStart && n === 4) opts.onStart(); return; }
        if (opts.onLevel) opts.onLevel(rms);
        var on = Math.max(0.012, floor * 3), off = Math.max(0.006, floor * 1.8);
        if (voiceAt < 0 && rms > on) { voiceAt = n; if (opts.onVoice) opts.onVoice(); }
        if (voiceAt >= 0) { quietMs = rms < off ? quietMs + blockMs : 0; if (quietMs > 700 && n - voiceAt > 3) return finish(); }
        if (Date.now() - startT > maxMs) finish(voiceAt < 0);
      };
      src.connect(proc); proc.connect(ac.destination);
    }).catch(function (e) { done = true; opts.onError(e); });
    return ctl;
  }
  /* WAV 16 kHz để nghe lại */
  function wav(samples, sr) {
    var d = downsample(samples, sr, 16000), x = d.x, rate = Math.round(d.sr), buf = new ArrayBuffer(44 + x.length * 2), v = new DataView(buf);
    function str(o, s) { for (var i = 0; i < s.length; i++) v.setUint8(o + i, s.charCodeAt(i)); }
    str(0, 'RIFF'); v.setUint32(4, 36 + x.length * 2, true); str(8, 'WAVE'); str(12, 'fmt '); v.setUint32(16, 16, true); v.setUint16(20, 1, true); v.setUint16(22, 1, true);
    v.setUint32(24, rate, true); v.setUint32(28, rate * 2, true); v.setUint16(32, 2, true); v.setUint16(34, 16, true); str(36, 'data'); v.setUint32(40, x.length * 2, true);
    var peak = 0; for (var i = 0; i < x.length; i++) peak = Math.max(peak, Math.abs(x[i])); var g = peak > 0 ? Math.min(8, 0.9 / peak) : 1;
    for (i = 0; i < x.length; i++) v.setInt16(44 + i * 2, Math.max(-1, Math.min(1, x[i] * g)) * 32767, true);
    return new Blob([buf], { type: 'audio/wav' });
  }
  /* Vẽ đường cao độ của người học (xanh) trên mẫu thanh cần đọc (xám) */
  function draw(canvas, r, target) {
    var g = canvas.getContext('2d'), W = canvas.width, Hh = canvas.height, lo = -8, hi = 8;
    g.clearRect(0, 0, W, Hh);
    var y = function (v) { return Hh - 8 - (v - lo) / (hi - lo) * (Hh - 16); }, x = function (i, n) { return 10 + i / (n - 1) * (W - 20); };
    g.strokeStyle = 'rgba(128,128,128,.25)'; g.lineWidth = 1; for (var k = lo; k <= hi; k += 4) { g.beginPath(); g.moveTo(0, y(k)); g.lineTo(W, y(k)); g.stroke(); }
    var tp = TPL[target]; g.setLineDash([6, 5]); g.strokeStyle = '#9ca3af'; g.lineWidth = 4; g.beginPath(); tp.forEach(function (v, i) { var X = x(i, tp.length), Y = y(v); if (i) g.lineTo(X, Y); else g.moveTo(X, Y); }); g.stroke(); g.setLineDash([]);
    if (r) { var pts = r.pts.map(function (v) { return v - r.mean; }); g.strokeStyle = r.tone === target ? '#16a34a' : '#dc2626'; g.lineWidth = 4; g.beginPath(); pts.forEach(function (v, i) { var X = x(i, pts.length), Y = y(Math.max(lo, Math.min(hi, v))); if (i) g.lineTo(X, Y); else g.moveTo(X, Y); }); g.stroke(); }
  }

  /* Đồ thị thời gian thực: đường giọng đang đọc (xanh) trên mẫu thanh cần đọc (nét đứt), trục ngang là thời gian thật.
     ref: độ cao giọng thường của người học (nửa cung), nếu chưa có thì đặt mẫu theo giọng đang đọc */
  var LEVEL = { 1: 3, 2: 1, 3: -2.5, 4: 0.5 }; /* độ cao trung bình của từng thanh so với giọng thường (thang 5 độ của Triệu Nguyên Nhậm, ~2 nửa cung mỗi độ) */
  function drawLive(canvas, pts, target, ref) {
    var g = canvas.getContext('2d'), W = canvas.width, Hh = canvas.height;
    g.clearRect(0, 0, W, Hh);
    var voiced = pts.filter(function (p) { return p.st !== null; }), t0 = voiced.length ? voiced[0].t : (pts.length ? pts[pts.length - 1].t : 0);
    var tEnd = voiced.length ? voiced[voiced.length - 1].t : t0, span = Math.max(1200, tEnd - t0 + 300), x0 = t0 - 120;
    var center = ref !== null && ref !== undefined ? ref : (voiced.length ? median(voiced.map(function (p) { return p.st; })) : null);
    var mid = center === null ? 0 : center, lo = mid - 9, hi = mid + 9;
    var X = function (t) { return 6 + (t - x0) / span * (W - 12); }, Y = function (v) { return Hh - 6 - (Math.max(lo, Math.min(hi, v)) - lo) / (hi - lo) * (Hh - 12); };
    g.strokeStyle = 'rgba(128,128,128,.22)'; g.lineWidth = 1; for (var k = -8; k <= 8; k += 4) { g.beginPath(); g.moveTo(0, Y(mid + k)); g.lineTo(W, Y(mid + k)); g.stroke(); }
    /* mẫu: trải theo độ dài bạn đang đọc (tối thiểu 0,5 giây) */
    var dur = Math.max(500, tEnd - t0), tp = TPL[target], off = ref !== null && ref !== undefined ? ref + LEVEL[target] : (voiced.length ? voiced.reduce(function (a, p) { return a + p.st; }, 0) / voiced.length : mid + LEVEL[target]);
    if (center !== null || !voiced.length) {
      g.setLineDash([7, 6]); g.strokeStyle = '#9ca3af'; g.lineWidth = 5; g.beginPath();
      tp.forEach(function (v, i) { var px = X(t0 + i / (tp.length - 1) * dur), py = Y(off + v); if (i) g.lineTo(px, py); else g.moveTo(px, py); }); g.stroke(); g.setLineDash([]);
    }
    /* giọng của bạn */
    g.strokeStyle = '#2563eb'; g.lineWidth = 4; g.lineJoin = 'round'; var on = false;
    g.beginPath(); pts.forEach(function (p) { if (p.st === null) { on = false; return; } var px = X(p.t), py = Y(p.st); if (on) g.lineTo(px, py); else { g.moveTo(px, py); on = true; } }); g.stroke();
    if (voiced.length) { var lp = voiced[voiced.length - 1]; g.fillStyle = '#2563eb'; g.beginPath(); g.arc(X(lp.t), Y(lp.st), 5, 0, 7); g.fill(); }
    else { g.fillStyle = '#6b7280'; g.font = '14px sans-serif'; g.fillText('Bắt đầu đọc…', 12, 18); }
  }
  global.ToneCheck = { track: track, contour: contour, analyze: analyze, grade: grade, near: near, feedback: feedback, record: record, supported: supported, wav: wav, draw: draw, drawLive: drawLive, live: live, NAME: NAME };
})(typeof window !== 'undefined' ? window : globalThis);
