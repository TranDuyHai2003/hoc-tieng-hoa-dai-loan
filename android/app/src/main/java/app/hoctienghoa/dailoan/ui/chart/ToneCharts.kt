package app.hoctienghoa.dailoan.ui.chart

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.core.audio.ContourCompare
import app.hoctienghoa.dailoan.core.audio.ModelCurve
import app.hoctienghoa.dailoan.core.audio.PitchPoint
import app.hoctienghoa.dailoan.core.audio.ToneAnalyzer
import app.hoctienghoa.dailoan.core.audio.ToneResult
import app.hoctienghoa.dailoan.core.feedback.SegMark
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlin.math.max
import kotlin.math.min

/* [Agent C] Đồ thị cao độ vẽ bằng Compose Canvas.
   Trục dọc: nửa cung so với giọng thường của người học (Store.s.pitch); 5 vạch mờ là 5 mức cao độ Chao (1 thấp … 5 cao),
   mỗi mức ~2 nửa cung, mức 3 = giọng thường. Mẫu: nét đứt màu colors.model; giọng người học: nét liền màu colors.user. */

/** Nửa cung của mức Chao k (1..5) so với giọng thường */
fun chaoLevelSt(k: Int): Float = (k - 3) * 2f

/* ---------- mẫu thanh dự phòng (giống tone.js) nếu ToneAnalyzer.template chưa sẵn sàng ---------- */
private val TPL_RAW: Map<Int, FloatArray> = mapOf(
    1 to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
    2 to floatArrayOf(-2f, -2.2f, -2f, -1.4f, -0.6f, 0.4f, 1.4f, 2.4f, 3.2f, 3.8f),
    3 to floatArrayOf(-0.5f, -1.5f, -2.5f, -3.2f, -3.6f, -3.6f, -3f, -1.8f, -0.4f, 1f),
    /* 6 = thanh 3 nửa (Đài Loan hay đọc trầm xuống, không lên lại) */
    6 to floatArrayOf(0f, -0.6f, -1.2f, -1.8f, -2.3f, -2.7f, -3f, -3.2f, -3.3f, -3.3f),
    4 to floatArrayOf(3f, 2.8f, 2.3f, 1.6f, 0.6f, -0.6f, -2f, -3.4f, -4.8f, -6f),
)

private fun centered(a: FloatArray): FloatArray { val m = a.average().toFloat(); return FloatArray(a.size) { a[it] - m } }

/** Mẫu hình dạng 10 điểm (đã trừ trung bình) của thanh 1..4; 6 = thanh 3 nửa; 5 = thanh nhẹ (ngắn, phẳng) */
fun toneTemplate(tone: Int): FloatArray = when (tone) {
    in 1..4 -> runCatching { ToneAnalyzer.template(tone) }.getOrNull()?.takeIf { it.size >= 2 } ?: centered(TPL_RAW.getValue(tone))
    6 -> centered(TPL_RAW.getValue(6))
    else -> FloatArray(4) { -it * 0.3f }
}

/** Độ cao trung bình của thanh so với giọng thường (nửa cung). 5 = thanh nhẹ, 6 = thanh 3 nửa */
fun toneLevel(tone: Int): Float = when (tone) {
    in 1..4 -> runCatching { ToneAnalyzer.LEVEL[tone] }.getOrNull() ?: floatArrayOf(3f, 1f, -2.5f, 0.5f)[tone - 1]
    6 -> -3.5f
    else -> -1f
}

/* ---------- công cụ vẽ ---------- */
private class Frame(val left: Float, val top: Float, val right: Float, val bottom: Float, val lo: Float, val hi: Float) {
    fun y(v: Float): Float = bottom - (v.coerceIn(lo, hi) - lo) / (hi - lo) * (bottom - top)
}

/** Đường cong mượt đi qua các điểm (trung điểm + bezier bậc 2) */
private fun smoothPath(pts: List<Offset>): Path {
    val p = Path()
    if (pts.isEmpty()) return p
    p.moveTo(pts[0].x, pts[0].y)
    if (pts.size == 1) { p.lineTo(pts[0].x + 0.1f, pts[0].y); return p }
    for (i in 1 until pts.size) {
        val a = pts[i - 1]; val b = pts[i]
        if (i == 1) { p.lineTo((a.x + b.x) / 2, (a.y + b.y) / 2); continue }
        p.quadraticTo(a.x, a.y, (a.x + b.x) / 2, (a.y + b.y) / 2)
    }
    p.lineTo(pts.last().x, pts.last().y)
    return p
}

