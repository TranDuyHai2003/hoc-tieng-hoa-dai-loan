package app.hoctienghoa.dailoan.core.audio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/* [Agent B] Âm thanh: đo cao độ YIN (thời gian thực + cả bản ghi), chấm thanh (port tone.js), WAV, so đường cao độ.
   Tệp này là logic thuần (không dùng lớp Android) để chạy kiểm thử JVM. Ghi âm AudioRecord ở Recorder.kt. */

/**
 * Một điểm cao độ: thời gian (ms từ lúc bắt đầu ghi, tính ở ĐẦU khung phân tích 35 ms, bước 10 ms) và cao độ
 * tính bằng nửa cung so với 100 Hz: `st = 12·log2(f0 / 100)` (vd 200 Hz = 12, 150 Hz ≈ 7,02). null = không hữu thanh.
 */
data class PitchPoint(val tMs: Float, val st: Float?)

/** pts: 10 điểm cao độ (nửa cung) đã căn theo độ dài; dist: khoảng cách tới mẫu thanh 1..4; rel: cao hơn/thấp hơn giọng thường (null nếu chưa đủ dữ liệu) */
data class ToneResult(val tone: Int, val dist: Map<Int, Float>, val pts: FloatArray, val mean: Float, val rel: Float?, val range: Float, val ms: Int)

/** Đo cao độ bằng YIN (giống tone.js: hạ mẫu về ~12 kHz, khung 35 ms, bước 10 ms, 65–480 Hz) */
object PitchTracker {
    /** Một khung YIN: f0 (Hz, 0 = không tìm thấy), ap (độ không tuần hoàn, nhỏ = rõ cao độ), rms */
    internal class Frame(@JvmField val f0: Float, @JvmField val ap: Float, @JvmField val rms: Float)

    internal class Params(fs: Double) {
        val W = (0.035 * fs).roundToInt()
        val H = (0.01 * fs).roundToInt()
        val minLag = (fs / 480).toInt()
        val maxLag = kotlin.math.ceil(fs / 65).toInt()
    }

    internal fun factor(sr: Int): Int = max(1, sr / 12000)

    internal fun downsample(x: FloatArray, sr: Int): Pair<FloatArray, Double> {
        val f = factor(sr); val n = x.size / f; val y = FloatArray(n)
        if (f == 1) { System.arraycopy(x, 0, y, 0, n); return y to sr.toDouble() }
        for (i in 0 until n) { var s = 0f; for (k in 0 until f) s += x[i * f + k]; y[i] = s / f }
        return y to sr.toDouble() / f
    }

    /** YIN cho một khung bắt đầu tại st (diff, cm: mảng nháp độ dài maxLag+1) */
    internal fun yinAt(x: FloatArray, st: Int, fs: Double, q: Params, diff: FloatArray, cm: FloatArray): Frame {
        val w = q.W; val minLag = q.minLag; val maxLag = q.maxLag
        var e = 0.0
        for (i in 0 until w) { val v = x[st + i]; e += v * v }
        for (tau in 1..maxLag) {
            var s = 0f; var j = st; val end = st + w; val o = tau
            while (j < end) { val v = x[j] - x[j + o]; s += v * v; j++ }
            diff[tau] = s
        }
        var run = 0.0; cm[0] = 1f
        for (tau in 1..maxLag) { run += diff[tau]; cm[tau] = if (run > 0) (diff[tau] * tau / run).toFloat() else 1f }
        var best = -1; var bv = 1f
        var tau = minLag
        while (tau <= maxLag) {
            if (cm[tau] < 0.15f) { while (tau + 1 <= maxLag && cm[tau + 1] < cm[tau]) tau++; best = tau; bv = cm[tau]; break }
            tau++
        }
        if (best < 0) for (t in minLag..maxLag) if (cm[t] < bv) { bv = cm[t]; best = t }
        var f0 = 0.0
        if (best > minLag && best < maxLag) {
            val a = cm[best - 1].toDouble(); val b = cm[best].toDouble(); val c = cm[best + 1].toDouble(); val den = a - 2 * b + c
            f0 = fs / (best + (if (den != 0.0) 0.5 * (a - c) / den else 0.0))
        }
        return Frame(f0.toFloat(), bv, sqrt(e / w).toFloat())
    }

