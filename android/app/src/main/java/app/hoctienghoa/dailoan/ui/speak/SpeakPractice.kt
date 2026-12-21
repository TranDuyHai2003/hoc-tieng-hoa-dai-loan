package app.hoctienghoa.dailoan.ui.speak

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.core.audio.ContourCompare
import app.hoctienghoa.dailoan.core.audio.ModelCurve
import app.hoctienghoa.dailoan.core.audio.PitchPoint
import app.hoctienghoa.dailoan.core.audio.PitchTracker
import app.hoctienghoa.dailoan.core.audio.RecEvent
import app.hoctienghoa.dailoan.core.audio.ToneAnalyzer
import app.hoctienghoa.dailoan.core.audio.ToneResult
import app.hoctienghoa.dailoan.core.audio.Wav
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.core.pinyin.ScoreResult
import app.hoctienghoa.dailoan.core.speech.SrEvent
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.state.RecordingMeta
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.chart.ChartLegend
import app.hoctienghoa.dailoan.ui.chart.ContourCompareChart
import app.hoctienghoa.dailoan.ui.chart.LiveToneChart
import app.hoctienghoa.dailoan.ui.chart.ToneShapeChart
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

/* [Agent C] Bộ điều khiển luyện nói dùng chung cho mọi nơi có câu/từ để đọc. */

/**
 * Luyện nói một câu/từ: 🎤 chấm điểm, đồ thị thời gian thực (mẫu nét đứt, giọng mình nét liền), kết quả, lời khuyên, nghe lại.
 *
 * - **1 âm tiết có thanh 1–4** (Pinyin.singleTone > 0): nhận dạng giọng nói đoán chữ theo tần suất nên không nghe ra thanh.
 *   Ghi âm bằng VoiceRecorder, vẽ cao độ thời gian thực trên mẫu (đường mẫu TTS nếu đã có, nếu không thì mẫu hình thanh),
 *   rồi ToneAnalyzer chấm, hiện ToneShapeChart + lời sửa; cập nhật giọng thường Store.s.pitch.
 * - **Nhiều âm tiết**: nhận dạng giọng nói (Recognizer) → chấm từng âm tiết (đúng / gần đúng hoặc sai thanh / sai).
 *
 * **Vì sao không chạy Recognizer và VoiceRecorder cùng lúc:** SpeechRecognizer mở micro trong tiến trình của dịch vụ nhận dạng
 * (ứng dụng Google / dịch vụ trên máy). Từ Android 10, khi hai nơi cùng thu âm, hệ thống chỉ cho một bên nhận tiếng
 * (thường là app đang hiện trên màn hình), bên kia nhận im lặng; máy cũ hơn thì mở micro lần hai bị lỗi. Nếu ghi song song,
 * trên nhiều máy chính phần nhận dạng (phần cho điểm) sẽ hỏng. Vì vậy làm tuần tự, chắc chắn chạy trên mọi máy:
 * 1) 🎤 nhận dạng để chấm điểm (hiện chữ máy đang nghe theo thời gian thực, tự nghe lại khi im lặng tới ~12 s, nút ⏹ Xong);
 * 2) nút riêng **📈 So ngữ điệu**: ghi bằng VoiceRecorder, vẽ đường cao độ thời gian thực chồng lên đường mẫu TTS
 *    (ModelContourCache), xong thì ContourCompareChart + % giống. Phần này chỉ để luyện, không tính điểm nhiệm vụ.
 * - **⏺ Ghi & tự chấm**: luôn có (là nút chính khi máy không có nhận dạng giọng nói). Ghi âm, nghe mẫu rồi nghe mình,
 *   xem đường ngữ điệu, tự chấm: Đạt = speakPass, Gần = speakPass − 15, Chưa = 30.
 *
 * onScore(điểm 0..100) gọi mỗi lần có điểm (chấm thanh, nhận dạng, tự chấm); % giống ngữ điệu không gọi onScore.
 * Không tự vẽ chữ Hán/nghĩa của item (nơi gọi đã vẽ). compact = gọn hơn (đồ thị thấp, ít chữ hướng dẫn).
 */
