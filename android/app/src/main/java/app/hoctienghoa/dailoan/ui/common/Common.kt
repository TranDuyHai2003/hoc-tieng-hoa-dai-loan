package app.hoctienghoa.dailoan.ui.common

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hoctienghoa.dailoan.Graph
import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.theme.AppTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/* Thành phần giao diện dùng chung cho mọi màn hình. */

/** Locale zh-TW để hệ thống chọn đúng nét chữ phồn thể Đài Loan (Han unification) */
val ZhTw = LocaleList("zh-TW")

@Composable
fun HanziText(text: String, size: TextUnit = 28.sp, modifier: Modifier = Modifier, color: Color = Color.Unspecified, weight: FontWeight = FontWeight.Medium, align: TextAlign? = null) {
    Text(text, modifier = modifier, color = color, textAlign = align, style = TextStyle(fontSize = size, localeList = ZhTw, fontWeight = weight, lineHeight = size * 1.3f))
}

/** Pinyin có dấu (và chú âm nếu bật). Khi cài đặt "ẩn pinyin" bật, chạm để hiện. force = luôn hiện */
@Composable
fun PinyinText(pinyinNum: String, modifier: Modifier = Modifier, size: TextUnit = 17.sp, force: Boolean = false, align: TextAlign? = null) {
    val rev by Store.rev.collectAsState()
    val st = Store.s.settings
    var shown by remember(pinyinNum, rev) { mutableStateOf(force || !st.hidePinyin) }
    val marks = remember(pinyinNum) { runCatching { Pinyin.marks(pinyinNum) }.getOrDefault(pinyinNum) }
    val zy = remember(pinyinNum) { runCatching { Pinyin.zhuyin(pinyinNum) }.getOrDefault("") }
    Column(modifier.clickable(enabled = !shown) { shown = true }) {
        if (shown) {
            Text(marks, fontSize = size, color = MaterialTheme.colorScheme.primary, textAlign = align, modifier = if (align != null) Modifier.fillMaxWidth() else Modifier)
            if (st.showZhuyin && zy.isNotEmpty()) Text(zy, style = TextStyle(fontSize = size * 0.8f, localeList = ZhTw), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = align, modifier = if (align != null) Modifier.fillMaxWidth() else Modifier)
        } else Text("••• chạm để xem pinyin", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Nút nghe thường và nghe chậm */
@Composable
fun SpeakerButtons(text: String, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        FilledTonalButton(onClick = { Graph.tts.speak(text) }) { Text("🔊") }
        FilledTonalButton(onClick = { Graph.tts.speak(text, slow = true) }) { Text("🐢") }
    }
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, accent: Color? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().drawBehind { if (accent != null) drawRect(accent, size = Size(4.dp.toPx(), size.height)) }.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp), content = content,
        )
    }
}

@Composable
fun Pill(text: String, color: Color = MaterialTheme.colorScheme.secondaryContainer, textColor: Color = MaterialTheme.colorScheme.onSecondaryContainer, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 13.sp, color = textColor, fontWeight = FontWeight.SemiBold)
}

@Composable
fun ProgressLine(frac: Float, modifier: Modifier = Modifier, color: Color = AppTheme.colors.ok) {
    Box(modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).height(8.dp).background(color))
    }
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier, size: TextUnit = 14.sp) {
    Text(text, modifier = modifier, fontSize = size, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun BackRow(label: String = "↑ Về danh sách nhiệm vụ", onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(8.dp)) { Text(label) }
}

/** Rung nhẹ khi đúng / hai nhịp khi sai (tắt được trong cài đặt) */
object Haptics {
    private val vib: Vibrator? by lazy {
        val c = Graph.ctx
        if (Build.VERSION.SDK_INT >= 31) (c.getSystemService(VibratorManager::class.java))?.defaultVibrator
        else @Suppress("DEPRECATION") c.getSystemService(Vibrator::class.java)
    }
    fun ok() { if (Store.s.settings.haptics) runCatching { vib?.vibrate(VibrationEffect.createOneShot(30, 120)) } }
    fun bad() { if (Store.s.settings.haptics) runCatching { vib?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 40, 60, 40), -1)) } }
    /** Ba nhịp tăng dần khi hoàn thành (ngày, tuần, mục tiêu) */
    fun success() { if (Store.s.settings.haptics) runCatching { vib?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 30, 70, 30, 70, 60), intArrayOf(0, 90, 0, 150, 0, 255), -1)) } }
}

