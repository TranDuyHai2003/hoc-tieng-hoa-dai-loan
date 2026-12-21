package app.hoctienghoa.dailoan.ui.chars

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.chars.CharData
import app.hoctienghoa.dailoan.chars.CharInfo
import app.hoctienghoa.dailoan.chars.CompInfo
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.common.ProgressLine
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.common.SpeakerButtons
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import java.text.Normalizer

/* [Agent D] Giao diện mặt chữ: phân tích bộ thủ/thành phần/gợi âm/quy luật Hán Việt, thứ tự nét và tập viết (dữ liệu nét offline trong assets/strokes). */

private val wsRe = Regex("\\s+")
private val badHv = Regex("[/()]")

private fun say(text: String) { runCatching { Graph.tts.speak(text) } }
private fun marks(py: String): String = if (py.isEmpty()) "" else runCatching { Pinyin.marks(py) }.getOrDefault(py)
private fun zhuyin(py: String): String = if (py.isEmpty()) "" else runCatching { Pinyin.zhuyin(py) }.getOrDefault("")
private fun headOf(h: String): String = h.split(' ', '/', '(', '（').first()

/** Phân tích từng chữ của word. full = các chữ cần phân tích đầy đủ (chữ mới), chữ khác hiện gọn "đã học". null = tất cả.
 *  strokesOpen = mở sẵn hoạt hình thứ tự nét cho các chữ phân tích đầy đủ */
@Composable
fun CharPanel(
    word: String, hv: String, curIndex: Int?, full: List<String>? = null, modifier: Modifier = Modifier,
    onWritten: ((String) -> Unit)? = null, strokesOpen: Boolean = false,
) {
    val chars = remember(word) { Content.hanChars(word) }
    if (chars.isEmpty()) { Muted("Không có chữ Hán để phân tích.", modifier); return }
    val hvs = remember(hv, word) { hv.trim().split(wsRe).let { if (it.size == chars.size) it else emptyList() } }
    /* đọc theo đúng ngữ cảnh của từ (便 trong 便宜 là pián) */
    val syl = remember(word) { CharData.contextSyllables(word) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (full == null || full.isNotEmpty()) {
            Text(buildAnnotatedString {
                append("Bộ thủ gợi "); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("nghĩa") }
                append("; phần tô vàng 🔊 gợi "); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("âm") }
                append(" (chữ hình thanh). Nhớ chữ như ghép hình, không nhớ từng nét.")
            }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        chars.forEachIndexed { i, ch ->
            val inf = remember(ch) { CharData.info(ch) }
            val py = syl.getOrNull(i) ?: CharData.py(ch).ifEmpty { inf?.py ?: "" }
            val hvc = hvs.getOrNull(i)?.takeIf { it.isNotEmpty() && !badHv.containsMatchIn(it) }?.lowercase() ?: CharData.hv(ch)
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (full != null && ch !in full) CharMini(ch, py, hvc, curIndex)
            else CharFull(ch, py, hvc, inf, word, curIndex, onWritten, strokesOpen)
        }
    }
}

/** Dòng gọn cho chữ đã học (.cp-mini) */
@Composable
private fun CharMini(ch: String, py: String, hvc: String, curIndex: Int?) {
    var open by remember(ch) { mutableStateOf(false) }
    val f = remember(ch) { CharData.firstUse(ch) }
    val fs = f?.let { Content.byId[it.sid] }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HanziText(ch, size = 28.sp, modifier = Modifier.clickable { say(ch) })
            Column(Modifier.weight(1f)) {
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append(marks(py)) }
                    if (hvc.isNotEmpty()) { append("  "); withStyle(SpanStyle(color = AppTheme.colors.hv)) { append(hvc) } }
                }, fontSize = 16.sp)
                val w = f?.head
                Text(buildAnnotatedString {
                    append("✓ Đã học")
                    if (f != null && w != null) {
                        append(" trong "); withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)) { append(w) }
                        append(" (${f.vi})")
                        if (fs != null && fs.index != curIndex) append(", ${fs.phaseShort} tuần ${fs.no}")
                    }
                }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable(enabled = w != null) { w?.let { say(it) } })
            }
            TextButton(onClick = { open = !open }) { Text(if (open) "🔍 Ẩn" else "🔍 Mặt chữ") }
        }
        if (open) CharPanel(ch, hvc, curIndex, null, Modifier.padding(start = 8.dp, top = 4.dp))
    }
}

