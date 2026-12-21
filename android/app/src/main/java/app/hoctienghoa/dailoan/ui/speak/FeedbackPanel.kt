package app.hoctienghoa.dailoan.ui.speak

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.core.audio.ModelCurve
import app.hoctienghoa.dailoan.core.audio.PitchPoint
import app.hoctienghoa.dailoan.core.audio.ToneResult
import app.hoctienghoa.dailoan.core.feedback.PitchIssue
import app.hoctienghoa.dailoan.core.feedback.SegMark
import app.hoctienghoa.dailoan.core.feedback.SpeechFeedback
import app.hoctienghoa.dailoan.core.feedback.WordRef
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.core.pinyin.ScoreResult
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.ui.chart.contourBounds
import app.hoctienghoa.dailoan.ui.chart.normalizeContour
import app.hoctienghoa.dailoan.ui.chart.toneTemplate
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.pron.ArticulationView
import app.hoctienghoa.dailoan.ui.pron.PronContent
import app.hoctienghoa.dailoan.ui.pron.PronData
import app.hoctienghoa.dailoan.ui.pron.PronMistake
import app.hoctienghoa.dailoan.ui.pron.PronSound
import app.hoctienghoa.dailoan.ui.theme.AppTheme

/* [Agent C] Bảng nhận xét sau mỗi lần chấm (chấm thanh, nhận dạng, so ngữ điệu, tự chấm có đường mẫu).
   Logic thuần nằm ở core/feedback/SpeechFeedback.kt; ở đây ghép với nội dung (từ vựng, charmap, pronunciation.json) và vẽ. */

/** Một chỗ chưa chuẩn: nhãn (ví dụ "zhī · phụ âm"), lời sửa, thẻ âm để xem cách đặt lưỡi */
data class FbFix(val label: String, val text: String, val sound: PronSound? = null)

/** Một dòng cao/thấp: dir +1 cao quá, -1 thấp quá, 0 phẳng/khác */
data class FbPitch(val text: String, val dir: Int)

data class FeedbackReport(
    /** Một dòng tóm tắt (hiện khi thu gọn) */
    val summary: String,
    val good: Boolean,
    /** 1. chỗ nào cao / thấp */
    val pitch: List<FbPitch> = emptyList(),
    val pitchHint: String? = null,
    /** 2. đang bị nói thành gì */
    val heardAs: List<String> = emptyList(),
    /** 3. chưa chuẩn chỗ nào */
    val fixes: List<FbFix> = emptyList(),
    /** 4. lỗi thường gặp, biến điệu, từ tương tự */
    val mistakes: List<PronMistake> = emptyList(),
    val sandhi: List<String> = emptyList(),
    val similar: List<WordRef> = emptyList(),
    /** vùng tô trên đồ thị */
    val marks: List<SegMark> = emptyList(),
)

/** Dựng nhận xét. Gọi trên luồng nền (đọc pronunciation.json lần đầu). */
object FeedbackBuilder {
    @Volatile private var vocabCache: List<Triple<String, String, String>>? = null
    @Volatile private var familiar: Map<String, String>? = null

    private fun vocab(): List<Triple<String, String, String>> = vocabCache ?: runCatching {
        Content.allVocab.map { (v, _) -> Triple(v.word, v.p.split('/', '(').first().trim(), v.vi) }.filter { it.first.isNotBlank() && it.second.isNotBlank() }.distinctBy { it.first }
    }.getOrDefault(emptyList()).also { if (it.isNotEmpty()) vocabCache = it }

    /** charmap chỉ gồm chữ có trong từ vựng giáo trình (quen hơn) */
    private fun familiarChars(): Map<String, String> = familiar ?: runCatching {
        val cm = Content.charmap
        val set = HashSet<String>(); vocab().forEach { set += Pinyin.hanChars(it.first) }
        set.mapNotNull { ch -> cm[ch]?.let { ch to it } }.toMap()
    }.getOrDefault(emptyMap()).also { if (it.isNotEmpty()) familiar = it }

    private fun pron(): PronData? = runCatching { PronContent.load(Graph.ctx) }.getOrNull()
    private fun sound(id: String?): PronSound? = id?.let { i -> pron()?.let { d -> (d.initials + d.finals).flatMap { it.sounds }.firstOrNull { it.id == i } } }