/** Màu theo thanh điệu (1..4, 5 = nhẹ) */
@Composable
fun toneColor(tone: Int): Color = when (tone) { 1 -> AppTheme.colors.tone1; 2 -> AppTheme.colors.tone2; 3 -> AppTheme.colors.tone3; 4 -> AppTheme.colors.tone4; else -> AppTheme.colors.tone5 }

@Suppress("unused") private val keepAlign = Alignment.Center

/* ===================== Phản hồi toàn cục: thông báo ngắn, chúc mừng, +XP ===================== */

/** Thông báo ngắn (snackbar) từ bất kỳ đâu; MainScreen hiển thị */
object Toaster {
    private val _msgs = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val msgs: SharedFlow<String> = _msgs
    fun show(msg: String) { _msgs.tryEmit(msg) }
}

data class Celebration(val emoji: String, val title: String, val sub: String = "", val id: Long = System.nanoTime())

/** Màn chúc mừng có pháo giấy (xong ngày, xong tuần, đạt mục tiêu ngày). MainScreen hiển thị */
object Celebrate {
    private val _cur = MutableStateFlow<Celebration?>(null)
    val current: StateFlow<Celebration?> = _cur
    fun fire(emoji: String, title: String, sub: String = "") { _cur.value = Celebration(emoji, title, sub) }
    fun dismiss() { _cur.value = null }
}

private class Confetto(val x: Float, val y0: Float, val speed: Float, val wobble: Float, val phase: Float, val spin: Float, val w: Float, val h: Float, val color: Color)

private val confettiColors = listOf(Color(0xFFE11D48), Color(0xFFF59E0B), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFFA855F7), Color(0xFFEC4899), Color(0xFF14B8A6))

/** Lớp phủ chúc mừng (đặt một lần ở gốc giao diện) */
@Composable
fun CelebrationOverlay() {
    val cur by Celebrate.current.collectAsState()
    val c = cur ?: return
    val fall = remember(c.id) { Animatable(0f) }
    val pop = remember(c.id) { Animatable(0.5f) }
    val pieces = remember(c.id) {
        val r = Random(c.id)
        List(90) { Confetto(r.nextFloat(), -r.nextFloat() * 0.6f - 0.05f, 0.9f + r.nextFloat() * 0.8f, 1f + r.nextFloat() * 2f, r.nextFloat(), (r.nextFloat() - 0.5f) * 4f, 6f + r.nextFloat() * 6f, 4f + r.nextFloat() * 4f, confettiColors[r.nextInt(confettiColors.size)]) }
    }
    LaunchedEffect(c.id) { Haptics.success() }
    LaunchedEffect(c.id) { pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) }
    LaunchedEffect(c.id) {
        fall.animateTo(1f, tween(3200, easing = LinearEasing))
        delay(600)
        if (Celebrate.current.value?.id == c.id) Celebrate.dismiss()
    }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { Celebrate.dismiss() },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val t = fall.value
            val d = density
            pieces.forEach { p ->
                val y = (p.y0 + t * p.speed * 1.3f) * size.height
                if (y < -20f || y > size.height + 20f) return@forEach
                val x = (p.x + sin(((t * p.wobble + p.phase) * 2 * PI).toFloat()) * 0.03f) * size.width
                rotate(p.spin * t * 360f + p.phase * 360f, pivot = Offset(x, y)) {
                    drawRect(p.color, topLeft = Offset(x - p.w * d / 2, y - p.h * d / 2), size = Size(p.w * d, p.h * d))
                }
            }
        }
        Card(
            Modifier.align(Alignment.Center).padding(32.dp).scale(pop.value),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(horizontal = 28.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(c.emoji, fontSize = 56.sp)
                Text(c.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                if (c.sub.isNotEmpty()) Muted(c.sub)
                TextButton(onClick = { Celebrate.dismiss() }) { Text("Tiếp tục") }
            }
        }
    }
}

