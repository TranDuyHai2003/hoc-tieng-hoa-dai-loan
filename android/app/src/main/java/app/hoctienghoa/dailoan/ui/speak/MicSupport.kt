package app.hoctienghoa.dailoan.ui.speak

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import java.io.File

/* [Agent C] Tiện ích dùng chung cho luyện nói: xin quyền micro tại chỗ, phát lại bản ghi, hướng dẫn khắc phục micro. */

/** Cổng quyền micro: run(action) chạy ngay nếu đã có quyền, nếu chưa thì hỏi quyền rồi chạy khi được cho phép */
class MicGate internal constructor(private val ctx: Context) {
    internal var launcher: ManagedActivityResultLauncher<String, Boolean>? = null
    private var pending: (() -> Unit)? = null
    /** true sau khi người dùng từ chối quyền */
    var denied by mutableStateOf(false); internal set

    val granted: Boolean get() = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    fun run(action: () -> Unit) {
        if (granted) { denied = false; action(); return }
        pending = action
        val l = launcher
        if (l == null) { denied = true; return }
        runCatching { l.launch(Manifest.permission.RECORD_AUDIO) }.onFailure { denied = true; pending = null }
    }

    internal fun onResult(ok: Boolean) {
        denied = !ok
        val p = pending; pending = null
        if (ok) p?.invoke()
    }

    fun openAppSettings() {
        runCatching {
            ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

@Composable
fun rememberMicGate(): MicGate {
    val ctx = LocalContext.current
    val gate = remember(ctx) { MicGate(ctx) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> gate.onResult(ok) }
    gate.launcher = launcher
    return gate
}

/** Thông báo khi quyền micro bị từ chối, kèm nút mở cài đặt ứng dụng */
@Composable
fun MicDeniedNote(gate: MicGate, modifier: Modifier = Modifier) {
    if (!gate.denied) return
    val c = AppTheme.colors
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = c.badSoft), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("🎙️ Chưa có quyền dùng micro", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "Không có micro thì app không nghe được bạn đọc để chấm điểm. Bấm lại nút 🎤 và chọn \"Cho phép\". " +
                    "Nếu hộp hỏi quyền không hiện nữa: Cài đặt → Ứng dụng → Học tiếng Hoa → Quyền → Micro → Cho phép.",
                fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedButton(onClick = { gate.openAppSettings() }, modifier = Modifier.padding(top = 6.dp)) { Text("⚙️ Mở cài đặt quyền") }
        }
    }
}

/** Phát lại file WAV (một bản một lúc). Gọi release() khi rời màn hình */
class VoicePlayer {
    private var mp: MediaPlayer? = null
    var playing by mutableStateOf(false); private set
    private val main = Handler(Looper.getMainLooper())

    fun play(f: File?, onDone: (() -> Unit)? = null) {
        if (f == null || !f.exists()) return
        main.post {
            stop()
            runCatching {
                val p = MediaPlayer()
                p.setDataSource(f.absolutePath)
                p.setOnCompletionListener { stop(); onDone?.invoke() }
                p.setOnErrorListener { _, _, _ -> stop(); true }
                p.prepare(); p.start()
                mp = p; playing = true
            }.onFailure { stop() }
        }
    }

    fun stop() {
        mp?.let { runCatching { it.stop() }; runCatching { it.release() } }
        mp = null; playing = false
    }

    fun release() { main.removeCallbacksAndMessages(null); stop() }
}

@Composable
fun rememberVoicePlayer(): VoicePlayer {
    val p = remember { VoicePlayer() }
    DisposableEffect(p) { onDispose { p.release() } }
    return p
}

/** Nghe mẫu (TTS) rồi nghe giọng mình ngay sau đó */
fun playModelThenMine(text: String, player: VoicePlayer, wav: File?) {
    runCatching { Graph.tts.speak(text, false) { player.play(wav) } }.onFailure { player.play(wav) }
}

/** Các bước khắc phục khi máy không nghe ra (bản Android của micHelpHtml) */
val MIC_HELP: List<String> = listOf(
    "Bấm 🎤, đợi dòng \"🔴 Đang nghe\" rồi mới đọc. Đọc to, cách điện thoại 20–30 cm, nơi yên tĩnh. Đọc xong bấm ⏹ Xong.",
    "Từ 1 chữ (媽, 八…): đọc rõ và kéo dài thanh điệu khoảng nửa giây để máy đo được cao độ.",
    "Nhận dạng giọng nói dùng dịch vụ của Google: cần ứng dụng Google còn bật và có quyền Micro. Không có mạng thì tải gói ngoại tuyến: Cài đặt → Google → Dịch vụ trong ứng dụng Google → Giọng nói → Nhận dạng giọng nói ngoại tuyến → thêm 中文 (台灣).",
    "Quyền micro của app: Cài đặt → Ứng dụng → Học tiếng Hoa → Quyền → Micro → Cho phép.",
    "Tháo tai nghe Bluetooth nếu đang đeo; tắt cuộc gọi hoặc app ghi âm khác đang dùng micro.",
    "Vẫn không được? Dùng nút ⏺ Ghi & tự chấm: ghi âm giọng mình, nghe so với mẫu rồi tự đánh giá. Vẫn được tính vào nhiệm vụ.",
)

/** Khối "Máy không nghe ra? Cách khắc phục" (mở/thu gọn) */
@Composable
fun MicHelp(open: Boolean = false, modifier: Modifier = Modifier) {
    var shown by rememberSaveable(open) { mutableStateOf(open) }
    Column(modifier.fillMaxWidth()) {
        Text(
            (if (shown) "▾ " else "▸ ") + "Máy không nghe ra? Cách khắc phục",
            modifier = Modifier.clickable { shown = !shown }.padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
        )
        if (shown) MIC_HELP.forEachIndexed { i, s -> Text("${i + 1}) $s", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp)) }
    }
}