@Composable
fun SpeakPractice(item: PracticeItem, onScore: (Int) -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    val scope = rememberCoroutineScope()
    val onScoreRef = rememberUpdatedState(onScore)
    val ctl = remember(item.key, item.hanzi, item.pinyin) { SpeakController(item, scope, onScoreRef) }
    val gate = rememberMicGate()
    val player = rememberVoicePlayer()
    DisposableEffect(ctl) { onDispose { ctl.cancel() } }
    SpeakPracticeUi(ctl, gate, player, modifier, compact)
}

internal enum class Busy { NONE, TONE, LISTEN, CONTOUR, SELF }

/** Chỉ một nơi dùng micro tại một thời điểm: take() hủy chủ cũ (nếu khác) rồi giữ micro */
internal object ActiveMic {
    private var owner: Any? = null
    private var cancelOwner: (() -> Unit)? = null
    fun take(who: Any, cancel: () -> Unit) {
        val prev = cancelOwner
        if (owner !== who && prev != null) { owner = null; cancelOwner = null; prev() }
        owner = who; cancelOwner = cancel
    }
    fun release(who: Any) { if (owner === who) { owner = null; cancelOwner = null } }
}

internal class SpeakController(val item: PracticeItem, private val scope: CoroutineScope, private val onScoreRef: State<(Int) -> Unit>) {
    val tone: Int = runCatching { Pinyin.singleTone(item.hanzi, item.pinyin) }.getOrDefault(0)
    val syllables: List<String> = runCatching { Pinyin.split(item.pinyin) }.getOrDefault(emptyList())
    val marks: List<String> = syllables.map { runCatching { Pinyin.toMark(it) }.getOrDefault(it) }
    val srAvailable: Boolean = runCatching { Graph.recognizer.isAvailable() }.getOrDefault(false)

    var busy by mutableStateOf(Busy.NONE); private set
    var status by mutableStateOf<String?>(null); private set
    var hint by mutableStateOf<String?>(null); private set
    var partial by mutableStateOf(""); private set
    var level by mutableFloatStateOf(0f); private set
    var live by mutableStateOf<List<PitchPoint>>(emptyList()); private set
    var liveKind by mutableStateOf(Busy.NONE); private set
    var model by mutableStateOf<ModelCurve?>(null); private set
    var error by mutableStateOf<String?>(null); private set
    var fails by mutableIntStateOf(0); private set

    /* kết quả */
    var toneRes by mutableStateOf<ToneResult?>(null); private set
    var toneScore by mutableStateOf<Int?>(null); private set
    var toneFeedback by mutableStateOf(""); private set
    var srRes by mutableStateOf<ScoreResult?>(null); private set
    var contourPts by mutableStateOf<List<PitchPoint>?>(null); private set
    var similarity by mutableStateOf<Int?>(null); private set
    var wav by mutableStateOf<File?>(null); private set
    var selfReady by mutableStateOf(false); private set
    var selfGrade by mutableStateOf<Int?>(null); private set
    var saved by mutableStateOf(false); private set
    /** nhận xét chi tiết của lần chấm gần nhất (FeedbackPanel) */
    var report by mutableStateOf<FeedbackReport?>(null); private set

    private var job: Job? = null
    private var modelJob: Deferred<ModelCurve?>? = null
    private var srSession = 0
    private var userStop = false

    val ref: Float? get() = Store.s.pitch.mean

    /** Lấy đường mẫu TTS (chỉ khi cần, để không tổng hợp giọng cho mọi câu trong danh sách) */
    fun ensureModel(): Deferred<ModelCurve?> {
        modelJob?.let { return it }
        val d = scope.async {
            val m = runCatching { Graph.modelContour.get(item.hanzi) }.getOrNull()
            if (m != null) model = m
            m
        }
        modelJob = d
        return d
    }

    private fun takeMic() {
        ActiveMic.take(this) { cancel() }
        runCatching { Graph.tts.stop() }
    }

    private fun clearResults() {
        error = null; hint = null; partial = ""; level = 0f
        toneRes = null; toneScore = null; toneFeedback = ""; srRes = null
        contourPts = null; similarity = null; selfReady = false; selfGrade = null; saved = false; report = null
    }

    private suspend fun buildReport(f: () -> FeedbackReport?) {
        report = withContext(Dispatchers.Default) { runCatching { f() }.getOrNull() }
    }

    private fun emit(score: Int) {
        if (score >= Store.s.settings.speakPass) Haptics.ok() else Haptics.bad()
        runCatching { onScoreRef.value(score) }
    }

