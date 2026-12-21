package app.hoctienghoa.dailoan.ui.chars

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.vector.PathParser
import app.hoctienghoa.dailoan.Graph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/* Dữ liệu nét chữ offline (hanzi-writer-data 2.0.1, gốc Make Me a Hanzi) trong assets/strokes/strokes.json.
   Mỗi chữ: s = đường viền từng nét (SVG, hộp 1024, đã lật trục y: y' = 900 − y), m = đường giữa (median) dạng [x0,y0,x1,y1,...]. */

/** Nét của một chữ, toạ độ trong hộp 1024×1024, trục y hướng xuống */
class CharStrokes(
    val ch: String,
    val outlines: List<Path>,
    val medians: List<List<Offset>>,
    /** Đường giữa đã kéo dài đầu nét (để nét tròn phủ kín điểm đầu) dùng cho hoạt hình */
    val animPaths: List<Path>,
    val animLens: List<Float>,
) {
    val count: Int get() = outlines.size
}

object StrokeRepo {
    const val BOX = 1024f
    private const val EXTEND = 100f
    private val mutex = Mutex()
    @Volatile private var raw: JsonObject? = null
    private val cache = ConcurrentHashMap<String, CharStrokes>()
    private val missing = ConcurrentHashMap.newKeySet<String>()

    /** Kết quả đã nạp (không chặn), null nếu chưa nạp hoặc không có */
    fun peek(ch: String): CharStrokes? = cache[ch]

    /** Đã biết chắc là không có dữ liệu */
    fun knownMissing(ch: String): Boolean = ch in missing

    suspend fun get(ch: String): CharStrokes? {
        cache[ch]?.let { return it }
        if (ch in missing) return null
        return withContext(Dispatchers.IO) {
            val all = mutex.withLock {
                raw ?: runCatching {
                    val txt = Graph.ctx.assets.open("strokes/strokes.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                    Json.parseToJsonElement(txt).jsonObject
                }.getOrElse { JsonObject(emptyMap()) }.also { raw = it }
            }
            val built = runCatching { all[ch]?.jsonObject?.let { build(ch, it) } }.getOrNull()
            if (built == null) missing += ch else cache[ch] = built
            built
        }
    }

    private fun build(ch: String, o: JsonObject): CharStrokes? {
        val s = (o["s"] as? JsonArray) ?: return null
        val m = (o["m"] as? JsonArray) ?: return null
        if (s.size != m.size || s.isEmpty()) return null
        val outlines = s.map { PathParser().parsePathString(it.jsonPrimitive.content).toPath() }
        val medians = m.map { arr ->
            val a = arr.jsonArray; (0 until a.size / 2).map { k -> Offset(a[2 * k].jsonPrimitive.int.toFloat(), a[2 * k + 1].jsonPrimitive.int.toFloat()) }
        }
        val anim = medians.map { extendStart(it, EXTEND) }
        val paths = anim.map { pts -> Path().apply { moveTo(pts[0].x, pts[0].y); for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y) } }
        val lens = paths.map { p -> PathMeasure().apply { setPath(p, false) }.length }
        return CharStrokes(ch, outlines, medians, paths, lens)
    }

    private fun extendStart(pts: List<Offset>, dist: Float): List<Offset> {
        if (pts.size < 2) return pts
        val v = pts[0] - pts[1]; val d = v.getDistance()
        if (d < 1e-3f) return pts
        return listOf(pts[0] + v * (dist / d)) + pts
    }
}

/* ---------- So khớp nét người dùng vẽ với nét chuẩn (port thuật toán strokeMatches của hanzi-writer) ---------- */
internal object StrokeMatcher {
    private const val AVG_DIST_THRESHOLD = 350f
    private const val COSINE_SIMILARITY_THRESHOLD = 0f
    private const val START_AND_END_DIST_THRESHOLD = 250f
    private const val FRECHET_THRESHOLD = 0.4f
    private const val MIN_LEN_THRESHOLD = 0.35f
    private val ROTATIONS = floatArrayOf((Math.PI / 16).toFloat(), (Math.PI / 32).toFloat(), 0f, (-Math.PI / 32).toFloat(), (-Math.PI / 16).toFloat())

    data class Result(val isMatch: Boolean, val backwards: Boolean, val avgDist: Float)

    fun matches(user: List<Offset>, medians: List<List<Offset>>, idx: Int, leniency: Float = 1f, outlineVisible: Boolean = true): Result {
        val pts = stripDuplicates(user)
        if (pts.size < 2 || idx !in medians.indices) return Result(false, false, Float.MAX_VALUE)
        val md = matchData(pts, medians[idx], idx, leniency, outlineVisible, true)
        if (!md.isMatch) return md
        /* nếu nét người dùng khớp một nét sau tốt hơn thì có lẽ họ vẽ nhầm nét */
        var closest = md.avgDist
        for (j in idx + 1 until medians.size) {
            val o = matchData(pts, medians[j], j, leniency, outlineVisible, false)
            if (o.isMatch && o.avgDist < closest) closest = o.avgDist
        }
        if (closest < md.avgDist) {
            val adj = 0.6f * (closest + md.avgDist) / (2 * md.avgDist)
            return matchData(pts, medians[idx], idx, leniency * adj, outlineVisible, true)
        }
        return md
    }