/** Phân tích đầy đủ một chữ (.cp-char) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CharFull(ch: String, py: String, hvc: String, inf: CharInfo?, word: String, curIndex: Int?, onWritten: ((String) -> Unit)?, strokesOpen: Boolean) {
    /* 0 = đóng, 1 = xem thứ tự nét, 2 = tập viết */
    var strokeMode by rememberSaveable(ch) { mutableIntStateOf(if (strokesOpen) 1 else 0) }
    val rule = remember(hvc, py) { CharData.hvRule(hvc, py) }
    val fam = remember(ch, curIndex) { CharData.families(listOf(ch), curIndex).phonetic }
    val rel = remember(ch, word) { CharData.related(ch, word) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HanziText(ch, size = 56.sp, modifier = Modifier.widthIn(min = 64.dp).clickable { say(ch) }, align = TextAlign.Center)
            Column(Modifier.weight(1f)) {
                Text(marks(py), fontSize = 20.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                val zy = zhuyin(py)
                if (zy.isNotEmpty()) HanziText(zy, size = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (hvc.isNotEmpty()) Text("Hán Việt: $hvc", fontSize = 15.sp, color = AppTheme.colors.hv, fontWeight = FontWeight.SemiBold)
            }
        }
        if (rule.isNotEmpty()) Note("📏 Quy luật Hán Việt: $rule")
        if (inf != null) {
            inf.radical?.let { r ->
                FlowRow(verticalArrangement = Arrangement.Center, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Bộ thủ:", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterVertically))
                    CompChip(r)
                    if (inf.radicalVariants.isNotEmpty() && inf.radicalVariants != r.ch)
                        Row(Modifier.align(Alignment.CenterVertically), verticalAlignment = Alignment.CenterVertically) {
                            Muted("viết trong chữ: ", size = 13.sp); HanziText(inf.radicalVariants, size = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                }
            }
            if (inf.comps.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ghép từ:", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterVertically))
                    inf.comps.forEachIndexed { k, c ->
                        if (k > 0) Text("+", modifier = Modifier.align(Alignment.CenterVertically))
                        CompChip(c)
                    }
                }
                inf.comps.firstOrNull { it.phonetic }?.let { ph ->
                    val phPy = ph.py
                    Muted("🔊 Phần gợi âm ${ph.ch}" + (if (phPy.isNotEmpty()) " đọc ${marks(phPy)}" else "") + (if (ph.hv.isNotEmpty()) " (HV ${ph.hv})" else "") +
                        " → chữ $ch đọc ${marks(py)}." + (if (phPy.isNotEmpty() && samePy(phPy, py)) " Giống hệt âm!" else if (phPy.isNotEmpty() && sameBase(phPy, py)) " Cùng vần, khác thanh." else ""), size = 13.sp)
                }
            }
            if (inf.hint.isNotEmpty()) Note("💡 ${inf.hint}")
        } else Note("Chưa có phân tích cho chữ này.")
        fam.firstOrNull { it.first == ch }?.let { x ->
            Text(buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Họ chữ cùng phần âm: ") }
                append("$ch ← ${x.second} → ${x.third.joinToString(" ")}")
            }, fontSize = 14.sp)
        }
        if (rel.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Muted("Cũng có trong:", size = 13.sp)
                rel.forEach { (v, sid) ->
                    val later = curIndex != null && (Content.byId[sid]?.index ?: 0) > curIndex
                    val w = headOf(v.h)
                    Text(buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) { append(w) }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(" ${v.vi}" + if (later) " (học sau)" else "") }
                    }, fontSize = 13.sp, modifier = Modifier.clickable { say(w) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { strokeMode = if (strokeMode == 1) 0 else 1 }) { Text(if (strokeMode == 1) "Ẩn thứ tự nét" else "✍️ Thứ tự nét") }
            FilledTonalButton(onClick = { strokeMode = if (strokeMode == 2) 0 else 2 }) { Text(if (strokeMode == 2) "Ẩn tập viết" else "✏️ Tập viết") }
        }
        if (strokeMode != 0) key(ch, strokeMode) {
            StrokeOrder(ch, onWritten = { onWritten?.invoke(ch) }, startInQuiz = strokeMode == 2)
        }
    }
}

