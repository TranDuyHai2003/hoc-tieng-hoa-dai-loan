package app.hoctienghoa.dailoan.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Phase
import app.hoctienghoa.dailoan.data.PlanPhase
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.ExpandableCard
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.Pill
import app.hoctienghoa.dailoan.ui.common.ProgressLine
import app.hoctienghoa.dailoan.ui.common.ProgressRing
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.common.Toaster
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.launch
import java.util.Calendar

/* Tab Lộ trình: đầu trang (chuỗi ngày, XP, mục tiêu), thẻ "Tiếp tục", bản đồ lộ trình dạng đường đi zig-zag. */

internal typealias PlanUnit = app.hoctienghoa.dailoan.data.Unit

private enum class NodeState { LOCKED, OPEN, CURRENT, PASSED }

private sealed interface HItem {
    val key: String
    data object Header : HItem { override val key = "header" }
    data object Hero : HItem { override val key = "hero" }
    data object Info : HItem { override val key = "info" }
    data class PhaseHead(val pp: PlanPhase, val ph: Phase) : HItem { override val key = "ph-" + pp.id }
    data class UnitHead(val u: PlanUnit, val idx: String) : HItem { override val key = "u-$idx" }
    data class Node(val s: Session, val pos: Int, val first: Boolean, val prevPassed: Boolean) : HItem { override val key = "n-" + s.id }
    data class BookNode(val u: PlanUnit, val pos: Int, val first: Boolean, val idx: String) : HItem { override val key = "b-$idx" }
    data object Footer : HItem { override val key = "footer" }
}

/** Vị trí ngang của nút theo hình sóng (dp so với giữa) */
private val WAVE = floatArrayOf(0f, 48f, 80f, 48f, 0f, -48f, -80f, -48f)
private fun waveX(pos: Int): Dp = WAVE[((pos % WAVE.size) + WAVE.size) % WAVE.size].dp

private val NODE_ROW = 104.dp
private val NODE = 66.dp

private fun buildItems(): List<HItem> {
    val out = ArrayList<HItem>()
    out += HItem.Header; out += HItem.Hero; out += HItem.Info
    var pos = 0
    Content.plan.phases.forEach { pp ->
        val ph = Content.phases.firstOrNull { it.id == pp.id } ?: return@forEach
        out += HItem.PhaseHead(pp, ph)
        pp.units.forEachIndexed { ui, u ->
            val idx = "${pp.id}-$ui"
            out += HItem.UnitHead(u, idx)
            val ss = u.s.mapNotNull { Content.byId[it] }
            if (ss.isEmpty()) { out += HItem.BookNode(u, pos++, true, idx) }
            var prevPassed = false
            ss.forEachIndexed { i, s ->
                val passed = Plan.isPassed(s)
                out += HItem.Node(s, pos++, i == 0, prevPassed)
                prevPassed = passed
            }
        }
    }
    out += HItem.Footer
    return out
}

@Composable
fun HomeScreen(nav: AppNav) {
    val rev by Store.rev.collectAsState()
    val items = remember(rev) { buildItems() }
    val next = remember(rev) { Plan.nextSession() }
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val curIdx = items.indexOfFirst { it is HItem.Node && it.s.id == next.id }
    val curVisible by remember(curIdx) { derivedStateOf { curIdx < 0 || state.layoutInfo.visibleItemsInfo.any { it.index == curIdx } } }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(state = state, modifier = Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 88.dp)) {
            items(items, key = { it.key }, contentType = { it::class }) { item ->
                when (item) {
                    HItem.Header -> HomeHeader(nav)
                    HItem.Hero -> HeroCard(next, nav)
                    HItem.Info -> PlanInfo()
                    is HItem.PhaseHead -> PhaseHeader(item.pp, item.ph)
                    is HItem.UnitHead -> UnitHeader(item.u)
                    is HItem.Node -> PathNode(item, next.id, nav)
                    is HItem.BookNode -> BookNode(item)
                    HItem.Footer -> Muted(
                        "Nội dung: ${Content.sessions.size} tuần · ${Content.allVocab.size} từ vựng · phồn thể, chuẩn Đài Loan, theo TOCFL.",
                        Modifier.fillMaxWidth().padding(24.dp), size = 13.sp,
                    )
                }
            }
        }
        AnimatedVisibility(
            !curVisible && curIdx > 0,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp), enter = fadeIn(), exit = fadeOut(),
        ) {
            ExtendedFloatingActionButton(onClick = { scope.launch { state.animateScrollToItem((curIdx - 1).coerceAtLeast(0)) } }) {
                Text("📍 Tuần ${next.no}")
            }
        }
    }
}