    internal fun frames(samples: FloatArray, sr: Int): List<Frame> {
        val (x, fs) = downsample(samples, sr); val q = Params(fs)
        val diff = FloatArray(q.maxLag + 1); val cm = FloatArray(q.maxLag + 1)
        val out = ArrayList<Frame>(max(0, x.size / max(1, q.H)))
        var st = 0
        while (st + q.W + q.maxLag < x.size) { out.add(yinAt(x, st, fs, q, diff, cm)); st += q.H }
        return out
    }

    internal fun hzToSt(f0: Double): Double = 12 * ln(f0 / 100) / ln(2.0)

    /** Thời gian (ms) của khung thứ i khi đo cả bản ghi ở tần số mẫu sr */
    internal fun frameMs(i: Int, sr: Int): Float {
        val fs = sr.toDouble() / factor(sr); return (i * Params(fs).H / fs * 1000).toFloat()
    }

    /**
     * Đo cả bản ghi: mỗi 10 ms một điểm. Hữu thanh khi f0 trong 65–480 Hz, ap < 0,3 và rms > 12% rms lớn nhất
     * (như contour() của tone.js); nhảy quãng tám so với trung vị được sửa (±12) hoặc bỏ.
     */
    fun track(samples: FloatArray, sr: Int): List<PitchPoint> {
        val fr = frames(samples, sr)
        var maxR = 0f; for (f in fr) if (f.rms > maxR) maxR = f.rms
        val st = fr.map { f -> if (f.f0 >= 65 && f.f0 <= 480 && f.ap < 0.3f && f.rms > maxR * 0.12f) hzToSt(f.f0.toDouble()) else null }
        val med = median(st.filterNotNull())
        return st.mapIndexed { i, v -> PitchPoint(frameMs(i, sr), v?.let { octaveFix(it, med) }?.toFloat()) }
    }

    internal fun octaveFix(v: Double, ref: Double): Double? {
        if (abs(v - ref) <= 7) return v
        if (abs(v - 12 - ref) < 4) return v - 12
        if (abs(v + 12 - ref) < 4) return v + 12
        return null
    }

    /**
     * Làm sạch đường cao độ để vẽ/so: bỏ các đoạn hữu thanh ngắn hơn minRun điểm (tiếng lạ), trung vị trượt 5 điểm
     * trong từng đoạn hữu thanh. Thời gian giữ nguyên.
     */
    fun smooth(points: List<PitchPoint>, minRun: Int = 3): List<PitchPoint> {
        val out = points.toMutableList(); var i = 0
        while (i < points.size) {
            if (points[i].st == null) { i++; continue }
            var j = i; while (j < points.size && points[j].st != null) j++
            if (j - i < minRun) for (k in i until j) out[k] = PitchPoint(points[k].tMs, null)
            else {
                val v = DoubleArray(j - i) { points[i + it].st!!.toDouble() }
                for (k in v.indices) {
                    val a = max(0, k - 2); val b = min(v.size, k + 3)
                    out[i + k] = PitchPoint(points[i + k].tMs, median(v.slice(a until b)).toFloat())
                }
            }
            i = j
        }
        return out
    }

    /**
     * Đường cao độ mẫu từ bản đọc của TTS: đo, làm sạch, cắt về đoạn từ điểm hữu thanh đầu tới cuối,
     * dời thời gian để điểm hữu thanh đầu = 0 ms. durationMs = khoảng hữu thanh đó. null nếu < 5 điểm hữu thanh.
     */
    fun modelCurve(samples: FloatArray, sr: Int): ModelCurve? {
        val p = smooth(track(samples, sr))
        val a = p.indexOfFirst { it.st != null }; val b = p.indexOfLast { it.st != null }
        if (a < 0 || p.count { it.st != null } < 5) return null
        val t0 = p[a].tMs
        val pts = p.subList(a, b + 1).map { PitchPoint(it.tMs - t0, it.st) }
        return ModelCurve(pts, pts.last().tMs)
    }

