package app.hoctienghoa.dailoan.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Build
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.notify.Reminder
import app.hoctienghoa.dailoan.state.RecordingMeta
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.ConfirmDialog
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.common.Toaster
import app.hoctienghoa.dailoan.ui.pron.MicCheck
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/* Tab Thêm: cài đặt, kiểm tra micro, hồ sơ ghi âm, sao lưu tiến độ, giới thiệu. */

@Suppress("DEPRECATION") // Slider(value, onValueChange) vẫn chạy tốt; bản SliderState rườm rà hơn cho thanh trượt đơn giản
@Composable
fun MoreScreen() {
    observeStore()
    val st = Store.s.settings
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
        Text("Cài đặt & hồ sơ", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))

        SectionCard {
            CardTitle("🎯 Mục tiêu & nhắc học")
            DailyGoalPicker()
            HorizontalDivider()
            ReminderControls()
        }

        SectionCard {
            CardTitle("🔊 Giọng đọc")
            VoiceCheck()
            VoicePicker()
            Text("Tốc độ thường: ${"%.2f".format(st.rate)}", fontSize = 14.sp)
            Slider(st.rate, { st.rate = (it * 20).roundToInt() / 20f; Store.changed() }, valueRange = 0.5f..1.2f, steps = 13)
            Text("Tốc độ chậm: ${"%.2f".format(st.slowRate)}", fontSize = 14.sp)
            Slider(st.slowRate, { st.slowRate = (it * 20).roundToInt() / 20f; Store.changed() }, valueRange = 0.3f..0.9f, steps = 11)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { runCatching { Graph.tts.speak("你好，我是你的中文老師。") } }) { Text("🔊 Thử giọng") }
                OutlinedButton(onClick = { runCatching { Graph.tts.speak("你好，我是你的中文老師。", slow = true) } }) { Text("🐢 Thử chậm") }
            }
        }

        SectionCard {
            CardTitle("🎙️ Micro & chấm điểm nói")
            MicCheck()
            SettingSwitch("Ưu tiên nhận dạng ngay trên máy", "Không cần mạng nếu máy có gói nhận dạng tiếng Hoa offline", st.preferOfflineAsr) { st.preferOfflineAsr = it; Store.changed() }
        }

        SectionCard {
            CardTitle("👁️ Hiển thị & độ khó")
            SettingSwitch("Ẩn pinyin (chạm để xem)", "Nên bật từ tuần 6 giai đoạn 1", st.hidePinyin) { st.hidePinyin = it; Store.changed() }
            SettingSwitch("Hiện chú âm ㄅㄆㄇㄈ", "Đài Loan dùng chú âm thay pinyin", st.showZhuyin) { st.showZhuyin = it; Store.changed() }
            SettingSwitch("Chế độ nghiêm ngặt", "Phải xong ngày/tuần trước mới mở ngày/tuần sau", st.strict) { st.strict = it; Store.changed() }
            Text("Điểm nói tối thiểu để tính đạt: ${st.speakPass}", fontSize = 14.sp)
            Slider(st.speakPass.toFloat(), { st.speakPass = ((it / 5).roundToInt() * 5); Store.changed() }, valueRange = 50f..90f, steps = 7)
            Text("Điểm kiểm tra tối thiểu: ${st.quizPass}%", fontSize = 14.sp)
            Slider(st.quizPass.toFloat(), { st.quizPass = ((it / 10).roundToInt() * 10); Store.changed() }, valueRange = 60f..100f, steps = 3)
        }

        SectionCard {
            CardTitle("🎨 Giao diện")
            ThemePicker()
            SettingSwitch("Rung phản hồi", "Rung nhẹ khi đúng, hai nhịp khi sai", st.haptics) { st.haptics = it; Store.changed() }
        }

        SectionCard {
            CardTitle("🎧 Hồ sơ ghi âm")
            Muted("Các bản ghi \"Tự dùng\" bạn đã lưu. Cuối mỗi tháng, nghe lại bản cũ để thấy tiến bộ.", size = 13.sp)
            Recordings()
        }

        SectionCard {
            CardTitle("💾 Sao lưu tiến độ")
            Backup()
        }

        SectionCard {
            CardTitle("ℹ️ Giới thiệu")
            About()
        }
    }
}