/* ---------- Đầu trang: chuỗi ngày, XP hôm nay, vòng mục tiêu ---------- */
@Composable
private fun HomeHeader(nav: AppNav) {
    observeStore()
    val streak = Store.streak()
    val xp = Store.xpToday()
    val goal = Store.s.settings.dailyGoalXp.coerceAtLeast(1)
    val due = runCatching { Srs.dueCards().size }.getOrDefault(0)
    val studied = Store.s.log[Store.today()] != null
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text("Lộ trình học", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Muted(if (studied) "Hôm nay đã học, giữ vững nhé!" else "Hôm nay chưa học: vài phút thôi cũng được", size = 13.sp)
        }
        StatChip(if (streak > 0) "🔥" else "🩶", "$streak", if (streak > 0) Color(0xFFF97316) else MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.clickable { nav.goTab("review") }) {
            StatChip("🃏", "$due", if (due > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        ProgressRing(xp.toFloat() / goal, size = 52.dp, stroke = 5.dp, color = if (xp >= goal) AppTheme.colors.ok else Color(0xFFF59E0B)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$xp", fontSize = 14.sp, fontWeight = FontWeight.Bold, lineHeight = 14.sp)
                Text("/$goal XP", fontSize = 8.sp, lineHeight = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatChip(icon: String, value: String, color: Color) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(icon, fontSize = 16.sp)
        Spacer(Modifier.width(4.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
    }
}

/* ---------- Thẻ "Tiếp tục" ---------- */
@Composable
private fun HeroCard(s: Session, nav: AppNav) {
    observeStore()
    val cd = Plan.currentDay(s)
    val spec = Plan.daySpec(s, cd)
    val doneN = spec.tasks.count { it.done }
    val nextTask = spec.tasks.firstOrNull { !it.done }
    val due = runCatching { Srs.dueCards().size }.getOrDefault(0)
    val passed = Plan.isPassed(s)
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                (if (passed) "ÔN LẠI" else if (doneN == 0 && cd == 1) "BẮT ĐẦU" else "TIẾP TỤC") + " · ${s.phaseShort} · Tuần ${s.no}",
                fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
            )
            Text(s.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("${Plan.DAY_NAMES.getOrElse(cd) { "Ngày $cd" }}: ${spec.title} · ~${spec.mins} phút", fontSize = 14.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProgressLine(if (spec.tasks.isEmpty()) 0f else doneN.toFloat() / spec.tasks.size, Modifier.weight(1f))
                Text("$doneN/${spec.tasks.size}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (nextTask != null) {
                Button(onClick = { nav.openTask(s.id, cd, nextTask.id) }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("▶  ${nextTask.label}", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(onClick = { nav.openSession(s.id) }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(if (spec.done) "✓ Xong hôm nay · Mở tuần" else "Mở tuần", fontWeight = FontWeight.Bold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { nav.openSession(s.id) }) { Text("Xem cả tuần") }
                if (due > 0) OutlinedButton(onClick = { nav.goTab("review") }) { Text("🃏 Ôn $due thẻ đến hạn") }
            }
        }
    }
    val daily = Content.tips.daily
    if (daily.isNotEmpty()) {
        val tip = daily[(Calendar.getInstance().get(Calendar.DAY_OF_MONTH) + s.index) % daily.size]
        SectionCard(accent = AppTheme.colors.warn) {
            Text("💡 Mẹo hôm nay", fontWeight = FontWeight.SemiBold)
            Text(tip, fontSize = 14.sp)
            TextButton(onClick = { nav.goTab("tips") }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("Xem tất cả mẹo →") }
        }
    }
}

/* ---------- Thông tin lộ trình đầy đủ (như trang chủ bản web) ---------- */
@Composable
private fun PlanInfo() {
    observeStore()
    val plan = Content.plan
    val totalWeeks = plan.phases.sumOf { it.weeks }
    val totalHours = plan.phases.sumOf { it.hours }
    val passed = Content.sessions.count { Plan.isPassed(it) }
    ExpandableCard("🧭 Lộ trình đầy đủ: $totalWeeks tuần · ~$totalHours giờ", subtitle = "Đã xong $passed/${Content.sessions.size} tuần trong app · 30 phút/tối") {
        Muted("Một bài của giáo trình học trong 2–3 tuần. Mỗi tuần trong app có 7 ngày với nhiệm vụ cụ thể (ôn thẻ, học từ mới, nhại, kiểm tra). Bài có sách 當代中文課程 thì học thêm hội thoại 2 và bài tập vào ngày 3–4. Số giờ tính cho người đang sống ở Đài Loan; học ở Việt Nam cần gấp rưỡi đến gấp đôi.", size = 13.sp)
        plan.phases.forEach { p ->
            val ph = Content.phases.firstOrNull { it.id == p.id }
            val have = p.units.sumOf { it.s.size }
            HorizontalDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(0.9f)) {
                    Text(ph?.short ?: p.id, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Muted(p.level, size = 12.sp)
                }
                Column(Modifier.weight(0.8f)) {
                    Text("${p.weeks} tuần", fontSize = 13.sp); Muted("${p.hours} giờ", size = 12.sp)
                }
                Column(Modifier.weight(1.6f)) {
                    Text(p.words, fontSize = 12.sp)
                    Muted("$have tuần có sẵn / ${p.units.size} bài", size = 12.sp)
                }
            }
        }
        HorizontalDivider()
        Text("Kế hoạch mỗi tuần", fontWeight = FontWeight.SemiBold)
        plan.week.forEach { w ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(w.getOrElse(0) { "" }, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(76.dp))
                Text(w.getOrElse(1) { "" }, fontSize = 13.sp, modifier = Modifier.weight(1f))
            }
        }
        Muted("Quy tắc vàng: không bỏ 2 ngày liên tiếp; ngày bận chỉ ôn thẻ 5 phút. Nghỉ hơn một tuần thì quay lại bằng một tuần chỉ ôn.", size = 13.sp)
    }
    ExpandableCard("📘 Cách học hiệu quả (đọc 1 lần)") {
        Text(METHOD_TEXT, fontSize = 14.sp, lineHeight = 21.sp)
    }
}

internal const val METHOD_TEXT = "Mỗi buổi 20–30 phút, 4 khối cố định:\n1) Ôn thẻ đến hạn (5–7 phút) · 2) Học mới (10–13 phút) · 3) Nghe & nhại (4–6 phút) · 4) Tự dùng (1–4 phút), rồi Kiểm tra.\n\n" +
    "Năm nguyên tắc:\n• Đều đặn hơn dài: 20 phút mỗi ngày tốt hơn 2 tiếng cuối tuần.\n• Ôn trước, học mới sau.\n• Hán Việt là đòn bẩy: mỗi từ đều ghi âm Hán Việt, hãy đọc nó trước.\n• Tai đi trước miệng: nghe mẫu, nhại theo cả ngữ điệu, rồi mới chấm điểm.\n• Chỉ sang bài sau khi đạt đủ điều kiện qua tuần.\n\n" +
    "Một tuần học: Ngày 1 mở bài và học từ phần 1 · Ngày 2 từ phần 2 và hội thoại (nghe trước, nhìn chữ sau) · Ngày 3 kiểm tra từ, luyện mẫu câu, sắp xếp câu · Ngày 4 nghe hiểu, hội thoại 2, bài đọc, mặt chữ · Ngày 5 kiểm tra tổng hợp và dịch nói · Thứ 7 ôn · Chủ nhật nghe nhẹ.\n\n" +
    "Chấm điểm phát âm: bấm 🎤, đợi \"Đang nghe\" rồi đọc to, đọc xong bấm ⏹ Xong. Máy không nhận được tiếng thì xem \"Thêm → Kiểm tra micro\"."

/* ---------- Đầu giai đoạn ---------- */
@Composable
private fun PhaseHeader(pp: PlanPhase, ph: Phase) {
    observeStore()
    val done = ph.sessions.count { Plan.isPassed(it) }
    val total = ph.sessions.size
    Card(
        Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 22.dp, bottom = 4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (total > 0 && done == total) AppTheme.colors.okSoft else MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(ph.short, color = MaterialTheme.colorScheme.secondary, textColor = MaterialTheme.colorScheme.onSecondary)
                Pill("TOCFL · ${pp.level}")
                Spacer(Modifier.weight(1f))
                Text("$done/$total", fontWeight = FontWeight.Bold)
            }
            Text(ph.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
            ProgressLine(if (total == 0) 0f else done.toFloat() / total)
            Text("${pp.weeks} tuần · ~${pp.hours} giờ · ${pp.words}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
            var open by androidx.compose.runtime.saveable.rememberSaveable(pp.id) { androidx.compose.runtime.mutableStateOf(false) }
            Text(if (open) "Thu gọn ▲" else "Chi tiết giai đoạn ▼", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { open = !open })
            AnimatedVisibility(open) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (ph.desc.isNotEmpty()) Text(ph.desc, fontSize = 13.sp)
                    if (pp.textbook.isNotEmpty()) Text("Sách: ${pp.textbook}", fontSize = 13.sp)
                    if (pp.milestone.isNotEmpty()) Text("Điều kiện qua giai đoạn: ${pp.milestone}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun UnitHeader(u: PlanUnit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f))
            Text(
                u.t, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp).weight(3f, fill = false),
            )
            HorizontalDivider(Modifier.weight(1f))
        }
        val sub = listOfNotNull("${u.weeks} tuần", u.book.takeIf { it.isNotEmpty() }).joinToString(" · ")
        Muted(sub, size = 12.sp)
        val note = listOf(u.note, u.extra).filter { it.isNotEmpty() }.joinToString("\n")
        if (note.isNotEmpty()) Muted(note, Modifier.padding(top = 2.dp), size = 12.sp)
    }
}

/* ---------- Nút trên bản đồ ---------- */
@Composable
private fun PathNode(item: HItem.Node, currentId: String, nav: AppNav) {
    observeStore()
    val s = item.s
    val passed = Plan.isPassed(s)
    val state = when {
        passed -> NodeState.PASSED
        s.id == currentId -> NodeState.CURRENT
        Plan.isUnlocked(s) -> NodeState.OPEN
        else -> NodeState.LOCKED
    }
    val daysDone = if (passed) 7 else (1..7).count { Plan.dayDone(s, it) }
    val onTap = {
        if (state == NodeState.LOCKED) Toaster.show("🔒 Tuần ${s.no} chưa mở. Hoàn thành tuần trước để mở (hoặc tắt chế độ nghiêm ngặt trong Thêm).")
        else nav.openSession(s.id)
    }
    NodeRow(
        pos = item.pos, first = item.first, linkDone = item.prevPassed,
        node = { NodeCircle(state, s.no, daysDone, onTap) },
        label = {
            Column(Modifier.clickable(onClick = onTap)) {
                Text("Tuần ${s.no}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    s.title, fontSize = 14.sp, fontWeight = if (state == NodeState.CURRENT) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = when (state) { NodeState.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant; NodeState.CURRENT -> MaterialTheme.colorScheme.primary; else -> MaterialTheme.colorScheme.onSurface },
                )
                Text(
                    when (state) { NodeState.PASSED -> "✓ hoàn thành"; NodeState.LOCKED -> "🔒 chưa mở"; else -> "$daysDone/7 ngày" + if (s.milestone) " · 🏁 cột mốc" else "" },
                    fontSize = 12.sp, color = if (state == NodeState.PASSED) AppTheme.colors.ok else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun BookNode(item: HItem.BookNode) {
    NodeRow(
        pos = item.pos, first = item.first, linkDone = false,
        node = {
            Box(Modifier.size(NODE).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                Text("📘", fontSize = 26.sp)
            }
        },
        label = {
            Column {
                Text("Học theo sách", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Muted("Thêm từ mới của bài vào \"Thẻ của tôi\" (tab Ôn thẻ) và luyện câu mẫu ở tab Phát âm.", size = 12.sp)
            }
        },
    )
}

/** Một hàng của đường đi: nút lệch theo hình sóng, nhãn ở phía còn trống, đoạn nối với nút phía trên */
@Composable
private fun NodeRow(pos: Int, first: Boolean, linkDone: Boolean, node: @Composable () -> Unit, label: @Composable () -> Unit) {
    val x = waveX(pos); val px = waveX(pos - 1)
    val lineColor = if (linkDone) AppTheme.colors.ok.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(NODE_ROW).drawBehind {
            if (first) return@drawBehind
            val cy = size.height / 2
            val a = Offset(size.width / 2 + px.toPx(), cy - size.height)
            val b = Offset(size.width / 2 + x.toPx(), cy)
            val dx = b.x - a.x; val dy = b.y - a.y
            val len = kotlin.math.sqrt(dx * dx + dy * dy)
            val r = NODE.toPx() / 2 + 8.dp.toPx()
            if (len <= 2 * r) return@drawBehind
            val ux = dx / len; val uy = dy / len
            drawLine(
                lineColor, Offset(a.x + ux * r, a.y + uy * r), Offset(b.x - ux * r, b.y - uy * r),
                strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 14.dp.toPx())),
            )
        },
    ) {
        val half = maxWidth / 2
        Box(Modifier.align(Alignment.Center).offset(x = x)) { node() }
        val gap = NODE / 2 + 14.dp
        if (x.value > 0f) {
            // nhãn bên trái
            val w = (half + x - gap - 16.dp).coerceAtLeast(80.dp)
            Box(Modifier.align(Alignment.CenterStart).padding(start = 16.dp).width(w), contentAlignment = Alignment.CenterEnd) { label() }
        } else {
            val w = (half - x - gap - 16.dp).coerceAtLeast(80.dp)
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).width(w), contentAlignment = Alignment.CenterStart) { label() }
        }
    }
}

@Composable
private fun NodeCircle(state: NodeState, no: Int, daysDone: Int, onTap: () -> Unit) {
    val ok = AppTheme.colors.ok
    val (fill, shade, fg) = when (state) {
        NodeState.PASSED -> Triple(ok, ok.copy(alpha = 0.55f), Color.White)
        NodeState.CURRENT -> Triple(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), MaterialTheme.colorScheme.onPrimary)
        NodeState.OPEN -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), MaterialTheme.colorScheme.onPrimaryContainer)
        NodeState.LOCKED -> Triple(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }
    val pulse = if (state == NodeState.CURRENT) {
        val t = rememberInfiniteTransition(label = "pulse")
        t.animateFloat(1f, 1.07f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse").value
    } else 1f
    val content: @Composable () -> Unit = {
        Box(Modifier.size(NODE).scale(pulse).clickable(onClick = onTap), contentAlignment = Alignment.TopCenter) {
            // bóng phía dưới tạo cảm giác nổi (kiểu Duolingo / Super Chinese)
            Box(Modifier.offset(y = 5.dp).size(NODE - 4.dp).clip(CircleShape).background(shade))
            Box(Modifier.size(NODE - 4.dp).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
                when (state) {
                    NodeState.PASSED -> Text("✓", color = fg, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    NodeState.LOCKED -> Text("🔒", fontSize = 22.sp)
                    NodeState.CURRENT -> Text("▶", color = fg, fontSize = 26.sp, fontWeight = FontWeight.Black)
                    NodeState.OPEN -> Text("$no", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (state == NodeState.CURRENT || (state == NodeState.OPEN && daysDone > 0)) {
        ProgressRing(daysDone / 7f, size = NODE + 16.dp, stroke = 5.dp, color = if (state == NodeState.CURRENT) Color(0xFFF59E0B) else ok) { content() }
    } else content()
}

/** Đăng ký vẽ lại khi trạng thái học thay đổi */
@Composable
internal fun observeStore(): Int = Store.rev.collectAsState().value
