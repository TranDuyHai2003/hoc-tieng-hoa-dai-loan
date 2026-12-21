package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.QuizGen
import app.hoctienghoa.dailoan.plan.Question
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.chars.CharPanelToggle
import app.hoctienghoa.dailoan.ui.chars.CharReview
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.ZhTw
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlin.math.roundToInt

/* Kiểm tra (port blockQuiz/runQuiz/runOrderQ): mọi loại câu của QuizGen. Chọn đáp án → "Kiểm tra" → bảng phản hồi xanh/đỏ.
   Lưu: ds.setField(arg.field, %) nếu cao hơn điểm cũ (quiz | listen | rad | charq | order); đạt khi ≥ arg.min. */

private val QUIZ_NAMES = mapOf("vocab" to "Kiểm tra từ vựng", "listen" to "Nghe hiểu", "final" to "Kiểm tra tổng hợp", "rad" to "Kiểm tra bộ thủ", "chars" to "Kiểm tra mặt chữ", "order" to "Sắp xếp câu")

@Composable
internal fun QuizBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val arg = task.arg
    val ds = remember { Store.day(s.id, day) }
    val min = if (arg.min > 0) arg.min else Store.s.settings.quizPass
    val n = if (arg.n > 0) arg.n else 10
    /* phase: 0 giới thiệu · 1 làm bài · 2 kết quả · 3 ôn câu sai · 4 xem lại mặt chữ */
    var phase by remember { mutableIntStateOf(0) }
    var run by remember { mutableIntStateOf(0) }
    var qs by remember { mutableStateOf<List<Question>>(emptyList()) }
    var correct by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableStateOf<List<Question>>(emptyList()) }
    var reviewDone by remember { mutableStateOf(false) }
    var xpGiven by remember { mutableStateOf(false) }

    fun start() { qs = QuizGen.make(s, arg.mode, n); run++; xpGiven = false; phase = 1 }

    when (phase) {
        0 -> IntroScreen(
            onClose, if (arg.mode == "listen") "🎧" else if (arg.mode == "order") "🧩" else "📝",
            "${QUIZ_NAMES[arg.mode] ?: "Kiểm tra"} · $n câu",
            desc = when (arg.mode) {
                "listen" -> "Nghe rồi chọn nghĩa, không nhìn chữ."
                "order" -> "Nhìn nghĩa tiếng Việt, chạm các từ theo đúng trật tự tiếng Hoa. Nhớ: thời gian và nơi chốn đứng trước động từ; định ngữ (…的) đứng trước danh từ, ngược với tiếng Việt."
                else -> "Làm lại bao nhiêu lần cũng được."
            },
            sub = "Cần ≥ $min%. Cao nhất hôm nay: ${ds.field(arg.field)}%",
            onStart = { start() },
            secondaryLabel = if (arg.mode == "chars") "📖 Xem lại mặt chữ các chữ mới tuần này" else null,
            onSecondary = { phase = 4 },
        )
        1 -> if (qs.isEmpty()) IntroScreen(onClose, "🤷", "Chưa đủ dữ liệu", "Tuần này chưa đủ nội dung để tạo câu hỏi cho bài này.", startLabel = "Về danh sách", onStart = onClose)
        else androidx.compose.runtime.key(run) {
            QuizRun(qs, onClose) { c, w ->
                correct = c; wrong = w
                val pct = (100.0 * c / qs.size).roundToInt()
                if (pct > ds.field(arg.field)) ds.setField(arg.field, pct)
                Store.logActivity()
                commit(s)
                phase = 2
            }
        }
        2 -> {
            val pct = if (qs.isEmpty()) 0 else (100.0 * correct / qs.size).roundToInt()
            val ok = pct >= min
            CompletionScreen(
                xp = if (xpGiven) 0 else correct * 2 + if (ok) 5 else 0,
                title = if (ok) "Đạt yêu cầu!" else "Chưa đạt",
                ok = ok,
                lines = listOf("$pct% ($correct/${qs.size}) · cần ≥ $min%", "Cao nhất hôm nay: ${ds.field(arg.field)}%") +
                    (if (!ok) listOf(if (arg.mode == "order") "Xem lại câu sai rồi làm lại." else "Xem lại từ vựng rồi làm lại.") else emptyList()),
                primaryLabel = if (ok) "Tiếp tục" else "Làm lại",
                onPrimary = { if (ok) onClose() else start() },
                secondaryLabel = if (ok) "Làm lại" else "Về danh sách nhiệm vụ",
                onSecondary = { if (ok) start() else onClose() },
            ) {
                if (wrong.isNotEmpty()) {
                    Panel {
                        Text("Câu sai (${wrong.size})", fontWeight = FontWeight.Bold)
                        wrong.forEachIndexed { k, q ->
                            if (k > 0) HorizontalDivider()
                            AnswerLine(q.ansH, q.ansP, q.ansVi)
                        }
                    }
                    TextButton(onClick = { reviewDone = false; xpGiven = true; run++; phase = 3 }) { Text("🔁 Ôn lại ${wrong.size} câu sai (không tính điểm)") }
                }
            }
        }
        3 -> if (reviewDone) CompletionScreen(xp = wrong.size, title = "Đã ôn lại câu sai", onPrimary = { phase = 2 }, primaryLabel = "Xong")
        else androidx.compose.runtime.key(run) { QuizRun(wrong, onClose = { phase = 2 }) { _, _ -> reviewDone = true } }
        else -> LessonScaffold(progress = null, onClose = { phase = 0 }) {
            CharReview(s)
        }
    }
}