@Composable
private fun CardTitle(t: String) { Text(t, fontWeight = FontWeight.Bold, fontSize = 17.sp) }

@Composable
internal fun SettingSwitch(title: String, sub: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontSize = 15.sp)
            if (sub != null) Muted(sub, size = 12.sp)
        }
        Switch(checked, onChange)
    }
}

/* ---------- Mục tiêu ngày ---------- */
@Composable
internal fun DailyGoalPicker() {
    val st = Store.s.settings
    Text("Mục tiêu mỗi ngày", fontSize = 15.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(20 to "Nhẹ", 50 to "Vừa", 100 to "Chăm", 150 to "Siêu").forEach { (xp, name) ->
            FilterChip(
                selected = st.dailyGoalXp == xp,
                onClick = { st.dailyGoalXp = xp; Store.changed() },
                label = { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(name, fontWeight = FontWeight.SemiBold); Text("$xp XP", fontSize = 11.sp) } },
            )
        }
    }
    Muted("Khoảng 10 XP ≈ 3–4 phút học. 50 XP ≈ một buổi 20 phút.", size = 12.sp)
}

/* ---------- Nhắc học ---------- */
@Composable
internal fun ReminderControls() {
    val ctx = LocalContext.current
    val st = Store.s.settings
    var showTime by remember { mutableStateOf(false) }
    var canNotify by remember { mutableStateOf(Reminder.canNotify(ctx)) }
    LifecycleResumeEffect(Unit) { canNotify = Reminder.canNotify(ctx); onPauseOrDispose { } }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        canNotify = Reminder.canNotify(ctx)
        if (!ok) Toaster.show("Chưa cho phép thông báo nên app chưa nhắc được. Có thể bật lại trong cài đặt ứng dụng.")
    }
    SettingSwitch("🔔 Nhắc học mỗi ngày", "Chỉ nhắc khi hôm nay bạn chưa học, kèm chuỗi ngày đang giữ", st.reminderOn) { on ->
        st.reminderOn = on; Store.changed()
        if (on && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    if (st.reminderOn) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Giờ nhắc", fontSize = 15.sp, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { showTime = true }) { Text("%02d:%02d".format(st.reminderHour, st.reminderMinute), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
        if (!canNotify) {
            Muted("⚠️ Thông báo của app đang bị tắt.", size = 13.sp)
            TextButton(onClick = {
                if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else openAppNotificationSettings(ctx)
            }) { Text("Bật thông báo") }
        } else {
            TextButton(onClick = { if (!Reminder.showIfNeeded(ctx, ignoreStudied = true)) Toaster.show("Không hiện được thông báo.") }) { Text("Thử thông báo") }
        }
    }
    if (showTime) ReminderTimeDialog(st.reminderHour, st.reminderMinute, onPick = { h, m -> st.reminderHour = h; st.reminderMinute = m; Store.changed(); Toaster.show("Sẽ nhắc lúc %02d:%02d mỗi ngày.".format(h, m)) }, onDismiss = { showTime = false })
}

private fun openAppNotificationSettings(ctx: Context) {
    runCatching {
        ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
    }.onFailure {
        runCatching { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", ctx.packageName, null))) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReminderTimeDialog(h: Int, m: Int, onPick: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(initialHour = h, initialMinute = m, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Giờ nhắc học") },
        text = { TimePicker(state) },
        confirmButton = { TextButton(onClick = { onPick(state.hour, state.minute); onDismiss() }) { Text("Lưu") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Huỷ") } },
    )
}

/* ---------- Giọng đọc ---------- */
@Composable
internal fun VoiceCheck() {
    val ctx = LocalContext.current
    val ready by Graph.tts.ready.collectAsState()
    var hasZh by remember { mutableStateOf<Boolean?>(null) }
    LifecycleResumeEffect(ready) {
        hasZh = if (ready) runCatching { Graph.tts.hasChinese() }.getOrDefault(false) else null
        onPauseOrDispose { }
    }
    when (hasZh) {
        null -> Muted("Đang kiểm tra giọng đọc…", size = 13.sp)
        true -> Text("✅ Máy đã có giọng đọc tiếng Hoa.", color = AppTheme.colors.ok, fontSize = 14.sp)
        false -> {
            Text("❌ Máy chưa có giọng đọc tiếng Hoa (nên dùng giọng 中文 (台灣)).", color = AppTheme.colors.bad, fontSize = 14.sp)
            Muted("Cài đặt → Hệ thống → Ngôn ngữ → Chuyển văn bản sang giọng nói → Google → tải giọng \"中文 (台灣)\", rồi quay lại app.", size = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { runCatching { ctx.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)) }.onFailure { Toaster.show("Không mở được trình cài giọng đọc.") } }) { Text("Tải giọng đọc") }
                OutlinedButton(onClick = {
                    runCatching { ctx.startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
                        .onFailure { runCatching { ctx.startActivity(Intent(Settings.ACTION_SETTINGS)) } }
                }) { Text("Cài đặt giọng nói") }
            }
        }
    }
}