private val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))

/** Vạch mờ 5 mức Chao, ghi số 1..5 bên trái */
private fun DrawScope.chaoGrid(f: Frame, center: Float, grid: Color, label: Color, tm: TextMeasurer) {
    val st = TextStyle(fontSize = 10.sp, color = label)
    for (k in 1..5) {
        val v = center + chaoLevelSt(k)
        if (v < f.lo || v > f.hi) continue
        val y = f.y(v)
        drawLine(grid, Offset(f.left, y), Offset(f.right, y), strokeWidth = if (k == 3) 1.6f else 1f)
        val r = tm.measure(k.toString(), st)
        drawText(r, topLeft = Offset(f.left - r.size.width - 4f, y - r.size.height / 2f))
    }
}

/** Tô vùng có vấn đề (SegMark: from..to theo 0..1 của trục thời gian đã căn) và mũi tên hướng cần sửa: ↑ nâng lên (đang thấp), ↓ hạ xuống (đang cao) */
private fun DrawScope.segMarks(marks: List<SegMark>, f: Frame, x: (Float) -> Float, low: Color, high: Color, tm: TextMeasurer) {
    marks.forEach { mk ->
        if (mk.dir == 0 || mk.to <= mk.from) return@forEach
        val col = if (mk.dir < 0) low else high
        val whole = mk.from <= 0.001f && mk.to >= 0.999f
        val x0 = x(mk.from); val x1 = x(mk.to)
        drawRect(col.copy(alpha = if (whole) 0.07f else 0.16f), topLeft = Offset(x0, f.top), size = androidx.compose.ui.geometry.Size(x1 - x0, f.bottom - f.top))
        if (!whole) {
            val r = tm.measure(if (mk.dir < 0) "↑" else "↓", TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = col))
            val y = if (mk.dir < 0) f.bottom - r.size.height - 2f else f.top + 2f
            drawText(r, topLeft = Offset((x0 + x1) / 2f - r.size.width / 2f, y))
        }
    }
}

private fun median(a: List<Float>): Float = if (a.isEmpty()) 0f else a.sorted()[a.size / 2]

/** Các điểm hữu thanh của đường mẫu: (ms từ điểm hữu thanh đầu, nửa cung) */
private fun voicedModel(model: ModelCurve?): List<Pair<Float, Float>> {
    val v = model?.points?.filter { it.st != null } ?: return emptyList()
    if (v.size < 4) return emptyList()
    val t0 = v.first().tMs
    return v.map { (it.tMs - t0) to it.st!! }
}

@Composable
private fun chartColors(): Triple<Color, Color, Color> {
    val on = MaterialTheme.colorScheme.onSurfaceVariant
    return Triple(on.copy(alpha = 0.16f), on.copy(alpha = 0.7f), on)
}

