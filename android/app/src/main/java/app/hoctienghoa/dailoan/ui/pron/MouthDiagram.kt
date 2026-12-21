package app.hoctienghoa.dailoan.ui.pron

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/* [Agent C] Sơ đồ mặt cắt dọc khoang miệng (nhìn nghiêng, mặt quay sang trái): môi, răng, lợi (chân răng), vòm cứng, vòm mềm,
   lưỡi, khoang mũi, họng, dây thanh. Hình lưỡi/môi/vòm mềm đổi theo vị trí cấu âm và chuyển động mượt khi đổi âm.
   Toạ độ thiết kế: x từ -14 (trước môi) tới 100 (sau gáy), y từ 0 (đỉnh) tới 82 (cổ). */

/** Tư thế cấu âm. Toạ độ lưỡi theo hệ thiết kế; jaw 0..1 (mở hàm); lipClose 0..1; lipRound -1 (bành) .. 1 (tròn, chu);
 *  labioDent 0..1 (môi dưới chạm răng trên); velum 0 (nâng, đóng mũi) .. 1 (hạ, hơi qua mũi); curl 0..1 (đầu lưỡi uốn cong);
 *  contact: điểm tiếp xúc/khe hẹp (cx, cy), contact = 1 chạm hẳn, 0.5 khe hẹp, 0 không vẽ */
data class Pose(
    val tipX: Float, val tipY: Float, val bladeX: Float, val bladeY: Float, val bodyX: Float, val bodyY: Float, val backX: Float, val backY: Float,
    val jaw: Float = 0.15f, val lipClose: Float = 0f, val lipRound: Float = 0f, val labioDent: Float = 0f, val velum: Float = 0f, val curl: Float = 0f,
    val contact: Float = 0f, val cx: Float = 0f, val cy: Float = 0f,
) {
    fun lerp(o: Pose, t: Float): Pose {
        fun l(a: Float, b: Float) = a + (b - a) * t
        return Pose(
            l(tipX, o.tipX), l(tipY, o.tipY), l(bladeX, o.bladeX), l(bladeY, o.bladeY), l(bodyX, o.bodyX), l(bodyY, o.bodyY), l(backX, o.backX), l(backY, o.backY),
            l(jaw, o.jaw), l(lipClose, o.lipClose), l(lipRound, o.lipRound), l(labioDent, o.labioDent), l(velum, o.velum), l(curl, o.curl),
            if (t < 0.5f) contact * (1 - 2 * t) else o.contact * (2 * t - 1), if (t < 0.5f) cx else o.cx, if (t < 0.5f) cy else o.cy,
        )
    }
}

/** Kiểu luồng hơi để vẽ mũi tên */
enum class Airflow { NONE, STOP, AFFRICATE, FRICATIVE, NASAL, LATERAL, APPROX, VOWEL }