/**
 * Theo dõi điểm kinh nghiệm hôm nay: hiện "+N XP" khi tăng và chúc mừng khi vừa đạt mục tiêu ngày.
 * Đặt một lần ở gốc giao diện (trong một Box phủ toàn màn hình).
 */
@Composable
fun BoxScope.XpWatcher() {
    val rev by Store.rev.collectAsState()
    var last by remember { mutableStateOf(Store.xpToday()) }
    var lastDay by remember { mutableStateOf(Store.today()) }
    var gain by remember { mutableStateOf(0) }
    var stamp by remember { mutableStateOf(0L) }
    LaunchedEffect(rev) {
        val now = Store.xpToday(); val day = Store.today()
        if (day != lastDay) { lastDay = day; last = now; return@LaunchedEffect }
        if (now > last) {
            val goal = Store.s.settings.dailyGoalXp
            gain = now - last; stamp = System.nanoTime()
            if (goal > 0 && last < goal && now >= goal) Celebrate.fire("🎯", "Đạt mục tiêu hôm nay!", "$now/$goal XP · chuỗi ${Store.streak()} ngày 🔥")
        }
        last = now
    }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(stamp) { if (stamp != 0L) { visible = true; delay(1500); visible = false } }
    AnimatedVisibility(
        visible, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp),
        enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
    ) {
        Text(
            "+$gain XP", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFF59E0B)).padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }
}

/* ===================== Thành phần nhỏ ===================== */

/** Vòng tiến độ (mục tiêu ngày, số ngày xong của tuần) */
@Composable
fun ProgressRing(
    frac: Float, modifier: Modifier = Modifier, size: Dp = 48.dp, stroke: Dp = 5.dp,
    color: Color = AppTheme.colors.ok, track: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val a by animateFloatAsState(frac.coerceIn(0f, 1f), tween(700), label = "ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx(); val tl = Offset(sw / 2, sw / 2); val sz = Size(this.size.width - sw, this.size.height - sw)
            drawArc(track, 0f, 360f, false, topLeft = tl, size = sz, style = Stroke(sw))
            if (a > 0f) drawArc(color, -90f, 360f * a, false, topLeft = tl, size = sz, style = Stroke(sw, cap = StrokeCap.Round))
        }
        content()
    }
}

/** Thẻ gập/mở (giống thẻ details của bản web) */
@Composable
fun ExpandableCard(title: String, modifier: Modifier = Modifier, subtitle: String? = null, initiallyOpen: Boolean = false, accent: Color? = null, content: @Composable ColumnScope.() -> Unit) {
    var open by rememberSaveable(title) { mutableStateOf(initiallyOpen) }
    SectionCard(modifier, accent = accent) {
        Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                if (subtitle != null) Muted(subtitle, size = 13.sp)
            }
            Text(if (open) "▲" else "▼", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        AnimatedVisibility(open, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
        }
    }
}

/** Hộp thoại xác nhận đơn giản */
@Composable
fun ConfirmDialog(title: String, text: String, confirmLabel: String = "Đồng ý", danger: Boolean = false, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = { onConfirm(); onDismiss() }) { Text(confirmLabel, color = if (danger) AppTheme.colors.bad else Color.Unspecified) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Huỷ") } },
    )
}

/** Tiêu đề mục lớn trong danh sách */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 2.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}
