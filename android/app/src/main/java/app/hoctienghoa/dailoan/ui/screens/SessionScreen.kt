package app.hoctienghoa.dailoan.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Block
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.blocks.TaskBlock
import app.hoctienghoa.dailoan.ui.common.Celebrate
import app.hoctienghoa.dailoan.ui.common.ExpandableCard
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.Pill
import app.hoctienghoa.dailoan.ui.common.ProgressLine
import app.hoctienghoa.dailoan.ui.common.ProgressRing
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* Tab Buổi học / màn một tuần: lý thuyết, 7 ngày, nhiệm vụ của ngày, điều kiện qua tuần, mẹo. Và màn làm một nhiệm vụ. */

private fun unitOf(sid: String): PlanUnit? = Content.plan.phases.firstNotNullOfOrNull { p -> p.units.firstOrNull { sid in it.s } }

/** Thời gian ước tính của một nhiệm vụ (phút) */
internal fun estMinutes(t: Task): Int {
    val base = when (t.block) {
        Block.CARDS -> 6; Block.LEARN -> 4; Block.WORDS -> 10; Block.SPEAK -> 6; Block.QUIZ -> 4
        Block.TONE -> 4; Block.SELF -> 4; Block.LISTEN_ALL -> 5; Block.PAIRS -> 3
    }
    return if (t.arg.short) (base + 1) / 2 else base
}