object MouthPoses {
    private val REST = Pose(15.5f, 39f, 23f, 32f, 38f, 28f, 56f, 34f)
    val all: Map<String, Pose> = mapOf(
        "rest" to REST,
        /* phụ âm */
        "bilabial" to REST.copy(jaw = 0.04f, lipClose = 1f, contact = 1f, cx = 4.5f, cy = 34.5f),
        "bilabial_nasal" to REST.copy(jaw = 0.04f, lipClose = 1f, velum = 1f, contact = 1f, cx = 4.5f, cy = 34.5f),
        "labiodental" to REST.copy(jaw = 0.06f, labioDent = 1f, contact = 0.5f, cx = 12f, cy = 35.2f),
        "alveolar" to Pose(16.6f, 26.6f, 22f, 29f, 38f, 30f, 56f, 35f, jaw = 0.1f, contact = 1f, cx = 16.8f, cy = 26f),
        "alveolar_nasal" to Pose(16.6f, 26.6f, 22f, 29f, 38f, 30f, 56f, 35f, jaw = 0.1f, velum = 1f, contact = 1f, cx = 16.8f, cy = 26f),
        "alveolar_lateral" to Pose(16.6f, 26.6f, 22f, 30.5f, 38f, 33f, 56f, 36f, jaw = 0.15f, contact = 1f, cx = 16.8f, cy = 26f),
        "dental" to Pose(14.4f, 30.6f, 20f, 30f, 37f, 30.5f, 56f, 35f, jaw = 0.03f, lipRound = -0.4f, contact = 1f, cx = 14.1f, cy = 30.4f),
        "dental_fric" to Pose(14.9f, 31.8f, 20.5f, 29.8f, 37f, 30.5f, 56f, 35f, jaw = 0.03f, lipRound = -0.4f, contact = 0.5f, cx = 14.3f, cy = 31f),
        "retroflex" to Pose(20.5f, 24.3f, 23f, 31f, 38f, 33f, 56f, 35f, jaw = 0.1f, curl = 1f, contact = 1f, cx = 20.4f, cy = 24f),
        "retroflex_fric" to Pose(20.5f, 25.9f, 23f, 31.5f, 38f, 33f, 56f, 35f, jaw = 0.1f, curl = 1f, contact = 0.5f, cx = 20.4f, cy = 24.4f),
        "retroflex_approx" to Pose(21f, 27f, 23.5f, 32f, 38f, 33f, 56f, 35f, jaw = 0.12f, curl = 0.9f, contact = 0.5f, cx = 21f, cy = 24.8f),
        "palatal" to Pose(14.8f, 38.5f, 19f, 29f, 30f, 20.8f, 53f, 32f, jaw = 0.04f, lipRound = -0.6f, contact = 1f, cx = 28f, cy = 20.6f),
        "palatal_fric" to Pose(14.8f, 38.5f, 19f, 29.5f, 30f, 22.4f, 53f, 32f, jaw = 0.04f, lipRound = -0.6f, contact = 0.5f, cx = 28f, cy = 20.8f),
        "velar" to Pose(15.5f, 41f, 25f, 35f, 42f, 27f, 54.5f, 22.8f, jaw = 0.2f, contact = 1f, cx = 55.5f, cy = 22.4f),
        "velar_fric" to Pose(15.5f, 41f, 25f, 35f, 42f, 28f, 54.5f, 24.8f, jaw = 0.2f, contact = 0.5f, cx = 55.5f, cy = 22.6f),
        "velar_nasal" to Pose(15.5f, 41f, 24f, 36f, 40f, 30f, 55f, 27f, jaw = 0.2f, velum = 1f, contact = 1f, cx = 56f, cy = 26.5f),
        /* nguyên âm */
        "i" to Pose(15f, 39f, 20f, 28.5f, 31f, 22.8f, 52f, 32f, jaw = 0.1f, lipRound = -1f),
        "yu" to Pose(15f, 39f, 20f, 28.5f, 31f, 22.8f, 52f, 32f, jaw = 0.1f, lipRound = 1f),
        "u" to Pose(16f, 42f, 25f, 35f, 40f, 26.5f, 52f, 24.8f, jaw = 0.15f, lipRound = 1f),
        "o" to Pose(16f, 44f, 26f, 37f, 41f, 30f, 53f, 29f, jaw = 0.4f, lipRound = 0.7f),
        "e" to Pose(16f, 43f, 25f, 36f, 41f, 30.5f, 53f, 29.5f, jaw = 0.35f, lipRound = -0.2f),
        "eh" to Pose(15.5f, 41f, 21f, 32f, 33f, 27.5f, 53f, 35f, jaw = 0.4f, lipRound = -0.5f),
        "schwa" to Pose(15.5f, 41f, 23f, 34f, 38f, 30f, 55f, 34f, jaw = 0.3f),
        "a" to Pose(16.5f, 47f, 25f, 44f, 40f, 40f, 55f, 40f, jaw = 1f),
        "a_back" to Pose(16.5f, 47f, 25f, 44.5f, 42f, 41f, 56f, 37f, jaw = 1f),
        "er" to Pose(21f, 28.5f, 24f, 33f, 38f, 32f, 55f, 33f, jaw = 0.35f, curl = 0.8f),
        "i_apical" to Pose(15f, 32.6f, 20.5f, 30.5f, 37f, 31f, 56f, 35f, jaw = 0.08f, lipRound = -0.3f, contact = 0.5f, cx = 14.4f, cy = 31.4f),
        "i_retro" to Pose(21f, 27.4f, 23.5f, 32f, 38f, 33f, 56f, 35f, jaw = 0.1f, curl = 1f, contact = 0.5f, cx = 21f, cy = 24.8f),
    )
    /* bí danh để file nội dung dễ viết */
    private val alias = mapOf("n" to "alveolar_nasal", "ng" to "velar_nasal", "m" to "bilabial_nasal", "ü" to "yu", "ê" to "eh", "ə" to "schwa")
    fun get(key: String): Pose = all[key] ?: all[alias[key] ?: ""] ?: REST

