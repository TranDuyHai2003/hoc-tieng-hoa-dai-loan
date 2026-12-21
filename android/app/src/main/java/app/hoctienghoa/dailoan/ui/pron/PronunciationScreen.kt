package app.hoctienghoa.dailoan.ui.pron

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.chart.ToneSequenceChart
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.Pill
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.common.ZhTw
import app.hoctienghoa.dailoan.ui.common.toneColor
import app.hoctienghoa.dailoan.ui.speak.SpeakPractice
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/* [Agent C] Tab Phát âm: thanh điệu, thanh mẫu, vận mẫu, biến điệu, lỗi người Việt.
   Thẻ mỗi âm có đủ 4 phần: (1) mặt cắt miệng với điểm tiếp xúc nhấp nháy + nhãn tiếng Việt, (2) môi nhìn thẳng (hoạt ảnh,
   chạy cùng mặt cắt), (3) mô tả + mẹo thực hành (mẩu giấy thử bật hơi), (4) ghi âm so với mẫu có đồ thị và điểm (SpeakPractice).
   Nội dung: assets/content/pronunciation.json (PronContent). Tự cuộn (LazyColumn), đặt toàn màn hình như một tab. */

private val SECTIONS = listOf("Thanh điệu", "Thanh mẫu", "Vận mẫu", "Biến điệu", "Lỗi người Việt")

/** Mỗi lần chạy app, mỗi ví dụ chỉ được cộng XP một lần khi đạt */
private val xpGiven = HashSet<String>()

private fun onPracticeScore(key: String, score: Int) {
    if (score >= Store.s.settings.speakPass && xpGiven.add(key)) Store.logActivity(2)
}

private fun say(text: String, slow: Boolean = false) { if (text.isNotBlank()) runCatching { Graph.tts.speak(text, slow) } }

private fun marks(p: String): String = if (p.none { it.isDigit() }) p else runCatching { Pinyin.marks(p) }.getOrDefault(p)

/** section: mục mở đầu (0 thanh điệu, 1 thanh mẫu, 2 vận mẫu, 3 biến điệu, 4 lỗi người Việt) */
@Composable
fun PronunciationScreen(section: Int = 0) {
    val ctx = LocalContext.current
    val data by produceState<PronData?>(null) { value = withContext(Dispatchers.IO) { runCatching { PronContent.load(ctx) }.getOrNull() } }
    var tab by rememberSaveable { mutableIntStateOf(section.coerceIn(0, SECTIONS.size - 1)) }
    val listState = rememberLazyListState()
    LaunchedEffect(tab) { listState.scrollToItem(0) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SECTIONS.forEachIndexed { i, t -> FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text(t) }) }
        }
        val d = data
        if (d == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, contentPadding = PaddingValues(bottom = 24.dp)) {
            when (tab) {
                0 -> {
                    item(key = "ti") {
                        SectionCard {
                            Text("Bốn thanh và thanh nhẹ", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Muted(d.intro, size = 13.sp)
                            ToneSequenceChart(listOf(1, 2, 3, 4, 5), height = 120.dp, labels = listOf("1 ā", "2 á", "3 ǎ", "4 à", "nhẹ"))
                            Muted(d.tonesIntro, size = 13.sp)
                        }
                    }
                    items(d.tones, key = { "t" + it.tone }) { ToneCard(it) }
                }
                1 -> {
                    item(key = "ii") { IntroCard("Thanh mẫu (phụ âm đầu)", d.initialsIntro, d.zhuyin) }
                    items(d.initials, key = { "g" + it.id }) { SoundGroupCard(it) }
                }
                2 -> {
                    item(key = "fi") { IntroCard("Vận mẫu (vần)", d.finalsIntro, null) }
                    items(d.finals, key = { "f" + it.id }) { SoundGroupCard(it) }
                }
                3 -> {
                    item(key = "si") { IntroCard("Biến điệu", d.sandhiIntro, null) }
                    items(d.sandhi, key = { "s" + it.id }) { SandhiCard(it) }
                }
                else -> {
                    item(key = "mi") { IntroCard("Lỗi thường gặp của người Việt", d.mistakesIntro, null) }
                    items(d.mistakes, key = { "m" + it.t }) { MistakeCard(it) }
                    item(key = "pairs") { PairsCard() }
                }
            }
        }
    }
}

