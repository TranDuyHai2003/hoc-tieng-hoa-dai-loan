package app.hoctienghoa.dailoan.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.core.srs.Card
import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.blocks.Flashcards
import app.hoctienghoa.dailoan.ui.common.ConfirmDialog
import app.hoctienghoa.dailoan.ui.common.ExpandableCard
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.Pill
import app.hoctienghoa.dailoan.ui.common.ProgressRing
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.common.SpeakerButtons
import app.hoctienghoa.dailoan.ui.common.Toaster
import app.hoctienghoa.dailoan.ui.theme.AppTheme

/* Tab Ôn thẻ: thẻ đến hạn, tỉ lệ nhớ, thẻ yếu, ôn tự do theo tuần, thẻ của tôi. */

private const val DAY_MS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen() {
    observeStore()
    // Lượt ôn đang chạy: danh sách id thẻ (lưu được khi app bị hệ thống đóng)
    var runIds by rememberSaveable { mutableStateOf("") }
    var runTitle by rememberSaveable { mutableStateOf("") }

    if (runIds.isNotEmpty()) {
        val queue = remember(runIds) { runIds.split('|').mapNotNull { runCatching { Srs.card(it) }.getOrNull() } }
        val stop = { runIds = "" }
        BackHandler(onBack = stop)
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(runTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { TextButton(onClick = stop) { Text("✕", fontSize = 20.sp, fontWeight = FontWeight.Bold) } },
                actions = { Pill("${queue.size} thẻ", modifier = Modifier.padding(end = 12.dp)) },
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Flashcards(queue) {
                    Store.logActivity()
                    runIds = ""
                    Toaster.show("🎉 Xong lượt ôn ${queue.size} thẻ!")
                }
            }
        }
        return
    }

    fun start(title: String, cards: List<Card>) {
        if (cards.isEmpty()) { Toaster.show("Không có thẻ nào để ôn."); return }
        runTitle = title; runIds = cards.joinToString("|") { it.id }
    }

    val due = runCatching { Srs.dueCards() }.getOrDefault(emptyList())
    val ret = runCatching { Srs.retention() }.getOrNull()
    val learning = Store.s.srs.keys.count { runCatching { Srs.card(it) }.getOrNull() != null }
    val weak = runCatching { Srs.weakCards(15) }.getOrDefault(emptyList())

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(bottom = 16.dp)) {
        Text("Ôn thẻ nhớ", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))
        // Tổng quan
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("${due.size}", fontSize = 40.sp, fontWeight = FontWeight.Black, color = if (due.isNotEmpty()) MaterialTheme.colorScheme.primary else AppTheme.colors.ok)
                    Text("thẻ đến hạn hôm nay", fontWeight = FontWeight.Medium)
                    Muted("Đang học $learning thẻ", size = 13.sp)
                }
                ProgressRing((ret ?: 0) / 100f, size = 76.dp, stroke = 7.dp, color = when { ret == null -> MaterialTheme.colorScheme.outline; ret >= 85 -> AppTheme.colors.ok; ret >= 70 -> AppTheme.colors.warn; else -> AppTheme.colors.bad }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (ret == null) "—" else "$ret%", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("nhớ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (due.isNotEmpty()) {
                Button(onClick = { start("Ôn ${due.size} thẻ đến hạn", due.shuffled()) }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("▶  Ôn ngay ${due.size} thẻ", fontWeight = FontWeight.Bold)
                }
            } else Text("✅ Hôm nay không còn thẻ đến hạn.", color = AppTheme.colors.ok, fontWeight = FontWeight.Medium)
            Muted("Thẻ mới chỉ được thêm khi bạn học tuần mới (10–20 thẻ mỗi lần). Ôn hết thẻ đến hạn mỗi ngày, kể cả ngày bận: chỉ 5 phút.", size = 13.sp)
        }
        // Thẻ yếu
        SectionCard(accent = AppTheme.colors.bad) {
            Text("😵 Thẻ hay quên", fontWeight = FontWeight.SemiBold)
            if (weak.isEmpty()) Muted("Chưa có thẻ nào bị quên. Tốt lắm!", size = 13.sp)
            else {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    weak.take(12).forEach { c ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            HanziText(c.front.split(' ', '/', '(').first(), size = 22.sp)
                            val r = Store.s.srs[c.id]
                            if (r != null && r.lapses > 0) Muted("quên ${r.lapses}", size = 11.sp)
                        }
                    }
                }
                OutlinedButton(onClick = { start("Ôn ${weak.size} thẻ yếu", weak) }, modifier = Modifier.fillMaxWidth()) { Text("Ôn ${weak.size} thẻ hay quên nhất") }
            }
        }
        // Ôn tự do theo tuần
        ExpandableCard("📚 Ôn tự do theo tuần", subtitle = "Ôn lại toàn bộ thẻ của một tuần bất kỳ đã mở") {
            val list = Content.sessions.filter { runCatching { Plan.isUnlocked(it) }.getOrDefault(false) }
            if (list.isEmpty()) Muted("Chưa có tuần nào mở.")
            list.forEach { s ->
                val cards = remember(s.id) { runCatching { Srs.cardsOf(s) }.getOrDefault(emptyList()) }
                if (cards.isEmpty()) return@forEach
                val learned = cards.count { runCatching { Srs.isLearned(it.id) }.getOrDefault(false) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${s.phaseShort} · Tuần ${s.no}: ${s.title}", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Muted("${cards.size} thẻ · đã học $learned", size = 12.sp)
                    }
                    TextButton(onClick = { start("Ôn tuần ${s.no}: ${s.title}", cards) }) { Text("Ôn") }
                }
            }
        }
        BrowseCards(learning)
        CustomCards()
    }
}