    /** Chữ nghe giống khi đọc base với thanh said: "麻 má (cây gai)" */
    fun soundsLikeText(base: String, said: Int): String? {
        val w = SpeechFeedback.soundsLike(base, said, vocab(), familiarChars())
            ?: SpeechFeedback.soundsLike(base, said, emptyList(), runCatching { Content.charmap }.getOrDefault(emptyMap()))
            ?: return null
        return w.h + " " + SpeechFeedback.mark(w.p) + (if (w.vi.isNotBlank()) " ('${w.vi}')" else "")
    }

    private fun pickMistakes(err: Set<String>, item: Set<String>, max: Int = 2): List<PronMistake> {
        val all = pron()?.mistakes ?: return emptyList()
        return all.map { m -> m to (3 * m.tags.count { it in err } + m.tags.count { it in item }) }
            .filter { it.second > 0 }.sortedByDescending { it.second }.take(max).map { it.first }
    }

    private fun pitchLines(iss: List<PitchIssue>) = iss.map { FbPitch(it.text, it.mark?.dir ?: 0) }
    private fun short(t: String) = t.substringBefore(" (~").substringBefore(":").trim()

    /** Mẹo cho phụ âm/vần dễ sai mà chế độ chấm thanh không kiểm tra được */
    private val HARD_INIT = setOf("p", "t", "k", "q", "c", "ch", "zh", "sh", "r", "z", "s", "j", "x", "b", "d", "g")
    private val HARD_FIN = setOf("ü", "üe", "üan", "ün", "e", "ong", "iong", "ian", "eng", "ang", "ing")

    fun forTone(item: PracticeItem, target: Int, r: ToneResult): FeedbackReport {
        val syl = Pinyin.split(item.pinyin).firstOrNull()?.let { Pinyin.parse(it) }
        val tpl = runCatching { toneTemplate(target) }.getOrNull()
        val iss = SpeechFeedback.toneIssues(r.pts, r.rel, target, tpl)
        val heard = ArrayList<String>(); val fixes = ArrayList<FbFix>()
        val wrongTone = r.tone in 1..4 && r.tone != target
        if (wrongTone && syl != null) {
            val like = soundsLikeText(syl.base, r.tone)
            heard += "Bạn đang đọc thành ${SpeechFeedback.NAME[r.tone]}" + (like?.let { " → nghe như $it" } ?: "") + ", không phải ${item.hanzi} ${SpeechFeedback.mark(item.pinyin)}."
            fixes += FbFix("Thanh điệu", SpeechFeedback.toneFix(target, r.tone))
        } else if (iss.isNotEmpty()) heard += "Máy vẫn nhận ra ${SpeechFeedback.NAME[target]}, nhưng hình thanh chưa chuẩn (xem phần trên)."
        if (syl != null) {
            if (syl.init in HARD_INIT) sound(syl.init)?.let { s -> fixes += FbFix("Phụ âm ${syl.init} (máy không chấm, tự kiểm tra)", s.mistake.ifBlank { s.tongue }, s) }
            if (syl.fin in HARD_FIN) sound(SpeechFeedback.finalId(syl))?.let { s -> fixes += FbFix("Vần ${s.py} (tự kiểm tra)", s.mistake.ifBlank { s.tongue }, s) }
        }
        val err = HashSet<String>(); if (wrongTone || iss.isNotEmpty()) err += "tone:$target"
        val tags = SpeechFeedback.tags(item.hanzi, item.pinyin)
        val good = !wrongTone && iss.isEmpty()
        val summary = when {
            good -> "👍 Đúng hình ${SpeechFeedback.NAME[target]}, cao độ ổn."
            wrongTone -> "Nghe thành thanh ${r.tone}" + (syl?.let { soundsLikeText(it.base, r.tone) }?.let { " ($it)" } ?: "") + (iss.firstOrNull()?.let { " · " + short(it.text) } ?: "")
            else -> iss.take(2).joinToString(" · ") { short(it.text) }
        }
        return FeedbackReport(
            summary, good, pitchLines(iss), null, heard, fixes,
            pickMistakes(err, tags), SpeechFeedback.sandhiNotes(item.hanzi, item.pinyin),
            SpeechFeedback.similarWords(item.hanzi, item.pinyin, vocab()), iss.mapNotNull { it.mark },
        )
    }

