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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.sin

/* [Agent C] Môi nhìn thẳng (hoạt ảnh), bộ đếm bước dùng chung cho sơ đồ miệng + môi, và mẩu giấy thử bật hơi. */

/** Bộ đếm bước dùng chung để sơ đồ mặt cắt và môi nhìn thẳng chuyển động cùng nhau (vần kép, vần mũi) */
@Stable
class ArticulationPlayer internal constructor() {
    var step by mutableIntStateOf(0); internal set
    var playing by mutableStateOf(true)
    internal var gen by mutableIntStateOf(0)
    /** Chạy lại từ tư thế đầu */
    fun replay() { step = 0; playing = true; gen++ }
}

/** n: số bước; key: đổi âm thì bắt đầu lại từ bước 0. Lặp: mỗi bước stepMs, dừng thêm ở bước cuối */
@Composable
fun rememberArticulationPlayer(n: Int, key: Any?, stepMs: Long = 1100): ArticulationPlayer {
    val p = remember(key) { ArticulationPlayer() }
    LaunchedEffect(p, n, p.playing, p.gen) {
        if (n < 2 || !p.playing) return@LaunchedEffect
        while (true) {
            delay(if (p.step % n == n - 1) stepMs + 900 else stepMs)
            p.step = (p.step + 1) % n
        }
    }
    return p
}

/** Suy trạng thái môi từ tư thế cấu âm (khi nội dung không ghi lip) */
fun lipFromPose(key: String): LipState {
    val p = MouthPoses.get(key)
    val o = if (p.lipClose > 0.5f) 0f else (0.1f + p.jaw * 0.9f).coerceIn(0f, 1f)
    return when {
        p.lipRound > 0.15f -> LipState("round", p.lipRound, o, p.labioDent > 0.5f)
        p.lipRound < -0.15f -> LipState("spread", -p.lipRound, o, p.labioDent > 0.5f)
        else -> LipState("neutral", 1f, o, p.labioDent > 0.5f)
    }
}

private data class LipNum(val r: Float, val o: Float, val ld: Float) {
    fun lerp(b: LipNum, t: Float) = LipNum(r + (b.r - r) * t, o + (b.o - o) * t, ld + (b.ld - ld) * t)
}

private fun LipState.num() = LipNum(when (s) { "round" -> k; "spread" -> -k; else -> 0f }.coerceIn(-1f, 1f), o.coerceIn(0f, 1f), if (ld) 1f else 0f)

/** Mô tả ngắn bằng tiếng Việt cho trạng thái môi */
fun lipCaption(l: LipState): String {
    val shape = when { l.ld -> "răng trên chạm môi dưới"; l.o < 0.03f -> "hai môi khép kín"; l.s == "round" && l.k > 0.6f -> "môi tròn, chu ra"; l.s == "round" -> "môi hơi tròn"; l.s == "spread" && l.k > 0.6f -> "môi dẹt, nhoẻn cười"; l.s == "spread" -> "môi hơi dẹt"; else -> "môi tự nhiên" }
    val open = when { l.ld || l.o < 0.03f -> ""; l.o >= 0.75f -> " · mở to"; l.o >= 0.35f -> " · mở vừa"; else -> " · mở nhỏ" }
    return shape + open
}

/**
 * Môi nhìn thẳng: hình môi (tròn / dẹt / tự nhiên), độ mở miệng, răng, đầu lưỡi thấy được qua khe miệng;
 * f: răng trên đặt lên môi dưới. states: các trạng thái nối nhau (vần kép), step: bước hiện tại (dùng chung với MouthDiagram).
 */