    /**
     * Đo theo thời gian thực: đẩy từng khối mẫu vào, nhận các điểm MỚI (mỗi 10 ms một điểm, thời gian tính từ mẫu
     * đầu tiên đã đẩy vào). Hữu thanh khi rms > max(0,004; 15% rms lớn nhất tới lúc đó); nhảy quãng tám so với điểm
     * trước được sửa hoặc bỏ (port live() của tone.js). Chi phí ~W·maxLag phép nhân mỗi 10 ms, chạy được trên luồng âm thanh.
     */
    class Live(sr: Int) {
        private val f = factor(sr)
        private val fs = sr.toDouble() / f
        private val q = Params(fs)
        private val diff = FloatArray(q.maxLag + 1)
        private val cm = FloatArray(q.maxLag + 1)
        private val rem = FloatArray(f); private var remN = 0
        private var buf = FloatArray(4 * (q.W + q.maxLag) + 4096); private var bufN = 0
        private var base = 0L; private var pos = 0L
        private var maxR = 0f; private var prev: Double? = null

        fun push(block: FloatArray): List<PitchPoint> {
            // hạ mẫu (gộp phần dư của khối trước)
            val total = remN + block.size; val n = total / f
            if (bufN + n > buf.size) buf = buf.copyOf(max(buf.size * 2, bufN + n + 1024))
            for (i in 0 until n) {
                var s = 0f
                for (k in 0 until f) { val idx = i * f + k; s += if (idx < remN) rem[idx] else block[idx - remN] }
                buf[bufN++] = s / f
            }
            val src = n * f
            val left = total - src; val r2 = FloatArray(left)
            for (k in 0 until left) { val idx = src + k; r2[k] = if (idx < remN) rem[idx] else block[idx - remN] }
            for (k in 0 until left) rem[k] = r2[k]; remN = left

            val out = ArrayList<PitchPoint>(n / max(1, q.H) + 1)
            while ((pos - base).toInt() + q.W + q.maxLag <= bufN) {
                val fr = yinAt(buf, (pos - base).toInt(), fs, q, diff, cm)
                if (fr.rms > maxR) maxR = fr.rms
                var st: Double? = null
                if (fr.f0 >= 65 && fr.f0 <= 480 && fr.ap < 0.3f && fr.rms > max(0.004f, maxR * 0.15f)) {
                    st = hzToSt(fr.f0.toDouble())
                    val p = prev
                    if (p != null && abs(st - p) > 7) st = if (abs(st - 12 - p) < 4) st - 12 else if (abs(st + 12 - p) < 4) st + 12 else null
                }
                prev = st
                out.add(PitchPoint((pos / fs * 1000).toFloat(), st?.toFloat()))
                pos += q.H
            }
            val drop = (pos - base).toInt()
            if (drop > 0) { System.arraycopy(buf, drop, buf, 0, bufN - drop); bufN -= drop; base += drop }
            return out
        }
    }
}

internal fun median(a: List<Double>): Double { if (a.isEmpty()) return 0.0; val b = a.sorted(); return b[b.size shr 1] }

/** Chấm thanh điệu cho từ một âm tiết (port analyze/grade/near/feedback của tone.js, giữ nguyên tham số đã tinh chỉnh) */
object ToneAnalyzer {
    val NAME: Map<Int, String> = mapOf(1 to "thanh 1 (cao, phẳng)", 2 to "thanh 2 (đi lên)", 3 to "thanh 3 (trầm xuống)", 4 to "thanh 4 (rơi mạnh)")
    /** Độ cao trung bình của từng thanh so với giọng thường (nửa cung) */
    val LEVEL: Map<Int, Float> = mapOf(1 to 3f, 2 to 1f, 3 to -2.5f, 4 to 0.5f)

    /** Đường cao độ đã làm sạch của đoạn hữu thanh dài nhất (nửa cung so với 100 Hz, mỗi điểm 10 ms) */
    internal class Contour(val st: DoubleArray, val ms: Int)