@Composable
private fun IntroCard(title: String, body: String, zhuyin: String?) {
    SectionCard {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        if (body.isNotBlank()) Muted(body, size = 13.sp)
        if (!zhuyin.isNullOrBlank()) {
            var open by rememberSaveable { mutableStateOf(false) }
            Text((if (open) "▾ " else "▸ ") + "🇹🇼 Chú âm ㄅㄆㄇ ở Đài Loan", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.clickable { open = !open }.padding(vertical = 2.dp))
            if (open) Text(zhuyin, fontSize = 13.sp)
        }
    }
}

/** Một dòng thông tin có biểu tượng và nhãn; bỏ qua nếu trống */
@Composable
private fun InfoRow(icon: String, label: String, text: String) {
    if (text.isBlank()) return
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(icon, fontSize = 16.sp, modifier = Modifier.width(24.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text, fontSize = 14.sp, lineHeight = 19.sp)
        }
    }
}

/** Ví dụ: chữ + pinyin + nghĩa, 🔊 nghe, 🎤 mở luyện nói có đồ thị (open = mở sẵn) */
@Composable
private fun ExampleRow(e: PronEx, keyPrefix: String, sayPinyin: String? = null, open0: Boolean = false) {
    var open by rememberSaveable(keyPrefix + e.h) { mutableStateOf(open0) }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HanziText(e.h, size = 24.sp, modifier = Modifier.clickable { say(e.h) })
            Column(Modifier.weight(1f)) {
                if (sayPinyin != null && sayPinyin != e.p) {
                    Text("viết " + marks(e.p) + " → đọc " + marks(sayPinyin), fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                } else PinyinText(e.p, size = 15.sp, force = true)
                if (e.vi.isNotBlank()) Muted(e.vi, size = 13.sp)
            }
            TextButton(onClick = { say(e.h) }) { Text("🔊") }
            TextButton(onClick = { say(e.h, slow = true) }) { Text("🐢") }
            TextButton(onClick = { open = !open }) { Text(if (open) "✕" else "🎤") }
        }
        if (open) SpeakPractice(
            PracticeItem(key = "pron_" + keyPrefix + "_" + e.h, hanzi = e.h, pinyin = e.p, vi = e.vi),
            onScore = { onPracticeScore(keyPrefix + e.h, it) }, compact = true, modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
        )
    }
}

/* ------------------------------------------------------------------ thanh điệu */

private fun toneSeqLabel(t: Int) = when (t) { 5 -> "nhẹ"; 6 -> "½3"; else -> t.toString() }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ToneCard(t: PronTone) {
    val col = toneColor(t.tone)
    SectionCard(accent = col) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(t.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = col)
            Text(t.mark, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = col)
            Pill("chú âm " + t.zy)
            Pill("mức " + t.chao)
            Pill(t.shape)
        }
        when (t.tone) {
            3 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) { Muted("đọc riêng (214)", size = 12.sp); ToneSequenceChart(listOf(3), height = 90.dp) }
                Column(Modifier.weight(1f)) { Muted("trong câu, kiểu Đài Loan (21)", size = 12.sp); ToneSequenceChart(listOf(6), height = 90.dp) }
            }
            5 -> {
                Muted("Thanh nhẹ đứng sau thanh 1, 2, 3, 4:", size = 12.sp)
                ToneSequenceChart(listOf(1, 5, 2, 5, 3, 5, 4, 5), height = 90.dp)
            }
            else -> ToneSequenceChart(listOf(t.tone), height = 90.dp)
        }
        InfoRow("🗣️", "Cách đọc", t.how)
        InfoRow("🇻🇳", "So với tiếng Việt", t.vi)
        InfoRow("⚠️", "Người Việt hay sai", t.mistake)
        InfoRow("🇹🇼", "Ở Đài Loan", t.tw)
        Text("Luyện: bấm 🎤 Chấm thanh, đọc và xem đường giọng bạn bám theo mẫu", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        t.ex.forEachIndexed { i, e -> ExampleRow(e, "tone${t.tone}", open0 = i == 0) }
    }
}

