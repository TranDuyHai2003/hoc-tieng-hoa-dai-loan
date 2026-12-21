package app.hoctienghoa.dailoan.ui.blocks

import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import app.hoctienghoa.dailoan.ui.common.ConfirmDialog
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.common.Haptics
import app.hoctienghoa.dailoan.ui.common.HanziText
import app.hoctienghoa.dailoan.ui.common.ZhTw
import app.hoctienghoa.dailoan.ui.theme.AppTheme
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/* Khung chung của các khối nhiệm vụ (kiểu Super Chinese / Duolingo): thanh tiến độ trên cùng, một bài mỗi màn,
   nút chính ở đáy, bảng phản hồi xanh/đỏ, màn hoàn thành có XP. Cùng các tiện ích nhỏ dùng chung trong gói. */

internal val mainHandler = Handler(Looper.getMainLooper())

/** Đọc bằng TTS; onDone chạy trên main thread */
internal fun say(text: String, slow: Boolean = false, onDone: (() -> Unit)? = null) {
    if (text.isBlank()) { onDone?.let { mainHandler.post(it) }; return }
    val cb: (() -> Unit)? = if (onDone == null) null else ({ mainHandler.post(onDone) })
    runCatching { Graph.tts.speak(text, slow, cb) }.onFailure { onDone?.let { mainHandler.post(it) } }
}

internal fun stopSpeaking() { runCatching { Graph.tts.stop() } }

/** Đọc và đợi đọc xong (có thời hạn phòng khi TTS không báo xong). Huỷ coroutine = dừng đọc */
internal suspend fun speakAwait(text: String, slow: Boolean = false) {
    if (text.isBlank()) return
    val est = 4000L + text.length * (if (slow) 900L else 550L)
    withTimeoutOrNull(est) {
        suspendCancellableCoroutine { cont ->
            val ok = runCatching { Graph.tts.speak(text, slow) { mainHandler.post { if (cont.isActive) cont.resume(Unit) } } }.isSuccess
            if (!ok && cont.isActive) cont.resume(Unit)
            cont.invokeOnCancellation { stopSpeaking() }
        }
    }
}

/** Chữ chính của một mục từ vựng ("你 / 妳" → "你"), giống split(/[\s\/(]/)[0] của bản web */
internal fun firstWord(h: String): String = h.split(' ', '/', '(', '（').first().trim().ifEmpty { h }

internal fun marks(p: String): String = runCatching { Pinyin.marks(p) }.getOrDefault(p)

internal fun sessionIndexOf(sid: String?): Int? = sid?.let { runCatching { Content.byId[it]?.index }.getOrNull() }

/** Ghi lại trạng thái đã sửa và kiểm tra hoàn thành tuần (như recheckPass của web) */
internal fun commit(s: Session) {
    Store.changed()
    if (Plan.recheckPass(s)) BlockEvents.weekPassed = s.title
}

/** Sự kiện giữa các khối: tuần vừa hoàn thành (hiện chúc mừng ở màn hoàn thành) */
internal object BlockEvents {
    var weekPassed by mutableStateOf<String?>(null)
}

/** Thanh tiến độ dày, có hoạt hình */
@Composable
internal fun LessonProgress(frac: Float, modifier: Modifier = Modifier, color: Color = AppTheme.colors.ok) {
    val f by animateFloatAsState(frac.coerceIn(0f, 1f), animationSpec = tween(350), label = "prog")
    Box(modifier.height(14.dp).clip(RoundedCornerShape(7.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (f > 0f) Box(Modifier.fillMaxWidth(f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(color)) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.3f)))
        }
    }
}

/**
 * Khung một bài: ✕ + thanh tiến độ (null = không có) + chữ bên phải, nội dung cuộn, vùng đáy (nút Kiểm tra / bảng phản hồi).
 */