    private fun center(t: DoubleArray): DoubleArray { val m = t.average(); return DoubleArray(t.size) { t[it] - m } }
    private val TPL1 = center(doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0))
    private val TPL2 = center(doubleArrayOf(-2.0, -2.2, -2.0, -1.4, -0.6, 0.4, 1.4, 2.4, 3.2, 3.8))
    private val TPL3 = center(doubleArrayOf(-0.5, -1.5, -2.5, -3.2, -3.6, -3.6, -3.0, -1.8, -0.4, 1.0))
    /** thanh 3 nửa (Đài Loan hay đọc trầm xuống, không lên lại) */
    private val TPL3B = center(doubleArrayOf(0.0, -0.6, -1.2, -1.8, -2.3, -2.7, -3.0, -3.2, -3.3, -3.3))
    private val TPL4 = center(doubleArrayOf(3.0, 2.8, 2.3, 1.6, 0.6, -0.6, -2.0, -3.4, -4.8, -6.0))
    private const val K3B = 5

    private fun tpl(k: Int): DoubleArray = when (k) { 1 -> TPL1; 2 -> TPL2; 3 -> TPL3; 4 -> TPL4; K3B -> TPL3B; else -> TPL1 }

    /** Mẫu hình dạng 10 điểm (đã trừ trung bình) */
    fun template(tone: Int): FloatArray = FloatArray(10) { tpl(tone)[it].toFloat() }
    /** Mẫu thanh 3 nửa (trầm xuống, không lên lại), 10 điểm đã trừ trung bình */
    fun templateHalfThird(): FloatArray = FloatArray(10) { TPL3B[it].toFloat() }

    internal fun contour(frames: List<PitchTracker.Frame>): Contour? {
        var maxR = 0f; for (f in frames) if (f.rms > maxR) maxR = f.rms
        val voiced = BooleanArray(frames.size) { val f = frames[it]; f.f0 >= 65 && f.f0 <= 480 && f.ap < 0.3f && f.rms > maxR * 0.12f }
        var bestS = -1; var bestL = 0; var s = -1; var gap = 0
        for (i in 0..voiced.size) {
            if (i < voiced.size && voiced[i]) { if (s < 0) s = i; gap = 0 }
            else if (s >= 0) {
                gap++
                if (gap > 4 || i == voiced.size) { val e = i - gap + 1; if (e - s > bestL) { bestL = e - s; bestS = s }; s = -1; gap = 0 }
            }
        }
        if (bestL < 10) return null
        val seg = arrayOfNulls<Double>(bestL)
        for (k in 0 until bestL) seg[k] = if (voiced[bestS + k]) PitchTracker.hzToSt(frames[bestS + k].f0.toDouble()) else null
        val med = median(seg.filterNotNull())
        for (k in seg.indices) { val v = seg[k] ?: continue; seg[k] = PitchTracker.octaveFix(v, med) }
        // nội suy chỗ trống
        var last: Double? = null
        for (i in seg.indices) {
            if (seg[i] == null) {
                var nx: Double? = null
                for (k in i + 1 until seg.size) if (seg[k] != null) { nx = seg[k]; break }
                seg[i] = if (last != null && nx != null) (last + nx) / 2 else (last ?: nx)
            }
            last = seg[i]
        }
        val full = DoubleArray(seg.size) { seg[it] ?: 0.0 }
        // trung vị trượt 5 điểm
        val sm = DoubleArray(full.size) { j -> median(full.slice(max(0, j - 2) until min(full.size, j + 3))) }
        // bỏ 8% đầu và cuối (lúc bật âm và tắt âm cao độ dao động)
        val cut = (sm.size * 0.08).toInt()
        val st = sm.copyOfRange(cut, sm.size - cut)
        return Contour(st, st.size * 10)
    }

    internal fun resample(a: DoubleArray, n: Int): DoubleArray = DoubleArray(n) { i ->
        val s = i * a.size / n; val e = max(s + 1, (i + 1) * a.size / n)
        var t = 0.0; for (k in s until e) t += a[k]; t / (e - s)
    }

    /** ref: độ cao giọng thường của người học (nửa cung, = Store.s.pitch.mean, null nếu chưa đủ 6 lần đo) */
    fun analyze(samples: FloatArray, sr: Int, ref: Float?): ToneResult? {
        val c = contour(PitchTracker.frames(samples, sr)) ?: return null
        return analyzeContour(c, ref)
    }

    internal fun analyzeContour(c: Contour, ref: Float?): ToneResult {
        val pts = resample(c.st, 10); val mean = pts.average(); val shape = DoubleArray(10) { pts[it] - mean }
        val dist = HashMap<Int, Double>()
        // co giãn mẫu theo biên độ giọng (người nói hẹp giọng vẫn được nhận đúng hướng), phạt nhẹ khi phải co nhỏ
        for (k in intArrayOf(1, 2, 3, K3B, 4)) {
            val t = tpl(k); var tt = 0.0; var st = 0.0
            for (i in 0 until 10) { tt += t[i] * t[i]; st += shape[i] * t[i] }
            val a = if (tt != 0.0) max(0.55, min(1.6, st / tt)) else 1.0
            var s = 0.0
            for (i in 0 until 10) { val dd = shape[i] - a * t[i]; s += dd * dd }
            dist[k] = sqrt(s / 10) + (if (a < 1) (1 - a) * 0.4 else 0.0)
        }
        // thanh 1 phải phẳng; thanh 3 nửa rơi chậm dần, rơi nhanh dần ở cuối là kiểu thanh 4
        val rg = pts.max() - pts.min(); val early = pts[0] - pts[3]; val late = pts[6] - pts[9]
        dist[1] = dist[1]!! + max(0.0, rg - 1.5) * 0.3
        dist[K3B] = dist[K3B]!! + max(0.0, late - early) * 0.3
        // độ cao so với giọng thường: thanh 1 phải cao, thanh 3 phải thấp
        val rel = ref?.let { mean - it }
        if (rel != null) {
            if (rel < 0) dist[1] = dist[1]!! + -rel * 0.35
            if (rel > 1.5) { dist[3] = dist[3]!! + (rel - 1.5) * 0.3; dist[K3B] = dist[K3B]!! + (rel - 1.5) * 0.3 }
        }
        val d = mapOf(1 to dist[1]!!.toFloat(), 2 to dist[2]!!.toFloat(), 3 to min(dist[3]!!, dist[K3B]!!).toFloat(), 4 to dist[4]!!.toFloat())
        var tone = 1; for (k in 2..4) if (d[k]!! < d[tone]!!) tone = k
        return ToneResult(tone, d, FloatArray(10) { pts[it].toFloat() }, mean.toFloat(), rel?.toFloat(), rg.toFloat(), c.ms)
    }

    /** gần đúng: đúng hướng nhưng chưa rõ (lên chưa đủ, rơi chưa đủ mạnh) → vẫn đạt 70, kèm lời sửa */
    fun near(r: ToneResult, target: Int): Boolean {
        if (r.tone == target || r.dist[target]!! - r.dist[r.tone]!! > 0.35f) return false
        val p = r.pts; val mn = p.min(); val at = p.indexOfFirst { it == mn } / 9f; val rg = p.max() - mn
        return when (target) {
            1 -> rg < 2
            2 -> p[9] - p[0] >= 1.5f && at < 0.5f
            3 -> p[0] - mn >= 1.5f && at > 0.2f && p[6] - p[9] < 1.2f
            else -> p[0] - p[9] >= 2.5f && at > 0.6f
        }
    }

    /** Điểm 0–100: đúng thanh ≥ 75, gần đúng = 70, sai ≤ 65 */
    fun grade(r: ToneResult, target: Int): Int {
        if (r.tone == target) return max(75, min(100, (100 - max(0f, r.dist[target]!! - 0.9f) * 15).roundToInt()))
        if (near(r, target)) return 70
        return max(20, min(65, (68 - (r.dist[target]!! - r.dist[r.tone]!!) * 18).roundToInt()))
    }

    private val FIX = mapOf(
        "1-2" to "Giọng đang đi lên. Thanh 1 giữ cao và phẳng như hát một nốt dài.",
        "1-3" to "Giọng đang trầm xuống, chưa đủ cao. Nâng giọng lên cao hơn ngang tiếng Việt và giữ phẳng.",
        "1-4" to "Giọng đang rơi xuống ở cuối. Giữ nguyên độ cao tới hết âm.",
        "2-1" to "Chưa đi lên đủ. Bắt đầu ở giữa rồi kéo lên như hỏi lại \"hả?\".",
        "2-3" to "Đang xuống rồi mới lên. Bắt đầu cao hơn một chút và đi lên thẳng.",
        "2-4" to "Giọng đang rơi. Thanh 2 phải đi lên như dấu sắc.",
        "3-1" to "Giọng đang phẳng. Thanh 3 hạ thấp, trầm xuống (hơi khàn), như dấu hỏi tiếng Việt nhưng thấp hơn.",
        "3-2" to "Giọng đang đi lên luôn (giống thanh 2). Thanh 3 phải trầm xuống trước.",
        "3-4" to "Bắt đầu quá cao và rơi mạnh (giống thanh 4). Thanh 3 bắt đầu thấp, trầm xuống.",
        "4-1" to "Chưa rơi. Bắt đầu cao rồi rơi mạnh, dứt khoát như quát \"Đi!\".",
        "4-2" to "Giọng đang đi lên. Thanh 4 phải rơi từ cao xuống thấp.",
        "4-3" to "Rơi chưa đủ mạnh hoặc bắt đầu chưa đủ cao. Bắt đầu thật cao, rơi một mạch xuống đáy.",
    )

    /** Lời nhận xét tiếng Việt */
    fun feedback(r: ToneResult, target: Int): String {
        if (r.tone == target) {
            if (target == 1 && r.rel != null && r.rel < 0.5f) return "Đúng hình thanh 1, nhưng chưa đủ cao so với giọng thường của bạn. Nâng cao hơn nữa."
            if (target == 4 && r.range < 4) return "Đúng hướng rơi. Rơi mạnh và sâu hơn nữa cho rõ."
            return "Đúng ${NAME[target]}."
        }
        val fix = FIX["$target-${r.tone}"] ?: ""
        if (near(r, target)) return "Gần đúng ${NAME[target]} (đạt), nhưng còn hơi giống ${NAME[r.tone]}. $fix"
        return "Máy nghe ra ${NAME[r.tone]}. $fix"
    }

    /**
     * Cập nhật độ cao giọng thường (như bản web: trung bình trượt tối đa 30 lần đo). Gọi sau mỗi lần analyze thành công:
     * `ToneAnalyzer.learnVoice(Store.s.pitch, r.mean); Store.changed()`.
     */
    fun learnVoice(pitch: app.hoctienghoa.dailoan.state.PitchRef, mean: Float) {
        if (pitch.n >= 30) { pitch.sum *= 29f / 30f; pitch.n = 29 }
        pitch.sum += mean; pitch.n++
    }
}