private fun toneless(p: String) = p.lowercase().filter { it in 'a'..'z' || it == 'ü' }
private fun samePy(a: String, b: String) = a.trim().lowercase() == b.trim().lowercase()
private fun sameBase(a: String, b: String) = toneless(a) == toneless(b) && toneless(a).isNotEmpty()

@Composable
private fun Note(text: String) {
    Text(text, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(AppTheme.colors.warnSoft.copy(alpha = 0.6f)).padding(horizontal = 8.dp, vertical = 5.dp))
}

/** Một thành phần: chữ + âm HV + nghĩa; phần gợi âm tô vàng 🔊. Chạm để nghe */
@Composable
private fun CompChip(c: CompInfo) {
    val bg = if (c.phonetic) AppTheme.colors.warnSoft else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(bg).clickable(enabled = c.py.isNotEmpty()) { say(c.ch) }.padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HanziText(c.ch, size = 20.sp)
        Spacer(Modifier.width(4.dp))
        Text(buildAnnotatedString {
            if (c.hv.isNotEmpty()) withStyle(SpanStyle(color = AppTheme.colors.hv, fontWeight = FontWeight.SemiBold)) { append(c.hv) }
            if (c.vi.isNotEmpty()) withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(" (${c.vi})") }
            if (c.phonetic) append(" 🔊")
        }, fontSize = 13.sp)
    }
}

/** Nút "🔍 Mặt chữ" mở/đóng CharPanel. full/onWritten chuyển thẳng cho CharPanel */
@Composable
fun CharPanelToggle(word: String, hv: String, curIndex: Int?, modifier: Modifier = Modifier, full: List<String>? = null, onWritten: ((String) -> Unit)? = null) {
    var open by rememberSaveable(word) { mutableStateOf(false) }
    Column(modifier) {
        OutlinedButton(onClick = { open = !open }) { Text(if (open) "🔍 Ẩn mặt chữ" else "🔍 Mặt chữ") }
        if (open) CharPanel(word, hv, curIndex, full, Modifier.padding(top = 6.dp), onWritten)
    }
}

/** Cùng bộ thủ / họ chữ cùng phần âm trong một tập chữ (familiesHtml) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharFamiliesView(chars: List<String>, uptoIndex: Int?, modifier: Modifier = Modifier) {
    val f = remember(chars, uptoIndex) { CharData.families(chars, uptoIndex) }
    val rads = Content.decomp.radicals
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (f.byRadical.isNotEmpty()) {
            Text("Cùng bộ thủ:", fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                f.byRadical.forEach { (r, cs) ->
                    val rr = rads[r].orEmpty()
                    Row(Modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)).padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("bộ ", fontSize = 13.sp); HanziText(r, size = 18.sp)
                        Text(" ${rr.getOrElse(0) { "" }} (${rr.getOrElse(1) { "" }}): ", fontSize = 13.sp)
                        HanziText(cs.joinToString(" "), size = 19.sp)
                    }
                }
            }
        }
        if (f.phonetic.isNotEmpty()) {
            Text(buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Họ chữ cùng phần âm") }
                append(" (nối chữ mới với chữ đã biết):")
            })
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                f.phonetic.forEach { (c, ph, kin) ->
                    Row(Modifier.clip(RoundedCornerShape(8.dp)).background(AppTheme.colors.warnSoft).padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        HanziText(c, size = 19.sp); Text(" ← ", fontSize = 13.sp); HanziText(ph, size = 19.sp); Text(" → ", fontSize = 13.sp); HanziText(kin.joinToString(" "), size = 19.sp)
                    }
                }
            }
        }
    }
}

/* ---------- Tra mặt chữ ---------- */

private fun stripVi(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("[\\u0300-\\u036f]"), "").replace('đ', 'd').replace('Đ', 'd').lowercase()

