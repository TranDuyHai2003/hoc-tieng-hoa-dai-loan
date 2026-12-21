package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.chars.CharData
import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.chars.CharPanel
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.common.SpeakerButtons
import app.hoctienghoa.dailoan.ui.speak.SpeakPractice
import app.hoctienghoa.dailoan.ui.theme.AppTheme

/* Học từ mới theo phần (port blockWords): từng từ một (nghe → Hán Việt → mặt chữ của chữ mới → đọc to), rồi nhớ lại ngay bằng thẻ.
   Lưu: ds.chars[chữ] = true khi qua từ có chữ mới · ds.wseen[part] = true khi xem hết · ds.speak[v.key] = điểm cao nhất khi đọc thử ·
   thẻ chấm qua Srs.grade (tiến độ nhiệm vụ = số thẻ của phần đã có reps > 0). */

@Composable
internal fun WordsBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val part = task.arg.part
    val partNo = if (part == 'A') 1 else 2
    val ds = remember { Store.day(s.id, day) }
    val vs = remember { Plan.itemsOf(s, if (part == 'A') "vocA" else "vocB") }
    val cards = remember { Srs.cardsPart(s, part) }
    val rads = remember { val h = (s.radicals.size + 1) / 2; if (part == 'A') s.radicals.take(h) else s.radicals.drop(h) }
    val partChars = remember { runCatching { CharData.newChars(s.id, part) }.getOrDefault(emptyList()).toSet() }
    /* Chữ lần đầu xuất hiện ở đúng từ này của tuần này (như CHAR_FIRST của web) */
    fun newCharsOf(v: PracticeItem): List<String> = Content.hanChars(firstWord(v.hanzi)).distinct().filter { c ->
        val f = runCatching { CharData.firstUse(c) }.getOrNull()
        if (f != null) f.sid == s.id && f.word == v.hanzi else c in partChars
    }

    /* phase: 0 giới thiệu · 1 từng từ · 2 thẻ nhớ · 3 xong */
    var phase by remember { mutableIntStateOf(0) }
    var i by remember { mutableIntStateOf(0) }
    val fc = remember { mutableStateOf<FcState?>(null) }

    fun startCards() { fc.value = FcState(cards); phase = 2 }

    when (phase) {
        0 -> {
            val learned = remember { cards.count { Srs.isLearned(it.id) } }
            val seenBefore = ds.wseen[part.toString()] == true || learned > 0
            IntroScreen(
                onClose, "📖", "Học từ mới phần $partNo: ${vs.size} từ" + (if (rads.isNotEmpty()) " + ${rads.size} bộ thủ" else ""),
                desc = "Mỗi từ một thẻ: ① nghe và nhìn chữ → ② đọc Hán Việt, đoán nghĩa → ③ mặt chữ: bộ thủ, phần gợi âm của chữ mới (chữ đã học chỉ nhắc lại một dòng) → ④ đọc to 2 lần (bấm 🎤 nếu muốn máy chấm). Hết lượt sẽ nhớ lại bằng thẻ: nhìn chữ, tự nói âm và nghĩa rồi mới lật.",
                sub = "Thẻ đã nhớ lại: $learned/${cards.size}",
                startLabel = if (seenBefore) "🃏 Nhớ lại bằng thẻ" else "▶ Bắt đầu học",
                onStart = { if (seenBefore || vs.isEmpty()) startCards() else { i = 0; phase = 1 } },
                secondaryLabel = if (seenBefore && vs.isNotEmpty()) "📖 Xem lại từng từ" else null,
                onSecondary = { i = 0; phase = 1 },
            ) {
                if (rads.isNotEmpty()) Panel {
                    Text("Bộ thủ phần $partNo", fontWeight = FontWeight.Bold)
                    Muted("Bộ thủ là \"chữ cái\" của chữ Hán. Nhìn bộ đoán nhóm nghĩa. Chúng cũng có trong thẻ nhớ.", 13)
                    rads.forEachIndexed { k, r ->
                        if (k > 0) HorizontalDivider()
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HanziText(r.r, 30.sp)
                            Column(Modifier.weight(1f)) {
                                Text(marks(r.p) + "  · " + r.hv, color = AppTheme.colors.hv, fontSize = 14.sp)
                                Text(r.vi, fontSize = 14.sp)
                            }
                            HanziText(r.ex, 18.sp)
                        }
                    }
                }
                if (vs.isNotEmpty()) Panel {
                    Text("Bảng từ phần này", fontWeight = FontWeight.Bold)
                    vs.forEachIndexed { k, v ->
                        if (k > 0) HorizontalDivider()
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    HanziText(v.hanzi, 22.sp); Text(marks(v.pinyin), color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                                }
                                Text(v.vi + if (v.hv.isNotBlank()) "  · ${v.hv}" else "", fontSize = 14.sp)
                            }
                            SpeakIcon(firstWord(v.hanzi), size = 38)
                        }
                    }
                }
            }
        }
        1 -> {
            val v = vs[i]
            val word = firstWord(v.hanzi)
            val nc = remember(i) { newCharsOf(v) }
            var mic by remember(i) { mutableStateOf(false) }
            LaunchedEffect(i) { say(word) }
            val lastWord = i + 1 >= vs.size
            LessonScaffold(progress = (i + 1f) / (vs.size + 1), onClose = onClose, trailing = "${i + 1}/${vs.size}", bottom = {
                BottomBar {
                    if (i > 0) GhostButton("← Trước", { i-- })
                    BigButton(if (lastWord) "✓ Nhớ lại bằng thẻ" else "Tiếp →", {
                        nc.forEach { ds.chars[it] = true }
                        if (lastWord) {
                            ds.wseen[part.toString()] = true
                            Store.logActivity()
                            Store.changed()
                            startCards()
                        } else { Store.changed(); i++ }
                    }, Modifier.weight(1f))
                }
            }) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HanziText(v.hanzi, if (v.hanzi.length > 4) 48.sp else 76.sp, align = TextAlign.Center)
                    PinyinText(v.pinyin, force = true, size = 22.sp, align = TextAlign.Center)
                    if (v.hv.isNotBlank()) Text("Hán Việt: ${v.hv}", color = AppTheme.colors.hv, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(v.vi, fontSize = 21.sp, textAlign = TextAlign.Center)
                    if (v.note.isNotBlank()) Muted(v.note, 14)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        SpeakerButtons(word)
                        TextButton(onClick = { mic = !mic }) { Text(if (mic) "Ẩn 🎤" else "🎤 Đọc thử") }
                    }
                }
                if (mic) Panel {
                    SpeakPractice(PracticeItem(v.key, word, v.pinyin, v.vi, hv = v.hv), onScore = { sc ->
                        if (sc > (ds.speak[v.key] ?: 0)) { ds.speak[v.key] = sc; Store.changed() }
                    }, compact = true)
                }
                Text("🔍 Mặt chữ" + if (nc.isNotEmpty()) ": ${nc.size} chữ mới" else "", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                if (nc.isEmpty()) Muted("Các chữ trong từ này bạn đã học, chỉ cần nhận lại.", 13)
                CharPanel(word, v.hv, s.index, nc)
            }
        }
        2 -> {
            val st = remember(fc.value) { fc.value ?: FcState(cards) }
            LessonScaffold(st.frac, onClose, trailing = "🃏") {
                if (st.graded == 0 && st.i == 0) Panel {
                    Text("Nhớ lại ngay: ${cards.size} thẻ", fontWeight = FontWeight.Bold)
                    Muted("Nhìn chữ, tự nói to âm đọc và nghĩa trước khi lật. Chấm thật lòng: \"Quên\" thì thẻ quay lại cuối lượt.", 13)
                }
                FlashcardsRun(st, onFinished = {
                    Store.logActivity()
                    commit(s)
                    phase = 3
                })
            }
        }
        else -> {
            val learned = remember { cards.count { Srs.isLearned(it.id) } }
            CompletionScreen(
                xp = 10 + vs.size, title = "Đã học xong phần $partNo!",
                lines = listOf("${vs.size} từ mới" + (if (rads.isNotEmpty()) " · ${rads.size} bộ thủ" else ""), "Thẻ đã nhớ lại: $learned/${cards.size}"),
                onPrimary = onClose,
            )
        }
    }
}