    /* ---------------- ghi âm (chấm thanh / so ngữ điệu / tự chấm) ---------------- */
    private fun record(kind: Busy, maxMs: Long, autoStop: Boolean, onDone: suspend (RecEvent.Done) -> Unit) {
        takeMic(); clearResults(); wav = null
        busy = kind; liveKind = kind; live = emptyList(); status = "🎙️ Đang mở micro…"
        job?.cancel()
        job = scope.launch {
            try {
                Graph.recorder.record(maxMs, autoStop).collect { ev ->
                    when (ev) {
                        RecEvent.Started -> status = when (kind) {
                            Busy.TONE -> "🔴 Đọc to, kéo dài khoảng nửa giây · đưa đường xanh bám theo nét đứt"
                            Busy.CONTOUR -> "🔴 Đọc cả câu, bắt chước lên xuống giọng của mẫu (nét đứt)"
                            else -> "🔴 Đang ghi âm… đọc to rồi bấm ⏹ Dừng ghi"
                        }
                        is RecEvent.Level -> level = ev.rms
                        is RecEvent.Pitch -> if (ev.points.isNotEmpty()) live = live + ev.points
                        RecEvent.Voice -> hint = "🔉 Đã nghe thấy tiếng…"
                        is RecEvent.Done -> { busy = Busy.NONE; hint = null; status = "⏳ Đang phân tích…"; try { onDone(ev) } finally { status = null } }
                        is RecEvent.Error -> { busy = Busy.NONE; status = null; fails++; error = ev.message }
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                fails++; error = "Không mở được micro: " + (t.message ?: t.javaClass.simpleName)
            } finally {
                if (busy == kind) { busy = Busy.NONE; status = null }
            }
        }
    }

    private suspend fun wavOf(d: RecEvent.Done): File? {
        d.wav?.takeIf { it.exists() }?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching { File(Graph.ctx.cacheDir, "speak_${item.key.filter { it.isLetterOrDigit() || it == '_' }}.wav").also { Wav.write(it, d.samples, d.sr) } }.getOrNull()
        }
    }

    private suspend fun trackOf(d: RecEvent.Done): List<PitchPoint> {
        val full = withContext(Dispatchers.Default) { runCatching { PitchTracker.track(d.samples, d.sr) }.getOrNull() }
        return if (full != null && full.count { it.st != null } >= 5) full else live
    }

    fun startTone() {
        if (tone !in 1..4) return
        ensureModel()
        record(Busy.TONE, 5000, true) { d ->
            wav = wavOf(d)
            if (d.noVoice) { fails++; error = "Không nghe thấy tiếng. Đọc to hơn, để điện thoại gần miệng hơn."; return@record }
            val r = withContext(Dispatchers.Default) { runCatching { ToneAnalyzer.analyze(d.samples, d.sr, ref) }.getOrNull() }
            if (r == null) { fails++; error = "Chưa đo được cao độ: âm quá ngắn hoặc quá nhỏ. Đọc to, kéo dài âm khoảng nửa giây."; return@record }
            fails = 0
            runCatching { ToneAnalyzer.learnVoice(Store.s.pitch, r.mean) }.onFailure {
                val p = Store.s.pitch
                if (p.n >= 30) { p.sum *= 29f / 30f; p.n = 29 }
                p.sum += r.mean; p.n++
            }
            Store.changed()
            val sc = runCatching { ToneAnalyzer.grade(r, tone) }.getOrDefault(0)
            toneFeedback = runCatching { ToneAnalyzer.feedback(r, tone) }.getOrDefault("")
            toneRes = r; toneScore = sc
            emit(sc)
            buildReport { FeedbackBuilder.forTone(item, tone, r) }
        }
    }

    fun startContour() {
        val md = ensureModel()
        val dur = model?.durationMs ?: (syllables.size.coerceAtLeast(1) * 350f)
        record(Busy.CONTOUR, (dur * 2 + 2500).toLong().coerceIn(4000, 15000), true) { d ->
            wav = wavOf(d)
            if (d.noVoice) { fails++; error = "Không nghe thấy tiếng. Đọc to hơn, để điện thoại gần miệng hơn."; return@record }
            val pts = trackOf(d)
            contourPts = pts
            val m = model ?: withTimeoutOrNull(5000) { md.await() }
            if (m == null) { error = "Chưa lấy được đường mẫu của giọng máy (kiểm tra giọng đọc tiếng Hoa trong Kiểm tra micro)."; return@record }
            similarity = withContext(Dispatchers.Default) { runCatching { ContourCompare.similarity(pts, m) }.getOrNull() }
            similarity?.let { if (it >= 70) Haptics.ok() }
            buildReport { FeedbackBuilder.forContour(item, pts, m, similarity) }
        }
    }

    fun startSelf() {
        val md = ensureModel()
        record(Busy.SELF, 15000, false) { d ->
            wav = wavOf(d)
            selfReady = true
            if (d.noVoice) { hint = "Bản ghi gần như im lặng. Nghe lại để kiểm tra; nếu không có tiếng, xem phần khắc phục bên dưới."; return@record }
            val pts = trackOf(d)
            contourPts = pts
            val m = model ?: withTimeoutOrNull(4000) { md.await() }
            if (m != null) {
                similarity = withContext(Dispatchers.Default) { runCatching { ContourCompare.similarity(pts, m) }.getOrNull() }
                buildReport { if (tone in 1..4) null else FeedbackBuilder.forContour(item, pts, m, similarity) }
            }
        }
    }

    fun selfGrade(v: Int) {
        if (selfGrade != null) return
        selfGrade = v; emit(v)
    }

    /* ---------------- nhận dạng giọng nói (nhiều âm tiết) ---------------- */
    fun startListen() {
        takeMic(); clearResults(); wav = null
        job?.cancel()
        busy = Busy.LISTEN; liveKind = Busy.NONE; status = "🎙️ Đang mở micro…"; userStop = false
        val session = ++srSession
        val t0 = SystemClock.elapsedRealtime()
        var restarts = 0
        fun finishAlts(alts: List<String>) {
            if (session != srSession) return
            srSession++; busy = Busy.NONE; status = null; hint = null
            val best = alts.filter { it.isNotBlank() }.mapNotNull { a -> runCatching { Pinyin.score(item.hanzi, item.pinyin, a, Content.charmap) }.getOrNull() }.maxByOrNull { it.score }
            if (best == null) { fails++; error = "Không chấm được câu này (máy nghe: ${alts.firstOrNull().orEmpty()})."; return }
            fails = 0; srRes = best; emit(best.score)
            srReport(best)
        }
        fun noSpeech() {
            if (session != srSession) return
            srSession++; busy = Busy.NONE; status = null; hint = null; fails++
            error = "Máy không nghe ra tiếng nào."
        }
        lateinit var once: () -> Unit
        val handler: (SrEvent) -> Unit = handler@{ ev ->
            if (session != srSession) return@handler
            when (ev) {
                SrEvent.Ready -> { status = "🔴 Đang nghe, đọc to ngay"; if (hint == null) hint = "Đọc xong bấm ⏹ Xong (hoặc im lặng 1–2 giây)." }
                SrEvent.Sound -> if (partial.isEmpty()) hint = "🔉 Đã nghe thấy tiếng…"
                is SrEvent.Partial -> if (ev.text.isNotBlank()) partial = ev.text
                is SrEvent.Result -> {
                    val alts = ev.alts.filter { it.isNotBlank() }
                    when { alts.isNotEmpty() -> finishAlts(alts); partial.isNotBlank() -> finishAlts(listOf(partial)); else -> noSpeech() }
                }
                SrEvent.NoSpeech -> when {
                    partial.isNotBlank() -> finishAlts(listOf(partial))
                    /* Recognizer đã tự nghe lại tới ~12 s; lớp này chỉ là lưới an toàn nếu NoSpeech đến sớm */
                    !userStop && SystemClock.elapsedRealtime() - t0 < 11_000 && restarts < 3 -> {
                        restarts++
                        scope.launch { delay(150); if (session == srSession) once() }
                    }
                    else -> noSpeech()
                }
                is SrEvent.Error -> {
                    if (partial.isNotBlank()) finishAlts(listOf(partial))
                    else { srSession++; busy = Busy.NONE; status = null; hint = null; fails++; error = ev.message }
                }
            }
        }
        once = {
            runCatching { Graph.recognizer.start(handler) }.onFailure {
                if (session == srSession) { srSession++; busy = Busy.NONE; status = null; fails++; error = "Không khởi động được nhận dạng giọng nói: " + (it.message ?: "") + ". Dùng ⏺ Ghi & tự chấm." }
            }
        }
        once()
    }

    private fun srReport(r: ScoreResult) { scope.launch { buildReport { FeedbackBuilder.forSr(item, r) } } }

    /** Nút ⏹ Xong / Dừng ghi */
    fun stop() {
        when (busy) {
            Busy.LISTEN -> {
                userStop = true
                val session = srSession
                runCatching { Graph.recognizer.stop() }
                /* phòng khi dịch vụ không trả kết quả sau khi chốt */
                scope.launch {
                    delay(3000)
                    if (session == srSession && busy == Busy.LISTEN) {
                        runCatching { Graph.recognizer.cancel() }
                        val p = partial
                        srSession++; busy = Busy.NONE; status = null; hint = null
                        if (p.isNotBlank()) {
                            val best = runCatching { Pinyin.score(item.hanzi, item.pinyin, p, Content.charmap) }.getOrNull()
                            if (best != null) { srRes = best; fails = 0; emit(best.score); srReport(best) }
                        } else { fails++; error = "Máy không nghe ra tiếng nào." }
                    }
                }
            }
            Busy.NONE -> {}
            else -> runCatching { Graph.recorder.stop() }.onFailure { job?.cancel() }
        }
    }

    /** Hủy mọi thứ đang chạy (rời màn hình, hoặc widget khác lấy micro) */
    fun cancel() {
        if (busy == Busy.LISTEN) runCatching { Graph.recognizer.cancel() }
        srSession++
        job?.cancel(); job = null
        busy = Busy.NONE; status = null
        ActiveMic.release(this)
    }

    /** Lưu bản ghi vào hồ sơ ghi âm (Store.s.recordings; file: đường dẫn tuyệt đối trong filesDir/recordings) */
    fun saveRecording() {
        val src = wav ?: return
        if (saved) return
        scope.launch {
            val now = System.currentTimeMillis()
            val f = withContext(Dispatchers.IO) {
                runCatching { File(Graph.ctx.filesDir, "recordings").apply { mkdirs() }.let { dir -> File(dir, "rec_$now.wav").also { src.copyTo(it, overwrite = true) } } }.getOrNull()
            } ?: return@launch
            Store.s.recordings.add(0, RecordingMeta(now, f.absolutePath, item.hanzi, now))
            Store.changed(); saved = true
        }
    }
}

/* ======================================================================== giao diện */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeakPracticeUi(ctl: SpeakController, gate: MicGate, player: VoicePlayer, modifier: Modifier, compact: Boolean) {
    val c = AppTheme.colors
    val single = ctl.tone in 1..4
    val busy = ctl.busy
    val chartH = if (compact) 120.dp else 160.dp
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MicDeniedNote(gate)
        /* ---- nút ---- */
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (busy != Busy.NONE) {
                Button(onClick = { ctl.stop() }, colors = ButtonDefaults.buttonColors(containerColor = c.bad, contentColor = Color.White)) {
                    Text(if (busy == Busy.SELF) "⏹ Dừng ghi" else "⏹ Xong")
                }
                TextButton(onClick = { ctl.cancel() }) { Text("Hủy") }
            } else {
                when {
                    single -> Button(onClick = { gate.run { ctl.startTone() } }) { Text("🎤 Chấm thanh") }
                    ctl.srAvailable -> Button(onClick = { gate.run { ctl.startListen() } }) { Text("🎤 Chấm điểm") }
                    else -> Button(onClick = { gate.run { ctl.startSelf() } }) { Text("⏺ Ghi & tự chấm") }
                }
                if (!single && (!compact || ctl.srRes != null || ctl.contourPts != null)) OutlinedButton(onClick = { gate.run { ctl.startContour() } }) { Text("📈 So ngữ điệu") }
                if (single || ctl.srAvailable) TextButton(onClick = { gate.run { ctl.startSelf() } }) { Text("⏺ Ghi & tự chấm") }
            }
        }
        if (!single && !ctl.srAvailable && !compact && busy == Busy.NONE && !ctl.selfReady)
            Text("Máy này chưa có nhận dạng giọng nói. Dùng \"⏺ Ghi & tự chấm\": ghi âm, nghe so với mẫu rồi tự đánh giá (xem Kiểm tra micro).", fontSize = 13.sp, color = c.warn)