    /** Nhãn tiếng Việt cho chỗ tiếp xúc (phụ âm) hoặc vị trí lưỡi (nguyên âm) */
    fun label(key: String): String = when (alias[key] ?: key) {
        "bilabial" -> "hai môi khép, chặn hơi"
        "bilabial_nasal" -> "hai môi khép, hơi ra mũi"
        "labiodental" -> "môi dưới chạm răng trên"
        "alveolar" -> "đầu lưỡi chạm lợi trên"
        "alveolar_nasal" -> "đầu lưỡi chạm lợi trên, hơi ra mũi"
        "alveolar_lateral" -> "đầu lưỡi chạm lợi, hơi thoát hai bên"
        "dental" -> "đầu lưỡi phẳng chạm sau răng trên"
        "dental_fric" -> "đầu lưỡi phẳng sát răng trên (khe hẹp)"
        "retroflex" -> "đầu lưỡi cong chạm sau lợi"
        "retroflex_fric" -> "đầu lưỡi cong sát vòm (khe hẹp)"
        "retroflex_approx" -> "đầu lưỡi cong, khe rộng"
        "palatal" -> "mặt lưỡi áp vòm cứng"
        "palatal_fric" -> "mặt lưỡi sát vòm cứng (khe hẹp)"
        "velar" -> "cuống lưỡi chạm vòm mềm"
        "velar_fric" -> "cuống lưỡi sát vòm mềm (khe hẹp)"
        "velar_nasal" -> "cuống lưỡi chạm vòm mềm, hơi ra mũi"
        "i" -> "lưỡi cao, phía trước"
        "yu" -> "lưỡi cao, phía trước, môi tròn"
        "u" -> "lưỡi cao, phía sau, môi tròn"
        "o" -> "lưỡi vừa, phía sau, môi tròn"
        "e" -> "lưỡi vừa, phía sau, môi không tròn"
        "eh" -> "lưỡi vừa, phía trước"
        "schwa" -> "lưỡi ở giữa, thả lỏng"
        "a" -> "lưỡi thấp, miệng mở to"
        "a_back" -> "lưỡi thấp, lùi về sau"
        "er" -> "lưỡi giữa, đầu lưỡi cong lên"
        "i_apical" -> "lưỡi giữ chỗ của s (không chạm)"
        "i_retro" -> "lưỡi giữ chỗ cong của sh (không chạm)"
        else -> ""
    }
}

/**
 * Sơ đồ mặt cắt miệng. keys: một tư thế, hoặc chuỗi tư thế (vần kép, vần mũi) sẽ chạy lần lượt và lặp lại.
 * air: kiểu luồng hơi (mũi tên chạy); aspirated: vẽ luồng hơi bật mạnh trước môi; voiced: dây thanh rung (null = không vẽ).
 * labels: ghi tên bộ phận. Khi đổi keys, lưỡi/môi/vòm mềm chuyển động mượt tới vị trí mới.
 */
@Composable
fun MouthDiagram(
    keys: List<String>, modifier: Modifier = Modifier, air: Airflow = Airflow.NONE, aspirated: Boolean = false, voiced: Boolean? = null,
    labels: Boolean = true, stepMs: Long = 1100,
    /** bước hiện tại do nơi gọi điều khiển (ArticulationPlayer, để chạy cùng LipView); -1 = tự chạy */
    step: Int = -1,
    /** ô nhỏ "môi nhìn thẳng" ở góc (tắt khi đã có LipView bên cạnh) */
    lipInset: Boolean = true,
    /** nhãn chỗ tiếp xúc; null = tự lấy theo tư thế (MouthPoses.label) */
    contactLabel: String? = null,
) {
    val seq = keys.ifEmpty { listOf("rest") }
    var own by remember(seq) { mutableIntStateOf(0) }
    LaunchedEffect(seq, step >= 0) {
        if (seq.size < 2 || step >= 0) return@LaunchedEffect
        while (true) {
            delay(if (own == seq.size - 1) stepMs + 900 else stepMs)
            own = (own + 1) % seq.size
        }
    }
    val idx = if (step >= 0) step % seq.size else own
    val key = seq[idx.coerceIn(0, seq.size - 1)]
    val text = contactLabel ?: MouthPoses.label(key)
    val target = MouthPoses.get(key)
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val prog = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (target == to) return@LaunchedEffect
        from = from.lerp(to, prog.value); to = target
        prog.snapTo(0f)
        prog.animateTo(1f, tween(if (seq.size > 1) 420 else 650, easing = FastOutSlowInEasing))
    }
    val pose = from.lerp(to, prog.value)
    val inf = rememberInfiniteTransition(label = "air")
    val phase by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "phase")
    val tm = rememberTextMeasurer()
    val col = MouthColors(
        skin = Color(0xFFF3C9A8), skinLine = Color(0xFFB07A5A), tissue = Color(0xFFF2A7A0), tongue = Color(0xFFE0606E), tongueLine = Color(0xFFA83246),
        teeth = Color(0xFFFFFDF5), teethLine = Color(0xFF9CA3AF), cavity = MaterialTheme.colorScheme.surface, air = AppTheme.colors.user,
        contact = AppTheme.colors.bad, text = MaterialTheme.colorScheme.onSurfaceVariant, voice = AppTheme.colors.warn,
    )
    Canvas(modifier.fillMaxWidth().aspectRatio(114f / 82f)) {
        val s = size.width / 114f
        val tr = Tr(s)
        /* vần mũi: khi vòm mềm hạ (đuôi -n/-ng) thì luồng hơi chuyển sang mũi */
        val eff = if ((air == Airflow.VOWEL || air == Airflow.APPROX) && pose.velum > 0.5f) Airflow.NASAL else air
        drawMouth(tr, pose, col, eff, aspirated, voiced, phase, if (labels) tm else null, lipInset, if (labels) text else "", tm)
    }
}