@Composable
internal fun LessonScaffold(
    progress: Float?,
    onClose: () -> Unit,
    trailing: String? = null,
    scroll: Boolean = true,
    bottom: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Đang làm dở (đã có tiến độ, chưa xong) thì hỏi trước khi thoát để khỏi mất bài vì lỡ tay
    val guard = progress != null && progress > 0f && progress < 1f
    var askQuit by remember { mutableStateOf(false) }
    BackHandler(enabled = guard) { askQuit = true }
    if (askQuit) ConfirmDialog(
        title = "Thoát bài đang làm?", text = "Phần đang làm dở của lượt này sẽ không được tính.",
        confirmLabel = "Thoát", danger = true, onConfirm = { stopSpeaking(); onClose() }, onDismiss = { askQuit = false },
    )
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { if (guard) askQuit = true else { stopSpeaking(); onClose() } }) { Text("✕", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (progress != null) LessonProgress(progress, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
            if (trailing != null) Text(trailing, modifier = Modifier.padding(start = 10.dp), fontWeight = FontWeight.Bold, color = AppTheme.colors.warn, fontSize = 15.sp)
        }
        val sc = rememberScrollState()
        Column(
            Modifier.weight(1f).fillMaxWidth().then(if (scroll) Modifier.verticalScroll(sc) else Modifier).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), content = content,
        )
        if (bottom != null) Column(Modifier.fillMaxWidth(), content = bottom)
    }
}

/** Nút chính to ở đáy màn hình */
@Composable
internal fun BigButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color? = null) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = if (color != null) ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White) else ButtonDefaults.buttonColors(),
    ) { Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

@Composable
internal fun GhostButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier.height(54.dp), shape = RoundedCornerShape(16.dp)) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Vùng đáy chuẩn: một hoặc hai nút */
@Composable
internal fun BottomBar(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, content = content)
}

/** Ô lựa chọn đáp án (state: 0 thường, 1 đang chọn, 2 đúng, 3 sai) */
@Composable
internal fun OptionCard(state: Int, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = AppTheme.colors
    val border = when (state) { 1 -> MaterialTheme.colorScheme.primary; 2 -> c.ok; 3 -> c.bad; else -> MaterialTheme.colorScheme.outlineVariant }
    val bg = when (state) { 1 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f); 2 -> c.okSoft; 3 -> c.badSoft; else -> MaterialTheme.colorScheme.surface }
    Surface(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(16.dp), color = bg, border = BorderStroke(2.dp, border),
    ) { Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, content = content) }
}

/** Chữ lựa chọn: dùng locale zh-TW để chữ Hán đúng nét Đài Loan, chữ Việt không bị ảnh hưởng */
@Composable
internal fun OptionText(text: String, big: Boolean = false) {
    val han = Content.hanChars(text).size
    val size = if (big || (han > 0 && han == text.replace(" ", "").length && han <= 4)) 26.sp else 17.sp
    Text(text, style = TextStyle(fontSize = size, localeList = ZhTw, lineHeight = size * 1.3f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}

/** Bảng phản hồi sau khi kiểm tra: xanh (đúng) / đỏ (sai), nội dung đáp án, nút tiếp */
@Composable
internal fun FeedbackPanel(ok: Boolean, headline: String, nextLabel: String = "Tiếp tục", onNext: () -> Unit, body: @Composable ColumnScope.() -> Unit = {}) {
    val c = AppTheme.colors
    val fg = if (ok) c.ok else c.bad
    Surface(color = if (ok) c.okSoft else c.badSoft, shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(34.dp).clip(CircleShape).background(fg), contentAlignment = Alignment.Center) {
                    Text(if (ok) "✓" else "✕", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Text(headline, color = fg, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(start = 10.dp))
            }
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp), content = body)
            BigButton(nextLabel, onNext, color = fg)
        }
    }
}

/** Câu trả lời đúng: chữ + pinyin + nghĩa + loa */
@Composable
internal fun AnswerLine(h: String, p: String, vi: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            if (h.isNotBlank()) HanziText(h, 26.sp)
            if (p.isNotBlank()) Text(marks(p), color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
            if (vi.isNotBlank()) Text(vi, fontSize = 15.sp)
        }
        if (h.isNotBlank()) SpeakIcon(h)
    }
}

/** Nút loa tròn nhỏ */
@Composable
internal fun SpeakIcon(text: String, slow: Boolean = false, size: Int = 44) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer).clickable { say(text, slow) },
        contentAlignment = Alignment.Center,
    ) { Text(if (slow) "🐢" else "🔊", fontSize = (size * 0.42f).sp) }
}

