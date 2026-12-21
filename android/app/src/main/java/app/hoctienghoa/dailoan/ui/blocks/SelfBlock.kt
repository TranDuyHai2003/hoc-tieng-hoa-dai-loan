package app.hoctienghoa.dailoan.ui.blocks

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.core.audio.RecEvent
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.core.speech.SrEvent
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.plan.Task
import app.hoctienghoa.dailoan.state.RecordingMeta
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.PinyinText
import app.hoctienghoa.dailoan.ui.speak.SpeakPractice
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/* Tự dùng (port blockSelf): ghi âm tự do (1–2 phút) + nghe lại + lưu vào hồ sơ ghi âm, hoặc nói và xem máy nghe ra gì.
   Bản dài (Ngày 5): thêm phần đọc theo mẫu từng câu của hội thoại/bài đọc (nghe mẫu, chấm gọn bằng SpeakPractice).
   Lưu: ds.self = true (khi ghi xong, khi máy nghe ra, hoặc bấm "Tôi đã nói xong"). Bản ghi lưu ở filesDir/recordings, RecordingMeta.file = đường dẫn tuyệt đối. */

private data class Line(val key: String, val who: String, val h: String, val p: String, val vi: String)

private fun passageLines(s: Session): List<Line> = when {
    s.dialog.isNotEmpty() -> s.dialog.mapIndexed { i, d -> Line("d$i", d.who, d.h, d.p, d.vi) }
    s.reading != null -> s.reading.text.mapIndexed { i, r -> Line("r$i", "", r.h, r.p, r.vi) }
    else -> s.sentences.mapIndexed { i, x -> Line("s$i", "", x.h, x.p, x.vi) }
}

/** Xin quyền micro rồi chạy action */
@Composable
internal fun rememberMicPermission(): ((() -> Unit) -> Unit) {
    val ctx = LocalContext.current
    val pending = remember { mutableStateOf<(() -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) pending.value?.invoke(); pending.value = null }
    return remember(launcher) {
        { action: () -> Unit ->
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) action()
            else { pending.value = action; runCatching { launcher.launch(Manifest.permission.RECORD_AUDIO) } }
        }
    }
}