private data class MouthColors(
    val skin: Color, val skinLine: Color, val tissue: Color, val tongue: Color, val tongueLine: Color, val teeth: Color, val teethLine: Color,
    val cavity: Color, val air: Color, val contact: Color, val text: Color, val voice: Color,
)

/** Đổi toạ độ thiết kế → pixel */
private class Tr(val s: Float) {
    fun p(x: Float, y: Float) = Offset((x + 14f) * s, y * s)
}

/** Spline Catmull-Rom (khép kín hoặc hở) qua các điểm */
private fun catmull(pts: List<Offset>, closed: Boolean): Path {
    val path = Path()
    if (pts.size < 2) return path
    val n = pts.size
    fun at(i: Int): Offset = if (closed) pts[((i % n) + n) % n] else pts[i.coerceIn(0, n - 1)]
    path.moveTo(pts[0].x, pts[0].y)
    val segs = if (closed) n else n - 1
    for (i in 0 until segs) {
        val p0 = at(i - 1); val p1 = at(i); val p2 = at(i + 1); val p3 = at(i + 2)
        val c1 = Offset(p1.x + (p2.x - p0.x) / 6f, p1.y + (p2.y - p0.y) / 6f)
        val c2 = Offset(p2.x - (p3.x - p1.x) / 6f, p2.y - (p3.y - p1.y) / 6f)
        path.cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
    }
    if (closed) path.close()
    return path
}