@Composable
private fun VoicePicker() {
    val st = Store.s.settings
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().clickable { open = true }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Giọng đọc", fontSize = 15.sp)
            Muted(
                if (st.voice.isEmpty()) "Tự động (ưu tiên zh-TW)" + (runCatching { Graph.tts.voiceLabel(Graph.tts.currentVoiceName()) }.getOrNull()?.let { " · $it" } ?: "")
                else runCatching { Graph.tts.voiceLabel(st.voice) }.getOrNull() ?: st.voice,
                size = 12.sp,
            )
        }
        Text("Đổi ▾", color = MaterialTheme.colorScheme.primary)
    }
    if (open) {
        val names = remember { runCatching { Graph.tts.voiceNames() }.getOrDefault(emptyList()) }
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text("Chọn giọng đọc") },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    item { VoiceRow("Tự động (ưu tiên zh-TW)", st.voice.isEmpty()) { st.voice = ""; Store.changed(); open = false } }
                    items(names) { n -> VoiceRow(runCatching { Graph.tts.voiceLabel(n) }.getOrNull() ?: n, st.voice == n) { st.voice = n; Store.changed(); open = false; runCatching { Graph.tts.speak("你好") } } }
                    if (names.isEmpty()) item { Muted("Chưa thấy giọng tiếng Hoa nào trên máy.", size = 13.sp) }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text("Đóng") } },
        )
    }
}

@Composable
private fun VoiceRow(name: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick)
        Text(name, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/* ---------- Giao diện ---------- */
@Composable
private fun ThemePicker() {
    val st = Store.s.settings
    val opts = listOf("system" to "Theo máy", "light" to "Sáng", "dark" to "Tối")
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        opts.forEachIndexed { i, (k, label) ->
            SegmentedButton(
                selected = st.theme == k, onClick = { st.theme = k; Store.changed() },
                shape = SegmentedButtonDefaults.itemShape(i, opts.size),
            ) { Text(label) }
        }
    }
}

/* ---------- Hồ sơ ghi âm ---------- */
internal fun recordingFile(ctx: Context, name: String): File? {
    val f = File(name)
    return listOf(f.takeIf { it.isAbsolute }, File(ctx.filesDir, name), File(File(ctx.filesDir, "recordings"), name)).firstOrNull { it != null && it.exists() }
}

@Composable
private fun Recordings() {
    val ctx = LocalContext.current
    val list = Store.s.recordings.sortedByDescending { it.at }
    var playing by remember { mutableStateOf<Long?>(null) }
    val holder = remember { arrayOfNulls<MediaPlayer>(1) }
    var del by remember { mutableStateOf<RecordingMeta?>(null) }
    fun stop() { holder[0]?.let { runCatching { it.stop() }; it.release() }; holder[0] = null; playing = null }
    DisposableEffect(Unit) { onDispose { stop() } }
    fun play(r: RecordingMeta) {
        stop()
        val f = recordingFile(ctx, r.file) ?: run { Toaster.show("Không tìm thấy file ghi âm."); return }
        runCatching {
            MediaPlayer().apply { setDataSource(f.absolutePath); setOnCompletionListener { stop() }; prepare(); start() }
        }.onSuccess { holder[0] = it; playing = r.id }.onFailure { Toaster.show("Không phát được bản ghi.") }
    }
    if (list.isEmpty()) Muted("Chưa có bản ghi nào.", size = 13.sp)
    val fmt = remember { SimpleDateFormat("HH:mm · d/M/yyyy", Locale.forLanguageTag("vi")) }
    list.forEach { r ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilledTonalButton(onClick = { if (playing == r.id) stop() else play(r) }) { Text(if (playing == r.id) "⏹" else "▶") }
            Column(Modifier.weight(1f)) {
                Text(r.label, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Muted(fmt.format(Date(r.at)), size = 12.sp)
            }
            TextButton(onClick = { del = r }) { Text("Xoá", color = AppTheme.colors.bad) }
        }
    }
    del?.let { r ->
        ConfirmDialog("Xoá bản ghi?", "Xoá bản ghi \"${r.label}\"? Không thể hoàn tác.", confirmLabel = "Xoá", danger = true, onConfirm = {
            if (playing == r.id) stop()
            recordingFile(ctx, r.file)?.delete()
            Store.s.recordings.removeAll { it.id == r.id }; Store.changed()
        }, onDismiss = { del = null })
    }
}

