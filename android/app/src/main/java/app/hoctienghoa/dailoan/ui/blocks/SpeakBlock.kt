package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.common.SpeakerButtons
import app.hoctienghoa.dailoan.ui.speak.SpeakPractice
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* Nghe & nhại + chấm điểm (port blockSpeak, shadowDialog).
   arg.kind: loại câu · arg.min: điểm đạt · arg.target: số câu cần đạt · arg.recall: dịch nói (nhìn nghĩa, tự nói câu tiếng Hoa).
   Hội thoại/bài đọc: bước 1 nghe cả đoạn không nhìn chữ (chữ làm mờ đến khi nghe xong: ds.heard[kind] = true).
   Lưu điểm: ds.speak[key] và sess.speak[key] = điểm cao nhất (giống record() của web); tiến độ = Plan.speakCount(ds, items, min). */

@Composable
internal fun SpeakBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val arg = task.arg
    val ds = remember { Store.day(s.id, day) }
    val sess = remember { Store.sess(s.id) }
    val kind = arg.kind.ifEmpty { "all" }
    val items = remember { Plan.itemsOf(s, kind) }
    val rev by Store.rev.collectAsState()
    val min = if (arg.min > 0) arg.min else Store.s.settings.speakPass
    val recall = arg.recall
    val passage = !recall && (kind == "dlg" || kind == "dlg2" || kind == "read")
    val startOk = remember { Plan.speakCount(ds, items, min) }

    /* phase: 0 giới thiệu/nghe cả đoạn · 1 từng câu · 2 nhại cả hội thoại · 3 xong */
    var phase by remember { mutableIntStateOf(0) }
    var i by remember { mutableIntStateOf(0) }
    var blur by remember { mutableStateOf(passage && ds.heard[kind] != true) }
    var celebrated by remember { mutableStateOf(false) }

    val okCount = remember(rev) { Plan.speakCount(ds, items, min) }
    val target = arg.target

    fun record(it: PracticeItem, sc: Int) {
        if (sc > (ds.speak[it.key] ?: 0)) ds.speak[it.key] = sc
        if (sc > (sess.speak[it.key] ?: 0)) sess.speak[it.key] = sc
        Store.logActivity()
        commit(s)
        if (target > 0 && !celebrated && Plan.speakCount(ds, items, min) >= target) { celebrated = true; Haptics.ok() }
    }

    val title = when {
        kind == "drill" -> "Luyện mẫu câu thay thế"
        recall -> "Dịch nói: nghĩa tiếng Việt → câu tiếng Hoa"
        kind == "read" -> "Bài đọc: nghe trước, rồi đọc to"
        passage -> "Hội thoại: nghe trước, rồi nhại từng câu"
        else -> "Nghe & nhại, chấm điểm"
    }
    val how = when {
        kind == "drill" -> "Cùng một mẫu câu, thay phần gạch dưới bằng từ khác. Đọc trôi chảy cả câu rồi chấm điểm; đây là cách nhanh nhất để mẫu câu \"vào miệng\"."
        recall -> "Nhìn nghĩa tiếng Việt, tự nói câu tiếng Hoa trước (nói thành tiếng, sai cũng được), rồi bấm 🎤 nói lại để máy chấm. Bí quá thì bấm \"👁 Xem đáp án\", nghe mẫu và nói theo. Tự nhớ ra câu là cách nhớ lâu nhất."
        passage -> "Bước 1: bấm \"🔊 Nghe cả đoạn\", nghe KHÔNG nhìn chữ, đoán ý (chữ đang làm mờ). Bước 2: chữ hiện ra, nghe từng câu 🔊 → nhại theo cả ngữ điệu → 🎤 chấm điểm."
        else -> "Với mỗi câu: 🔊 nghe → nhại ngay, bắt chước cả ngữ điệu → 🎤 bấm, đợi \"Đang nghe\" rồi đọc to, đọc xong bấm ⏹ Xong."
    }
    val goal = if (target > 0) "Mục tiêu: $target câu đạt ≥ $min điểm. Đã đạt: $okCount." else ""
    val canShadow = s.dialog.isNotEmpty() && (kind == "dlg" || kind == "all")

    if (items.isEmpty()) {
        IntroScreen(onClose, "🎤", title, "Tuần này không có câu nào cho bài này.", startLabel = "Về danh sách", onStart = onClose)
        return
    }

    when (phase) {
        0 -> if (passage) PassageListen(s, kind, items, title, how, goal, onClose, heardNow = {
            if (ds.heard[kind] != true) { ds.heard[kind] = true; Store.logActivity(); Store.changed() }
            blur = false
        }, onStart = { phase = 1 }, blurInit = blur, onShadow = if (canShadow) ({ phase = 2 }) else null)
        else IntroScreen(onClose, if (recall) "🧠" else "🎤", title, how, sub = goal.ifEmpty { null }, onStart = { phase = 1 },
            secondaryLabel = if (canShadow) "▶ Nhại cả hội thoại · đã làm ${ds.shadow} lượt" else null, onSecondary = { phase = 2 })
        1 -> {
            val it = items[i]
            var revealed by remember(i) { mutableStateOf(!recall) }
            val best = ds.speak[it.key] ?: 0
            LaunchedEffect(i) { stopSpeaking(); if (!recall && !blur) say(it.hanzi) }
            val last = i == items.lastIndex
            LessonScaffold(
                progress = if (target > 0) okCount.toFloat() / target else (i + 1f) / items.size,
                onClose = onClose,
                trailing = if (target > 0) "$okCount/$target ✓" else "${i + 1}/${items.size}",
                bottom = {
                    BottomBar {
                        if (i > 0) GhostButton("←", { i-- })
                        BigButton(if (last) "Hoàn thành ✓" else "Tiếp →", { if (last) phase = 3 else i++ }, Modifier.weight(1f),
                            color = if (last || (target > 0 && okCount >= target)) AppTheme.colors.ok else null)
                    }
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Muted("Câu ${i + 1}/${items.size}", 13)
                    Box(Modifier.weight(1f))
                    val bc = if (best >= min) AppTheme.colors.ok else if (best > 0) AppTheme.colors.warn else MaterialTheme.colorScheme.outline
                    Surface(shape = RoundedCornerShape(50), color = bc) { Text(if (best > 0) "$best đ" else "–", Modifier.padding(horizontal = 10.dp, vertical = 2.dp), color = MaterialTheme.colorScheme.surface, fontWeight = FontWeight.Bold) }
                }
                if (target > 0 && okCount >= target) Surface(shape = RoundedCornerShape(12.dp), color = AppTheme.colors.okSoft) {
                    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🎉 Đã đủ $target câu đạt.", color = AppTheme.colors.ok, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { phase = 3 }) { Text("Hoàn thành") }
                    }
                }
                Panel {
                    if (it.who.isNotBlank()) Text(it.who, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (recall) {
                        Text("🇻🇳 ${it.vi}", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        if (revealed) {
                            HanziText(it.hanzi, if (it.hanzi.length > 10) 24.sp else 32.sp)
                            PinyinText(it.pinyin)
                            SpeakerButtons(it.hanzi)
                        } else TextButton(onClick = { revealed = true; say(it.hanzi) }) { Text("👁 Xem đáp án") }
                    } else {
                        Column(Modifier.blurIf(blur).clickable(enabled = blur) { blur = false }) {
                            HanziText(it.hanzi, if (it.hanzi.length > 10) 24.sp else 32.sp)
                            PinyinText(it.pinyin)
                            Text(it.vi, fontSize = 16.sp)
                            if (it.note.isNotBlank()) Muted(it.note, 13)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SpeakerButtons(it.hanzi)
                            if (passage) TextButton(onClick = { blur = !blur }) { Text(if (blur) "👁 Hiện chữ" else "🙈 Làm mờ") }
                        }
                    }
                }
                SpeakPractice(it, onScore = { sc -> blur = false; record(it, sc); if (recall) revealed = true })
                if (canShadow && i == 0) TextButton(onClick = { phase = 2 }) { Text("▶ Nhại cả hội thoại (máy đọc từng câu, bạn nhại trong chỗ nghỉ) · đã làm ${ds.shadow} lượt") }
            }
        }
        2 -> ShadowBlock(s, day, onClose = { phase = 1 }, onDone = { phase = 1 })
        else -> {
            val now = Plan.speakCount(ds, items, min)
            val gained = (now - startOk).coerceAtLeast(0)
            val reached = target <= 0 || now >= target
            CompletionScreen(
                xp = 5 + 2 * gained, title = if (reached) "Luyện nói xong!" else "Đã luyện xong lượt này",
                ok = reached,
                lines = buildList {
                    if (target > 0) add("Câu đạt ≥ $min điểm: $now/$target")
                    if (gained > 0) add("Hôm nay đạt thêm $gained câu.")
                    if (!reached) add("Chưa đủ mục tiêu. Nghe 🐢 và thử lại những câu chưa đạt.")
                },
                onPrimary = onClose,
                secondaryLabel = if (!reached) "Luyện tiếp" else null,
                onSecondary = { i = items.indexOfFirst { x -> (ds.speak[x.key] ?: 0) < min && ds.manual[x.key] != true }.coerceAtLeast(0); phase = 1 },
            )
        }
    }
}