@Composable
fun LipView(states: List<LipState>, step: Int, modifier: Modifier = Modifier, caption: Boolean = true) {
    val seq = states.ifEmpty { listOf(LipState()) }
    val cur = seq[((step % seq.size) + seq.size) % seq.size]
    val target = cur.num()
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val prog = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (target == to) return@LaunchedEffect
        from = from.lerp(to, prog.value); to = target
        prog.snapTo(0f)
        prog.animateTo(1f, tween(if (seq.size > 1) 420 else 650, easing = FastOutSlowInEasing))
    }
    val l = from.lerp(to, prog.value)
    val skin = Color(0xFFF3C9A8); val skinLine = Color(0xFFB07A5A); val lip = Color(0xFFD9707A); val lipDark = Color(0xFFA84452)
    val mouth = Color(0xFF4A1620); val teeth = Color(0xFFFFFDF5); val tongue = Color(0xFFE0606E)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.35f)) {
            val w = size.width; val h = size.height; val cx = w / 2f; val cy = h * 0.52f
            drawRoundRect(skin, size = size, cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f))
            /* mũi phía trên cho dễ nhận ra hướng nhìn */
            drawArc(skinLine.copy(alpha = 0.5f), 20f, 140f, false, topLeft = Offset(cx - w * 0.09f, h * 0.02f), size = Size(w * 0.18f, h * 0.14f), style = Stroke(2.5f))
            val r = l.r
            /* độ rộng miệng: dẹt rộng ra, tròn thu hẹp; độ cao khe mở theo o */
            val mw = w * (0.46f - 0.16f * r.coerceAtLeast(0f) + 0.12f * (-r).coerceAtLeast(0f))
            val openH = h * 0.36f * l.o * (1f - 0.35f * (-r).coerceAtLeast(0f)) + h * 0.06f * r.coerceAtLeast(0f) * (if (l.o > 0.03f) 1f else 0f)
            val lipTh = h * (0.075f + 0.04f * r.coerceAtLeast(0f))
            val oh = max(openH, 1f)
            /* môi ngoài: hình bầu, môi trên có "cung" nhẹ */
            val outer = Path().apply {
                val left = cx - mw / 2f - lipTh * 0.6f; val right = cx + mw / 2f + lipTh * 0.6f
                val top = cy - oh / 2f - lipTh; val bot = cy + oh / 2f + lipTh * 1.1f
                moveTo(left, cy)
                cubicTo(left + mw * 0.12f, top, cx - mw * 0.2f, top - lipTh * 0.2f, cx, top + lipTh * 0.25f)
                cubicTo(cx + mw * 0.2f, top - lipTh * 0.2f, right - mw * 0.12f, top, right, cy)
                cubicTo(right - mw * 0.1f, bot, left + mw * 0.1f, bot, left, cy)
                close()
            }
            drawPath(outer, lip)
            drawPath(outer, lipDark, style = Stroke(2f))
            /* khe miệng */
            val inner = Path().apply {
                val left = cx - mw / 2f; val right = cx + mw / 2f
                moveTo(left, cy)
                cubicTo(left + mw * 0.15f, cy - oh * 0.62f, right - mw * 0.15f, cy - oh * 0.62f, right, cy)
                cubicTo(right - mw * 0.15f, cy + oh * 0.62f, left + mw * 0.15f, cy + oh * 0.62f, left, cy)
                close()
            }
            if (l.o > 0.03f || l.ld > 0.5f) {
                drawPath(inner, mouth)
                clipPath(inner) {
                    /* răng trên */
                    val tH = (h * 0.07f).coerceAtMost(oh * 0.45f + h * 0.02f)
                    drawRect(teeth, topLeft = Offset(cx - mw * 0.36f, cy - oh / 2f - 2f), size = Size(mw * 0.72f, tH + 2f))
                    for (i in -2..2) drawLine(Color(0xFFD1D5DB), Offset(cx + i * mw * 0.12f, cy - oh / 2f), Offset(cx + i * mw * 0.12f, cy - oh / 2f + tH), strokeWidth = 1.2f)
                    /* răng dưới khi mở to */
                    if (l.o > 0.45f) drawRect(teeth, topLeft = Offset(cx - mw * 0.3f, cy + oh / 2f - h * 0.05f), size = Size(mw * 0.6f, h * 0.06f))
                    /* đầu lưỡi */
                    if (l.o > 0.15f) drawOval(tongue, topLeft = Offset(cx - mw * 0.28f, cy + oh * 0.12f), size = Size(mw * 0.56f, oh * 0.7f))
                }
            } else {
                /* khép: đường khép môi */
                drawLine(lipDark, Offset(cx - mw / 2f, cy), Offset(cx + mw / 2f, cy), strokeWidth = 3f, cap = StrokeCap.Round)
            }
            /* f: răng trên đặt lên môi dưới */
            if (l.ld > 0.05f) {
                val a = l.ld
                drawRect(teeth.copy(alpha = a), topLeft = Offset(cx - mw * 0.3f, cy - h * 0.035f), size = Size(mw * 0.6f, h * 0.07f))
                for (i in -2..2) drawLine(Color(0xFFD1D5DB).copy(alpha = a), Offset(cx + i * mw * 0.1f, cy - h * 0.035f), Offset(cx + i * mw * 0.1f, cy + h * 0.035f), strokeWidth = 1.2f)
            }
            /* nếp chu môi / khoé cười */
            if (r > 0.3f) for (i in 0 until 8) {
                val ang = i * 45f
                rotate(ang, Offset(cx, cy)) { drawLine(lipDark.copy(alpha = 0.35f * r), Offset(cx + mw / 2f + lipTh * 0.2f, cy), Offset(cx + mw / 2f + lipTh * 0.9f, cy), strokeWidth = 2f, cap = StrokeCap.Round) }
            }
            if (r < -0.3f) {
                val a = -r
                drawArc(skinLine.copy(alpha = 0.5f * a), 200f, 70f, false, topLeft = Offset(cx - mw / 2f - lipTh * 2.2f, cy - lipTh * 1.6f), size = Size(lipTh * 2.4f, lipTh * 3.2f), style = Stroke(2.5f))
                drawArc(skinLine.copy(alpha = 0.5f * a), -90f, 70f, false, topLeft = Offset(cx + mw / 2f - lipTh * 0.2f, cy - lipTh * 1.6f), size = Size(lipTh * 2.4f, lipTh * 3.2f), style = Stroke(2.5f))
            }
        }
        if (caption) Text(lipCaption(seq[((step % seq.size) + seq.size) % seq.size]), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/**
 * Mẩu giấy thử bật hơi treo trước miệng: âm bật hơi → giấy bay phấp phới; không bật hơi → giấy gần như đứng yên.
 */
@Composable
fun PaperStrip(aspirated: Boolean, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "paper")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "t")
    val air = AppTheme.colors.user
    val onV = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.width(84.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.width(84.dp).height(70.dp)) {
            val w = size.width; val h = size.height
            /* thanh treo */
            drawLine(onV, Offset(w * 0.45f, 4f), Offset(w * 0.95f, 4f), strokeWidth = 3f, cap = StrokeCap.Round)
            /* góc lệch: bật hơi = phồng ra nhanh rồi rung; không bật hơi = rung rất nhẹ */
            val puff = if (aspirated) { val k = (t * 1.4f).coerceAtMost(1f); val env = sin(k * Math.PI.toFloat()); 38f * env + 4f * sin(t * 40f) * env } else 2f * sin(t * 6.283f * 2f)
            rotate(puff, Offset(w * 0.7f, 6f)) {
                val p = Path().apply {
                    moveTo(w * 0.62f, 6f); lineTo(w * 0.78f, 6f)
                    quadraticTo(w * 0.8f, h * 0.55f, w * 0.77f + puff * 0.1f, h - 4f)
                    lineTo(w * 0.61f + puff * 0.1f, h - 4f)
                    quadraticTo(w * 0.64f, h * 0.55f, w * 0.62f, 6f)
                    close()
                }
                drawPath(p, Color.White); drawPath(p, onV.copy(alpha = 0.6f), style = Stroke(1.5f))
            }
            /* luồng hơi từ trái sang */
            if (aspirated) {
                val k = (t * 1.4f).coerceAtMost(1f)
                if (k < 1f) for (i in 0..2) {
                    val y = h * (0.35f + i * 0.15f); val x0 = w * 0.02f + k * w * 0.3f
                    drawLine(air.copy(alpha = 1f - k), Offset(x0, y), Offset(x0 + w * 0.18f, y), strokeWidth = 3f, cap = StrokeCap.Round)
                }
            }
        }
        Text(if (aspirated) "giấy bay" else "giấy đứng yên", fontSize = 11.sp, color = onV)
    }
}