/** Tìm chữ trong khoá học theo âm Hán Việt hoặc pinyin (có dấu, số thanh hoặc không thanh) */
private fun searchChars(q: String): List<String> {
    val raw = q.trim().lowercase().replace(" ", ""); if (raw.isEmpty()) return emptyList()
    val plain = stripVi(raw).replace('v', 'ü')
    val viMarked = plain != raw.replace('v', 'ü')          /* có dấu: so khớp chính xác */
    val hasDigit = raw.any { it.isDigit() }
    val out = ArrayList<String>()
    CharData.courseChars().forEach { c ->
        val hv = CharData.hv(c)
        val py = CharData.py(c).lowercase()
        val hvHit = hv.isNotEmpty() && (if (viMarked) hv == raw else stripVi(hv) == plain)
        val pyHit = py.isNotEmpty() && when {
            hasDigit -> py.replace('v', 'ü') == raw.replace('v', 'ü')
            viMarked -> marks(py).lowercase() == raw
            else -> toneless(stripVi(py)) == plain.filter { it.isLetter() }
        }
        if (hvHit || pyHit) out += c
    }
    return out.take(48)
}

/** Ô tra mặt chữ bất kỳ (tab Mẹo). Gõ chữ Hán, hoặc âm Hán Việt / pinyin để tìm chữ trong khoá học */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharLookup(modifier: Modifier = Modifier) {
    var input by rememberSaveable { mutableStateOf("") }
    var shown by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<String>>(emptyList()) }
    var msg by remember { mutableStateOf("") }
    fun go() {
        val w = input.trim()
        if (Content.hanChars(w).isNotEmpty()) { shown = w; hits = emptyList(); msg = "" }
        else if (w.isEmpty()) msg = "Hãy gõ chữ Hán, âm Hán Việt hoặc pinyin."
        else { hits = searchChars(w); shown = ""; msg = if (hits.isEmpty()) "Không tìm thấy chữ nào trong khoá học đọc là \"$w\". Hãy gõ chữ Hán." else "Các chữ trong khoá học đọc là \"$w\":" }
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input, onValueChange = { input = it }, singleLine = true, modifier = Modifier.weight(1f),
                label = { Text("Chữ Hán, Hán Việt hoặc pinyin") }, placeholder = { Text("vd: 謝謝, học, xue2") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { go() }),
            )
            Button(onClick = { go() }) { Text("Tra") }
        }
        if (msg.isNotEmpty()) Muted(msg)
        if (hits.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                hits.forEach { c ->
                    Column(
                        Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
                            .clickable { input = c; shown = c; msg = "" }.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HanziText(c, size = 26.sp)
                        Text(marks(CharData.py(c)), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        if (shown.isNotEmpty()) key(shown) {
            Row(verticalAlignment = Alignment.CenterVertically) { HanziText(shown, size = 30.sp, modifier = Modifier.weight(1f)); SpeakerButtons(shown) }
            CharPanel(shown, "", null)
        }
    }
}

/* ---------- Xem lại mặt chữ các chữ mới trong tuần (blockChars) ---------- */

/** Xem lại mặt chữ các chữ mới trong tuần: danh sách, thẻ tự hỏi rồi xem phân tích, và lượt viết mỗi chữ một lần.
 *  part = 'A' / 'B' để chỉ xem nửa tuần; onWritten gọi khi viết xong một chữ (để bên gọi ghi nhận tiến độ) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharReview(s: Session, modifier: Modifier = Modifier, part: Char = '*', onWritten: ((String) -> Unit)? = null) {
    val cs = remember(s.id, part) { CharData.newChars(s.id, part) }
    var mode by rememberSaveable(s.id) { mutableIntStateOf(0) }
    var idx by rememberSaveable(s.id, mode) { mutableIntStateOf(0) }
    val written = remember(s.id) { mutableStateListOf<String>() }
    fun markWritten(c: String) { if (c !in written) written += c; onWritten?.invoke(c) }

    Column(modifier.fillMaxWidth()) {
        SectionCard {
            Text("Xem lại mặt chữ: ${cs.size} chữ mới tuần này", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Muted("Che phần phân tích, nhìn chữ và tự hỏi: bộ gì? phần nào gợi âm? đọc thế nào? Rồi mới xem.")
            CharFamiliesView(cs, s.index)
            if (cs.isNotEmpty()) SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf("📋 Danh sách", "🃏 Từng thẻ", "✍️ Viết").forEachIndexed { k, label ->
                    SegmentedButton(selected = mode == k, onClick = { mode = k }, shape = SegmentedButtonDefaults.itemShape(k, 3)) { Text(label, fontSize = 13.sp) }
                }
            }
        }
        if (cs.isEmpty()) { SectionCard { Muted("Tuần này không có chữ mới.") }; return@Column }
        when (mode) {
            0 -> cs.forEachIndexed { i, c ->
                val f = CharData.firstUse(c)
                SectionCard {
                    CharHeaderLine(i, cs.size, f?.head, f?.vi)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HanziText(c, size = 44.sp, modifier = Modifier.weight(1f).clickable { say(c) })
                        if (c in written) Text("✓ đã viết", color = AppTheme.colors.ok, fontSize = 13.sp)
                    }
                    CharPanelToggle(c, CharData.hv(c), s.index, onWritten = { markWritten(it) })
                }
            }
            1 -> {
                val c = cs[idx.coerceIn(0, cs.lastIndex)]
                val f = CharData.firstUse(c)
                var reveal by remember(c) { mutableStateOf(false) }
                SectionCard {
                    CharHeaderLine(idx, cs.size, f?.head, f?.vi)
                    ProgressLine((idx + 1f) / cs.size)
                    HanziText(c, size = 96.sp, modifier = Modifier.fillMaxWidth().clickable { say(c) }, align = TextAlign.Center)
                    if (!reveal) {
                        Muted("Tự trả lời trước: bộ thủ? phần gợi âm? đọc thế nào? nghĩa gì?", size = 13.sp)
                        Button(onClick = { reveal = true; say(c) }, modifier = Modifier.fillMaxWidth()) { Text("👁 Xem phân tích") }
                    } else key(c) { CharPanel(c, CharData.hv(c), s.index, null, onWritten = { markWritten(it) }, strokesOpen = true) }
                    NavRow(idx, cs.size, onPrev = { idx-- }, onNext = { idx++ })
                }
            }
            else -> {
                if (idx >= cs.size) {
                    SectionCard(accent = AppTheme.colors.ok) {
                        Text("🎉 Đã viết ${cs.count { it in written }}/${cs.size} chữ mới.", fontWeight = FontWeight.Bold)
                        Muted("Viết lại vài lần vào giấy để nhớ tay. Chữ nào sai nhiều, mở \"Danh sách\" để xem lại phân tích.")
                        OutlinedButton(onClick = { idx = 0 }) { Text("↺ Viết lại từ đầu") }
                    }
                } else {
                    val c = cs[idx]
                    val f = CharData.firstUse(c)
                    SectionCard {
                        CharHeaderLine(idx, cs.size, f?.head, f?.vi)
                        ProgressLine(cs.count { it in written }.toFloat() / cs.size)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f)) {
                                PinyinText(CharData.py(c), size = 20.sp)
                                val h = CharData.hv(c)
                                if (h.isNotEmpty()) Text("Hán Việt: $h", color = AppTheme.colors.hv, fontWeight = FontWeight.SemiBold)
                            }
                            SpeakerButtons(c)
                        }
                        key(c) { StrokeOrder(c, startInQuiz = true, onWritten = { markWritten(c) }) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (idx > 0) OutlinedButton(onClick = { idx-- }) { Text("← Trước") }
                            Button(onClick = { idx++ }, modifier = Modifier.weight(1f)) {
                                Text(if (c in written) (if (idx + 1 < cs.size) "Tiếp →" else "✓ Xong") else "Bỏ qua →")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CharHeaderLine(i: Int, n: Int, word: String?, vi: String?) {
    Text(buildAnnotatedString {
        append("Chữ ${i + 1}/$n")
        if (!word.isNullOrEmpty()) {
            append(" · trong từ ")
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)) { append(word) }
            if (!vi.isNullOrEmpty()) append(" ($vi)")
        }
    }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable(enabled = !word.isNullOrEmpty()) { word?.let { say(it) } })
}

@Composable
private fun NavRow(i: Int, n: Int, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (i > 0) OutlinedButton(onClick = onPrev) { Text("← Trước") }
        if (i + 1 < n) Button(onClick = onNext, modifier = Modifier.weight(1f)) { Text("Tiếp →") }
    }
}
