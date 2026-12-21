package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.chars.CharData
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.theme.AppTheme

/* Mở bài (port blockLearn): mục tiêu tuần, mẹo cho người Việt + cặp âm dễ lẫn, lý thuyết, mẫu câu trọng tâm, danh sách từ mới có loa.
   Mỗi phần một màn. Xong: ds.seen = true rồi chuyển sang khối học từ mới đầu tiên chưa xong. */

private sealed interface LearnPage {
    data object Overview : LearnPage
    data object Tips : LearnPage
    data class Theory(val t: String, val b: String) : LearnPage
    data object Sentences : LearnPage
    data object Vocab : LearnPage
}

@Composable
internal fun LearnBlock(s: Session, day: Int, onClose: () -> Unit, onNext: (Task) -> Unit, nextTask: () -> Task?) {
    val ds = remember { Store.day(s.id, day) }
    val weekTip = remember { runCatching { Content.tips.week[s.id] }.getOrNull() }
    val pairs = remember { runCatching { CharData.weekPairs(s) }.getOrDefault(emptyList()) }
    val pages = remember {
        buildList {
            add(LearnPage.Overview)
            if (!weekTip.isNullOrBlank() || pairs.isNotEmpty()) add(LearnPage.Tips)
            s.theory.forEach { add(LearnPage.Theory(it.t, it.b)) }
            if (s.sentences.isNotEmpty()) add(LearnPage.Sentences)
            if (s.vocab.isNotEmpty()) add(LearnPage.Vocab)
        }
    }
    var i by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    var next by remember { mutableStateOf<Task?>(null) }

    if (done) {
        CompletionScreen(
            xp = 5, title = "Đã xong phần mở bài!",
            lines = listOf("Giờ học từ mới: từng từ một, nghe, Hán Việt, mặt chữ, đọc to rồi nhớ lại bằng thẻ."),
            primaryLabel = if (next != null) "Học từ mới →" else "Tiếp tục",
            onPrimary = { next?.let(onNext) ?: onClose() },
            secondaryLabel = if (next != null) "Về danh sách nhiệm vụ" else null, onSecondary = onClose,
        )
        return
    }

    val last = i == pages.lastIndex
    LessonScaffold(progress = (i + 1f) / pages.size, onClose = onClose, bottom = {
        BottomBar {
            if (i > 0) GhostButton("←", { i-- })
            BigButton(if (last) "✓ Tôi đã đọc xong" else "Tiếp →", {
                if (!last) i++ else {
                    ds.seen = true
                    Store.logActivity()
                    commit(s)
                    next = nextTask()
                    done = true
                }
            }, Modifier.weight(1f), color = if (last) AppTheme.colors.ok else null)
        }
    }) {
        when (val p = pages[i]) {
            LearnPage.Overview -> {
                Text("Mở bài · Tuần ${s.no}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Title(s.title)
                if (s.goal.isNotBlank()) Panel { Text("🎯 Mục tiêu tuần", fontWeight = FontWeight.Bold); Text(s.goal, fontSize = 16.sp) }
                if (s.focus.isNotBlank()) Panel { Text("👄 Phát âm trọng tâm", fontWeight = FontWeight.Bold); Text(s.focus, fontSize = 16.sp) }
                val parts = buildList {
                    if (s.vocab.isNotEmpty()) add("${s.vocab.size} từ mới (2 phần)")
                    if (s.radicals.isNotEmpty()) add("${s.radicals.size} bộ thủ")
                    if (s.sentences.isNotEmpty()) add("${s.sentences.size} mẫu câu")
                    if (s.dialog.isNotEmpty()) add("hội thoại")
                    if (s.dialog2.isNotEmpty()) add("hội thoại 2")
                    if (s.reading != null) add("bài đọc")
                    if (s.drills.isNotEmpty()) add("luyện mẫu câu thay thế")
                }
                if (parts.isNotEmpty()) Muted("Tuần này: " + parts.joinToString(" · ") + ".")
            }
            LearnPage.Tips -> {
                Title("💡 Mẹo tuần này cho người Việt")
                if (!weekTip.isNullOrBlank()) Panel(accent = AppTheme.colors.warn) { Text(weekTip, fontSize = 16.sp, lineHeight = 23.sp) }
                if (pairs.isNotEmpty()) {
                    Muted("Cặp âm dễ lẫn có trong tuần này (chạm để nghe, Thứ 7 sẽ kiểm tra):")
                    pairs.forEach { pr ->
                        Panel {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(Modifier.weight(1f).clickable { say(pr.getOrElse(0) { "" }) }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    HanziText(pr.getOrElse(0) { "" }, 30.sp); Text(pr.getOrElse(1) { "" }, color = MaterialTheme.colorScheme.primary)
                                }
                                Text("/", fontSize = 22.sp)
                                Column(Modifier.weight(1f).clickable { say(pr.getOrElse(2) { "" }) }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    HanziText(pr.getOrElse(2) { "" }, 30.sp); Text(pr.getOrElse(3) { "" }, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (pr.getOrElse(4) { "" }.isNotBlank()) Muted(pr[4], 13)
                        }
                    }
                }
            }
            is LearnPage.Theory -> {
                Title(p.t)
                Panel { Text(p.b, fontSize = 16.sp, lineHeight = 24.sp) }
            }
            LearnPage.Sentences -> {
                Title("Mẫu câu trọng tâm")
                Muted("Nghe từng câu, để ý trật tự từ. Ngày 1 sẽ luyện nhại và chấm điểm các câu này.")
                s.sentences.forEach { x ->
                    Panel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                HanziText(x.h, 24.sp)
                                PinyinText(x.p, size = 15.sp)
                                Text(x.vi, fontSize = 15.sp)
                                if (x.note.isNotBlank()) Muted(x.note, 13)
                            }
                            SpeakIcon(x.h)
                        }
                    }
                }
            }
            LearnPage.Vocab -> {
                Title("Từ mới tuần này (${s.vocab.size})")
                Muted("Xem nhanh cả danh sách. Bước sau sẽ học kỹ từng từ: Hán Việt, mặt chữ, đọc to và thẻ nhớ.")
                Panel {
                    s.vocab.forEachIndexed { k, v ->
                        if (k > 0) HorizontalDivider()
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HanziText(v.h, 22.sp)
                                    Text(marks(v.p), color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                                }
                                Text(v.vi + if (v.hv.isNotBlank()) "  · ${v.hv}" else "", fontSize = 14.sp)
                            }
                            SpeakIcon(firstWord(v.h), size = 38)
                        }
                    }
                }
            }
        }
    }
    LaunchedEffect(i) { stopSpeaking() }
}
