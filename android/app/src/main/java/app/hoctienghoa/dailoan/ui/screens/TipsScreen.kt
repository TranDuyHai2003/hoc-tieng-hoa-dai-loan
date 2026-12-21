package app.hoctienghoa.dailoan.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.blocks.PairDrill
import app.hoctienghoa.dailoan.ui.chars.CharLookup
import app.hoctienghoa.dailoan.ui.common.ExpandableCard
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.common.SectionTitle
import app.hoctienghoa.dailoan.ui.common.ZhTw
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.launch

/* Tab Mẹo cho người Việt: tra mặt chữ, phát âm đối chiếu, nghe phân biệt, Hán Việt, Đài Loan, cách học, mẹo từng tuần. */

private fun say(text: String) { runCatching { Graph.tts.speak(text) } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen() {
    var pairRun by rememberSaveable { mutableStateOf(false) }
    if (pairRun) {
        val stop = { pairRun = false }
        BackHandler(onBack = stop)
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Nghe phân biệt cặp âm") },
                navigationIcon = { TextButton(onClick = stop) { Text("✕", fontSize = 20.sp, fontWeight = FontWeight.Bold) } },
            )
            Box(Modifier.weight(1f).fillMaxWidth()) { PairDrill(emptyList()) { Store.logActivity() } }
        }
        return
    }

    val t = Content.tips
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // vị trí (chỉ số mục) của từng phần để nhảy tới
    val anchors = HashMap<String, Int>()
    var count = 0
    fun LazyListScope.entry(key: String, anchor: String? = null, content: @Composable () -> Unit) {
        if (anchor != null) anchors[anchor] = count
        count++
        item(key) { content() }
    }

    LazyColumn(state = state, modifier = Modifier.fillMaxSize().imePadding(), contentPadding = PaddingValues(bottom = 24.dp)) {
        entry("intro") {
            Column {
                Text("Mẹo cho người Việt", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 12.dp))
                Muted("Đọc mỗi phần một lần, rồi quay lại khi gặp lỗi. Chạm chữ Hán gạch chân để nghe.", Modifier.padding(horizontal = 16.dp), size = 13.sp)
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("pron" to "Phát âm", "pairs" to "Nghe phân biệt", "hv" to "Hán Việt", "tw" to "Đài Loan", "study" to "Cách học", "week" to "Từng tuần").forEach { (k, label) ->
                        AssistChip(onClick = { anchors[k]?.let { scope.launch { state.animateScrollToItem(it) } } }, label = { Text(label) })
                    }
                }
            }
        }
        entry("lookup") {
            SectionCard {
                Text("🔍 Tra mặt chữ", fontWeight = FontWeight.SemiBold)
                Muted("Gõ hoặc dán chữ Hán bất kỳ (${Content.decomp.chars.size} chữ trong giáo trình có phân tích đầy đủ): bộ thủ, cách ghép, gợi ý nhớ, thứ tự nét và tập viết.", size = 13.sp)
                CharLookup()
            }
        }
        /* 1. Phát âm */
        entry("t-pron", "pron") { SectionTitle("1 · Phát âm: đối chiếu với tiếng Việt") }
        t.pron.forEachIndexed { i, sec ->
            entry("pron-$i") {
                ExpandableCard(sec.t, initiallyOpen = i == 0) {
                    sec.rows.forEachIndexed { j, r ->
                        if (j > 0) HorizontalDivider()
                        Text(r.getOrElse(0) { "" }, fontWeight = FontWeight.Bold)
                        Text(r.getOrElse(1) { "" }, fontSize = 14.sp)
                        val ex = r.getOrElse(2) { "" }
                        if (ex.isNotEmpty()) Examples(ex)
                    }
                }
            }
        }
        /* 2. Nghe phân biệt */
        entry("t-pairs", "pairs") { SectionTitle("2 · Nghe phân biệt cặp âm dễ lẫn") }
        entry("pairs") {
            SectionCard {
                Muted("Máy đọc một trong hai chữ, bạn chọn chữ nghe được. Làm 10 lần, mục tiêu từ 8/10. Lặp lại hằng ngày trong tháng đầu.", size = 13.sp)
                Button(onClick = { pairRun = true }, modifier = Modifier.fillMaxWidth()) { Text("▶ Bắt đầu 10 câu") }
            }
        }
        entry("pairs-list") {
            ExpandableCard("Danh sách cặp (chạm để nghe)") {
                t.pairs.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PairSide(p.getOrElse(0) { "" }, p.getOrElse(1) { "" })
                        Muted("/")
                        PairSide(p.getOrElse(2) { "" }, p.getOrElse(3) { "" })
                        Muted(p.getOrElse(4) { "" }, Modifier.weight(1f), size = 12.sp)
                    }
                }
            }
        }
        /* 3. Hán Việt */
        entry("t-hv", "hv") { SectionTitle("3 · Hán Việt → pinyin: quy luật gần đúng") }
        entry("hv-intro") { SectionCard { Text(t.hanviet.intro, fontSize = 14.sp, lineHeight = 21.sp) } }
        entry("hv-ini") { ExpandableCard("Phụ âm đầu", initiallyOpen = true) { Table(listOf("Hán Việt", "Pinyin", "Ví dụ"), t.hanviet.initials) } }
        entry("hv-fin") { ExpandableCard("Vần và âm cuối") { Table(listOf("Hán Việt", "Pinyin", "Ví dụ"), t.hanviet.finals) } }
        entry("hv-tone") { ExpandableCard("Dấu Hán Việt → thanh điệu") { Table(listOf("Dấu HV", "Thanh", "Ví dụ"), t.hanviet.tones) } }
        entry("hv-ff") { ExpandableCard("\"Bạn giả\" Hán Việt: nghĩa đã đổi") { Table(null, t.hanviet.falseFriends) } }
        /* 4. Đài Loan */
        entry("t-tw", "tw") { SectionTitle("4 · Tiếng Hoa Đài Loan khác đại lục") }
        entry("tw-intro") { SectionCard { Text(t.taiwan.intro, fontSize = 14.sp, lineHeight = 21.sp) } }
        entry("tw-words") {
            ExpandableCard("Từ ngữ khác nhau", initiallyOpen = true) {
                Row { listOf("Nghĩa", "Đài Loan", "Đại lục").forEach { Text(it, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp) } }
                t.taiwan.words.forEach { r ->
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(r.getOrElse(0) { "" }, Modifier.weight(1f), fontSize = 13.sp)
                        val tw = r.getOrElse(1) { "" }
                        Text(tw, Modifier.weight(1f).clickable { say(firstHan(tw) ?: tw) }, fontWeight = FontWeight.Bold, style = TextStyle(fontSize = 16.sp, localeList = ZhTw))
                        Text(r.getOrElse(2) { "" }, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }
        }
        entry("tw-manners") {
            ExpandableCard("Ứng xử") { t.taiwan.manners.forEach { Text("• $it", fontSize = 14.sp) } }
        }
        /* 5. Cách học */
        entry("t-study", "study") { SectionTitle("5 · Cách học hiệu quả") }
        t.study.forEachIndexed { i, x ->
            entry("study-$i") { ExpandableCard(x.t) { Text(x.b, fontSize = 14.sp, lineHeight = 21.sp) } }
        }
        if (t.daily.isNotEmpty()) entry("daily") {
            ExpandableCard("Mẹo nhỏ mỗi ngày (${t.daily.size})") { t.daily.forEach { Text("💡 $it", fontSize = 14.sp) } }
        }
        /* 6. Mẹo từng tuần */
        if (t.week.isNotEmpty()) {
            entry("t-week", "week") { SectionTitle("6 · Mẹo từng tuần") }
            entry("week-note") { Muted("Mẹo này hiện ở Ngày 1 của mỗi tuần. Xem lại ở đây khi cần.", Modifier.padding(horizontal = 16.dp), size = 13.sp) }
            Content.sessions.forEach { s ->
                val tip = t.week[s.id] ?: return@forEach
                entry("week-${s.id}") { ExpandableCard("${s.phaseShort} · Tuần ${s.no}: ${s.title}") { Text(tip, fontSize = 14.sp, lineHeight = 21.sp) } }
            }
        }
    }
}