sealed interface RecEvent {
    /** Micro đã mở và đã đo xong tiếng ồn nền (~0,2 s): báo người học "đọc ngay" */
    data object Started : RecEvent
    /** Độ to (rms 0..1) của khối 50 ms vừa ghi, ~20 lần/giây */
    data class Level(val rms: Float) : RecEvent
    /**
     * Các điểm cao độ MỚI kể từ sự kiện Pitch trước (tăng dần, không lặp lại): người dùng tự nối vào danh sách.
     * Thời gian tính từ đầu bản ghi (cùng gốc với Done.samples), mỗi 10 ms một điểm; st = nửa cung so với 100 Hz.
     */
    data class Pitch(val points: List<PitchPoint>) : RecEvent
    /** Lần đầu nghe thấy tiếng nói */
    data object Voice : RecEvent
    /** wav: bản ghi đã lưu (cacheDir/rec/last.wav, đã chuẩn hóa độ to) để nghe lại; bị ghi đè ở lần ghi sau */
    data class Done(val samples: FloatArray, val sr: Int, val noVoice: Boolean, val wav: File?) : RecEvent
    data class Error(val message: String) : RecEvent
}

/** Đọc/ghi WAV PCM */
object Wav {
    /** Ghi WAV 16-bit mono. normalize: đưa đỉnh về 0,9 (tăng tối đa ×8) như bản web để nghe lại rõ */
    fun write(f: File, samples: FloatArray, sr: Int) = write(f, samples, sr, false)