/** Danh sách thẻ đang học, sắp theo ngày đến hạn */
@Composable
private fun BrowseCards(total: Int) {
    ExpandableCard("📋 Danh sách thẻ đang học ($total)") {
        val now = System.currentTimeMillis()
        val rows = Store.s.srs.entries.sortedBy { it.value.due }.mapNotNull { e -> runCatching { Srs.card(e.key) }.getOrNull()?.let { it to e.value } }
        if (rows.isEmpty()) Muted("Chưa có thẻ.")
        rows.take(150).forEach { (c, r) ->
            val d = Math.ceil((r.due - now).toDouble() / DAY_MS).toInt()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HanziText(c.front, size = 20.sp)
                Column(Modifier.weight(1f)) {
                    Text(runCatching { Pinyin.marks(c.pinyin) }.getOrDefault(c.pinyin), fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Text(c.back, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Muted((if (d <= 0) "đến hạn" else "còn $d ngày") + " · quên ${r.lapses} lần", size = 11.sp)
                }
                SpeakerButtons(c.front.split(' ', '/', '(').first())
            }
        }
        if (rows.size > 150) Muted("… và ${rows.size - 150} thẻ nữa", size = 12.sp)
    }
}

/** Thẻ của tôi: thêm từ của sách giáo trình vào hệ thống ôn */
@Composable
private fun CustomCards() {
    var h by rememberSaveable { mutableStateOf("") }
    var p by rememberSaveable { mutableStateOf("") }
    var pEdited by rememberSaveable { mutableStateOf(false) }
    var vi by rememberSaveable { mutableStateOf("") }
    var hv by rememberSaveable { mutableStateOf("") }
    var del by remember { mutableStateOf<String?>(null) }
    val custom = Store.s.custom
    ExpandableCard("➕ Thẻ của tôi · ${custom.size} thẻ", subtitle = "Thêm từ mới của sách 當代中文課程 / HelloChinese") {
        Muted("Pinyin tự điền theo chữ, bạn sửa nếu sai (viết số thanh: ni3 hao3).", size = 13.sp)
        OutlinedTextField(
            h, { v -> h = v; if (!pEdited) p = Content.hanChars(v).joinToString(" ") { Content.charmap[it] ?: "" }.trim() },
            label = { Text("Chữ Hán, ví dụ: 水果") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.titleLarge.copy(localeList = app.hoctienghoa.dailoan.ui.common.ZhTw),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )
        OutlinedTextField(p, { p = it; pEdited = it.isNotBlank() }, label = { Text("Pinyin số thanh") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            supportingText = { if (p.isNotBlank()) Text(runCatching { Pinyin.marks(p) }.getOrDefault("")) })
        OutlinedTextField(vi, { vi = it }, label = { Text("Nghĩa tiếng Việt") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(hv, { hv = it }, label = { Text("Hán Việt (tuỳ chọn)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            val chars = Content.hanChars(h.trim())
            when {
                chars.isEmpty() || vi.isBlank() -> Toaster.show("Cần chữ Hán và nghĩa.")
                Pinyin.split(p).size != chars.size -> Toaster.show("Số âm tiết pinyin phải bằng số chữ Hán.")
                else -> {
                    Srs.addCustom(h.trim(), p.trim(), vi.trim(), hv.trim())
                    Toaster.show("Đã thêm thẻ: ${h.trim()}. Thẻ sẽ xuất hiện trong lượt ôn.")
                    Store.logActivity()
                    h = ""; p = ""; vi = ""; hv = ""; pEdited = false
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Thêm thẻ") }
        if (custom.isNotEmpty()) HorizontalDivider()
        custom.toList().forEach { c ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HanziText(c.front, size = 20.sp)
                Column(Modifier.weight(1f)) {
                    Text(runCatching { Pinyin.marks(c.pinyin) }.getOrDefault(c.pinyin), fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Text(c.back + if (c.hv.isNotEmpty()) " · HV: ${c.hv}" else "", fontSize = 13.sp)
                }
                TextButton(onClick = { del = c.id }) { Text("Xoá", color = AppTheme.colors.bad) }
            }
        }
    }
    del?.let { id ->
        val c = custom.firstOrNull { it.id == id }
        ConfirmDialog("Xoá thẻ?", "Xoá thẻ \"${c?.front ?: ""}\" và lịch ôn của nó?", confirmLabel = "Xoá", danger = true,
            onConfirm = { Srs.removeCustom(id); Toaster.show("Đã xoá thẻ.") }, onDismiss = { del = null })
    }
}