/** Chú thích dưới đồ thị: – – mẫu · ── giọng bạn (thêm phần extra nếu có) */
@Composable
fun ChartLegend(modelLabel: String = "mẫu", userLabel: String = "giọng bạn", extra: String? = null, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Canvas(Modifier.width(26.dp).height(8.dp)) { drawLine(c.model, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))) }
            Text(modelLabel, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Canvas(Modifier.width(26.dp).height(8.dp)) { drawLine(c.user, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = 5f, cap = StrokeCap.Round) }
            Text(userLabel, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (extra != null) Text(extra, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * Thời gian thực: đường giọng đang đọc (liền) trên đường mẫu (đứt): mẫu TTS nếu có, nếu không thì mẫu hình thanh targetTone (0 = không có).
 * - 1 âm tiết (targetTone 1..4): cửa sổ thời gian cố định windowMs (mặc định 1,5 s, nới ra nếu đọc dài hơn); mẫu trải theo độ dài bạn đang đọc
 *   (tối thiểu 0,5 s), đặt ở độ cao của thanh (ref + LEVEL) để thấy thanh 1 phải cao, thanh 3 phải thấp.
 * - Câu (targetTone 0): mẫu TTS giữ đúng nhịp thời gian thật, đặt trùng độ cao giọng thường; cửa sổ lớn dần theo mẫu và giọng đọc.
 * ref: giọng thường (nửa cung so với 100 Hz); null thì lấy trung vị giọng đang đọc.
 */
@Composable
fun LiveToneChart(
    user: List<PitchPoint>, model: ModelCurve?, targetTone: Int, ref: Float?, modifier: Modifier = Modifier,
    windowMs: Float = 1500f, height: androidx.compose.ui.unit.Dp = 160.dp, hint: String = "Bắt đầu đọc…",
) {
    val colors = AppTheme.colors
    val (grid, label, onSurf) = chartColors()
    val tm = rememberTextMeasurer()
    val single = targetTone in 1..4
    val voiced = user.filter { it.st != null }
    val t0 = voiced.firstOrNull()?.tMs ?: (user.lastOrNull()?.tMs ?: 0f)
    val tEnd = voiced.lastOrNull()?.tMs ?: t0
    val mv = remember(model) { voicedModel(model) }
    val modelDur = mv.lastOrNull()?.first ?: 0f
    val center: Float? = ref ?: if (voiced.isNotEmpty()) median(voiced.map { it.st!! }) else null
    val userMean: Float? = if (voiced.isNotEmpty()) voiced.map { it.st!! }.average().toFloat() else null
    val spanTarget = if (single) max(windowMs, tEnd - t0 + 300f) else maxOf(1500f, modelDur * 1.1f + 300f, tEnd - t0 + 300f)
    val span by animateFloatAsState(spanTarget, tween(250), label = "span")
    val mid by animateFloatAsState(center ?: 0f, tween(300), label = "mid")
    val modelOff: Float = if (single) (ref?.plus(toneLevel(targetTone)) ?: userMean ?: (mid + toneLevel(targetTone))) else (ref ?: userMean ?: mid)
    val off by animateFloatAsState(modelOff, tween(300), label = "off")
    val tpl = remember(targetTone) { if (single) toneTemplate(targetTone) else null }
    val modelMean = if (mv.isNotEmpty()) mv.map { it.second }.average().toFloat() else 0f

    Canvas(modifier.fillMaxWidth().height(height)) {
        val f = Frame(16.dp.toPx(), 8f, size.width - 8f, size.height - 8f, mid - 9f, mid + 9f)
        val x0 = t0 - 120f
        fun X(t: Float) = f.left + (t - x0) / span * (f.right - f.left)
        chaoGrid(f, mid, grid, label, tm)
        /* mẫu */
        val modelPts: List<Offset> = when {
            single && mv.isNotEmpty() -> {
                val dur = max(500f, tEnd - t0); val md = max(1f, modelDur)
                mv.map { (t, st) -> Offset(X(t0 + t / md * dur), f.y(off + st - modelMean)) }
            }
            single && tpl != null -> {
                val dur = max(500f, tEnd - t0)
                tpl.indices.map { i -> Offset(X(t0 + i.toFloat() / (tpl.size - 1) * dur), f.y(off + tpl[i])) }
            }
            mv.isNotEmpty() -> mv.map { (t, st) -> Offset(X(t0 + t), f.y(off + st - modelMean)) }
            else -> emptyList()
        }
        if (modelPts.isNotEmpty() && (center != null || voiced.isEmpty())) {
            if (!single) {
                /* câu: vẽ mẫu thành từng đoạn theo chỗ ngắt hữu thanh để không nối qua phụ âm vô thanh */
                var seg = ArrayList<Offset>(); var lastT = -1f
                mv.forEachIndexed { i, (t, _) ->
                    if (lastT >= 0 && t - lastT > 60f && seg.size > 1) { drawPath(smoothPath(seg), colors.model, style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash)); seg = ArrayList() }
                    seg += modelPts[i]; lastT = t
                }
                if (seg.size > 1) drawPath(smoothPath(seg), colors.model, style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
            } else drawPath(smoothPath(modelPts), colors.model, style = Stroke(11f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
        }
        /* giọng người học: các đoạn hữu thanh liên tiếp */
        var seg = ArrayList<Offset>()
        fun flush() { if (seg.size > 1) drawPath(smoothPath(seg), colors.user, style = Stroke(8f, cap = StrokeCap.Round, join = StrokeJoin.Round)); seg = ArrayList() }
        user.forEach { p -> if (p.st == null) flush() else seg += Offset(X(p.tMs), f.y(p.st)) }
        flush()
        val lp = voiced.lastOrNull()
        if (lp != null) {
            val c = Offset(X(lp.tMs), f.y(lp.st!!))
            drawCircle(colors.user.copy(alpha = 0.25f), 16f, c); drawCircle(colors.user, 9f, c)
        } else {
            val r = tm.measure(hint, TextStyle(fontSize = 13.sp, color = onSurf))
            drawText(r, topLeft = Offset(f.left + 8f, f.top + 4f))
        }
    }
}

/**
 * Sau khi chấm (1 âm tiết): hình dạng 10 điểm của người học (liền) so với mẫu thanh (đứt), trục dọc theo giọng thường.
 * Khi đã biết giọng thường (result.rel != null) đường của bạn đặt đúng độ cao thật: thấy được thanh 1 đã đủ cao chưa.
 */
@Composable
fun ToneShapeChart(result: ToneResult, target: Int, modifier: Modifier = Modifier, height: androidx.compose.ui.unit.Dp = 160.dp, marks: List<SegMark> = emptyList()) {
    val colors = AppTheme.colors
    val (grid, label, onSurf) = chartColors()
    val tm = rememberTextMeasurer()
    val tpl = remember(target) { toneTemplate(target) }
    val lvl = toneLevel(target)
    val userCenter = result.rel ?: lvl
    val shape = remember(result) { val m = result.pts.average().toFloat(); result.pts.map { it - m } }
    Canvas(modifier.fillMaxWidth().height(height)) {
        val f = Frame(16.dp.toPx(), 8f, size.width - 10f, size.height - 8f, -9f, 9f)
        chaoGrid(f, 0f, grid, label, tm)
        fun X(i: Int, n: Int) = f.left + 10f + i.toFloat() / max(1, n - 1) * (f.right - f.left - 20f)
        segMarks(marks, f, { fr -> f.left + 10f + fr * (f.right - f.left - 20f) }, colors.bad, colors.warn, tm)
        drawPath(smoothPath(tpl.indices.map { Offset(X(it, tpl.size), f.y(lvl + tpl[it])) }), colors.model, style = Stroke(11f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
        if (shape.size > 1) {
            val pts = shape.indices.map { Offset(X(it, shape.size), f.y(userCenter + shape[it])) }
            drawPath(smoothPath(pts), colors.user, style = Stroke(8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(colors.user, 9f, pts.last())
        }
        if (result.rel == null) {
            val r = tm.measure("chỉ so hình dạng (chưa đủ dữ liệu giọng thường)", TextStyle(fontSize = 10.sp, color = onSurf.copy(alpha = 0.7f)))
            drawText(r, topLeft = Offset(f.right - r.size.width, f.bottom - r.size.height))
        }
    }
}

/* ---------- chuẩn hoá đường cao độ (dự phòng khi ContourCompare chưa sẵn sàng) ---------- */
private fun normalizeLocal(points: List<PitchPoint>, n: Int): FloatArray {
    val first = points.indexOfFirst { it.st != null }; val last = points.indexOfLast { it.st != null }
    if (first < 0 || last - first < 3) return FloatArray(0)
    val seg = points.subList(first, last + 1).map { it.st }.toMutableList()
    var prev: Float? = null
    for (i in seg.indices) {
        if (seg[i] == null) {
            val nx = (i + 1 until seg.size).firstNotNullOfOrNull { seg[it] }
            seg[i] = if (prev != null && nx != null) (prev + nx) / 2 else prev ?: nx
        }
        prev = seg[i]
    }
    val a = seg.map { it ?: 0f }
    return FloatArray(n) { i -> val pos = i.toFloat() * (a.size - 1) / max(1, n - 1); val k = pos.toInt().coerceAtMost(a.size - 2).coerceAtLeast(0); val fr = pos - k; a[k] * (1 - fr) + a[min(k + 1, a.size - 1)] * fr }
}

/** Chuẩn hoá phần hữu thanh về n điểm (dùng ContourCompare.normalize, dự phòng bằng bản nội bộ) */
fun normalizeContour(points: List<PitchPoint>, n: Int = 60): FloatArray =
    runCatching { ContourCompare.normalize(points, n) }.getOrNull()?.takeIf { it.isNotEmpty() } ?: normalizeLocal(points, n)

/** Vị trí ranh giới âm tiết (0..1 trên phần hữu thanh) đoán từ các khoảng vô thanh ≥ 40 ms */
fun syllableBoundaries(points: List<PitchPoint>): List<Float> {
    val first = points.indexOfFirst { it.st != null }; val last = points.indexOfLast { it.st != null }
    if (first < 0 || last <= first) return emptyList()
    val t0 = points[first].tMs; val t1 = points[last].tMs; if (t1 <= t0) return emptyList()
    val out = ArrayList<Float>(); var gapStart = -1
    for (i in first..last) {
        if (points[i].st == null) { if (gapStart < 0) gapStart = i }
        else if (gapStart >= 0) {
            val gs = points[gapStart].tMs; val ge = points[i].tMs
            if (ge - gs >= 40f) out += (((gs + ge) / 2f) - t0) / (t1 - t0)
            gapStart = -1
        }
    }
    return out
}

private fun pickBounds(user: List<Float>, model: List<Float>, n: Int): List<Float> =
    when { n > 1 && user.size == n - 1 -> user; n > 1 && model.size == n - 1 -> model; n == 0 -> user; else -> emptyList() }

/** Ranh giới âm tiết đúng như ContourCompareChart vẽ (để nhận xét và vùng tô khớp với đồ thị); n = số nhãn âm tiết */
fun contourBounds(user: List<PitchPoint>, model: ModelCurve, n: Int): List<Float> = pickBounds(syllableBoundaries(user), syllableBoundaries(model.points), n)

/**
 * Sau khi đọc (nhiều âm tiết): đường ngữ điệu của người học so với mẫu TTS, đã căn độ dài (cùng chuẩn hoá về 0..1).
 * Mẫu được dời về đúng độ cao trung bình của bạn. Vạch dọc mờ = chỗ ngắt giữa các âm tiết (đoán từ khoảng vô thanh);
 * labels (pinyin từng âm tiết) ghi dưới đáy. similarity (0–100) hiện ở chú thích.
 */
@Composable
fun ContourCompareChart(
    user: List<PitchPoint>, model: ModelCurve, modifier: Modifier = Modifier,
    similarity: Int? = null, labels: List<String> = emptyList(), ref: Float? = Store.s.pitch.mean, height: androidx.compose.ui.unit.Dp = 170.dp,
    marks: List<SegMark> = emptyList(),
) {
    val colors = AppTheme.colors
    val (grid, label, onSurf) = chartColors()
    val tm = rememberTextMeasurer()
    val u = remember(user) { normalizeContour(user, 60) }
    val m = remember(model) { normalizeContour(model.points, 60) }
    val bounds = remember(user) { syllableBoundaries(user) }
    val mBounds = remember(model) { syllableBoundaries(model.points) }
    Column(modifier.fillMaxWidth()) {
        if (u.isEmpty() || m.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(60.dp), contentAlignment = Alignment.Center) {
                Text(if (u.isEmpty()) "Chưa đo được đường cao độ của bạn (đọc to, rõ hơn)." else "Chưa có đường mẫu.", fontSize = 13.sp, color = onSurf)
            }
            return@Column
        }
        val uMean = u.average().toFloat(); val mMean = m.average().toFloat()
        val mm = FloatArray(m.size) { m[it] - mMean + uMean }
        val center = ref ?: uMean
        val lo0 = min(u.min(), mm.min()) - 1.5f; val hi0 = max(u.max(), mm.max()) + 1.5f
        val lo = min(lo0, center - 7f); val hi = max(hi0, center + 7f)
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val bottomPad = if (labels.isNotEmpty()) 18.dp.toPx() else 8f
            val f = Frame(16.dp.toPx(), 8f, size.width - 10f, size.height - bottomPad, lo, hi)
            chaoGrid(f, center, grid, label, tm)
            fun X(fr: Float) = f.left + 6f + fr * (f.right - f.left - 12f)
            /* ranh giới âm tiết: ưu tiên của người học, nếu số đoạn không khớp thì dùng của mẫu */
            val n = labels.size
            val b = pickBounds(bounds, mBounds, n)
            segMarks(marks, f, ::X, colors.bad, colors.warn, tm)
            b.forEach { fr -> drawLine(grid.copy(alpha = 0.5f), Offset(X(fr), f.top), Offset(X(fr), f.bottom), strokeWidth = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))) }
            drawPath(smoothPath(mm.indices.map { Offset(X(it / (mm.size - 1f)), f.y(mm[it])) }), colors.model, style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
            drawPath(smoothPath(u.indices.map { Offset(X(it / (u.size - 1f)), f.y(u[it])) }), colors.user, style = Stroke(7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            if (n > 0) {
                val edges = if (b.size == n - 1) listOf(0f) + b + listOf(1f) else (0..n).map { it.toFloat() / n }
                val st = TextStyle(fontSize = 11.sp, color = onSurf)
                for (i in 0 until n) {
                    val r = tm.measure(labels[i], st)
                    val cx = X((edges[i] + edges[i + 1]) / 2f)
                    drawText(r, topLeft = Offset((cx - r.size.width / 2f).coerceIn(0f, size.width - r.size.width), size.height - r.size.height.toFloat()))
                }
            }
        }
        ChartLegend(modelLabel = "mẫu (giọng máy)", userLabel = "giọng bạn", extra = similarity?.let { "Giống mẫu: $it%" })
    }
}

/**
 * Hình dạng mẫu của một hoặc nhiều thanh nối nhau (minh hoạ, không cần ghi âm). tones: 1..4, 5 = nhẹ, 6 = thanh 3 nửa.
 * Mỗi thanh tô theo màu thanh, đặt ở đúng độ cao (mức Chao). Dùng cho bảng thanh điệu và biến điệu.
 */
@Composable
fun ToneSequenceChart(tones: List<Int>, modifier: Modifier = Modifier, height: androidx.compose.ui.unit.Dp = 110.dp, labels: List<String> = emptyList(), crossed: Boolean = false) {
    val c = AppTheme.colors
    val (grid, label, onSurf) = chartColors()
    val tm = rememberTextMeasurer()
    fun col(t: Int) = when (t) { 1 -> c.tone1; 2 -> c.tone2; 3, 6 -> c.tone3; 4 -> c.tone4; else -> c.tone5 }
    Canvas(modifier.fillMaxWidth().height(height)) {
        val bottomPad = if (labels.isNotEmpty()) 18.dp.toPx() else 6f
        val f = Frame(16.dp.toPx(), 6f, size.width - 6f, size.height - bottomPad, -6.5f, 5.5f)
        chaoGrid(f, 0f, grid, label, tm)
        /* độ rộng: thanh nhẹ ngắn hơn */
        val w = tones.map { if (it == 5) 0.45f else 1f }; val total = w.sum().coerceAtLeast(0.1f)
        var acc = 0f
        val inner = f.right - f.left - 8f
        tones.forEachIndexed { i, t ->
            val xs = f.left + 4f + acc / total * inner; val xe = f.left + 4f + (acc + w[i]) / total * inner
            val gap = (xe - xs) * 0.1f
            val tp = toneTemplate(t); val lv = toneLevel(t)
            val pts = tp.indices.map { k -> Offset(xs + gap + k.toFloat() / (tp.size - 1) * (xe - xs - 2 * gap), f.y(lv + tp[k])) }
            if (t == 5) drawCircle(col(t), 9f, Offset((xs + xe) / 2, f.y(lv)))
            else {
                drawPath(smoothPath(pts), col(t), style = Stroke(10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawCircle(col(t), 7f, pts.last())
            }
            if (i < labels.size) {
                val r = tm.measure(labels[i], TextStyle(fontSize = 12.sp, color = onSurf, fontWeight = FontWeight.SemiBold))
                drawText(r, topLeft = Offset(((xs + xe) / 2 - r.size.width / 2f).coerceIn(0f, size.width - r.size.width), size.height - r.size.height.toFloat()))
            }
            acc += w[i]
        }
        if (crossed) drawLine(c.bad.copy(alpha = 0.8f), Offset(f.left, f.bottom), Offset(f.right, f.top), strokeWidth = 5f, cap = StrokeCap.Round)
    }
}