    fun write(f: File, samples: FloatArray, sr: Int, normalize: Boolean) {
        var g = 1f
        if (normalize) { var peak = 0f; for (v in samples) peak = max(peak, abs(v)); if (peak > 0) g = min(8f, 0.9f / peak) }
        val n = samples.size
        val bb = ByteBuffer.allocate(44 + n * 2).order(ByteOrder.LITTLE_ENDIAN)
        bb.put("RIFF".toByteArray()); bb.putInt(36 + n * 2); bb.put("WAVE".toByteArray())
        bb.put("fmt ".toByteArray()); bb.putInt(16); bb.putShort(1); bb.putShort(1); bb.putInt(sr); bb.putInt(sr * 2); bb.putShort(2); bb.putShort(16)
        bb.put("data".toByteArray()); bb.putInt(n * 2)
        for (v in samples) bb.putShort((max(-1f, min(1f, v * g)) * 32767).toInt().toShort())
        f.parentFile?.mkdirs()
        f.writeBytes(bb.array())
    }

    /**
     * Đọc WAV (PCM 8/16/24/32-bit, float 32/64, WAVE_FORMAT_EXTENSIBLE), trộn về mono, trả (mẫu −1..1, tần số mẫu).
     * Bỏ qua các khối lạ (LIST, fact...), chịu được kích thước khối data = 0 hoặc 0xFFFFFFFF (TTS ghi kiểu luồng).
     * Ném IllegalArgumentException nếu không phải WAV PCM.
     */
    fun read(f: File): Pair<FloatArray, Int> = decode(f.readBytes())

