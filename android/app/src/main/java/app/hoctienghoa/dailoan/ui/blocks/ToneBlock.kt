package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.QuizGen
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.plan.ToneQ
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.toneColor
import app.hoctienghoa.dailoan.ui.speak.SpeakPractice
import kotlin.math.roundToInt

/* Nghe đoán thanh điệu (port blockTone/runToneDrill): 10 chữ, nghe rồi chọn thanh 1–4 (có hình dạng thanh), đạt ≥ 70%.
   Lưu: ds.tone = % cao nhất. Sau mỗi câu có thể bấm "🎤 Nói thử" để chấm thanh bằng cao độ. */

private val TONE_HINT = listOf("ā cao đều", "á đi lên", "ǎ xuống lên", "à rơi mạnh")

/** Hình dạng thanh theo thang 5 mức của Chao Nguyên Nhậm: 55, 35, 214, 51 */
private val TONE_SHAPE = mapOf(
    1 to listOf(0f to 5f, 1f to 5f),
    2 to listOf(0f to 3f, 1f to 5f),
    3 to listOf(0f to 2f, 0.5f to 1f, 1f to 4f),
    4 to listOf(0f to 5f, 1f to 1f),
)

@Composable
internal fun ToneShape(tone: Int, color: Color, modifier: Modifier = Modifier) {
    val grid = color.copy(alpha = 0.15f)
    Canvas(modifier) {
        val pad = 6.dp.toPx()
        val w = size.width - 2 * pad; val h = size.height - 2 * pad
        fun y(level: Float) = pad + h * (5f - level) / 4f
        for (l in 1..5) drawLine(grid, Offset(pad, y(l.toFloat())), Offset(pad + w, y(l.toFloat())), strokeWidth = 1.dp.toPx())
        val pts = TONE_SHAPE[tone] ?: return@Canvas
        val path = Path()
        val xy = pts.map { (x, l) -> Offset(pad + w * x, y(l)) }
        path.moveTo(xy[0].x, xy[0].y)
        if (xy.size == 3) {
            /* đường cong đi qua điểm giữa: điểm điều khiển = 2·giữa − trung bình hai đầu */
            val cx = 2 * xy[1].x - (xy[0].x + xy[2].x) / 2; val cy = 2 * xy[1].y - (xy[0].y + xy[2].y) / 2
            path.quadraticTo(cx, cy, xy[2].x, xy[2].y)
        } else xy.drop(1).forEach { path.lineTo(it.x, it.y) }
        drawPath(path, color, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun ToneBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val ds = remember { Store.day(s.id, day) }
    var phase by remember { mutableIntStateOf(0) }
    var run by remember { mutableIntStateOf(0) }
    var qs by remember { mutableStateOf<List<ToneQ>>(emptyList()) }
    var correct by remember { mutableIntStateOf(0) }
    fun start() { qs = QuizGen.toneDrill(s, 10); run++; phase = 1 }
    when (phase) {
        0 -> IntroScreen(onClose, "🎵", "Nghe đoán thanh điệu · 10 lần", "Máy đọc một chữ, bạn chọn thanh 1–4. Nhìn hình dạng thanh để nhớ: thanh 1 cao đều, thanh 2 đi lên, thanh 3 xuống thấp rồi lên, thanh 4 rơi mạnh.",
            sub = "Cần ≥ 70%. Cao nhất hôm nay: ${ds.tone}%", onStart = { start() }) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (1..4).forEach { t ->
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        ToneShape(t, toneColor(t), Modifier.width(64.dp).height(48.dp))
                        Text("$t", fontWeight = FontWeight.Bold, color = toneColor(t))
                    }
                }
            }
        }
        1 -> if (qs.isEmpty()) IntroScreen(onClose, "🤷", "Chưa đủ dữ liệu", "Tuần này chưa có chữ nào để luyện thanh.", startLabel = "Về danh sách", onStart = onClose)
        else androidx.compose.runtime.key(run) {
            ToneRun(qs, onClose) { c ->
                correct = c
                val pct = (100.0 * c / qs.size).roundToInt()
                if (pct > ds.tone) ds.tone = pct
                Store.logActivity()
                commit(s)
                phase = 2
            }
        }
        else -> {
            val pct = if (qs.isEmpty()) 0 else (100.0 * correct / qs.size).roundToInt()
            val ok = pct >= 70
            CompletionScreen(
                xp = correct * 2 + if (ok) 5 else 0, title = if (ok) "Tai bạn đã nghe ra thanh điệu!" else "Chưa đạt",
                ok = ok, lines = listOf("$pct% ($correct/${qs.size}) · cần ≥ 70%", "Cao nhất hôm nay: ${ds.tone}%") + (if (!ok) listOf("Nghe lại bài thanh điệu rồi thử lại.") else emptyList()),
                primaryLabel = if (ok) "Tiếp tục" else "Làm lại", onPrimary = { if (ok) onClose() else start() },
                secondaryLabel = if (ok) "Làm lại" else "Về danh sách nhiệm vụ", onSecondary = { if (ok) start() else onClose() },
            )
        }
    }
}

