package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.core.srs.Card
import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.chars.CharPanelToggle
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.common.SpeakerButtons
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlin.math.abs

/* Thẻ nhớ: port runFlashcards + blockCards (đến hạn / ôn cả tuần / từ mới theo phần). */

/** Trạng thái một lượt thẻ: thẻ "Quên" dồn vào again, hết lượt thì ôn lại again */
internal class FcState(q: List<Card>) {
    var queue by mutableStateOf(q)
    var i by mutableIntStateOf(0)
    val again = mutableListOf<Card>()
    var flipped by mutableStateOf(false)
    var graded by mutableIntStateOf(0)
    var notice by mutableStateOf<String?>(null)
    var finished by mutableStateOf(q.isEmpty())
    val remaining: Int get() = (queue.size - i).coerceAtLeast(0) + again.size
    val frac: Float get() = if (graded + remaining == 0) 1f else graded.toFloat() / (graded + remaining)
}

/** Thẻ hiện tại + nút chấm. onFinished(số lần chấm) khi hết thẻ */
@Composable
internal fun FlashcardsRun(st: FcState, onFinished: (Int) -> Unit, onProgress: ((Int, Int) -> Unit)? = null) {
    if (st.finished) { LaunchedEffect(Unit) { onFinished(st.graded) }; return }
    val c = st.queue[st.i]
    val word = firstWord(c.front)
    val reverse = remember(c.id, st.i, st.queue) { c.type == 'v' && (Store.s.srs[c.id]?.reps ?: 0) > 2 && Math.random() < 0.4 }
    LaunchedEffect(st.graded, st.queue.size) { onProgress?.invoke(st.graded, st.graded + st.remaining) }

    fun grade(g: Int) {
        Srs.grade(c.id, g)
        if (g == 0) { st.again += c; Haptics.bad() } else Haptics.ok()
        st.graded++
        st.flipped = false
        st.notice = null
        st.i++
        if (st.i >= st.queue.size) {
            if (st.again.isNotEmpty()) {
                st.queue = st.again.toList(); st.again.clear(); st.i = 0
                st.notice = "Ôn lại ${st.queue.size} thẻ bạn chưa nhớ"
            } else st.finished = true
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        st.notice?.let { Surface(shape = RoundedCornerShape(12.dp), color = AppTheme.colors.warnSoft) { Text("🔁 $it", Modifier.padding(10.dp), color = AppTheme.colors.warn, fontWeight = FontWeight.SemiBold) } }
        Text("Thẻ ${st.i + 1}/${st.queue.size}" + (if (reverse) " · Nghĩa → chữ" else ""), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        FlipCard(c, word, reverse, st.flipped, onFlip = { if (!st.flipped) { st.flipped = true; say(word) } }, onSwipe = { right -> grade(if (right) 2 else 0) })
        if (!st.flipped) {
            Muted("Nhìn mặt trước, tự nói to âm đọc và nghĩa rồi mới lật. Đã lật: vuốt phải = Tốt, vuốt trái = Quên.", 13)
            BigButton("Lật thẻ", { st.flipped = true; say(word) })
        } else {
            GradeRow(c.id) { grade(it) }
            Muted("Quên = không nhớ · Khó = nhớ sau khi nghĩ lâu · Tốt = nhớ trong 3 giây · Dễ = nhớ ngay", 12)
        }
    }
}

@Composable
private fun FlipCard(c: Card, word: String, reverse: Boolean, flipped: Boolean, onFlip: () -> Unit, onSwipe: (Boolean) -> Unit) {
    val rot by animateFloatAsState(if (flipped) 180f else 0f, animationSpec = tween(420), label = "flip")
    var dx by remember(c.id, flipped) { mutableFloatStateOf(0f) }
    val swipe = Modifier.pointerInput(c.id, flipped) {
        if (!flipped) return@pointerInput
        detectHorizontalDragGestures(
            onDragEnd = { val t = 110.dp.toPx(); if (abs(dx) > t) onSwipe(dx > 0) else dx = 0f },
            onDragCancel = { dx = 0f },
        ) { ch, amount -> ch.consume(); dx += amount }
    }
    val colors = AppTheme.colors
    val tint = when { dx > 60f -> colors.okSoft; dx < -60f -> colors.badSoft; else -> MaterialTheme.colorScheme.surfaceContainerLow }
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp).then(swipe)
            .graphicsLayer { rotationY = rot; cameraDistance = 14 * density; translationX = dx; rotationZ = dx / 60f }
            .clickable(onClick = onFlip),
        shape = RoundedCornerShape(24.dp), color = tint, shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(Modifier.heightIn(min = 300.dp).padding(20.dp), contentAlignment = Alignment.Center) {
            if (rot <= 90f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (reverse) {
                        Text(c.back, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        if (c.hv.isNotBlank()) Text("Hán Việt: ${c.hv}", color = AppTheme.colors.hv, fontSize = 16.sp)
                    } else {
                        HanziText(c.front, if (c.front.length > 4) 48.sp else 72.sp, align = TextAlign.Center)
                        SpeakIcon(word)
                    }
                    Muted("(chạm để lật)", 13)
                }
            } else {
                Column(Modifier.graphicsLayer { rotationY = 180f }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HanziText(c.front, if (c.front.length > 4) 40.sp else 60.sp, align = TextAlign.Center)
                    PinyinText(c.pinyin, force = true, size = 20.sp, align = TextAlign.Center)
                    if (c.hv.isNotBlank()) Text("Hán Việt: ${c.hv}", color = AppTheme.colors.hv, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(c.back, fontSize = 20.sp, textAlign = TextAlign.Center)
                    if (c.note.isNotBlank()) Text(c.note, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    SpeakerButtons(word)
                    if (c.type != 'r') CharPanelToggle(word, c.hv, sessionIndexOf(c.sid))
                }
            }
        }
    }
}

@Composable
private fun GradeRow(id: String, onGrade: (Int) -> Unit) {
    val c = AppTheme.colors
    val labels = listOf("Quên", "Khó", "Tốt", "Dễ")
    val cols = listOf(c.bad, c.warn, c.ok, MaterialTheme.colorScheme.primary)
    val ivs = remember(id) { listOf("10 phút") + (1..3).map { g -> runCatching { Srs.ivLabel(id, g) }.getOrDefault("") } }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (0..3).forEach { g ->
            Button(
                onClick = { onGrade(g) }, modifier = Modifier.weight(1f).heightIn(min = 60.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = cols[g], contentColor = Color.White),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(labels[g], fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(ivs[g], fontSize = 11.sp)
                }
            }
        }
    }
}

/** Phiên bản độc lập (tab Ôn thẻ): có dòng tiến độ riêng và màn "Xong lượt" */
@Composable
internal fun FlashcardsStandalone(queue: List<Card>, onDone: () -> Unit, modifier: Modifier, showEnd: Boolean, onProgress: ((Int, Int) -> Unit)?) {
    val st = remember { FcState(queue) }
    var done by remember { mutableStateOf(queue.isEmpty()) }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (done) {
            if (!showEnd) LaunchedEffect(Unit) { onDone() }
            else Panel(accent = AppTheme.colors.ok) {
                Text(if (queue.isEmpty()) "✅ Không có thẻ nào cần làm." else "🎉 Xong lượt thẻ này!", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                BigButton("Tiếp tục →", onDone, color = AppTheme.colors.ok)
            }
        } else {
            LessonProgress(st.frac, Modifier.fillMaxWidth())
            FlashcardsRun(st, onFinished = { done = true }, onProgress = onProgress)
        }
    }
}

/* ---- Khối thẻ nhớ trong ngày: due | weak | (khác) từ mới theo phần ---- */
@Composable
internal fun CardsBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val ds = remember { Store.day(s.id, day) }
    val mode = task.arg.mode
    val queue = remember {
        when (mode) {
            "due" -> Srs.dueCards()
            "weak" -> { val own = Srs.cardsOf(s); val ids = own.map { it.id }.toSet(); own + Srs.weakCards(15).filter { it.id !in ids } }
            else -> Srs.cardsPart(s, task.arg.part)
        }
    }
    val st = remember { FcState(queue) }
    var phase by remember { mutableIntStateOf(if (queue.isEmpty()) 2 else 0) }
    val (title, desc) = when (mode) {
        "due" -> "Ôn thẻ đến hạn (${queue.size})" to "Nhìn mặt trước, đọc to pinyin và nghĩa, bấm lật rồi tự chấm thật lòng."
        "weak" -> "Ôn cả tuần: ${queue.size} thẻ" to "Toàn bộ thẻ của tuần này cộng 15 thẻ bạn hay quên nhất."
        else -> "Học ${queue.size} từ mới (phần ${if (task.arg.part == 'A') 1 else 2})" to "Thẻ mới: lật xem, nghe, đọc to 2 lần rồi chấm. Chấm \"Quên\" nếu chưa chắc để thẻ quay lại ngay."
    }
    when (phase) {
        0 -> IntroScreen(onClose, "🃏", title, desc + "\n\nThang chấm: Quên = không nhớ · Khó = nhớ sau khi nghĩ lâu · Tốt = nhớ trong 3 giây · Dễ = nhớ ngay.", sub = task.label, onStart = { phase = 1 })
        1 -> LessonScaffold(st.frac, onClose, trailing = "${st.graded}") {
            FlashcardsRun(st, onFinished = {
                if (mode == "due") ds.review = true
                if (mode == "weak") ds.weak = true
                Store.logActivity()
                commit(s)
                phase = 2
            })
        }
        else -> {
            if (queue.isEmpty()) LaunchedEffect(Unit) { if (mode == "due") { ds.review = true; commit(s) } }
            CompletionScreen(
                xp = if (queue.isEmpty()) 0 else 5 + st.graded.coerceAtMost(40),
                title = if (queue.isEmpty()) "Không có thẻ nào cần làm" else "Xong lượt thẻ!",
                lines = if (queue.isEmpty()) listOf("✅ Hôm nay không còn thẻ ở mục này.") else listOf("Đã chấm ${st.graded} lượt thẻ."),
                onPrimary = onClose,
            )
        }
    }
}