    fun forSr(item: PracticeItem, r: ScoreResult): FeedbackReport {
        val syls = Pinyin.split(item.pinyin)
        val chars = Pinyin.hanChars(item.hanzi).takeIf { it.size == syls.size }
        val spoken = SpeechFeedback.spokenTones(item.hanzi, item.pinyin)
        val diag = SpeechFeedback.diagnose(syls, r.matched, r.heardAt, spoken)
        val heard = ArrayList<String>(); val fixes = ArrayList<FbFix>(); val err = HashSet<String>()
        diag.forEach { d ->
            val ch = chars?.getOrNull(d.index)?.let { "$it " } ?: ""
            val h = SpeechFeedback.parse(d.heard)
            val onlyTone = d.fixes.all { it.part == "tone" }
            val like = if (onlyTone && h != null && h.tone in 1..4) soundsLikeText(h.base, h.tone)?.takeIf { !it.startsWith(ch.trim() + " ") || ch.isEmpty() } else null
            heard += if (d.heard == "—") "$ch${d.target} → máy không nghe ra" else "$ch${d.target} → máy nghe ra ${d.heard}" + (like?.let { " (nghe như $it)" } ?: "")
            val t = Pinyin.parse(syls[d.index])
            d.fixes.forEach { f ->
                val part = when (f.part) { "init" -> "phụ âm"; "fin" -> "vần"; "tone" -> "thanh"; else -> "cả âm" }
                fixes += FbFix("${d.target} · $part", f.text, sound(f.soundId))
                if (t != null) when (f.part) { "init" -> err += "init:" + t.init; "fin" -> err += "fin:" + t.fin; "tone" -> err += "tone:" + t.tone }
            }
        }
        val tags = SpeechFeedback.tags(item.hanzi, item.pinyin)
        val good = diag.isEmpty() && r.score >= 90
        val summary = when {
            good -> "👍 Máy nghe ra đúng từng âm."
            diag.isEmpty() -> "Các âm đều nghe đúng; có thể máy nghe thêm chữ thừa."
            else -> "${diag.size} âm chưa chuẩn: " + diag.take(3).joinToString(", ") { if (it.heard == "—") "${it.target} (không nghe ra)" else "${it.target} → ${it.heard}" }
        }
        val toneErr = diag.any { d -> d.fixes.any { it.part == "tone" } }
        return FeedbackReport(
            summary, good, emptyList(),
            if (toneErr) "Nhận dạng không cho biết cao/thấp ở đâu: bấm 📈 So ngữ điệu để xem đường giọng so với mẫu." else null,
            heard.take(5), fixes.take(5),
            pickMistakes(err, tags), SpeechFeedback.sandhiNotes(item.hanzi, item.pinyin),
            SpeechFeedback.similarWords(item.hanzi, item.pinyin, vocab()),
        )
    }

    fun forContour(item: PracticeItem, user: List<PitchPoint>, model: ModelCurve, similarity: Int?): FeedbackReport? {
        val u = normalizeContour(user, 60); val m = normalizeContour(model.points, 60)
        if (u.isEmpty() || m.isEmpty()) return null
        val syls = Pinyin.split(item.pinyin)
        val labels = syls.map { SpeechFeedback.mark(it) }
        val lab = if (labels.size in 2..12) labels else emptyList()
        val bounds = contourBounds(user, model, lab.size)
        val tones = SpeechFeedback.spokenTones(item.hanzi, item.pinyin)
        val iss = SpeechFeedback.contourIssues(u, m, bounds, lab, tones)
        val err = HashSet<String>()
        iss.forEach { i -> if (i.syl >= 0) tones.getOrNull(i.syl)?.let { err += "tone:$it" } }
        val sandhi = SpeechFeedback.sandhiNotes(item.hanzi, item.pinyin)
        if (sandhi.isNotEmpty()) err += "sandhi"
        val good = iss.isEmpty() && (similarity ?: 100) >= 70
        val summary = when {
            good -> "👍 Lên xuống giọng khớp mẫu."
            iss.isEmpty() -> "Không có chỗ lệch lớn, nhưng tổng thể chưa giống mẫu: nghe 🐢 và nhại từng cụm."
            else -> iss.take(2).joinToString(" · ") { short(it.text) }
        }
        val heard = ArrayList<String>()
        if (lab.isEmpty() && syls.size > 12) heard += "Câu dài: nhận xét theo cả câu, chưa tách được từng âm tiết."
        return FeedbackReport(
            summary, good, pitchLines(iss), null, heard, emptyList(),
            pickMistakes(err, SpeechFeedback.tags(item.hanzi, item.pinyin)), sandhi,
            SpeechFeedback.similarWords(item.hanzi, item.pinyin, vocab()), iss.mapNotNull { it.mark },
        )
    }
}