        /* ---- trạng thái trực tiếp ---- */
        ctl.status?.let { Text(it, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (it.startsWith("🔴")) c.bad else MaterialTheme.colorScheme.onSurfaceVariant) }
        if (busy == Busy.LISTEN) {
            if (ctl.partial.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Máy đang nghe: ", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HanziText(ctl.partial, size = 20.sp)
            } else ctl.hint?.let { Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else if (busy != Busy.NONE) {
            LevelBar(ctl.level)
            ctl.hint?.let { if (!compact) Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        /* đồ thị thời gian thực (đang ghi, hoặc giữ lại sau khi chấm thanh để so) */
        val showLive = (busy == Busy.TONE || busy == Busy.CONTOUR || busy == Busy.SELF) || (busy == Busy.NONE && ctl.liveKind == Busy.TONE && ctl.toneRes != null && !compact)
        if (showLive) {
            if (busy == Busy.NONE) Text("Khi đọc (thời gian thật)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LiveToneChart(ctl.live, ctl.model, if (single) ctl.tone else 0, ctl.ref, height = chartH, windowMs = if (single) 1500f else 2500f)
            ChartLegend(modelLabel = if (single) "mẫu " + (ToneAnalyzer.NAME[ctl.tone] ?: "") else "mẫu (giọng máy)")
        }

        /* ---- lỗi ---- */
        ctl.error?.let { msg ->
            Text(msg, fontSize = 14.sp, color = c.bad, fontWeight = FontWeight.SemiBold)
            MicHelp(open = ctl.fails >= 2)
        }

        /* ---- kết quả chấm thanh ---- */
        val tr = ctl.toneRes; val ts = ctl.toneScore
        if (tr != null && ts != null && busy == Busy.NONE) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ScoreBadge(ts)
                Text((if (ts >= 70) (if (tr.tone == ctl.tone) "✅ " else "🙂 ") else "❌ ") + ctl.toneFeedback, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
            Text("So hình dạng (đã căn theo độ dài)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ToneShapeChart(tr, ctl.tone, height = chartH, marks = ctl.report?.marks ?: emptyList())
            ChartLegend(modelLabel = "mẫu " + (ToneAnalyzer.NAME[ctl.tone] ?: ""))
            if (!compact) Text("Máy chỉ chấm thanh điệu. Phụ âm và vần: nghe lại bản ghi và so với mẫu.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ctl.report?.let { FeedbackPanel(it, compact = compact) }
        }

        /* ---- kết quả nhận dạng ---- */
        val sr = ctl.srRes
        if (sr != null && busy == Busy.NONE) {
            SrResultView(ctl, sr, compact)
            ctl.report?.let { FeedbackPanel(it, compact = compact) }
        }

        /* ---- so ngữ điệu ---- */
        val cp = ctl.contourPts; val m = ctl.model
        if (cp != null && busy == Busy.NONE) {
            if (m != null) {
                Text("Đường ngữ điệu: bạn so với mẫu (đã căn độ dài)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ContourCompareChart(cp, m, similarity = ctl.similarity, labels = if (ctl.marks.size in 2..12) ctl.marks else emptyList(), height = if (compact) 130.dp else 170.dp, marks = ctl.report?.marks ?: emptyList())
                ctl.similarity?.let { s ->
                    Text(
                        when {
                            s >= 80 -> "👍 Ngữ điệu rất giống mẫu."
                            s >= 60 -> "🙂 Khá giống. Chú ý những chỗ đường xanh lệch xa nét đứt: lên/xuống chưa đủ."
                            else -> "📉 Ngữ điệu còn khác mẫu nhiều. Nghe 🐢 chậm, nhại từng cụm 2–3 chữ, phóng đại lên xuống giọng."
                        }, fontSize = 13.sp,
                    )
                }
                if (ctl.srRes == null) ctl.report?.let { FeedbackPanel(it, compact = compact) }
            } else if (ctl.liveKind == Busy.SELF) Text("(Chưa có đường mẫu của giọng máy để so ngữ điệu.)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        /* ---- tự chấm ---- */
        if (ctl.selfReady && busy == Busy.NONE) SelfGradeView(ctl, compact)

        /* ---- nghe lại ---- */
        val w = ctl.wav
        if (w != null && busy == Busy.NONE) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FilledTonalButton(onClick = { player.play(w) }) { Text(if (player.playing) "▶ Đang phát…" else "▶ Nghe lại giọng mình") }
                OutlinedButton(onClick = { playModelThenMine(ctl.item.hanzi, player, w) }) { Text("🔁 Mẫu rồi mình") }
                if (!compact) TextButton(onClick = { ctl.saveRecording() }, enabled = !ctl.saved) { Text(if (ctl.saved) "✓ Đã lưu" else "💾 Lưu bản ghi") }
            }
        }
    }
}

@Composable
private fun LevelBar(level: Float) {
    val c = AppTheme.colors
    val frac = (level * 6f).coerceIn(0f, 1f)
    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        Box(Modifier.fillMaxWidth(frac).height(6.dp).background(if (frac > 0.15f) c.ok else c.warn))
    }
}

@Composable
internal fun ScoreBadge(score: Int, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    val (bg, fg) = when { score >= 85 -> c.okSoft to c.ok; score >= 60 -> c.warnSoft to c.warn; else -> c.badSoft to c.bad }
    Box(modifier.size(52.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Text(score.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SrResultView(ctl: SpeakController, r: ScoreResult, compact: Boolean) {
    val c = AppTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ScoreBadge(r.score)
        FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ctl.marks.forEachIndexed { i, sy ->
                val code = r.matched.getOrElse(i) { 0 }
                val (bg, fg) = when (code) { 2 -> c.okSoft to c.ok; 1, 3 -> c.warnSoft to c.warn; else -> c.badSoft to c.bad }
                Text(sy, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 7.dp, vertical = 3.dp), color = fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Máy nghe thấy: ", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HanziText(r.heard.ifBlank { "—" }, size = 18.sp)
        if (r.heardPinyin.isNotBlank()) Text("  (" + r.heardPinyin + ")", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    val tips = ArrayList<String>()
    if (r.score == 100) tips += "Tuyệt vời, máy nghe ra đúng y câu mẫu."
    else {
        fun lab(code: Int) = ctl.marks.indices.filter { r.matched.getOrElse(it) { 0 } == code }.map { i ->
            ctl.marks[i] + (r.heardAt.getOrNull(i)?.takeIf { it.isNotBlank() && code != 1 }?.let { " (máy nghe: $it)" } ?: "")
        }
        val wrong = lab(0); val tone = lab(1); val near = lab(3)
        if (near.isNotEmpty()) tips += "Gần đúng: " + near.joinToString(", ") + " → kiểm tra cong lưỡi zh/ch/sh, -n/-ng, ü."
        if (tone.isNotEmpty()) tips += "Sai thanh điệu: " + tone.joinToString(", ") + " → cường điệu thanh hơn một chút (bấm 📈 So ngữ điệu để xem)."
        if (wrong.isNotEmpty()) tips += "Âm chưa rõ: " + wrong.joinToString(", ") + " → nghe chậm (🐢) rồi đọc tách từng âm tiết."
        if (wrong.isEmpty() && tone.isEmpty() && near.isEmpty()) tips += "Có âm thừa hoặc máy nghe thêm chữ. Thử lại, nói liền mạch và bấm ⏹ Xong ngay khi đọc xong."
        if (r.score >= Store.s.settings.speakPass) tips += "Đã đạt."
    }
    if (!compact || r.score < 100) Text(tips.joinToString(" "), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelfGradeView(ctl: SpeakController, compact: Boolean) {
    val c = AppTheme.colors
    val sp = Store.s.settings.speakPass
    if (!compact) Text(
        "So với mẫu: thanh 1 đủ cao chưa? thanh 4 rơi đủ mạnh chưa? b/d/g có bị rung như tiếng Việt không? p/t/k có bật hơi không? zh/ch/sh có cong lưỡi không?",
        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val g = ctl.selfGrade
    if (g == null) {
        Text("Tự chấm:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalButton(onClick = { ctl.selfGrade(sp) }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = c.okSoft, contentColor = c.ok)) { Text("😀 Đạt") }
            FilledTonalButton(onClick = { ctl.selfGrade((sp - 15).coerceAtLeast(0)) }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = c.warnSoft, contentColor = c.warn)) { Text("🙂 Gần giống") }
            FilledTonalButton(onClick = { ctl.selfGrade(30) }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = c.badSoft, contentColor = c.bad)) { Text("😕 Chưa giống") }
        }
    } else Text("Đã ghi nhận $g điểm (tự chấm). " + if (g >= sp) "✅" else "Nghe mẫu 🐢 và thử lại nhé.", fontSize = 13.sp, color = if (g >= sp) c.ok else c.warn)
}
