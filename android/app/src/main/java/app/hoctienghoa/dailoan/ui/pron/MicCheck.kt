package app.hoctienghoa.dailoan.ui.pron

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.core.audio.RecEvent
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.state.PitchRef
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.speak.ActiveMic
import app.hoctienghoa.dailoan.ui.speak.MIC_HELP
import app.hoctienghoa.dailoan.ui.speak.MicDeniedNote
import app.hoctienghoa.dailoan.ui.speak.SpeakPractice
import app.hoctienghoa.dailoan.ui.speak.rememberMicGate
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToInt

/* [Agent C] Kiểm tra micro & chấm điểm nói (bản Android của mic-card trên web). Gốc là Column thường (nơi đặt đã cuộn). */

/** Kiểm tra micro: trạng thái giọng đọc/nhận dạng/quyền, đo âm lượng, thử nhận dạng, thử chấm thanh có đồ thị, cách khắc phục (dùng trong màn Thêm) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MicCheck() {
    val ctx = LocalContext.current
    val c = AppTheme.colors
    val gate = rememberMicGate()
    val ttsReady by Graph.tts.ready.collectAsState()
    val rev by Store.rev.collectAsState()
    val hasZh = ttsReady && runCatching { Graph.tts.hasChinese() }.getOrDefault(false)
    val srOk = remember { runCatching { Graph.recognizer.isAvailable() }.getOrDefault(false) }
    val onDevice = remember { runCatching { Graph.recognizer.hasOnDevice() }.getOrDefault(false) }
    val scope = rememberCoroutineScope()
    var lvlJob by remember { mutableStateOf<Job?>(null) }
    var level by remember { mutableFloatStateOf(0f) }
    var peak by remember { mutableFloatStateOf(0f) }
    var lvlOut by remember { mutableStateOf<String?>(null) }
    val owner = remember { Any() }
    DisposableEffect(Unit) { onDispose { lvlJob?.cancel(); ActiveMic.release(owner) } }

    fun line(ok: Boolean?, text: String) = (when (ok) { true -> "✅ "; false -> "❌ "; null -> "ℹ️ " }) + text

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("🎙️ Kiểm tra micro & chấm điểm nói", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        /* ---- trạng thái ---- */
        Text(line(gate.granted.also { rev }, if (gate.granted) "Đã cho phép dùng micro." else "Chưa cho phép dùng micro."), fontSize = 14.sp)
        if (!gate.granted) OutlinedButton(onClick = { gate.run { Store.changed() } }) { Text("🎙️ Cho phép micro") }
        MicDeniedNote(gate)
        Text(line(srOk, if (srOk) "Máy có dịch vụ nhận dạng giọng nói (dùng để chấm câu nhiều chữ)." else "Máy không có dịch vụ nhận dạng giọng nói: câu nhiều chữ dùng \"⏺ Ghi & tự chấm\"."), fontSize = 14.sp)
        if (srOk) Text(line(if (onDevice) true else null, if (onDevice) "Có nhận dạng ngay trên máy (không cần mạng)." else "Không có nhận dạng ngoại tuyến: chấm câu nhiều chữ cần internet."), fontSize = 14.sp)
        Text(line(true, "Chấm thanh điệu từ 1 chữ (đo cao độ) chạy ngay trên máy, không cần mạng."), fontSize = 14.sp)
        Text(
            line(hasZh, when { !ttsReady -> "Đang khởi động giọng đọc…"; hasZh -> "Có giọng đọc tiếng Hoa" + (runCatching { Graph.tts.voiceLabel(Graph.tts.currentVoiceName()) }.getOrNull()?.let { ": $it" } ?: "."); else -> "Máy chưa có giọng đọc tiếng Hoa (cần để nghe mẫu và vẽ đường mẫu)." }),
            fontSize = 14.sp,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalButton(onClick = { runCatching { Graph.tts.speak("你好，我是你的中文老師。") } }) { Text("🔊 Thử giọng") }
            if (!hasZh) OutlinedButton(onClick = {
                runCatching { ctx.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            }) { Text("⬇ Cài giọng đọc") }
            TextButton(onClick = {
                runCatching { ctx.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    .onFailure { runCatching { ctx.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
            }) { Text("⚙️ Cài đặt giọng đọc") }
        }
        if (!hasZh && ttsReady) Muted("Cài đặt → Hệ thống → Ngôn ngữ → Chuyển văn bản sang giọng nói → Công cụ ưu tiên: Google → ⚙️ → Cài đặt dữ liệu giọng nói → tải \"中文 (台灣)\". Sau đó mở lại app.", size = 13.sp)

        /* ---- bước 1: âm lượng ---- */
        Text("Bước 1: micro có thu tiếng không? Bấm đo rồi nói vài câu trong 5 giây, thanh màu phải nhảy lên.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(enabled = lvlJob == null, onClick = {
            gate.run {
                runCatching { Graph.tts.stop() }
                ActiveMic.take(owner) { lvlJob?.cancel(); lvlJob = null }
                peak = 0f; level = 0f; lvlOut = "Nói thử vài câu…"
                lvlJob = scope.launch {
                    try {
                        Graph.recorder.record(5000, autoStop = false).collect { ev ->
                            when (ev) {
                                is RecEvent.Level -> { level = ev.rms; if (ev.rms > peak) peak = ev.rms }
                                is RecEvent.Error -> lvlOut = "❌ " + ev.message
                                is RecEvent.Done -> lvlOut = when {
                                    peak > 0.05f -> "✅ Micro thu tiếng tốt (mức ${(peak * 600).roundToInt().coerceAtMost(100)}%)."
                                    peak > 0.012f -> "⚠️ Micro thu được nhưng nhỏ (mức ${(peak * 600).roundToInt()}%). Nói to hơn hoặc để điện thoại gần miệng hơn."
                                    else -> "❌ Gần như không thu được tiếng. Kiểm tra quyền Micro, tháo tai nghe Bluetooth, tắt app gọi điện/ghi âm khác."
                                }
                                else -> {}
                            }
                        }
                    } catch (ce: CancellationException) { throw ce } catch (t: Throwable) {
                        lvlOut = "❌ Không mở được micro: " + (t.message ?: "")
                    } finally { lvlJob = null; level = 0f; ActiveMic.release(owner) }
                }
            }
        }) { Text(if (lvlJob != null) "Đang đo…" else "🎚️ Đo âm lượng micro") }
        if (lvlJob != null || lvlOut != null) {
            Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth((level * 6f).coerceIn(0f, 1f)).height(10.dp).background(if (level * 6f > 0.15f) c.ok else c.warn))
            }
            lvlOut?.let { Text(it, fontSize = 14.sp) }
        }

        /* ---- bước 2: nhận dạng ---- */
        Text("Bước 2: thử nhận dạng. Bấm 🎤, đợi \"Đang nghe\", nói 你好 (nǐ hǎo) rồi bấm ⏹ Xong. Máy sẽ hiện chữ nó nghe được.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HanziText("你好", size = 26.sp)
        SpeakPractice(PracticeItem("mic_test_sr", "你好", "ni3 hao3", "xin chào"), onScore = {}, compact = true)

        /* ---- bước 3: chấm thanh ---- */
        Text("Bước 3: thử chấm thanh. Bấm 🎤, đọc 媽 (mā) cao và phẳng, kéo dài nửa giây. Đường xanh (giọng bạn) phải bám theo nét đứt (mẫu).", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HanziText("媽", size = 26.sp)
        SpeakPractice(PracticeItem("mic_test_tone", "媽", "ma1", "mẹ"), onScore = {})
        val ref = Store.s.pitch.also { rev }
        val mean = ref.mean
        Text(
            if (mean != null) "Giọng thường của bạn: khoảng ${(100.0 * 2.0.pow(mean / 12.0)).roundToInt()} Hz (đo từ ${ref.n} lần đọc). Máy dùng mức này để biết thanh 1 của bạn đã đủ cao chưa."
            else "Máy chưa biết giọng thường của bạn (cần khoảng 6 lần chấm thanh). Trước đó chỉ so hình dạng thanh.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (ref.n > 0) TextButton(onClick = { Store.s.pitch = PitchRef(); Store.changed() }) { Text("↺ Đo lại giọng thường") }

        /* ---- khắc phục ---- */
        Text("Máy không nghe ra? Cách khắc phục", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        MIC_HELP.forEachIndexed { i, s -> Text("${i + 1}) $s", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 2.dp)) }
    }
}