/** Bước 1 của hội thoại/bài đọc: nghe cả đoạn, chữ làm mờ, câu đang đọc được tô sáng */
@Composable
private fun PassageListen(
    s: Session, kind: String, items: List<PracticeItem>, title: String, how: String, goal: String, onClose: () -> Unit,
    heardNow: () -> Unit, onStart: () -> Unit, blurInit: Boolean, onShadow: (() -> Unit)?,
) {
    var blur by remember { mutableStateOf(blurInit) }
    var playing by remember { mutableIntStateOf(-1) }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    fun playAll(slow: Boolean) {
        job?.cancel()
        job = scope.launch {
            for ((k, it) in items.withIndex()) { playing = k; speakAwait(it.hanzi, slow); delay(250) }
            playing = -1; blur = false; heardNow(); Haptics.ok()
        }
    }
    LessonScaffold(progress = null, onClose = { job?.cancel(); onClose() }, bottom = {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onShadow != null) GhostButton("▶ Nhại cả hội thoại", { job?.cancel(); onShadow() }, Modifier.fillMaxWidth())
            BigButton(if (blur) "Bỏ qua, nhại từng câu →" else "Nhại & chấm từng câu →", { job?.cancel(); stopSpeaking(); onStart() })
        }
    }) {
        Title(title)
        Muted(how)
        if (goal.isNotEmpty()) Text(goal, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            BigButton(if (playing >= 0) "⏹ Dừng" else "🔊 Nghe cả đoạn", {
                if (playing >= 0) { job?.cancel(); playing = -1 } else playAll(false)
            }, Modifier.weight(1f))
            GhostButton("🐢", { playAll(true) })
        }
        if (kind == "read" && s.reading != null) Text(s.reading.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Muted(if (blur) "Chữ đang làm mờ: nghe trước, đoán ý." else "Chạm một câu để nghe lại.", 13)
            Box(Modifier.weight(1f))
            FilterChip(selected = !blur, onClick = { blur = !blur }, label = { Text(if (blur) "👁 Hiện chữ" else "🙈 Làm mờ") })
        }
        items.forEachIndexed { k, it ->
            val on = k == playing
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                    .clickable { job?.cancel(); playing = -1; say(it.hanzi) }.padding(10.dp),
            ) {
                if (it.who.isNotBlank()) Text(it.who, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Column(Modifier.blurIf(blur)) {
                    HanziText(it.hanzi, 22.sp)
                    if (!blur) { PinyinText(it.pinyin, size = 14.sp); Text(it.vi, fontSize = 14.sp) }
                }
            }
        }
    }
}