/** Chạy một lượt câu hỏi; onFinish(số câu đúng, các câu sai) */
@Composable
internal fun QuizRun(qs: List<Question>, onClose: () -> Unit, onFinish: (Int, List<Question>) -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    val wrong = remember { mutableListOf<Question>() }
    val q = qs[i]
    /* trạng thái câu hiện tại */
    var sel by remember(i) { mutableIntStateOf(-1) }
    var typed by remember(i) { mutableStateOf("") }
    val order = remember(i) { mutableStateListOf<Int>() }
    var answered by remember(i) { mutableStateOf(false) }
    var ok by remember(i) { mutableStateOf(false) }
    var msg by remember(i) { mutableStateOf("") }

    LaunchedEffect(i) { stopSpeaking(); if (q.autoSpeak.isNotBlank()) say(q.autoSpeak) }

    val canCheck = when (q.type) {
        "typepy" -> typed.isNotBlank()
        "order" -> order.size == q.tokens.size
        else -> sel >= 0
    }
    fun check() {
        if (answered || !canCheck) return
        when (q.type) {
            "typepy" -> {
                val a = runCatching { Pinyin.normNum(typed) }.getOrDefault(typed.trim().lowercase())
                val r = runCatching { Pinyin.normNum(q.answerPinyinNum) }.getOrDefault(q.answerPinyinNum)
                ok = a == r
                msg = when {
                    ok -> ""
                    a.replace(Regex("[1-5]"), "") == r.replace(Regex("[1-5]"), "") -> "Đúng âm nhưng sai thanh điệu. Thanh điệu quyết định nghĩa, nghe lại và đọc to theo."
                    else -> "Bạn gõ: ${typed.ifBlank { "(trống)" }}"
                }
            }
            "order" -> {
                val a = order.map { q.tokens[it] }
                ok = QuizGen.orderOk(q, a)
                msg = if (ok) "Đúng trật tự." else "Bạn xếp: ${a.joinToString(" ")}\nĐúng là: ${q.tokens.joinToString(" ")}"
            }
            else -> { ok = sel == q.correct; msg = "" }
        }
        answered = true
        if (ok) { correct++; Haptics.ok() } else { wrong += q; Haptics.bad() }
        if (q.autoSpeak.isBlank()) say(q.ansH)
    }
    fun next() { if (i + 1 >= qs.size) onFinish(correct, wrong.toList()) else i++ }

    LessonScaffold(
        progress = (i + if (answered) 1f else 0f) / qs.size, onClose = onClose, trailing = "${i + 1}/${qs.size}",
        bottom = {
            if (!answered) BottomBar { BigButton("Kiểm tra", { check() }, Modifier.weight(1f), enabled = canCheck) }
            else FeedbackPanel(ok, if (ok) pickPraise(i) else "Chưa đúng", if (i + 1 < qs.size) "Tiếp tục" else "Xem điểm", { next() }) {
                if (msg.isNotBlank()) Text(msg, fontSize = 15.sp, style = TextStyle(localeList = ZhTw))
                if (!ok || q.type != "order") AnswerLine(q.ansH, q.ansP, q.ansVi)
                if (q.altAnswers.isNotEmpty()) Muted("Cũng đúng: " + q.altAnswers.joinToString(" · "), 14)
                if (q.panelWord.isNotBlank()) CharPanelToggle(q.panelWord, "", null)
            }
        },
    ) {
        QuestionPrompt(q)
        when (q.type) {
            "typepy" -> {
                Muted("Gõ pinyin kèm số thanh, ví dụ ni3 hao3 (ü gõ là v). Tự nhớ ra âm đọc khó hơn chọn đáp án, nhưng nhớ lâu hơn nhiều.", 13)
                OutlinedTextField(
                    value = typed, onValueChange = { if (!answered) typed = it }, enabled = !answered,
                    placeholder = { Text("ni3 hao3") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 20.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Done, autoCorrectEnabled = false),
                    keyboardActions = KeyboardActions(onDone = { check() }),
                    isError = answered && !ok,
                )
            }
            "order" -> OrderBoard(q, order, answered, ok)
            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { k, o ->
                    val st = when {
                        answered && k == q.correct -> 2
                        answered && k == sel -> 3
                        !answered && k == sel -> 1
                        else -> 0
                    }
                    OptionCard(st, enabled = !answered, onClick = { sel = k }) { OptionText(o) }
                }
            }
        }
    }
}