/* ------------------------------------------------------------------ thanh mẫu / vận mẫu */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundGroupCard(g: PronGroup) {
    var sel by rememberSaveable(g.id) { mutableIntStateOf(0) }
    val c = AppTheme.colors
    SectionCard {
        Text(g.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        if (g.place.isNotBlank()) Text("👅 " + g.place, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
        if (g.intro.isNotBlank()) Muted(g.intro, size = 13.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            g.sounds.forEachIndexed { i, s ->
                val on = i == sel
                Column(
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                        .border(2.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .clickable { sel = i; say(s.say.ifBlank { s.ex.firstOrNull()?.h ?: "" }) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(s.zy, style = TextStyle(fontSize = 20.sp, localeList = ZhTw), fontWeight = FontWeight.Medium)
                    Text(s.py, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (s.asp) c.warn else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        if (g.sounds.any { it.asp }) Muted("Màu cam = âm bật hơi", size = 11.sp)
        val s = g.sounds.getOrNull(sel)
        if (s != null) SoundDetail(s, g.id)
    }
}

/** Mặt cắt miệng + môi nhìn thẳng (+ mẩu giấy thử bật hơi), chạy cùng nhau; cạnh nhau trên màn rộng, xếp chồng trên màn hẹp */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ArticulationView(s: PronSound) {
    val player = rememberArticulationPlayer(s.m.size, s.id)
    val lips = s.lip.ifEmpty { s.m.map(::lipFromPose) }
    val consonant = s.air != "vowel"
    val c = AppTheme.colors
    val frame = Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface).padding(4.dp)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 520.dp
        val mouth: @Composable (Modifier) -> Unit = { m ->
            Column(m.then(frame)) {
                Muted("Mặt cắt nghiêng", size = 11.sp)
                MouthDiagram(s.m, air = s.airflow, aspirated = s.asp, voiced = if (consonant) s.voiced else null, step = player.step, lipInset = false)
            }
        }
        val lipBox: @Composable (Modifier) -> Unit = { m ->
            Column(m.then(frame), horizontalAlignment = Alignment.CenterHorizontally) {
                Muted("Môi nhìn thẳng", size = 11.sp)
                LipView(lips, player.step)
            }
        }
        if (wide) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            mouth(Modifier.weight(1.5f))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                lipBox(Modifier.fillMaxWidth())
                if (consonant) PaperStrip(s.asp)
            }
        } else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            mouth(Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                lipBox(Modifier.weight(1f))
                if (consonant) PaperStrip(s.asp)
            }
        }
    }
    if (s.m.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        s.m.forEachIndexed { i, k ->
            val on = player.step % s.m.size == i
            if (i > 0) Text("→", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            Pill(poseName(k), color = if (on) c.okSoft else MaterialTheme.colorScheme.surfaceVariant, textColor = if (on) c.ok else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = { player.playing = !player.playing }) { Text(if (player.playing) "⏸ Dừng" else "▶ Chạy") }
        TextButton(onClick = { player.replay() }) { Text("↺ Từ đầu") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundDetail(s: PronSound, groupId: String) {
    val c = AppTheme.colors
    val sayText = s.say.ifBlank { s.ex.firstOrNull()?.h ?: "" }
    Spacer(Modifier.height(4.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(s.zy, style = TextStyle(fontSize = 34.sp, localeList = ZhTw), fontWeight = FontWeight.Medium)
        Column(Modifier.weight(1f)) {
            Text(s.py, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Muted("IPA " + s.ipa + if (s.say.isNotBlank()) " · nghe tên chữ: " + s.say else "", size = 12.sp)
        }
        if (sayText.isNotBlank()) {
            TextButton(onClick = { say(sayText) }) { Text("🔊") }
            TextButton(onClick = { say(sayText, slow = true) }) { Text("🐢") }
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (s.air != "vowel") {
            if (s.asp) Pill("💨 bật hơi", color = c.warnSoft, textColor = c.warn) else Pill("không bật hơi")
            when (s.voiced) { true -> Pill("dây thanh rung"); false -> Pill("dây thanh không rung"); null -> {} }
        }
        when (s.air) {
            "stop" -> Pill("âm tắc (chặn rồi bật)"); "affricate" -> Pill("âm tắc-xát"); "fric" -> Pill("âm xát")
            "nasal" -> Pill("âm mũi"); "lateral" -> Pill("âm bên"); "approx" -> Pill("âm lướt")
        }
    }
    /* (1) + (2): mặt cắt và môi */
    ArticulationView(s)
    /* (3): mô tả và mẹo */
    InfoRow("👅", "Vị trí lưỡi", s.tongue)
    InfoRow("👄", "Môi", s.lips)
    InfoRow("💨", "Bật hơi (thử bằng mẩu giấy / bàn tay)", s.breath)
    InfoRow("✋", "Dây thanh (đặt ngón tay lên cổ họng)", s.voice)
    InfoRow("🇻🇳", "So với tiếng Việt", s.vi)
    InfoRow("⚠️", "Người Việt hay sai", s.mistake)
    InfoRow("🇹🇼", "Ở Đài Loan", s.tw)
    InfoRow("✍️", "Cách viết", s.spell)
    InfoRow("💡", "Mẹo", s.tip)
    if (s.pair.size >= 2) {
        Text("Cặp dễ lẫn: " + s.pairNote, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { s.pair.take(2).forEach { e -> PairChip(e, Modifier.weight(1f)) } }
    }
    /* (4): ghi âm, so với mẫu, chấm điểm */
    if (s.ex.isNotEmpty()) {
        Text("🎤 Luyện và so với mẫu (đồ thị + điểm)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        s.ex.forEachIndexed { i, e -> ExampleRow(e, groupId + "_" + s.id, open0 = i == 0) }
    }
}

private fun poseName(k: String): String = when (k) {
    "a", "a_back" -> "a"; "o" -> "ô"; "e" -> "e (ơ)"; "eh" -> "ê"; "schwa" -> "ơ"; "i" -> "i"; "u" -> "u"; "yu" -> "ü"; "er" -> "er (cong lưỡi)"
    "n", "alveolar_nasal" -> "-n"; "ng", "velar_nasal" -> "-ng"; "i_apical", "i_retro" -> "-i"; else -> k
}

@Composable
private fun PairChip(e: PronEx, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.secondaryContainer).clickable { say(e.h) }.padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HanziText(e.h, size = 22.sp)
        Column {
            Text(marks(e.p), fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
            if (e.vi.isNotBlank()) Text(e.vi, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Text("🔊", fontSize = 14.sp)
    }
}

/* ------------------------------------------------------------------ biến điệu */

@Composable
private fun SandhiCard(sd: PronSandhi) {
    SectionCard(accent = MaterialTheme.colorScheme.primary) {
        Text(sd.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Muted("Viết (thanh gốc)", size = 12.sp)
                ToneSequenceChart(sd.tones, height = 90.dp, labels = sd.tones.map(::toneSeqLabel))
            }
            Column(Modifier.weight(1f)) {
                Muted("Đọc", size = 12.sp)
                ToneSequenceChart(sd.spoken, height = 90.dp, labels = sd.spoken.map(::toneSeqLabel))
            }
        }
        InfoRow("📏", "Quy tắc", sd.rule)
        InfoRow("🗣️", "Cách đọc", sd.how)
        InfoRow("🇹🇼", "Ở Đài Loan", sd.tw)
        sd.ex.forEach { e -> ExampleRow(PronEx(e.h, e.p, e.vi), "sandhi_" + sd.id, sayPinyin = e.say) }
    }
}

/* ------------------------------------------------------------------ lỗi người Việt */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MistakeCard(m: PronMistake) {
    val c = AppTheme.colors
    SectionCard(accent = c.bad) {
        Text("⚠️ " + m.t, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(m.b, fontSize = 14.sp, lineHeight = 19.sp)
        if (m.fix.isNotBlank()) Text("✅ Cách sửa: " + m.fix, fontSize = 14.sp, color = c.ok, lineHeight = 19.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { m.ex.forEach { e -> PairChip(e) } }
        var practice by rememberSaveable(m.t) { mutableStateOf(false) }
        if (m.ex.isNotEmpty()) TextButton(onClick = { practice = !practice }) { Text(if (practice) "Ẩn luyện nói" else "🎤 Luyện các ví dụ") }
        if (practice) m.ex.forEach { ExampleRow(it, "mis") }
    }
}

/** Cặp âm dễ lẫn (tips.pairs) để luyện nghe phân biệt */
@Composable
private fun PairsCard() {
    val pairs = runCatching { Content.tips.pairs }.getOrDefault(emptyList())
    if (pairs.isEmpty()) return
    SectionCard {
        Text("👂 Luyện nghe cặp âm dễ lẫn", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Muted("Chạm từng chữ để nghe. Nghe đi nghe lại tới khi phân biệt được, rồi tự đọc cả hai.", size = 13.sp)
        pairs.forEach { p ->
            if (p.size < 5) return@forEach
            Column(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PairChip(PronEx(p[0], p[1]), Modifier.weight(1f))
                    PairChip(PronEx(p[2], p[3]), Modifier.weight(1f))
                }
                Muted(p[4], size = 12.sp)
            }
        }
    }
}