@Composable
private fun ToneRun(qs: List<ToneQ>, onClose: () -> Unit, onFinish: (Int) -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    val q = qs[i]
    var sel by remember(i) { mutableIntStateOf(0) }
    var answered by remember(i) { mutableStateOf(false) }
    var mic by remember(i) { mutableStateOf(false) }
    LaunchedEffect(i) { say(q.ch) }
    val ok = sel == q.tone
    LessonScaffold(
        progress = (i + if (answered) 1f else 0f) / qs.size, onClose = onClose, trailing = "${i + 1}/${qs.size}",
        bottom = {
            if (!answered) BottomBar {
                BigButton("Kiểm tra", {
                    answered = true
                    if (ok) { correct++; Haptics.ok() } else Haptics.bad()
                }, Modifier.weight(1f), enabled = sel > 0)
            } else FeedbackPanel(ok, if (ok) "Chính xác!" else "Thanh ${q.tone}, không phải thanh $sel", if (i + 1 < qs.size) "Tiếp tục" else "Xem điểm", {
                if (i + 1 >= qs.size) onFinish(correct) else i++
            }) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HanziText(q.ch, 40.sp)
                    Column(Modifier.weight(1f)) {
                        Text(runCatching { Pinyin.toMark(q.pinyin) }.getOrDefault(q.pinyin), fontSize = 22.sp, color = toneColor(q.tone), fontWeight = FontWeight.Bold)
                        Text(TONE_HINT.getOrElse(q.tone - 1) { "" }, fontSize = 14.sp)
                    }
                    ToneShape(q.tone, toneColor(q.tone), Modifier.width(64.dp).height(44.dp))
                    SpeakIcon(q.ch)
                }
                TextButton(onClick = { mic = !mic }) { Text(if (mic) "Ẩn 🎤" else "🎤 Nói thử chữ này") }
                if (mic) SpeakPractice(PracticeItem("tone$i", q.ch, q.pinyin), onScore = {}, compact = true)
            }
        },
    ) {
        BigSpeaker(q.ch)
        Text("Chữ vừa nghe mang thanh mấy?", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        listOf(listOf(1, 2), listOf(3, 4)).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t ->
                    val st = when {
                        answered && t == q.tone -> 2
                        answered && t == sel -> 3
                        !answered && t == sel -> 1
                        else -> 0
                    }
                    OptionCard(st, enabled = !answered, onClick = { sel = t }, modifier = Modifier.weight(1f)) {
                        Text("Thanh $t", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = toneColor(t))
                        ToneShape(t, toneColor(t), Modifier.fillMaxWidth().height(56.dp))
                        Text(TONE_HINT[t - 1], fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