    fun decode(b: ByteArray): Pair<FloatArray, Int> {
        require(b.size >= 12 && String(b, 0, 4, Charsets.US_ASCII).let { it == "RIFF" || it == "RIFX" } && String(b, 8, 4, Charsets.US_ASCII) == "WAVE") { "Không phải tệp WAV" }
        val bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN)
        var p = 12; var fmt = -1; var ch = 1; var sr = 0; var bits = 16
        var dataOff = -1; var dataLen = 0
        while (p + 8 <= b.size) {
            val id = String(b, p, 4, Charsets.US_ASCII); val len = bb.getInt(p + 4).toLong() and 0xFFFFFFFFL
            val body = p + 8
            if (id == "fmt " && body + 16 <= b.size) {
                fmt = bb.getShort(body).toInt() and 0xFFFF; ch = max(1, bb.getShort(body + 2).toInt() and 0xFFFF)
                sr = bb.getInt(body + 4); bits = bb.getShort(body + 14).toInt() and 0xFFFF
                if (fmt == 0xFFFE && len >= 26 && body + 26 <= b.size) fmt = bb.getShort(body + 24).toInt() and 0xFFFF
            } else if (id == "data") {
                dataOff = body
                dataLen = if (len == 0L || body + len > b.size) b.size - body else len.toInt()
                break
            }
            if (len > b.size) break
            p = body + len.toInt() + (len.toInt() and 1)
        }
        require(fmt >= 0 && dataOff >= 0 && sr > 0) { "WAV thiếu khối fmt/data" }
        require(fmt == 1 || fmt == 3) { "WAV không phải PCM (định dạng $fmt)" }
        val bps = bits / 8; require(bps in 1..8) { "Số bit lạ: $bits" }
        val frames = dataLen / (bps * ch); val out = FloatArray(frames)
        for (i in 0 until frames) {
            var s = 0.0
            for (c in 0 until ch) {
                val o = dataOff + (i * ch + c) * bps
                s += when {
                    fmt == 3 && bps == 4 -> bb.getFloat(o).toDouble()
                    fmt == 3 && bps == 8 -> bb.getDouble(o)
                    bps == 1 -> ((b[o].toInt() and 0xFF) - 128) / 128.0
                    bps == 2 -> bb.getShort(o) / 32768.0
                    bps == 3 -> (((b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8) or (b[o + 2].toInt() shl 16))) / 8388608.0
                    bps == 4 -> bb.getInt(o) / 2147483648.0
                    else -> 0.0
                }
            }
            out[i] = (s / ch).toFloat()
        }
        return out to sr
    }
}

/**
 * Đường cao độ mẫu do giọng đọc máy (TTS) đọc. points: mỗi 10 ms, đã làm mượt, t = 0 ở điểm hữu thanh đầu tiên,
 * kết thúc ở điểm hữu thanh cuối; durationMs = độ dài đoạn hữu thanh đó. st: nửa cung so với 100 Hz.
 */
data class ModelCurve(val points: List<PitchPoint>, val durationMs: Float)

object ContourCompare {
    /** Số điểm hữu thanh tối thiểu để so (dưới mức này similarity = 0) */
    const val MIN_VOICED = 5
    private const val N = 50
    /** r cho 50 điểm (khoảng cách DTW bằng ~0,83 lần độ dao động: kiểu phẳng so với có lên xuống) */
    private const val R50 = 0.83
    private val SCALES = doubleArrayOf(0.6, 0.8, 1.0, 1.25, 1.5)

