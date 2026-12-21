package app.hoctienghoa.dailoan.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.SectionCard
import app.hoctienghoa.dailoan.ui.theme.AppTheme

/* Hướng dẫn lần đầu: chào mừng và cách học · giọng đọc và micro · mục tiêu và nhắc học. */

private const val PAGES = 3

@Composable
fun Onboarding(onDone: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val ctx = LocalContext.current
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onDone() }
    val finish = {
        val st = Store.s.settings
        if (st.reminderOn && Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else onDone()
    }
    BackHandler(enabled = page > 0) { page-- }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).padding(start = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(PAGES) { i ->
                        Box(
                            Modifier.height(8.dp).width(if (i == page) 28.dp else 8.dp).clip(CircleShape)
                                .background(if (i <= page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                        )
                    }
                }
                if (page < PAGES - 1) TextButton(onClick = finish) { Text("Bỏ qua") }
            }
            AnimatedContent(
                page, Modifier.weight(1f),
                transitionSpec = {
                    if (targetState > initialState) slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                    else slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                }, label = "onboard",
            ) { p ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                    when (p) {
                        0 -> WelcomePage()
                        1 -> DevicePage()
                        else -> GoalPage()
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (page > 0) TextButton(onClick = { page-- }) { Text("← Quay lại") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { if (page < PAGES - 1) page++ else finish() },
                    modifier = Modifier.height(52.dp), shape = RoundedCornerShape(14.dp),
                ) { Text(if (page < PAGES - 1) "Tiếp tục →" else "Bắt đầu học 🚀", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            HanziText("學", size = 52.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Text("Chào mừng bạn!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Học tiếng Hoa Đài Loan (國語, chữ phồn thể) theo lộ trình TOCFL, dành riêng cho người Việt.",
            textAlign = TextAlign.Center, fontSize = 16.sp,
        )
    }
    SectionCard {
        Text("Cách học trong app", fontWeight = FontWeight.Bold)
        Bullet("🗺️", "Lộ trình chia thành từng tuần. Mỗi tuần có 7 ngày, mỗi ngày 20–30 phút với nhiệm vụ cụ thể.")
        Bullet("🃏", "Ôn thẻ trước, học mới sau. Thẻ nhớ tự hẹn ngày ôn đúng lúc bạn sắp quên.")
        Bullet("🇻🇳", "Hán Việt là đòn bẩy: mỗi từ đều ghi âm Hán Việt và mẹo riêng cho người Việt.")
        Bullet("👂", "Tai đi trước miệng: nghe mẫu, nhại theo, rồi máy chấm phát âm và thanh điệu.")
        Bullet("✅", "Đạt đủ điểm mới qua ngày, xong 7 ngày mới mở tuần sau.")
        Bullet("🔥", "Học mỗi ngày để giữ chuỗi ngày và đạt mục tiêu XP.")
    }
}

@Composable
private fun Bullet(icon: String, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(icon, fontSize = 18.sp)
        Text(text, fontSize = 15.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun DevicePage() {
    val ctx = LocalContext.current
    var micOk by remember { mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) }
    LifecycleResumeEffect(Unit) { micOk = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED; onPauseOrDispose { } }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { micOk = it }

    Text("Giọng đọc & micro", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
    SectionCard {
        Text("🔊 Giọng đọc tiếng Hoa", fontWeight = FontWeight.Bold)
        Muted("App dùng giọng đọc của máy để đọc mẫu. Giọng Đài Loan 中文 (台灣) cho phát âm chuẩn nhất.", size = 13.sp)
        VoiceCheck()
        FilledTonalButton(onClick = { runCatching { Graph.tts.speak("你好！歡迎來學中文。") } }) { Text("🔊 Nghe thử: 你好！") }
    }
    SectionCard {
        Text("🎙️ Micro", fontWeight = FontWeight.Bold)
        Muted(
            "App cần micro để chấm phát âm và vẽ đường cao độ thanh điệu của bạn. Tiếng nói được xử lý ngay trên máy, " +
                "chỉ bản ghi bạn chủ động lưu mới được giữ lại.",
            size = 13.sp,
        )
        if (micOk) Text("✅ Đã cho phép dùng micro.", color = AppTheme.colors.ok)
        else Button(onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }) { Text("Cho phép micro") }
    }
}

@Composable
private fun GoalPage() {
    observeStore()
    Text("Mục tiêu & nhắc học", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
    SectionCard {
        DailyGoalPicker()
    }
    SectionCard {
        ReminderControls()
        Muted("Mẹo: chọn giờ cố định mỗi tối (ví dụ sau bữa tối). Đều đặn 20 phút mỗi ngày tốt hơn 2 tiếng cuối tuần.", size = 13.sp)
    }
}