/** Nút loa lớn ở giữa (bài nghe) */
@Composable
internal fun BigSpeaker(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(96.dp).clip(RoundedCornerShape(26.dp)).background(MaterialTheme.colorScheme.primary).clickable { say(text) },
            contentAlignment = Alignment.Center,
        ) { Text("🔊", fontSize = 42.sp) }
        Spacer(Modifier.size(14.dp))
        Box(
            Modifier.size(60.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.secondaryContainer).clickable { say(text, slow = true) },
            contentAlignment = Alignment.Center,
        ) { Text("🐢", fontSize = 26.sp) }
    }
}

/** Làm mờ chữ (nghe trước, nhìn sau). API < 31 không có blur → làm gần trong suốt */
internal fun Modifier.blurIf(on: Boolean): Modifier =
    if (!on) this else if (Build.VERSION.SDK_INT >= 31) this.blur(12.dp) else this.alpha(0.06f)

@Composable
internal fun Title(text: String) { Text(text, fontSize = 22.sp, fontWeight = FontWeight.Bold) }

@Composable
internal fun Muted(text: String, size: Int = 14) { Text(text, fontSize = size.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }

/** Khung nội dung có viền nhẹ */
@Composable
internal fun Panel(modifier: Modifier = Modifier, accent: Color? = null, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (accent != null) BorderStroke(2.dp, accent) else null,
    ) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content) }
}

/**
 * Màn hoàn thành: dấu ✓ có hoạt hình, rung, +XP (ghi Store.logActivity(xp) đúng một lần), chúc mừng nếu tuần vừa xong.
 */
@Composable
internal fun CompletionScreen(
    xp: Int,
    title: String,
    lines: List<String> = emptyList(),
    ok: Boolean = true,
    primaryLabel: String = "Tiếp tục",
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    extra: @Composable ColumnScope.() -> Unit = {},
) {
    var shown by remember { mutableStateOf(false) }
    val week = remember { BlockEvents.weekPassed }
    LaunchedEffect(Unit) {
        Store.logActivity(xp)
        if (ok) Haptics.ok() else Haptics.bad()
        shown = true
        BlockEvents.weekPassed = null
    }
    val sc by animateFloatAsState(if (shown) 1f else 0.3f, animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow), label = "done")
    val c = AppTheme.colors
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.size(120.dp).scale(sc).clip(CircleShape).background(if (ok) c.ok else c.warn).border(6.dp, (if (ok) c.okSoft else c.warnSoft), CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text(if (ok) "✓" else "↻", color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Bold) }
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (xp > 0) Surface(shape = RoundedCornerShape(14.dp), color = c.warnSoft) {
                Text("⚡ +$xp XP", modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp), color = c.warn, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            lines.forEach { Text(it, textAlign = TextAlign.Center, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (week != null) Panel(accent = c.ok) {
                Text("🎉 Bạn đã hoàn thành tuần \"$week\"! Tuần tiếp theo đã mở.", fontWeight = FontWeight.Bold, color = c.ok, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            extra()
        }
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (secondaryLabel != null && onSecondary != null) GhostButton(secondaryLabel, onSecondary, Modifier.fillMaxWidth())
            BigButton(primaryLabel, onPrimary, color = if (ok) c.ok else null)
        }
    }
}

/** Màn giới thiệu ngắn trước khi bắt đầu một bài */
@Composable
internal fun IntroScreen(
    onClose: () -> Unit, icon: String, title: String, desc: String, sub: String? = null,
    startLabel: String = "Bắt đầu", onStart: () -> Unit, startEnabled: Boolean = true,
    secondaryLabel: String? = null, onSecondary: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    LessonScaffold(progress = null, onClose = onClose, bottom = {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (secondaryLabel != null && onSecondary != null) GhostButton(secondaryLabel, onSecondary, Modifier.fillMaxWidth())
            BigButton(startLabel, onStart, enabled = startEnabled)
        }
    }) {
        Text(icon, fontSize = 52.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        if (sub != null) Text(sub, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        if (desc.isNotBlank()) Panel { Text(desc, fontSize = 15.sp, lineHeight = 22.sp) }
        content()
    }
}
