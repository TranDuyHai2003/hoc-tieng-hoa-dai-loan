package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.chars.CharData
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.PairQ
import app.hoctienghoa.dailoan.plan.QuizGen
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.theme.AppTheme

/* Nghe phân biệt cặp âm dễ lẫn (port blockPairs/runPairDrill): 10 câu, máy đọc một trong hai chữ, chọn chữ nghe được.
   Lưu: ds.pairs = số câu đúng cao nhất (đạt ≥ 8/10). */

/** Chạy 10 câu; onFinish(số câu đúng) */
@Composable
internal fun PairRun(qs: List<PairQ>, onClose: () -> Unit, onFinish: (Int) -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    val q = qs[i]
    val p = q.pair
    val target = p.getOrElse(q.side) { "" }
    var sel by remember(i) { mutableIntStateOf(-1) }
    var answered by remember(i) { mutableStateOf(false) }
    LaunchedEffect(i) { say(target) }
    val ok = sel == q.side
    LessonScaffold(
        progress = (i + if (answered) 1f else 0f) / qs.size, onClose = onClose, trailing = "${i + 1}/${qs.size}",
        bottom = {
            if (!answered) BottomBar {
                BigButton("Kiểm tra", { answered = true; if (ok) { correct++; Haptics.ok() } else Haptics.bad() }, Modifier.weight(1f), enabled = sel >= 0)
            } else FeedbackPanel(ok, if (ok) "Đúng rồi!" else "Máy đọc: $target", if (i + 1 < qs.size) "Tiếp tục" else "Xem kết quả", {
                if (i + 1 >= qs.size) onFinish(correct) else i++
            }) {
                Text("Nghe lại cả hai:", fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(0, 2).forEach { k ->
                        OutlinedButton(onClick = { say(p.getOrElse(k) { "" }) }) {
                            HanziText(p.getOrElse(k) { "" }, 22.sp); Text("  " + p.getOrElse(k + 1) { "" })
                        }
                    }
                }
                if (p.getOrElse(4) { "" }.isNotBlank()) Muted(p[4], 13)
            }
        },
    ) {
        if (p.getOrElse(4) { "" }.isNotBlank()) Muted(p[4], 13)
        BigSpeaker(target)
        Text("Bạn nghe thấy chữ nào?", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(0, 2).forEach { k ->
                val st = when {
                    answered && k == q.side -> 2
                    answered && k == sel -> 3
                    !answered && k == sel -> 1
                    else -> 0
                }
                OptionCard(st, enabled = !answered, onClick = { sel = k }, modifier = Modifier.weight(1f)) {
                    HanziText(p.getOrElse(k) { "" }, 52.sp, align = TextAlign.Center)
                    Text(p.getOrElse(k + 1) { "" }, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                }
            }
        }
    }
}

/** Bản độc lập (tab Mẹo): làm 10 câu, hiện kết quả + Làm lại; onDone(số đúng) gọi khi có kết quả */
@Composable
internal fun PairDrillStandalone(pref: List<List<String>>, onDone: (Int) -> Unit, modifier: Modifier) {
    var run by remember { mutableIntStateOf(0) }
    var result by remember { mutableIntStateOf(-1) }
    val qs = remember(run) { QuizGen.pairDrill(pref, 10) }
    Column(modifier.fillMaxWidth().fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (result >= 0) {
            LaunchedEffect(run) { Store.logActivity(); onDone(result) }
            Panel(accent = if (result >= 8) AppTheme.colors.ok else AppTheme.colors.warn) {
                Text("$result/${qs.size}", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = if (result >= 8) AppTheme.colors.ok else AppTheme.colors.warn, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Text(if (result >= 8) "✅ Tai bạn phân biệt tốt." else "Chưa đạt 8/10. Nghe lại các cặp sai bằng nút loa rồi thử lại.", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                BigButton("Làm lại", { result = -1; run++ })
            }
        } else if (qs.isEmpty()) Muted("Chưa có cặp âm nào.")
        else Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            key(run) {
                /* lấp đầy chỗ được cấp; nếu nằm trong trang cuộn (chiều cao vô hạn) thì tối đa 680 dp */
                Box(Modifier.fillMaxWidth().heightIn(max = 680.dp).fillMaxHeight()) {
                    PairRun(qs, onClose = { result = -1; run++ }) { c -> result = c }
                }
            }
        }
    }
}

@Composable
internal fun PairsBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val ds = remember { Store.day(s.id, day) }
    val wp = remember { runCatching { CharData.weekPairs(s) }.getOrDefault(emptyList()) }
    var phase by remember { mutableIntStateOf(0) }
    var run by remember { mutableIntStateOf(0) }
    var qs by remember { mutableStateOf<List<PairQ>>(emptyList()) }
    var correct by remember { mutableIntStateOf(0) }
    fun start() { qs = QuizGen.pairDrill(wp, 10); run++; phase = 1 }
    when (phase) {
        0 -> IntroScreen(onClose, "👂", "Nghe phân biệt cặp âm dễ lẫn",
            "Máy đọc một trong hai chữ, bạn chọn chữ nghe được. " + (if (wp.isNotEmpty()) "${wp.size} cặp đầu lấy từ nội dung tuần này, còn lại chọn ngẫu nhiên." else "Các cặp chọn ngẫu nhiên."),
            sub = "Cần đúng ≥ 8/10. Cao nhất hôm nay: ${ds.pairs}/10", startLabel = "▶ Bắt đầu 10 câu", onStart = { start() })
        1 -> if (qs.isEmpty()) IntroScreen(onClose, "🤷", "Chưa có cặp âm", "", startLabel = "Về danh sách", onStart = onClose)
        else key(run) {
            PairRun(qs, onClose) { c ->
                correct = c
                if (c > ds.pairs) ds.pairs = c
                Store.logActivity()
                commit(s)
                phase = 2
            }
        }
        else -> {
            val ok = correct >= 8
            CompletionScreen(
                xp = correct * 2 + if (ok) 5 else 0, title = if (ok) "Tai bạn phân biệt tốt!" else "Chưa đạt 8/10",
                ok = ok, lines = listOf("$correct/${qs.size} câu đúng", "Cao nhất hôm nay: ${ds.pairs}/10"),
                primaryLabel = if (ok) "Tiếp tục" else "Làm lại", onPrimary = { if (ok) onClose() else start() },
                secondaryLabel = if (ok) "Làm lại" else "Về danh sách nhiệm vụ", onSecondary = { if (ok) start() else onClose() },
            )
        }
    }
}