private fun DrawScope.arrowHead(tip: Offset, from: Offset, color: Color, len: Float) {
    val a = atan2(tip.y - from.y, tip.x - from.x)
    val p = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(tip.x - len * cos(a - 0.45f), tip.y - len * sin(a - 0.45f))
        lineTo(tip.x - len * cos(a + 0.45f), tip.y - len * sin(a + 0.45f))
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.label(tm: TextMeasurer?, text: String, at: Offset, color: Color, size: Float = 9f, bold: Boolean = false) {
    if (tm == null) return
    val r = tm.measure(text, TextStyle(fontSize = size.sp, color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal))
    drawText(r, topLeft = Offset(at.x - r.size.width / 2f, at.y - r.size.height / 2f))
}

private fun DrawScope.drawMouth(t: Tr, ps: Pose, c: MouthColors, air: Airflow, aspirated: Boolean, voiced: Boolean?, phase: Float, tm: TextMeasurer?, lipInset: Boolean, contactText: String, tmAlways: TextMeasurer) {
    val s = t.s
    val jawDy = ps.jaw * 7f
    val round = ps.lipRound.coerceIn(-1f, 1f)
    val protrude = if (round > 0) round * 2.6f else 0f
    fun P(x: Float, y: Float) = t.p(x, y)

    /* ---- đầu: da mặt và các khoang ---- */
    val head = listOf(P(6f, 0f), P(4f, 10f), P(0.5f, 17.5f), P(1.5f, 20.5f), P(7f, 22.5f), P(80f, 22.5f), P(80f, 0f))
    drawPath(Path().apply { moveTo(head[0].x, head[0].y); head.drop(1).forEach { lineTo(it.x, it.y) }; close() }, c.skin)
    /* khoang mũi (để trống) */
    val nasal = catmull(listOf(P(3f, 18.5f), P(12f, 11f), P(32f, 7.5f), P(55f, 8f), P(66f, 13f), P(70f, 19f), P(62f, 18f), P(52f, 17f), P(30f, 16.5f), P(14f, 18.5f), P(7f, 20f)), true)
    drawPath(nasal, c.cavity)
    drawPath(nasal, c.skinLine.copy(alpha = 0.5f), style = Stroke(1.2f))
    /* cổ và họng phía sau */
    drawRect(c.skin, topLeft = P(66f, 14f), size = Size(34f * s, 68f * s))
    val phar = Path().apply {
        val a = P(62f, 18f); moveTo(a.x, a.y)
        listOf(P(70f, 19f), P(71.5f, 30f), P(71.5f, 55f), P(70.5f, 82f), P(61f, 82f), P(61f, 66f), P(63f, 40f)).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(phar, c.cavity)

    /* ---- hàm dưới (môi dưới, răng dưới, cằm) ---- */
    val chin = Path().apply {
        val a = P(11f, 37f + jawDy); moveTo(a.x, a.y)
        listOf(P(6f, 42f + jawDy), P(6.5f, 50f + jawDy), P(10f, 57f + jawDy), P(22f, 62f + jawDy * 0.7f), P(48f, 66f + jawDy * 0.4f), P(62f, 70f), P(62f, 82f), P(0f, 82f), P(0f, 40f)).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(chin, c.skin)
    /* khoang miệng (nền tối nhạt giữa vòm và sàn miệng) */
    val mouthCav = catmull(listOf(P(12f, 33.5f), P(16f, 26f), P(24f, 21.5f), P(42f, 19f), P(56f, 21f), P(63f, 30f), P(64f, 50f), P(62f, 68f), P(46f, 60f + jawDy * 0.5f), P(26f, 52f + jawDy), P(14f, 44f + jawDy), P(12.5f, 37f + jawDy)), true)
    drawPath(mouthCav, c.cavity)

    /* ---- vòm miệng: lợi, vòm cứng (mô hồng), vòm mềm ---- */
    val palate = Path().apply {
        val a = P(14.6f, 27f); moveTo(a.x, a.y)
        cubicTo(P(15.8f, 25.2f).x, P(15.8f, 25.2f).y, P(17.5f, 25.6f).x, P(17.5f, 25.6f).y, P(19f, 24.8f).x, P(19f, 24.8f).y)
        cubicTo(P(24f, 22f).x, P(24f, 22f).y, P(32f, 19f).x, P(32f, 19f).y, P(42f, 19f).x, P(42f, 19f).y)
        cubicTo(P(47f, 19f).x, P(47f, 19f).y, P(50f, 19.8f).x, P(50f, 19.8f).y, P(52f, 20.5f).x, P(52f, 20.5f).y)
        listOf(P(52f, 17.5f), P(42f, 16f), P(30f, 16.5f), P(18f, 19f), P(12f, 22f)).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(palate, c.tissue)
    drawPath(palate, c.skinLine.copy(alpha = 0.6f), style = Stroke(1.2f))
    /* vòm mềm: nâng (đóng đường mũi) hoặc hạ (hơi đi qua mũi) */
    val v = ps.velum
    val velum = catmull(listOf(P(51.5f, 17.8f), P(58f, 19f + v * 2f), P(63.5f, 25f + v * 5f), P(64.5f + -v * 3.5f, 30.5f + v * 4f), P(62f - v * 3f, 30f + v * 4f), P(57.5f, 24f + v * 4f), P(52f, 21f)), true)
    drawPath(velum, c.tissue)
    drawPath(velum, c.skinLine.copy(alpha = 0.6f), style = Stroke(1.2f))

    /* ---- răng ---- */
    val upTooth = Path().apply { val a = P(12.4f, 26.5f); moveTo(a.x, a.y); listOf(P(11f, 32.5f), P(12f, 35.2f), P(13.8f, 33.5f), P(15f, 27f)).forEach { lineTo(it.x, it.y) }; close() }
    drawPath(upTooth, c.teeth); drawPath(upTooth, c.teethLine, style = Stroke(1.2f))
    val loTooth = Path().apply { val a = P(13f, 44.5f + jawDy); moveTo(a.x, a.y); listOf(P(12.6f, 38f + jawDy), P(13.2f, 36.4f + jawDy), P(14.8f, 37.5f + jawDy), P(15.6f, 44.5f + jawDy)).forEach { lineTo(it.x, it.y) }; close() }
    drawPath(loTooth, c.teeth); drawPath(loTooth, c.teethLine, style = Stroke(1.2f))

    /* ---- môi ---- */
    val close = ps.lipClose; val ld = ps.labioDent
    val upLipBottom = 33.2f + close * 1.3f
    val loLipTop = (35.8f + jawDy) * (1 - close) + 34.5f * close
    val loLipTopLd = loLipTop * (1 - ld) + 35f * ld
    val loX = ld * 4.5f
    val upLip = catmull(listOf(P(9f, 22.5f), P(4.5f - protrude, 25.5f), P(3f - protrude, 30f), P(4f - protrude, upLipBottom), P(8f, upLipBottom + 0.2f), P(11.5f, 30f), P(10.5f, 24f)), true)
    drawPath(upLip, c.skin); drawPath(upLip, c.skinLine, style = Stroke(1.4f))
    val loLip = catmull(listOf(P(12.5f + loX * 0.2f, loLipTopLd + 1f), P(8f + loX, loLipTopLd), P(4f - protrude + loX, loLipTopLd + 0.6f), P(3.6f - protrude + loX * 0.6f, loLipTopLd + 4f), P(6f, loLipTopLd + 7f), P(11f, loLipTopLd + 6f)), true)
    drawPath(loLip, c.skin); drawPath(loLip, c.skinLine, style = Stroke(1.4f))
    /* đường viền mặt: mũi, cằm */
    drawPath(catmull(listOf(P(6f, 0f), P(4f, 10f), P(0.5f, 17.5f), P(1.5f, 20.5f), P(7f, 22.5f)), false), c.skinLine, style = Stroke(1.6f))
    drawPath(catmull(listOf(P(5f, 43f + jawDy), P(6.5f, 50f + jawDy), P(10f, 57f + jawDy), P(22f, 62f + jawDy * 0.7f)), false), c.skinLine, style = Stroke(1.6f))

    /* ---- lưỡi ---- */
    val floorFront = P(16.5f, 45.5f + jawDy)
    val pts = ArrayList<Offset>()
    pts += floorFront
    if (ps.curl > 0.05f) pts += P(ps.tipX - 2.5f * ps.curl, (ps.tipY + 8f).coerceAtMost(44f + jawDy))
    pts += P(ps.tipX, ps.tipY)
    pts += P(ps.bladeX, ps.bladeY)
    pts += P(ps.bodyX, ps.bodyY)
    /* điểm vòm giữa thân và cuống lưỡi cho mặt lưng lưỡi cong tròn */
    pts += P((ps.bodyX + ps.backX) / 2f, (ps.bodyY + ps.backY) / 2f - 1f)
    pts += P(ps.backX, ps.backY)
    pts += P(61f, 50f)
    pts += P(61.5f, 69f)
    pts += P(44f, 59f + jawDy * 0.5f)
    pts += P(26f, 51f + jawDy * 0.9f)
    val tongue = catmull(pts, true)
    drawPath(tongue, c.tongue)
    drawPath(tongue, c.tongueLine, style = Stroke(1.6f, join = StrokeJoin.Round))
    /* rãnh giữa lưỡi (gợi khối) */
    drawPath(catmull(listOf(P(ps.bladeX + 1f, ps.bladeY + 4f), P(ps.bodyX, ps.bodyY + 5f), P(ps.backX - 2f, ps.backY + 8f)), false), c.tongueLine.copy(alpha = 0.35f), style = Stroke(1.2f))

    /* ---- dây thanh ---- */
    val vf = P(66f, 75f)
    if (voiced != null) {
        if (voiced) {
            val wav = Path(); val n = 14
            for (i in 0..n) {
                val x = vf.x - 5f * s + i * (10f * s / n)
                val y = vf.y + sin(i * 1.4f + phase * 6.283f * 3f) * 1.3f * s
                if (i == 0) wav.moveTo(x, y) else wav.lineTo(x, y)
            }
            drawPath(wav, c.voice, style = Stroke(2.4f, cap = StrokeCap.Round))
        } else drawLine(c.text.copy(alpha = 0.7f), Offset(vf.x - 5f * s, vf.y), Offset(vf.x + 5f * s, vf.y), strokeWidth = 2.4f, cap = StrokeCap.Round)
        label(tm, if (voiced) "dây thanh rung" else "dây thanh không rung", P(86f, 75f), if (voiced) c.voice else c.text, 9f, bold = true)
    }

    /* ---- luồng hơi ---- */
    val dashFx = PathEffect.dashPathEffect(floatArrayOf(4f * s, 3f * s), -phase * 7f * s)
    val airStroke = Stroke(2.2f * s / 2.2f + 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dashFx)
    fun midGap(x: Float, tongueY: Float, roofY: Float) = P(x, (tongueY + roofY) / 2f)
    val lipMidY = (upLipBottom + loLipTopLd) / 2f
    val oral = listOf(P(65.5f, 70f), P(66f, 46f), midGap(ps.backX - 2f, ps.backY, 22f), midGap(ps.bodyX, ps.bodyY, 19.5f), midGap((ps.bladeX + ps.tipX) / 2f, (ps.bladeY + ps.tipY) / 2f, 24.5f), P(8f, lipMidY), P(-4f, lipMidY))
    when (air) {
        Airflow.NONE -> {}
        Airflow.NASAL -> {
            val nose = listOf(P(65.5f, 70f), P(66.5f, 40f), P(66f, 24f), P(60f, 13.5f), P(40f, 11.5f), P(18f, 14f), P(4f, 18.5f), P(-6f, 20f))
            drawPath(catmull(nose, false), c.air, style = airStroke)
            arrowHead(nose.last(), nose[nose.size - 2], c.air, 3.2f * s)
            label(tm, "hơi ra mũi", P(-4f, 25.5f), c.air, 9f, bold = true)
        }
        Airflow.STOP, Airflow.AFFRICATE -> {
            /* hơi bị chặn tại điểm tiếp xúc rồi bật ra */
            val stopAt = P(ps.cx, ps.cy)
            val upto = oral.filter { it.x > stopAt.x + 2f * s } + stopAt
            drawPath(catmull(upto, false), c.air, style = airStroke)
            drawLine(c.contact, Offset(stopAt.x - 2f * s, stopAt.y - 2.5f * s), Offset(stopAt.x + 2f * s, stopAt.y + 2.5f * s), strokeWidth = 2.5f, cap = StrokeCap.Round)
            if (air == Airflow.AFFRICATE) label(tm, "chặn → xát", P(ps.cx + 6f, ps.cy + 4.5f), c.contact, 8f, bold = true)
        }
        else -> {
            drawPath(catmull(oral, false), c.air, style = airStroke)
            arrowHead(oral.last(), oral[oral.size - 2], c.air, 3.2f * s)
            if (air == Airflow.LATERAL) label(tm, "hơi thoát hai bên lưỡi", P(30f, 44f + jawDy), c.air, 8.5f, bold = true)
            if (air == Airflow.FRICATIVE) {
                /* tiếng xát ở khe hẹp */
                val g = P(ps.cx, ps.cy)
                for (k in 0..2) drawArc(c.air, -60f, 120f, false, topLeft = Offset(g.x - (2f + k * 1.6f) * s - 3f * s, g.y - (2f + k * 1.6f) * s), size = Size((4f + k * 3.2f) * s, (4f + k * 3.2f) * s), style = Stroke(1.4f))
            }
        }
    }
    /* bật hơi: luồng hơi mạnh trước môi */
    if (aspirated) {
        val o = P(-3f, lipMidY)
        val k = phase
        for (i in 0..2) {
            val r = (2.5f + i * 2.2f + k * 2f) * s
            drawArc(c.air.copy(alpha = (0.9f - i * 0.25f) * (1f - k * 0.5f)), 140f, 80f, false, topLeft = Offset(o.x - r, o.y - r), size = Size(2 * r, 2 * r), style = Stroke(2.2f, cap = StrokeCap.Round))
        }
        label(tm, "💨 bật hơi", P(-6f, lipMidY + 9f), c.air, 9f, bold = true)
    }

    /* ---- điểm tiếp xúc: chấm đỏ nhấp nháy + nhãn ở đỉnh hình, nối bằng đường dẫn ---- */
    val pulse = 0.5f + 0.5f * sin(phase * 6.2832f)
    if (ps.contact > 0.05f) {
        val cpt = P(ps.cx, ps.cy)
        val a = ps.contact.coerceIn(0f, 1f)
        drawCircle(c.contact.copy(alpha = 0.18f * a + 0.15f * a * (1 - pulse)), (2.8f + 2.2f * pulse) * s, cpt)
        if (ps.contact > 0.75f) drawCircle(c.contact.copy(alpha = a), 1.3f * s, cpt)
        else drawCircle(c.contact.copy(alpha = a), 1.6f * s, cpt, style = Stroke(1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 3f))))
    }
    if (contactText.isNotBlank()) {
        val r = tmAlways.measure(contactText, TextStyle(fontSize = 10.sp, color = if (ps.contact > 0.05f) c.contact else c.text, fontWeight = FontWeight.Bold))
        val cxPill = P(34f, 0f).x
        val pillW = r.size.width + 10f; val pillH = r.size.height + 4f
        val left = (cxPill - pillW / 2f).coerceIn(2f, size.width - pillW - 2f); val top = 2f
        if (ps.contact > 0.05f) drawLine(c.contact.copy(alpha = 0.7f), Offset((left + pillW / 2f).coerceIn(left + 6f, left + pillW - 6f), top + pillH), P(ps.cx, ps.cy), strokeWidth = 1.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)))
        drawRoundRect(Color.White.copy(alpha = 0.92f), topLeft = Offset(left, top), size = Size(pillW, pillH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillH / 2f))
        drawRoundRect((if (ps.contact > 0.05f) c.contact else c.text).copy(alpha = 0.6f), topLeft = Offset(left, top), size = Size(pillW, pillH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillH / 2f), style = Stroke(1.2f))
        drawText(r, topLeft = Offset(left + 5f, top + 2f))
    }

    /* ---- môi nhìn thẳng (ô nhỏ góc phải trên) ---- */
    if (lipInset) {
    val box = P(84f, 3f); val bw = 26f * s; val bh = 15f * s
    drawRoundRect(c.skin, topLeft = box, size = Size(bw, bh), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * s))
    val ctr = Offset(box.x + bw / 2f, box.y + bh / 2f - 1f * s)
    val lw = when { round > 0 -> 14f - 8f * round; else -> 14f - 4f * round } * s
    val lh = when { close > 0.6f || ld > 0.6f -> 0.6f; round > 0 -> 4f + 2f * round; else -> 4.4f + 3.5f * ps.jaw + round * 1.6f }.coerceAtLeast(0.6f) * s
    drawOval(c.tissue, topLeft = Offset(ctr.x - lw / 2f - 1.6f * s, ctr.y - lh / 2f - 1.6f * s), size = Size(lw + 3.2f * s, lh + 3.2f * s))
    drawOval(Color(0xFF5B1A22), topLeft = Offset(ctr.x - lw / 2f, ctr.y - lh / 2f), size = Size(lw, lh))
    if (lh > 2.5f * s) drawRect(c.teeth, topLeft = Offset(ctr.x - lw / 3f, ctr.y - lh / 2f), size = Size(lw / 1.5f, 1.1f * s))
    label(tm, when { close > 0.6f -> "môi khép"; ld > 0.6f -> "môi dưới chạm răng trên"; round > 0.5f -> "môi tròn, chu ra"; round < -0.5f -> "môi bành (cười)"; else -> "môi tự nhiên" }, Offset(ctr.x, box.y + bh + 4.5f * s), c.text, 8.5f)
    }

    /* ---- nhãn bộ phận ---- */
    if (tm != null) {
        label(tm, "khoang mũi", P(36f, 12f), c.text, 8.5f)
        label(tm, "vòm cứng", P(36f, 22.2f), c.text, 8.5f)
        label(tm, "vòm mềm", P(57.5f, 15.5f), c.text, 8.5f)
        drawLine(c.text.copy(alpha = 0.5f), P(17f, 23.4f), P(16.6f, 25.4f), strokeWidth = 1f)
        label(tm, "lợi", P(17.5f, 21.6f), c.text, 8.5f)
        fun lead(text: String, at: Offset, to: Offset) { drawLine(c.text.copy(alpha = 0.5f), Offset(at.x + 5f * s, at.y), to, strokeWidth = 1f); label(tm, text, at, c.text, 8.5f) }
        lead("răng", P(-8f, 28.5f), P(11.4f, 31f))
        lead("môi", P(-8f, 40f + jawDy * 0.5f), P(3.8f, 38f + jawDy))
        label(tm, "lưỡi", P((ps.bodyX + 44f) / 2f, ((ps.bodyY + 52f) / 2f) + 3f), Color.White, 9f, bold = true)
        label(tm, "họng", P(68f, 50f), c.text, 8.5f)
    }
}