private fun firstHan(s: String): String? = Regex("[\\u3400-\\u9FFF]+").find(s)?.value

/** Ví dụ "媽 mā, 天 tiān · ..." : phần có chữ Hán chạm để nghe */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Examples(ex: String) {
    val primary = MaterialTheme.colorScheme.primary
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ex.split(" · ").forEach { part ->
            val h = firstHan(part)
            if (h == null) Text(part, fontSize = 14.sp)
            else Text(
                buildAnnotatedString { withStyle(SpanStyle(textDecoration = TextDecoration.Underline, color = primary)) { append(part) } },
                style = TextStyle(fontSize = 17.sp, localeList = ZhTw),
                modifier = Modifier.clickable { say(h) },
            )
        }
    }
}

@Composable
private fun PairSide(h: String, p: String) {
    Row(Modifier.clickable { say(h) }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        HanziText(h, size = 22.sp)
        Text(p, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun Table(header: List<String>?, rows: List<List<String>>) {
    val cols = header?.size ?: (rows.maxOfOrNull { it.size } ?: 2)
    if (header != null) Row { header.forEach { Text(it, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp) } }
    rows.forEach { r ->
        HorizontalDivider()
        Row {
            for (i in 0 until cols) {
                val v = r.getOrElse(i) { "" }
                Text(
                    v, Modifier.weight(if (i == cols - 1 && cols > 2) 1.4f else 1f).padding(end = 4.dp), fontSize = 13.sp,
                    fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal,
                    color = if (i == 0) AppTheme.colors.hv else androidx.compose.ui.graphics.Color.Unspecified,
                    style = TextStyle(localeList = ZhTw),
                )
            }
        }
    }
}