/**
 * Bảng nhận xét 4 phần. compact: chỉ hiện dòng tóm tắt + "Xem nhận xét chi tiết" (bấm để mở).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedbackPanel(report: FeedbackReport, modifier: Modifier = Modifier, compact: Boolean = false) {
    val c = AppTheme.colors
    var open by rememberSaveable(report.summary) { mutableStateOf(!compact && !report.good) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (report.good) c.okSoft else MaterialTheme.colorScheme.surfaceVariant).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            Text("💬 ", fontSize = 15.sp)
            Text(report.summary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), color = if (report.good) c.ok else MaterialTheme.colorScheme.onSurface)
        }
        if (!open) {
            TextButton(onClick = { open = true }, modifier = Modifier.padding(0.dp)) { Text("Xem nhận xét chi tiết ▾", fontSize = 13.sp) }
            return@Column
        }
        /* 1 */
        if (report.pitch.isNotEmpty() || report.pitchHint != null) {
            Section("📍 Chỗ nào cao, chỗ nào thấp")
            report.pitch.forEach { p ->
                Row(verticalAlignment = Alignment.Top) {
                    Text(when { p.dir < 0 -> "↑ "; p.dir > 0 -> "↓ "; else -> "• " }, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = when { p.dir < 0 -> c.bad; p.dir > 0 -> c.warn; else -> muted })
                    Text(p.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                }
            }
            if (report.pitch.any { it.dir != 0 }) Text("Vùng tô trên đồ thị: đỏ = thấp hơn mẫu (cần nâng ↑), cam = cao hơn mẫu (cần hạ ↓).", fontSize = 11.sp, color = muted)
            report.pitchHint?.let { Text(it, fontSize = 13.sp, color = muted) }
        }
        /* 2 */
        if (report.heardAs.isNotEmpty()) {
            Section("👂 Đang bị nói thành gì")
            report.heardAs.forEach { Bullet(it) }
        }
        /* 3 */
        if (report.fixes.isNotEmpty()) {
            Section("🔧 Chưa chuẩn chỗ nào")
            report.fixes.forEach { FixRow(it) }
        }
        /* 4 */
        if (report.mistakes.isNotEmpty() || report.sandhi.isNotEmpty() || report.similar.isNotEmpty()) {
            Section("⚠️ Lỗi thường gặp với các từ tương tự")
            report.sandhi.forEach { Bullet("🔀 $it") }
            report.mistakes.forEach { m ->
                Column {
                    Text(m.t, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(m.fix.ifBlank { m.b }, fontSize = 13.sp, color = muted)
                }
            }
            if (report.similar.isNotEmpty()) {
                Text("Từ tương tự để luyện:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    report.similar.forEach { w -> SimilarChip(w) }
                }
            }
        }
        if (report.pitch.isEmpty() && report.heardAs.isEmpty() && report.fixes.isEmpty() && report.pitchHint == null)
            Text("Không thấy lỗi rõ ràng. Giữ như vậy và thử đọc nhanh hơn, tự nhiên hơn.", fontSize = 13.sp, color = muted)
        if (compact) TextButton(onClick = { open = false }) { Text("Thu gọn ▴", fontSize = 13.sp) }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun Bullet(text: String) {
    Row { Text("• ", fontSize = 13.sp); Text(text, fontSize = 13.sp, modifier = Modifier.weight(1f)) }
}

@Composable
private fun FixRow(f: FbFix) {
    var show by remember(f) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(f.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(f.text, fontSize = 13.sp)
        val s = f.sound
        if (s != null) {
            TextButton(onClick = { show = !show }) { Text(if (show) "Ẩn cách đặt lưỡi ▴" else "👅 Xem cách đặt lưỡi (${s.py}) ▾", fontSize = 13.sp) }
            AnimatedVisibility(show) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surface).padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ArticulationView(s)
                    if (s.tongue.isNotBlank()) Text("Lưỡi: " + s.tongue, fontSize = 13.sp)
                    if (s.lips.isNotBlank()) Text("Môi: " + s.lips, fontSize = 13.sp)
                    if (s.breath.isNotBlank()) Text("Hơi: " + s.breath, fontSize = 13.sp)
                    if (s.tip.isNotBlank()) Text("💡 " + s.tip, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SimilarChip(w: WordRef) {
    Row(
        Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surface).clickable { runCatching { Graph.tts.speak(w.h) } }.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("🔊", fontSize = 14.sp)
        HanziText(w.h, size = 20.sp)
        Column {
            Text(Pinyin.marks(w.p), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            val sub = listOf(w.vi, w.why).filter { it.isNotBlank() }.joinToString(" · ")
            if (sub.isNotBlank()) Text(sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}

