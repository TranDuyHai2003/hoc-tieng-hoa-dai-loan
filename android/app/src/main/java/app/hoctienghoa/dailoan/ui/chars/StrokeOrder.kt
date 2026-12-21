package app.hoctienghoa.dailoan.ui.chars

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.chars.CharData
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* Hoạt hình thứ tự nét (Canvas) và chế độ tập viết bằng ngón tay, dữ liệu offline trong assets/strokes. */

private const val MASK_WIDTH = 200f
private const val PAD_FRAC = 0.04f

/** Hoạt hình thứ tự nét + chế độ tập viết bằng ngón tay.
 *  startInQuiz = mở thẳng chế độ tập viết; autoPlay = tự chạy hoạt hình khi mở; boxSize = cạnh ô chữ */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StrokeOrder(
    ch: String,
    modifier: Modifier = Modifier,
    onWritten: (() -> Unit)? = null,
    startInQuiz: Boolean = false,
    autoPlay: Boolean = true,
    boxSize: Dp = 220.dp,
) {
    /* first = đã nạp xong (có hoặc không có dữ liệu), second = dữ liệu nét */
    val state by produceState(StrokeRepo.peek(ch).let { (it != null || StrokeRepo.knownMissing(ch)) to it }, ch) { value = true to StrokeRepo.get(ch) }
    val data = state.second
    val loading = !state.first
    val written by rememberUpdatedState(onWritten)

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val d = data
        when {
            d != null -> StrokeBoard(d, startInQuiz, autoPlay, boxSize) { written?.invoke() }
            loading -> Box(Modifier.size(boxSize), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else -> {
                HanziText(ch, size = 96.sp)
                Muted("Chưa có dữ liệu thứ tự nét cho chữ $ch. Hãy chép tay theo mẫu chữ trên, từ trên xuống, trái sang phải, ngoài trước trong sau.", size = 13.sp)
            }
        }
        if (CharData.twStrokeOrderDiffers(ch)) {
            Text(
                "⚠️ Dữ liệu nét theo chuẩn Đại Lục. Thứ tự nét chuẩn Đài Loan (教育部) của chữ này có thể khác; khi đi học hãy theo cách giáo viên Đài Loan dạy.",
                fontSize = 12.sp, color = AppTheme.colors.warn, textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StrokeBoard(d: CharStrokes, startInQuiz: Boolean, autoPlay: Boolean, boxSize: Dp, onWritten: () -> Unit) {
    val scope = rememberCoroutineScope()
    var quiz by remember(d) { mutableStateOf(startInQuiz) }
    var drawn by remember(d) { mutableIntStateOf(0) }
    var partial by remember(d) { mutableFloatStateOf(0f) }
    var slow by remember { mutableStateOf(false) }
    var job by remember(d) { mutableStateOf<Job?>(null) }
    var msg by remember(d) { mutableStateOf(if (startInQuiz) "Vẽ từng nét theo đúng thứ tự. Sai 3 lần máy sẽ gợi ý." else "Xem kỹ hướng và thứ tự từng nét.") }
    var misses by remember(d) { mutableIntStateOf(0) }
    var mistakes by remember(d) { mutableIntStateOf(0) }
    var done by remember(d) { mutableStateOf(false) }
    var hintIdx by remember(d) { mutableIntStateOf(-1) }
    val hintAnim = remember(d) { Animatable(0f) }
    var badFlash by remember(d) { mutableStateOf(false) }
    val user = remember(d) { mutableStateListOf<Offset>() }
    val n = d.count

    val strokeColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.13f)
    val gridColor = Color(0xFFDC2626).copy(alpha = 0.28f)
    val drawColor = AppTheme.colors.ok
    val badColor = AppTheme.colors.bad
    val hintColor = AppTheme.colors.warn

    suspend fun animateStroke(i: Int, speed: Float) {
        val len = d.animLens[i]
        val dur = ((len + 600f) / (3f * speed)).coerceAtLeast(80f)
        partial = 0f
        val start = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val p = ((now - start) / 1_000_000f / dur).coerceAtMost(1f)
            partial = p
            if (p >= 1f) break
        }
        drawn = i + 1; partial = 0f
    }
    val speed = { if (slow) 0.5f else 1.4f }
    fun play() {
        job?.cancel(); quiz = false; done = false; user.clear(); hintIdx = -1
        job = scope.launch {
            drawn = 0; partial = 0f; delay(250)
            for (i in 0 until n) { animateStroke(i, speed()); delay((250 / speed()).toLong()) }
        }
    }
    fun step() {
        job?.cancel(); quiz = false; done = false; user.clear()
        if (drawn >= n) drawn = 0
        val i = drawn
        job = scope.launch { animateStroke(i, speed()) }
        msg = "Nét ${i + 1}/$n."
    }
    fun startQuiz() {
        job?.cancel(); quiz = true; drawn = 0; partial = 0f; misses = 0; mistakes = 0; done = false; user.clear(); hintIdx = -1
        msg = "Vẽ từng nét theo đúng thứ tự. Sai 3 lần máy sẽ gợi ý."
    }
    fun flashHint(i: Int) {
        job?.cancel()
        job = scope.launch {
            hintIdx = i; hintAnim.snapTo(0f)
            hintAnim.animateTo(1f, tween(((d.animLens[i] + 600f) / 2.4f).toInt()))
            delay(500); hintIdx = -1
        }
    }
    fun evaluate(ptsCanvas: List<Offset>, side: Float) {
        if (!quiz || done || drawn >= n) return
        val pad = side * PAD_FRAC; val sc = (side - 2 * pad) / StrokeRepo.BOX
        val pts = ptsCanvas.map { Offset((it.x - pad) / sc, (it.y - pad) / sc) }
        val r = StrokeMatcher.matches(pts, d.medians, drawn)
        if (r.isMatch) {
            drawn += 1; misses = 0; hintIdx = -1; user.clear()
            if (drawn >= n) {
                done = true; Haptics.ok()
                msg = "🎉 Viết xong chữ ${d.ch} với $mistakes lỗi. Viết lại 2 lần nữa để nhớ tay."
                onWritten()
            } else msg = "Đúng nét $drawn/$n."
        } else {
            misses += 1; mistakes += 1; Haptics.bad()
            msg = if (r.backwards) "Nét ${drawn + 1} viết ngược chiều, thử lại." else "Nét ${drawn + 1} chưa đúng, thử lại."
            badFlash = true
            scope.launch { delay(350); if (badFlash) { badFlash = false; user.clear() } }
            if (misses >= 3) { msg += " Xem gợi ý nét màu cam."; flashHint(drawn) }
        }
    }

    LaunchedEffect(d) { if (startInQuiz) startQuiz() else if (autoPlay) play() else drawn = n }
    DisposableEffect(d) { onDispose { job?.cancel() } }

    val input = if (quiz) Modifier.pointerInput(d, quiz) {
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            user.clear(); badFlash = false; user += down.position
            while (true) {
                val ev = awaitPointerEvent()
                val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (!c.pressed) { c.consume(); break }
                if ((c.position - user.last()).getDistance() > 2f) user += c.position
                c.consume()
            }
            evaluate(user.toList(), size.width.toFloat())
        }
    } else Modifier

    Canvas(Modifier.size(boxSize).then(input)) {
        val side = size.minDimension
        drawGrid(side, gridColor)
        val pad = side * PAD_FRAC; val sc = (side - 2 * pad) / StrokeRepo.BOX
        withTransform({ translate(pad, pad); scale(sc, sc, pivot = Offset.Zero) }) {
            d.outlines.forEach { drawPath(it, outlineColor) }
            for (i in 0 until drawn.coerceAtMost(n)) drawPath(d.outlines[i], strokeColor)
            if (!quiz && drawn < n && partial > 0f) revealStroke(d, drawn, partial, strokeColor)
            if (hintIdx in 0 until n) revealStroke(d, hintIdx, hintAnim.value, hintColor.copy(alpha = 0.85f))
        }
        if (user.size >= 2) {
            val p = Path().apply { moveTo(user[0].x, user[0].y); for (k in 1 until user.size) lineTo(user[k].x, user[k].y) }
            drawPath(p, if (badFlash) badColor else drawColor, style = Stroke(width = side * 0.035f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
    Text(msg, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { play(); msg = "Xem kỹ hướng và thứ tự từng nét." }) { Text("▶ Xem lại") }
        OutlinedButton(onClick = { step() }) { Text("⏭ Từng nét") }
        OutlinedButton(onClick = { slow = !slow }) { Text(if (slow) "🐢 Chậm" else "🐇 Nhanh") }
        if (quiz && !done && drawn < n) OutlinedButton(onClick = { mistakes += 1; flashHint(drawn) }) { Text("💡 Gợi ý") }
        Button(onClick = { startQuiz() }) { Text(if (done) "✍️ Viết lại" else "✍️ Tập viết") }
    }
}

/** Ô 米字格: viền liền, hai đường giữa và hai đường chéo nét đứt */
private fun DrawScope.drawGrid(side: Float, c: Color) {
    val w = 1.dp.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))
    drawRect(c, size = androidx.compose.ui.geometry.Size(side, side), style = Stroke(width = w * 1.5f))
    drawLine(c, Offset(side / 2, 0f), Offset(side / 2, side), w, pathEffect = dash)
    drawLine(c, Offset(0f, side / 2), Offset(side, side / 2), w, pathEffect = dash)
    drawLine(c, Offset(0f, 0f), Offset(side, side), w, pathEffect = dash)
    drawLine(c, Offset(side, 0f), Offset(0f, side), w, pathEffect = dash)
}

/** Vẽ một phần nét: đường giữa dày được vẽ dần, cắt theo viền nét */
private fun DrawScope.revealStroke(d: CharStrokes, i: Int, frac: Float, color: Color) {
    if (frac <= 0f) return
    val seg = Path()
    PathMeasure().apply { setPath(d.animPaths[i], false); getSegment(0f, d.animLens[i] * frac.coerceIn(0f, 1f), seg, true) }
    clipPath(d.outlines[i]) {
        drawPath(seg, color, style = Stroke(width = MASK_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