private fun blockIcon(b: Block): String = when (b) {
    Block.CARDS -> "🃏"; Block.LEARN -> "📖"; Block.WORDS -> "🈶"; Block.SPEAK -> "🗣️"; Block.QUIZ -> "📝"
    Block.TONE -> "🎵"; Block.SELF -> "✍️"; Block.LISTEN_ALL -> "🎧"; Block.PAIRS -> "👂"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(sid: String, nav: AppNav, inTab: Boolean) {
    observeStore()
    val s = Content.byId[sid] ?: return
    var day by rememberSaveable(sid) { mutableIntStateOf(Plan.currentDay(s).coerceIn(1, 7)) }
    val unlocked = Plan.isUnlocked(s)
    val spec = Plan.daySpec(s, day)
    val dayOpen = unlocked && Plan.isDayUnlocked(s, day)
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("${s.phaseShort} · Tuần ${s.no}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            navigationIcon = { if (!inTab) BackGlyph { nav.back() } },
            actions = { if (inTab) TextButton(onClick = { nav.goTab("home") }) { Text("🗺️ Đổi tuần") } },
        )
        Column(Modifier.weight(1f).verticalScroll(scroll).padding(bottom = 16.dp)) {
            if (!unlocked) SectionCard(accent = AppTheme.colors.warn) {
                Text("🔒 Tuần này chưa mở", fontWeight = FontWeight.SemiBold)
                Muted("Hoàn thành tuần trước để mở. Bạn vẫn xem được nội dung; muốn học ngay thì tắt \"Chế độ nghiêm ngặt\" trong tab Thêm.")
            }
            // Thanh 7 ngày
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (d in 1..7) {
                    val done = Plan.dayDone(s, d)
                    val open = unlocked && Plan.isDayUnlocked(s, d)
                    FilterChip(
                        selected = d == day,
                        onClick = { day = d },
                        label = { Text((if (done) "✓ " else if (!open) "🔒 " else "") + Plan.DAY_NAMES.getOrElse(d) { "Ngày $d" }) },
                        colors = if (done && d != day) FilterChipDefaults.filterChipColors(containerColor = AppTheme.colors.okSoft, labelColor = AppTheme.colors.ok) else FilterChipDefaults.filterChipColors(),
                    )
                }
            }
            // Thẻ ngày
            val doneN = spec.tasks.count { it.done }
            val totalMin = spec.tasks.filter { !it.done }.sumOf { estMinutes(it) }
            SectionCard(accent = if (spec.done) AppTheme.colors.ok else MaterialTheme.colorScheme.primary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${Plan.DAY_NAMES.getOrElse(day) { "Ngày $day" }} · ${spec.title}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Muted("~${spec.mins} phút · $doneN/${spec.tasks.size} nhiệm vụ xong" + if (!spec.done && doneN > 0) " · còn ~$totalMin phút" else "", size = 13.sp)
                    }
                    ProgressRing(if (spec.tasks.isEmpty()) 0f else doneN.toFloat() / spec.tasks.size, size = 44.dp) {
                        Text(if (spec.done) "✓" else "$doneN", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                if (!dayOpen) Muted(
                    if (!unlocked) "🔒 Mở tuần này trước." else "🔒 Xong ${Plan.DAY_NAMES.getOrElse(day - 1) { "ngày trước" }} để mở ngày này.",
                    size = 13.sp,
                )
                val firstOpen = spec.tasks.indexOfFirst { !it.done }
                spec.tasks.forEachIndexed { i, t ->
                    TaskRow(t, i == firstOpen, dayOpen) { nav.openTask(s.id, day, t.id) }
                }
                if (spec.done) {
                    if (day < 7) {
                        Button(onClick = { day += 1 }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text("Xong! Sang ${Plan.DAY_NAMES.getOrElse(day + 1) { "ngày sau" }} →") }
                        Muted("Lời khuyên: để mai hãy làm ngày tiếp theo. Hôm nay còn thời gian thì ôn thêm thẻ.", size = 13.sp)
                    } else {
                        val nx = Content.sessions.getOrNull(s.index + 1)
                        if (nx != null) Button(onClick = { nav.openSession(nx.id, replace = !inTab) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                            Text("🎉 Tuần hoàn thành · Sang tuần ${nx.no}: ${nx.title} →", maxLines = 2)
                        } else Text("🏆 Bạn đã đi hết nội dung trong app. Tiếp tục ôn thẻ mỗi ngày và theo lộ trình với sách.")
                    }
                }
            }
            PassCard(s)
            // Mục tiêu và lý thuyết
            ExpandableCard("📖 Mục tiêu & lý thuyết của tuần", initiallyOpen = day == 1) {
                if (s.goal.isNotEmpty()) Text("Mục tiêu tuần: ${s.goal}", fontSize = 14.sp)
                if (s.focus.isNotEmpty()) Text("Phát âm trọng tâm: ${s.focus}", fontSize = 14.sp)
                val parts = buildList {
                    if (s.vocab.isNotEmpty()) add("${s.vocab.size} từ mới (2 phần)")
                    if (s.radicals.isNotEmpty()) add("${s.radicals.size} bộ thủ")
                    if (s.sentences.isNotEmpty()) add("${s.sentences.size} mẫu câu")
                    if (s.dialog.isNotEmpty()) add("hội thoại")
                    if (s.dialog2.isNotEmpty()) add("hội thoại 2")
                    if (s.reading != null) add("bài đọc")
                    if (s.drills.isNotEmpty()) add("luyện mẫu câu thay thế")
                }
                if (parts.isNotEmpty()) Muted("Tuần này: ${parts.joinToString(" · ")}.", size = 13.sp)
                s.theory.forEach { th ->
                    Spacer(Modifier.height(4.dp))
                    Text(th.t, fontWeight = FontWeight.SemiBold)
                    Text(th.b, fontSize = 14.sp, lineHeight = 21.sp)
                }
            }
            // Mẹo
            val tips = Content.tips
            val weekTip = tips.week[s.id]
            if (tips.daily.isNotEmpty() && day != 1) SectionCard(accent = AppTheme.colors.warn) {
                Text("💡 Mẹo hôm nay", fontWeight = FontWeight.SemiBold)
                Text(tips.daily[(s.index * 7 + day) % tips.daily.size], fontSize = 14.sp)
            }
            if (weekTip != null) ExpandableCard("🇻🇳 Mẹo tuần này cho người Việt", initiallyOpen = day == 1, accent = AppTheme.colors.warn) {
                Text(weekTip, fontSize = 14.sp, lineHeight = 21.sp)
            }
            unitOf(s.id)?.let { u ->
                ExpandableCard(u.t + if (u.book.isNotEmpty()) " · ${u.book}" else "") {
                    Muted(
                        "Tuần này trong app gồm 7 ngày như thanh trên. " + when {
                            u.extra.isNotEmpty() -> u.extra
                            s.dialog2.isNotEmpty() || s.drills.isNotEmpty() -> "App đã có đủ hội thoại 2, bài đọc và luyện mẫu câu cho tuần này. Nếu có sách 當代中文課程, làm thêm bài tập của bài tương ứng và thêm từ mới ngoài app vào \"Thẻ của tôi\"."
                            else -> "Nếu có sách 當代中文課程, học thêm hội thoại 2 và bài tập của bài tương ứng vào ngày 3–4, thêm từ mới vào \"Thẻ của tôi\"."
                        },
                        size = 13.sp,
                    )
                    if (u.note.isNotEmpty()) Muted(u.note, size = 13.sp)
                }
            }
            OutlinedButton(onClick = { nav.openCharReview(s.id, day) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("🔍 Xem lại mặt chữ của tuần")
            }
        }
    }
}

@Composable
private fun TaskRow(t: Task, isNext: Boolean, enabled: Boolean, onOpen: () -> Unit) {
    val ok = AppTheme.colors.ok
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(if (isNext && enabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onOpen).padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(if (t.done) ok else MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            if (t.done) Text("✓", color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp) else Text(blockIcon(t.block), fontSize = 16.sp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(t.label, fontSize = 15.sp, fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal, color = if (enabled) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (t.target > 1) Pill("${t.prog.coerceAtMost(t.target)}/${t.target}", color = if (t.done) AppTheme.colors.okSoft else MaterialTheme.colorScheme.secondaryContainer, textColor = if (t.done) ok else MaterialTheme.colorScheme.onSecondaryContainer)
                Muted("~${estMinutes(t)} phút", size = 12.sp)
            }
            if (t.target > 1 && !t.done && t.prog > 0) ProgressLine(t.prog.toFloat() / t.target, Modifier.padding(top = 2.dp))
        }
        if (enabled) {
            if (isNext) Button(onClick = onOpen, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp)) { Text("Làm") }
            else TextButton(onClick = onOpen) { Text(if (t.done) "Làm lại" else "Làm") }
        }
    }
}

@Composable
private fun PassCard(s: Session) {
    val st = Store.s.settings
    val passed = Plan.isPassed(s)
    val daysDone = (1..7).count { Plan.dayDone(s, it) }
    SectionCard(accent = if (passed) AppTheme.colors.ok else null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProgressRing(if (passed) 1f else daysDone / 7f, size = 52.dp) {
                Text(if (passed) "✓" else "$daysDone/7", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Column(Modifier.weight(1f)) {
                if (passed) {
                    Text("✅ Đã qua tuần này", fontWeight = FontWeight.Bold, color = AppTheme.colors.ok)
                    val at = Store.sess(s.id).passedAt
                    if (at > 0) Muted("Hoàn thành ngày " + SimpleDateFormat("d/M/yyyy", Locale.forLanguageTag("vi")).format(Date(at)), size = 13.sp)
                } else {
                    Text("Điều kiện qua tuần", fontWeight = FontWeight.Bold)
                    Muted("Xong cả 7 ngày (đang $daysDone/7).", size = 13.sp)
                }
            }
        }
        Muted(
            "Một ngày tính là xong khi mọi nhiệm vụ đạt chỉ tiêu: mỗi câu nói đạt từ ${st.speakPass} điểm, mỗi bài kiểm tra đạt từ ${st.quizPass}%.",
            size = 13.sp,
        )
        Muted(
            if (st.strict) "🔒 Chế độ nghiêm ngặt đang bật: phải xong ngày trước mới mở ngày sau, xong tuần trước mới mở tuần sau. Đổi ngưỡng điểm hoặc tắt trong tab Thêm."
            else "🔓 Chế độ nghiêm ngặt đang tắt: mọi ngày và mọi tuần đều mở. Bật lại trong tab Thêm để học đúng thứ tự.",
            size = 13.sp,
        )
    }
}

/* ===================== Màn làm một nhiệm vụ (toàn màn hình, ẩn thanh dưới) ===================== */

@Composable
fun TaskHost(sid: String, day: Int, taskId: String, onClose: () -> Unit) {
    observeStore()
    val s = Content.byId[sid] ?: return
    val live = Plan.daySpec(s, day).tasks.firstOrNull { it.id == taskId }
    // Bản chụp ổn định của nhiệm vụ khi mở (khối nhiệm vụ đọc tiến độ thật từ Store)
    val snapshot = remember(sid, day, taskId) { live }
    var wasPassed by rememberSaveable(sid) { mutableStateOf(Plan.isPassed(s)) }
    var wasDayDone by rememberSaveable(sid, day) { mutableStateOf(Plan.dayDone(s, day)) }
    var closed by remember { mutableStateOf(false) }

    val close: () -> Unit = {
        if (!closed) {
            closed = true
            val passedNow = Plan.isPassed(s)
            val dayNow = Plan.dayDone(s, day)
            if (!wasPassed && passedNow) {
                val nx = Content.sessions.getOrNull(s.index + 1)
                Celebrate.fire("🏆", "Hoàn thành tuần ${s.no}!", "“${s.title}”" + if (nx != null) " · Tuần ${nx.no} đã mở" else "")
            } else if (!wasDayDone && dayNow) {
                Celebrate.fire("🎉", "Xong ${Plan.DAY_NAMES.getOrElse(day) { "ngày $day" }}!", if (day < 7) "Mai làm tiếp ${Plan.DAY_NAMES.getOrElse(day + 1) { "" }} nhé · chuỗi ${Store.streak()} ngày 🔥" else "Còn vài bước nữa là xong tuần")
            }
            wasPassed = passedNow; wasDayDone = dayNow
            onClose()
        }
    }
    BackHandler(onBack = close)

    // TaskBlock tự vẽ khung toàn màn hình (✕, thanh tiến độ, BackHandler gọi onClose); vùng này đã trừ thanh hệ thống
    Box(Modifier.fillMaxSize()) {
        if (snapshot == null) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Không tìm thấy nhiệm vụ này.", fontWeight = FontWeight.SemiBold)
                Muted("Danh sách nhiệm vụ của ngày có thể đã thay đổi.")
                Button(onClick = close) { Text("← Về danh sách nhiệm vụ") }
            }
        } else {
            TaskBlock(s, day, snapshot, onClose = close)
        }
    }
}