    private fun matchData(points: List<Offset>, stroke: List<Offset>, strokeNum: Int, leniency: Float, outlineVisible: Boolean, checkBackwards: Boolean): Result {
        val avg = points.sumOf { p -> stroke.minOf { (it - p).getDistance() }.toDouble() }.toFloat() / points.size
        val distMod = if (outlineVisible || strokeNum > 0) 0.5f else 1f
        if (avg > AVG_DIST_THRESHOLD * distMod * leniency) return Result(false, false, avg)
        val startEnd = (stroke.first() - points.first()).getDistance() <= START_AND_END_DIST_THRESHOLD * leniency &&
            (stroke.last() - points.last()).getDistance() <= START_AND_END_DIST_THRESHOLD * leniency
        val isMatch = startEnd && directionMatches(points, stroke) && shapeFit(points, stroke, leniency) && lengthMatches(points, stroke, leniency)
        if (checkBackwards && !isMatch) {
            val back = matchData(points.reversed(), stroke, strokeNum, leniency, outlineVisible, false)
            if (back.isMatch) return Result(false, true, avg)
        }
        return Result(isMatch, false, avg)
    }

    private fun stripDuplicates(p: List<Offset>): List<Offset> {
        if (p.size < 2) return p
        val out = ArrayList<Offset>(p.size); out += p[0]
        for (i in 1 until p.size) if (p[i] != out.last()) out += p[i]
        return out
    }

    private fun vectors(p: List<Offset>): List<Offset> = (1 until p.size).map { p[it] - p[it - 1] }
    private fun length(p: List<Offset>): Float { var s = 0f; for (i in 1 until p.size) s += (p[i] - p[i - 1]).getDistance(); return s }
    private fun cosine(a: Offset, b: Offset): Float { val d = a.getDistance() * b.getDistance(); return if (d < 1e-6f) 0f else (a.x * b.x + a.y * b.y) / d }

    private fun directionMatches(points: List<Offset>, stroke: List<Offset>): Boolean {
        val ev = vectors(points); val sv = vectors(stroke)
        if (ev.isEmpty() || sv.isEmpty()) return false
        val avg = ev.map { e -> sv.maxOf { cosine(it, e) } }.average().toFloat()
        return avg > COSINE_SIMILARITY_THRESHOLD
    }

    private fun lengthMatches(points: List<Offset>, stroke: List<Offset>, leniency: Float): Boolean =
        leniency * (length(points) + 25) / (length(stroke) + 25) >= MIN_LEN_THRESHOLD

    private fun shapeFit(a: List<Offset>, b: List<Offset>, leniency: Float): Boolean {
        val n1 = normalize(a) ?: return false
        val n2 = normalize(b) ?: return false
        var minD = Float.MAX_VALUE
        for (th in ROTATIONS) { val d = frechet(n1, rotate(n2, th)); if (d < minD) minD = d }
        return minD <= FRECHET_THRESHOLD * leniency
    }

    private fun rotate(c: List<Offset>, th: Float): List<Offset> { val cs = cos(th); val sn = sin(th); return c.map { Offset(cs * it.x - sn * it.y, sn * it.x + cs * it.y) } }

    /** Lấy lại mẫu n điểm cách đều dọc theo đường */
    private fun resample(c: List<Offset>, n: Int = 30): List<Offset> {
        val total = length(c)
        if (total < 1e-6f) return List(n) { c.first() }
        val seg = total / (n - 1)
        val out = ArrayList<Offset>(n); out += c.first()
        var i = 1; var prev = c.first(); var remain = seg
        while (out.size < n - 1 && i < c.size) {
            val d = (c[i] - prev).getDistance()
            if (d < remain) { remain -= d; prev = c[i]; i++ }
            else { val p = prev + (c[i] - prev) * (remain / d); out += p; prev = p; remain = seg }
        }
        while (out.size < n - 1) out += c.last()
        out += c.last()
        return out
    }

    private fun normalize(c: List<Offset>): List<Offset>? {
        val o = resample(c)
        val mx = o.sumOf { it.x.toDouble() }.toFloat() / o.size; val my = o.sumOf { it.y.toDouble() }.toFloat() / o.size
        val t = o.map { Offset(it.x - mx, it.y - my) }
        val f = t.first(); val l = t.last()
        val scale = sqrt(((f.x * f.x + f.y * f.y) + (l.x * l.x + l.y * l.y)) / 2f)
        if (scale < 1e-6f) return null
        return subdivide(t.map { Offset(it.x / scale, it.y / scale) })
    }

    private fun subdivide(c: List<Offset>, maxLen: Float = 0.05f): List<Offset> {
        val out = ArrayList<Offset>(); out += c.first()
        for (k in 1 until c.size) {
            val prev = out.last(); val p = c[k]; val d = (p - prev).getDistance()
            if (d > maxLen) { val n = ceil(d / maxLen).toInt(); for (j in 1..n) out += prev + (p - prev) * (j.toFloat() / n) }
            else out += p
        }
        return out
    }

    /** Khoảng cách Fréchet rời rạc */
    private fun frechet(a: List<Offset>, b: List<Offset>): Float {
        val m = b.size
        var prev = FloatArray(m); var cur = FloatArray(m)
        for (i in a.indices) {
            for (j in 0 until m) {
                val d = (a[i] - b[j]).getDistance()
                cur[j] = when {
                    i == 0 && j == 0 -> d
                    i == 0 -> max(cur[j - 1], d)
                    j == 0 -> max(prev[0], d)
                    else -> max(min(min(prev[j], prev[j - 1]), cur[j - 1]), d)
                }
            }
            val t = prev; prev = cur; cur = t
        }
        return prev[m - 1]
    }

}