    /**
     * So hình dạng đường cao độ của người học với mẫu (căn thời gian bằng DTW, bỏ chênh lệch độ cao giọng). 0–100.
     * Cả hai được chuẩn hóa (normalize, trừ trung bình), cho phép co giãn biên độ người học ×0,6–1,5; khoảng cách DTW
     * (trung bình |chênh lệch| nửa cung, bước đối xứng có ràng buộc độ dốc ½–2) chia cho độ dao động của đường lớn hơn (sau co giãn)
     * (tối thiểu 0,5 nửa cung) được r, rồi đổi ra điểm 100/(1+(r/0,83)²): khớp ≈ 85–100, phẳng so với có lên xuống ≈ 40–60, ngược chiều < 40.
     */
    fun similarity(user: List<PitchPoint>, model: ModelCurve): Int {
        if (user.count { it.st != null } < MIN_VOICED || model.points.count { it.st != null } < MIN_VOICED) return 0
        val u = normalize(user, N); val mf = normalize(model.points, N); val m = DoubleArray(N) { mf[it].toDouble() }
        val su = u.sumOf { abs(it.toDouble()) } / N; val sm = m.sumOf { abs(it) } / N
        var r = Double.MAX_VALUE
        val us = DoubleArray(N)
        for (a in SCALES) { for (i in 0 until N) us[i] = u[i] * a; r = min(r, dtw(us, m) / max(0.5, max(a * su, sm))) }
        val q = r / R50
        return (100 / (1 + q * q)).roundToInt().coerceIn(0, 100)
    }

    /**
     * DTW đối xứng (Sakoe–Chiba, P = 1: các bước (1,1), (1,2), (2,1) nên độ dốc trong ½–2), chi phí |x−y|,
     * chuẩn hóa theo N+M → trung bình chênh lệch theo nửa cung.
     */
    internal fun dtw(x: DoubleArray, y: DoubleArray): Double {
        val n = x.size; val m = y.size; val inf = Double.MAX_VALUE / 4
        val g = Array(n) { DoubleArray(m) { inf } }
        fun d(i: Int, j: Int) = abs(x[i] - y[j])
        for (i in 0 until n) for (j in 0 until m) {
            if (i == 0 && j == 0) { g[0][0] = 2 * d(0, 0); continue }
            var v = inf
            if (i >= 1 && j >= 1) v = min(v, g[i - 1][j - 1] + 2 * d(i, j))
            if (i >= 1 && j >= 2) v = min(v, g[i - 1][j - 2] + 2 * d(i, j - 1) + d(i, j))
            if (i >= 2 && j >= 1) v = min(v, g[i - 2][j - 1] + 2 * d(i - 1, j) + d(i, j))
            g[i][j] = v
        }
        return g[n - 1][m - 1] / (n + m)
    }

    /**
     * Cắt phần hữu thanh, đưa về độ dài n điểm (để vẽ chồng). Bỏ tiếng lạ ngắn và làm mượt (PitchTracker.smooth),
     * lấy từ điểm hữu thanh đầu tới cuối, nội suy tuyến tính theo thời gian qua chỗ trống, rồi trừ trung bình
     * (kết quả không phụ thuộc giọng cao/thấp). Không có điểm hữu thanh → toàn 0.
     */
    fun normalize(points: List<PitchPoint>, n: Int = 60): FloatArray {
        val v = PitchTracker.smooth(points).filter { it.st != null }.ifEmpty { points.filter { it.st != null } }
        val out = FloatArray(n)
        if (v.isEmpty() || n <= 0) return out
        val t0 = v.first().tMs.toDouble(); val t1 = v.last().tMs.toDouble()
        var k = 0
        for (i in 0 until n) {
            val t = if (n == 1 || t1 <= t0) t0 else t0 + (t1 - t0) * i / (n - 1)
            while (k + 1 < v.size && v[k + 1].tMs < t) k++
            val a = v[k]; val b = v[min(k + 1, v.size - 1)]
            val span = (b.tMs - a.tMs).toDouble()
            out[i] = if (span <= 0) a.st!! else (a.st!! + (b.st!! - a.st) * ((t - a.tMs) / span).coerceIn(0.0, 1.0)).toFloat()
        }
        val mean = out.average().toFloat()
        for (i in 0 until n) out[i] -= mean
        return out
    }
}