/* ---------- Sao lưu / nhập / xoá ---------- */
@Composable
private fun Backup() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingImport by remember { mutableStateOf<String?>(null) }
    var askReset by remember { mutableStateOf(false) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = Store.exportJson()
        scope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { ctx.contentResolver.openOutputStream(uri)!!.use { it.write(text.toByteArray(Charsets.UTF_8)) } }.isSuccess }
            Toaster.show(if (ok) "✅ Đã xuất tiến độ ra file." else "Không ghi được file.")
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) { runCatching { ctx.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) } }.getOrNull() }
            if (text == null || !text.contains("\"sessions\"") || !text.contains("\"srs\"")) Toaster.show("File không hợp lệ: không phải file tiến độ của app.")
            else pendingImport = text
        }
    }
    Muted("Tiến độ lưu trong máy. Xuất file để chuyển sang máy khác hoặc phòng mất dữ liệu. Nhập được cả file xuất từ bản web.", size = 13.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(onClick = { exporter.launch("tiendo-tienghoa-${Store.today()}.json") }) { Text("⬇ Xuất file") }
        FilledTonalButton(onClick = { importer.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }) { Text("⬆ Nhập file") }
    }
    TextButton(onClick = { askReset = true }) { Text("Xoá toàn bộ tiến độ", color = AppTheme.colors.bad) }

    pendingImport?.let { text ->
        ConfirmDialog(
            "Nhập tiến độ?", "Tiến độ, thẻ nhớ và cài đặt hiện tại sẽ bị thay bằng nội dung trong file. Nên xuất file sao lưu trước.",
            confirmLabel = "Nhập", danger = true,
            onConfirm = {
                runCatching { Store.importJson(text); Store.s.onboarded = true; Store.changed() }
                    .onSuccess { Toaster.show("✅ Đã nhập tiến độ.") }
                    .onFailure { Toaster.show("File không hợp lệ: ${it.message?.take(80)}") }
            },
            onDismiss = { pendingImport = null },
        )
    }
    if (askReset) ConfirmDialog(
        "Xoá toàn bộ tiến độ?", "Xoá toàn bộ tiến độ, thẻ nhớ, điểm, bản ghi âm và cài đặt. Không thể hoàn tác.",
        confirmLabel = "Xoá hết", danger = true,
        onConfirm = {
            Store.s.recordings.forEach { r -> recordingFile(ctx, r.file)?.delete() }
            Store.reset(); Store.s.onboarded = true; Store.changed()
            Toaster.show("Đã xoá toàn bộ tiến độ.")
        },
        onDismiss = { askReset = false },
    )
}

@Composable
private fun About() {
    val ctx = LocalContext.current
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "" }
    Text("Học tiếng Hoa Đài Loan (國語, phồn thể) theo lộ trình TOCFL, dành cho người Việt.", fontSize = 14.sp)
    Muted("Nội dung: ${Content.sessions.size} tuần · ${Content.allVocab.size} từ vựng · ${Content.decomp.chars.size} chữ có phân tích mặt chữ.", size = 13.sp)
    Muted("Giọng đọc dùng bộ chuyển văn bản sang giọng nói của máy; chấm điểm nói dùng nhận dạng giọng nói của máy (ưu tiên offline) và đo cao độ ngay trên máy.", size = 13.sp)
    Muted("Phiên bản $version", size = 12.sp)
}