/* ---- Nhại cả hội thoại: máy đọc từng câu, chừa chỗ nghỉ để nhại (port shadowDialog). Xong 1 lượt: ds.shadow++ ---- */
@Composable
internal fun ShadowBlock(s: Session, day: Int, onClose: () -> Unit, onDone: () -> Unit) {
    val ds = remember { Store.day(s.id, day) }
    val lines = s.dialog
    var idx by remember { mutableIntStateOf(-1) }
    var stage by remember { mutableIntStateOf(0) } // 0 chưa chạy · 1 nghe · 2 nhại
    var slow by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var finished by remember { mutableStateOf(false) }
    val gap = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    if (finished) {
        CompletionScreen(xp = 10, title = "Xong một lượt nhại!", lines = listOf("Đã nhại cả hội thoại ${ds.shadow} lượt."),
            onPrimary = onDone, secondaryLabel = "Nhại lại lần nữa", onSecondary = { finished = false; idx = -1; stage = 0 })
        return
    }
    fun stop() { job?.cancel(); job = null; stage = 0; stopSpeaking() }
    fun start() {
        job?.cancel()
        job = scope.launch {
            for ((k, l) in lines.withIndex()) {
                idx = k; stage = 1; gap.snapTo(0f)
                speakAwait(l.h, slow)
                stage = 2
                val ms = 800 + l.h.length * 350 * (if (slow) 3 else 2) / 2
                gap.animateTo(1f, tween(ms, easing = LinearEasing))
            }
            stage = 0; job = null
            ds.shadow++
            Store.logActivity()
            commit(s)
            finished = true
        }
    }
    LessonScaffold(progress = if (idx < 0) 0f else (idx + if (stage == 2) gap.value else 0f) / lines.size, onClose = { stop(); onClose() }, trailing = "${ds.shadow} lượt", bottom = {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = slow, onClick = { slow = !slow }, label = { Text("🐢 Chậm") })
            }
            if (stage == 0) BigButton(if (idx < 0) "▶ Bắt đầu nhại" else "▶ Nhại lại từ đầu", { start() }, enabled = lines.isNotEmpty())
            else BigButton("⏹ Dừng", { stop() }, color = AppTheme.colors.bad)
        }
    }) {
        Title("Nhại cả hội thoại")
        Muted("Máy đọc từng câu. Ngay khi máy dừng, bạn nhại lại câu đó thành tiếng trong chỗ nghỉ (thanh vàng chạy hết là sang câu sau). Bắt chước cả ngữ điệu và tốc độ.")
        if (idx >= 0 && stage != 0) {
            val l = lines[idx]
            Panel(accent = if (stage == 1) MaterialTheme.colorScheme.primary else AppTheme.colors.warn) {
                Text(if (stage == 1) "🔊 Nghe…" else "🗣️ Nhại theo!", fontWeight = FontWeight.Bold, color = if (stage == 1) MaterialTheme.colorScheme.primary else AppTheme.colors.warn)
                if (l.who.isNotBlank()) Text(l.who, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                HanziText(l.h, 30.sp)
                PinyinText(l.p)
                Text(l.vi, fontSize = 15.sp)
                if (stage == 2) Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(AppTheme.colors.warnSoft)) {
                    Box(Modifier.fillMaxWidth(gap.value.coerceIn(0f, 1f)).height(8.dp).background(AppTheme.colors.warn))
                }
            }
        }
        lines.forEachIndexed { k, l ->
            val on = k == idx && stage != 0
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                    .clickable(enabled = stage == 0) { say(l.h, slow) }.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(l.who, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                HanziText(l.h, 18.sp, color = if (k < idx && stage != 0) MaterialTheme.colorScheme.onSurfaceVariant else androidx.compose.ui.graphics.Color.Unspecified)
            }
        }
        if (lines.isEmpty()) Text("Tuần này không có hội thoại.", textAlign = TextAlign.Center)
    }
}