private fun pickPraise(i: Int) = listOf("Chính xác!", "Tuyệt vời!", "Đúng rồi!", "Giỏi lắm!")[i % 4]

/** Phần đề: loa (bài nghe), chữ to, pinyin, câu hỏi */
@Composable
private fun QuestionPrompt(q: Question) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (q.autoSpeak.isNotBlank()) BigSpeaker(q.autoSpeak)
        if (q.promptBig.isNotBlank()) HanziText(q.promptBig, if (q.promptBig.length > 5) 40.sp else 64.sp, align = TextAlign.Center)
        if (q.promptPinyin.isNotBlank()) Text(marks(q.promptPinyin), fontSize = 26.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
        if (q.promptText.isNotBlank()) Text(
            q.promptText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            style = TextStyle(fontSize = if (q.type == "vi2h" || q.type == "order") 21.sp else 17.sp, localeList = ZhTw, fontWeight = if (q.type == "vi2h" || q.type == "order") FontWeight.SemiBold else FontWeight.Normal),
        )
    }
}

/** Sắp xếp câu: chạm thẻ từ ở kho để đưa lên dòng trả lời, chạm từ ở dòng trả lời để bỏ */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderBoard(q: Question, order: MutableList<Int>, answered: Boolean, ok: Boolean) {
    val c = AppTheme.colors
    val lineColor = when { !answered -> MaterialTheme.colorScheme.outlineVariant; ok -> c.ok; else -> c.bad }
    Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(2.dp, lineColor), color = MaterialTheme.colorScheme.surfaceContainerLowest, modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp)) {
        FlowRow(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            order.forEachIndexed { k, ti -> Tile(q.tokens[ti], enabled = !answered, used = false) { order.removeAt(k) } }
        }
    }
    Muted("Chạm các từ theo đúng thứ tự tiếng Hoa. Chạm từ trong ô trên để bỏ.", 13)
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        q.bank.forEach { ti ->
            val used = ti in order
            Tile(q.tokens[ti], enabled = !answered && !used, used = used) { order.add(ti) }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = { if (!answered) order.clear() }, enabled = !answered && order.isNotEmpty()) { Text("Xoá hết") }
        TextButton(onClick = { say(q.ansH) }) { Text("🔊 Gợi ý: nghe câu") }
    }
}

@Composable
private fun Tile(text: String, enabled: Boolean, used: Boolean, onClick: () -> Unit) {
    val bg = if (used) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
    Surface(
        shape = RoundedCornerShape(12.dp), color = bg, shadowElevation = if (used) 0.dp else 2.dp,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled, onClick = onClick),
    ) {
        HanziText(text, 24.sp, Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = if (used) Color.Transparent else Color.Unspecified)
    }
}
