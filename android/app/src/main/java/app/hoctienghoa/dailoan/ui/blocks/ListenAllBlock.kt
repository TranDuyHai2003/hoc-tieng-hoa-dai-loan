package app.hoctienghoa.dailoan.ui.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* Nghe cả bài không nhìn chữ (port blockListenAll): hội thoại 1, nếu không có thì bài đọc, nếu không có thì các mẫu câu.
   Phát từng câu liên tiếp, tô sáng câu đang đọc, chạm một câu để nghe lại, chế độ chậm. Nghe hết một lượt: ds.listenAll++ (mục tiêu task.target lượt). */

private data class LLine(val who: String, val h: String, val p: String, val vi: String)

@Composable
internal fun ListenAllBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val ds = remember { Store.day(s.id, day) }
    val target = task.target.coerceAtLeast(1)
    val lines = remember {
        when {
            s.dialog.isNotEmpty() -> s.dialog.map { LLine(it.who, it.h, it.p, it.vi) }
            s.reading != null -> s.reading.text.map { LLine("", it.h, it.p, it.vi) }
            else -> s.sentences.map { LLine("", it.h, it.p, it.vi) }
        }
    }
    val scope = rememberCoroutineScope()
    var count by remember { mutableIntStateOf(ds.listenAll) }
    var passes by remember { mutableIntStateOf(0) }
    var playing by remember { mutableIntStateOf(-1) }
    var job by remember { mutableStateOf<Job?>(null) }
    var slow by remember { mutableStateOf(false) }
    var showText by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { job?.cancel() } }

    fun stop() { job?.cancel(); job = null; playing = -1 }
    fun playAll() {
        stop()
        job = scope.launch {
            for ((k, l) in lines.withIndex()) { playing = k; speakAwait(l.h, slow); delay(if (slow) 500 else 300) }
            playing = -1; job = null
            ds.listenAll++
            count = ds.listenAll; passes++
            Store.logActivity()
            commit(s)
            Haptics.ok()
        }
    }

    if (finished) {
        CompletionScreen(xp = 5 * passes, title = "Đã nghe xong!", lines = listOf("Đã nghe $count lượt hôm nay."), onPrimary = onClose)
        return
    }

    LessonScaffold(progress = count.toFloat() / target, onClose = { stop(); onClose() }, trailing = "$count/$target lượt", bottom = {
        BottomBar {
            if (job != null) BigButton("⏹ Dừng", { stop() }, Modifier.weight(1f), color = AppTheme.colors.bad)
            else if (passes > 0 && count >= target) {
                GhostButton("🔁", { playAll() })
                BigButton("Hoàn thành ✓", { finished = true }, Modifier.weight(1f), color = AppTheme.colors.ok)
            } else BigButton(if (passes > 0) "🔊 Nghe thêm một lượt" else "🔊 Nghe một lượt", { playAll() }, Modifier.weight(1f), enabled = lines.isNotEmpty())
        }
    }) {
        Title("Nghe cả bài")
        Muted("Nhắm mắt hoặc không nhìn chữ, nghe hết một lượt và cố hiểu. Câu đang đọc được tô sáng; chạm một câu để nghe lại câu đó.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(selected = slow, onClick = { slow = !slow }, label = { Text("🐢 Chậm") })
            FilterChip(selected = showText, onClick = { showText = !showText }, label = { Text(if (showText) "🙈 Ẩn chữ" else "👁 Xem chữ (nếu cần)") })
        }
        if (count >= target) Surface(shape = RoundedCornerShape(12.dp), color = AppTheme.colors.okSoft) {
            Text("✅ Đã đủ $target lượt nghe.", Modifier.padding(10.dp), color = AppTheme.colors.ok, fontWeight = FontWeight.Bold)
        }
        if (s.dialog.isEmpty() && s.reading != null) Text(s.reading.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        lines.forEachIndexed { k, l ->
            val on = k == playing
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                    .clickable { stop(); say(l.h, slow) }.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.padding(end = 10.dp)) { Text(if (on) "🔊" else "${k + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                Column(Modifier.weight(1f)) {
                    if (l.who.isNotBlank()) Text(l.who, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Column(Modifier.blurIf(!showText)) {
                        HanziText(l.h, 20.sp)
                        if (showText) { PinyinText(l.p, size = 14.sp); Text(l.vi, fontSize = 14.sp) }
                    }
                }
            }
        }
    }
}