@Composable
internal fun SelfBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    val short = task.arg.short
    val ds = remember { Store.day(s.id, day) }
    val scope = rememberCoroutineScope()
    val mic = rememberMicPermission()
    var selfDone by remember { mutableStateOf(ds.self) }
    var finished by remember { mutableStateOf(false) }

    /* ghi âm */
    var recording by remember { mutableStateOf(false) }
    var level by remember { mutableFloatStateOf(0f) }
    var elapsed by remember { mutableIntStateOf(0) }
    var recJob by remember { mutableStateOf<Job?>(null) }
    var wav by remember { mutableStateOf<File?>(null) }
    var recMsg by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    val player = remember { arrayOfNulls<MediaPlayer>(1) }
    /* nhận dạng */
    var srOn by remember { mutableStateOf(false) }
    var srText by remember { mutableStateOf("") }
    var srFinal by remember { mutableStateOf("") }

    fun markSelf() { if (!ds.self) { ds.self = true }; selfDone = true; Store.logActivity(); commit(s) }
    fun stopPlay() { player[0]?.let { runCatching { it.stop() }; it.release() }; player[0] = null }
    fun play(f: File) {
        stopPlay()
        player[0] = runCatching { MediaPlayer().apply { setDataSource(f.absolutePath); prepare(); start(); setOnCompletionListener { stopPlay() } } }.getOrNull()
    }
    DisposableEffect(Unit) { onDispose { recJob?.cancel(); stopPlay(); runCatching { Graph.recognizer.cancel() } } }

    fun startRec() {
        stopSpeaking(); stopPlay(); saved = false; wav = null; recMsg = ""
        recording = true; elapsed = 0
        recJob = scope.launch {
            val ticker = launch { while (true) { delay(1000); elapsed++ } }
            runCatching {
                Graph.recorder.record(maxMs = if (short) 60_000 else 120_000, autoStop = false).collect { ev ->
                    when (ev) {
                        is RecEvent.Level -> level = ev.rms
                        is RecEvent.Done -> {
                            wav = ev.wav
                            recMsg = if (ev.noVoice) "Không nghe thấy tiếng. Nói to hơn, để điện thoại gần miệng hơn." else ""
                            if (!ev.noVoice) markSelf()
                        }
                        is RecEvent.Error -> recMsg = ev.message
                        else -> {}
                    }
                }
            }.onFailure { recMsg = "Không ghi âm được: ${it.message ?: it.javaClass.simpleName}" }
            ticker.cancel(); recording = false; level = 0f
        }
    }
    fun stopRec() { runCatching { Graph.recorder.stop() } }

    fun saveRec() {
        val f = wav ?: return
        runCatching {
            val dir = File(Graph.ctx.filesDir, "recordings").apply { mkdirs() }
            val id = System.currentTimeMillis()
            val dest = File(dir, "$id.wav")
            f.copyTo(dest, overwrite = true)
            val label = "${s.phaseShort} Tuần ${s.no} ${Plan.DAY_NAMES.getOrElse(day) { "" }}" + if (s.milestone && !short) " · MỐC" else ""
            Store.s.recordings.add(RecordingMeta(id, dest.absolutePath, label, id))
            Store.changed()
        }.onSuccess { saved = true; recMsg = "Đã lưu. Xem lại trong Thêm → Hồ sơ ghi âm." }.onFailure { recMsg = "Không lưu được." }
    }

    fun startSr() {
        stopSpeaking(); srText = ""; srFinal = ""; srOn = true
        runCatching {
            Graph.recognizer.start { ev ->
                when (ev) {
                    is SrEvent.Partial -> srText = ev.text
                    is SrEvent.Result -> { srOn = false; srFinal = ev.alts.firstOrNull().orEmpty(); if (srFinal.isNotBlank()) markSelf() }
                    is SrEvent.NoSpeech -> { srOn = false; srText = "Máy không nghe ra tiếng nào." }
                    is SrEvent.Error -> { srOn = false; srText = ev.message }
                    else -> {}
                }
            }
        }.onFailure { srOn = false; srText = "Máy không có nhận dạng giọng nói. Dùng ⏺ Ghi âm." }
    }

    if (finished) {
        CompletionScreen(xp = 10, title = "Bạn đã tự nói được!", lines = listOf("Không cần đúng hết, cần dùng được từ vừa học. Cuối tháng nghe lại bản ghi để thấy tiến bộ."), onPrimary = onClose)
        return
    }

    val prompt = if (short) "Nói to 1–2 câu về chính bạn, dùng ít nhất một từ vừa học hôm nay." + (s.sentences.firstOrNull()?.let { " Ví dụ: ${it.h} → thay bằng thông tin thật." } ?: "")
    else s.selfUse.ifBlank { "Ghi âm khoảng 1 phút: kể về bản thân bằng các từ và mẫu câu của tuần này." }
    val lines = remember { if (short) emptyList() else passageLines(s) }

    LessonScaffold(progress = if (selfDone) 1f else 0f, onClose = onClose, bottom = {
        BottomBar { BigButton("✓ Tôi đã nói xong", { markSelf(); finished = true }, Modifier.weight(1f), color = AppTheme.colors.ok) }
    }) {
        Title(if (short) "Tự dùng: nói câu của bạn" else "Tự dùng: ghi âm 1 phút")
        Panel(accent = MaterialTheme.colorScheme.primary) { Text(prompt, fontSize = 17.sp, lineHeight = 25.sp) }
        Muted("Không cần đúng hết, cần dùng được từ vừa học. Ghi âm để sau 3 tháng nghe lại thấy tiến bộ.", 13)
        if (selfDone) Text("✅ Đã làm.", color = AppTheme.colors.ok, fontWeight = FontWeight.Bold)

        /* Ghi âm tự do */
        Panel {
            Text("⏺ Ghi âm", fontWeight = FontWeight.Bold)
            if (recording) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🔴 ${elapsed / 60}:${(elapsed % 60).toString().padStart(2, '0')}", fontWeight = FontWeight.Bold, color = AppTheme.colors.bad)
                    Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                        Box(Modifier.fillMaxWidth((level * 6f).coerceIn(0.02f, 1f)).height(10.dp).background(AppTheme.colors.ok))
                    }
                }
                BigButton("⏹ Dừng ghi", { stopRec() }, color = AppTheme.colors.bad)
            } else {
                BigButton(if (wav == null) "⏺ Bắt đầu ghi âm" else "⏺ Ghi lại", { mic { startRec() } })
                wav?.let { f ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { play(f) }) { Text("▶ Nghe lại") }
                        OutlinedButton(onClick = { saveRec() }, enabled = !saved) { Text(if (saved) "✓ Đã lưu" else "💾 Lưu vào hồ sơ") }
                    }
                }
            }
            if (recMsg.isNotBlank()) Muted(recMsg, 13)
        }

        /* Nói tự do và xem máy nghe ra gì */
        Panel {
            Text("🎤 Nói và xem máy nghe ra gì", fontWeight = FontWeight.Bold)
            if (srOn) {
                Text("🔴 Đang nghe… nói đi! Nói xong bấm ⏹ Xong.", color = AppTheme.colors.bad)
                if (srText.isNotBlank()) Text("Máy đang nghe: $srText")
                BigButton("⏹ Xong", { runCatching { Graph.recognizer.stop() } }, color = AppTheme.colors.bad)
            } else {
                OutlinedButton(onClick = { mic { startSr() } }, modifier = Modifier.fillMaxWidth()) { Text("🎤 Nói") }
                if (srFinal.isNotBlank()) {
                    HanziText(srFinal, 24.sp)
                    val pin = remember(srFinal) {
                        Content.hanChars(srFinal).joinToString(" ") { c -> Content.charmap[c]?.let { p -> runCatching { Pinyin.toMark(p) }.getOrDefault(p) } ?: c }
                    }
                    Text(pin, color = MaterialTheme.colorScheme.primary)
                    Muted("Nếu máy nghe ra đúng ý bạn, người Đài cũng hiểu. Nếu sai, nói chậm và rõ thanh điệu hơn.", 13)
                } else if (srText.isNotBlank()) Muted(srText, 13)
            }
        }

        /* Bản dài: đọc theo mẫu từng câu */
        if (lines.isNotEmpty()) ModelLines(lines)
    }
}

/** Nghe mẫu từng câu (phát lần lượt, tô sáng câu đang đọc) và đọc theo, chấm gọn từng câu */
@Composable
private fun ModelLines(lines: List<Line>) {
    val scope = rememberCoroutineScope()
    var playing by remember { mutableIntStateOf(-1) }
    var job by remember { mutableStateOf<Job?>(null) }
    var open by remember { mutableIntStateOf(-1) }
    DisposableEffect(Unit) { onDispose { job?.cancel() } }
    Panel {
        Text("📜 Đọc theo mẫu từng câu", fontWeight = FontWeight.Bold)
        Muted("Khởi động trước khi tự nói: nghe mẫu từng câu, đọc to theo, bấm một câu để luyện và chấm điểm câu đó.", 13)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                if (job != null) { job?.cancel(); job = null; playing = -1 } else job = scope.launch {
                    for ((k, l) in lines.withIndex()) { playing = k; speakAwait(l.h); delay(400L + l.h.length * 300L) }
                    playing = -1; job = null
                }
            }) { Text(if (job != null) "⏹ Dừng" else "▶ Nghe mẫu từng câu (có chỗ nghỉ để đọc theo)") }
        }
        lines.forEachIndexed { k, l ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (k == playing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                    .clickable { open = if (open == k) -1 else k }.padding(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        if (l.who.isNotBlank()) Text(l.who, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        HanziText(l.h, 20.sp)
                        if (open == k) { PinyinText(l.p, size = 14.sp); Text(l.vi, fontSize = 14.sp) }
                    }
                    SpeakIcon(l.h, size = 36)
                }
                if (open == k) {
                    SpeakPractice(PracticeItem(l.key, l.h, l.p, l.vi, l.who), onScore = {}, compact = true)
                    TextButton(onClick = { open = -1 }) { Text("Thu gọn") }
                }
            }
        }
    }
    LaunchedEffect(open) { if (open >= 0) { job?.cancel(); job = null; playing = -1 } }
}
