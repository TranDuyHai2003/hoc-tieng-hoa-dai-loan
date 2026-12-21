package app.hoctienghoa.dailoan.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.notify.Reminder
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.state.Store
import app.hoctienghoa.dailoan.ui.chars.CharReview
import app.hoctienghoa.dailoan.ui.common.CelebrationOverlay
import app.hoctienghoa.dailoan.ui.common.Muted
import app.hoctienghoa.dailoan.ui.common.Toaster
import app.hoctienghoa.dailoan.ui.common.XpWatcher
import app.hoctienghoa.dailoan.ui.pron.PronunciationScreen

/* Khung app: thanh điều hướng dưới (Lộ trình, Buổi học, Ôn thẻ, Phát âm, Mẹo, Thêm), các màn hình chính, hướng dẫn lần đầu. */

internal data class TabDef(val route: String, val label: String, val icon: String)

internal val TABS = listOf(
    TabDef("home", "Lộ trình", "🗺️"),
    TabDef("session", "Buổi học", "📖"),
    TabDef("review", "Ôn thẻ", "🃏"),
    TabDef("pron", "Phát âm", "🎤"),
    TabDef("tips", "Mẹo", "💡"),
    TabDef("more", "Thêm", "⚙️"),
)

/** Các thao tác điều hướng dùng trong các màn hình */
class AppNav internal constructor(private val nav: NavHostController, private val getTab: () -> String, private val setTab: (String) -> Unit) {
    /** Mở một tuần (đặt làm tuần hiện tại). replace = thay màn tuần đang mở thay vì chồng lên */
    fun openSession(sid: String, replace: Boolean = false) {
        val s = Content.byId[sid] ?: return
        if (!Plan.isUnlocked(s)) { Toaster.show("🔒 Tuần này chưa mở. Hãy hoàn thành tuần trước (hoặc tắt \"chế độ nghiêm ngặt\" trong Thêm)."); return }
        Store.s.current = sid; Store.changed()
        val cur = nav.currentBackStackEntry?.destination?.route
        nav.navigate("session/$sid") {
            launchSingleTop = true
            if (replace && cur == "session/{sid}") nav.currentBackStackEntry?.destination?.id?.let { popUpTo(it) { inclusive = true } }
        }
    }

    fun openTask(sid: String, day: Int, taskId: String) {
        Store.s.current = sid; Store.changed()
        nav.navigate("task/$sid/$day/${Uri.encode(taskId)}") { launchSingleTop = true }
    }

    /** Xem lại mặt chữ; chữ viết xong được ghi vào tiến độ của ngày [day] */
    fun openCharReview(sid: String, day: Int = 0) { nav.navigate("charreview/$sid?day=$day") { launchSingleTop = true } }

    fun goTab(route: String) {
        val cur = nav.currentBackStackEntry?.destination?.route
        if (cur == route) return
        // Bấm lại tab đang chọn: về gốc của tab
        if (getTab() == route && nav.popBackStack(route, inclusive = false)) return
        setTab(route)
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun back() { nav.popBackStack() }
}

/** Tuần đang học (tab Buổi học) */
internal fun currentSessionId(): String {
    val cur = Store.s.current
    return if (cur != null && Content.byId.containsKey(cur)) cur else Plan.nextSession().id
}

@Composable
fun MainScreen() {
    val rev by Store.rev.collectAsState()
    val ctx = LocalContext.current
    val st = Store.s.settings.also { rev }

    // Nhắc học: đặt lại lịch mỗi khi đổi cài đặt
    LaunchedEffect(st.reminderOn, st.reminderHour, st.reminderMinute) { runCatching { Reminder.sync(ctx) } }
    // Đã học hôm nay thì gỡ thông báo nhắc (nếu đang hiện)
    val studiedToday = Store.s.log[Store.today()] != null
    LaunchedEffect(studiedToday) { if (studiedToday) runCatching { Reminder.cancelShown(ctx) } }

    Box(Modifier.fillMaxSize()) {
        if (!Store.s.onboarded) {
            Onboarding(onDone = { Store.s.onboarded = true; Store.changed() })
        } else {
            AppShell()
        }
        XpWatcher()
        CelebrationOverlay()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppShell() {
    val nav = rememberNavController()
    var tab by rememberSaveable { mutableStateOf("home") }
    val appNav = remember(nav) { AppNav(nav, { tab }) { tab = it } }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { Toaster.msgs.collect { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar(it) } }
    DisposableEffect(nav) {
        val l = NavController.OnDestinationChangedListener { _, d, _ -> TABS.find { it.route == d.route }?.let { tab = it.route } }
        nav.addOnDestinationChangedListener(l)
        onDispose { nav.removeOnDestinationChangedListener(l) }
    }
    val showBar = route?.startsWith("task/") != true

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (showBar) NavigationBar {
                TABS.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t.route,
                        onClick = { appNav.goTab(t.route) },
                        icon = { Text(t.icon, fontSize = 20.sp) },
                        label = { Text(t.label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Clip) },
                        alwaysShowLabel = true,
                    )
                }
            }
        },
    ) { pad ->
        NavHost(
            nav, startDestination = "home",
            modifier = Modifier.fillMaxSize().padding(pad).consumeWindowInsets(pad),
        ) {
            composable("home") { HomeScreen(appNav) }
            composable("session") {
                val sid = currentSessionId().also { Store.rev.collectAsState().value }
                SessionScreen(sid, appNav, inTab = true)
            }
            composable("review") { ReviewScreen() }
            composable("pron") { Box(Modifier.fillMaxSize()) { PronunciationScreen() } }
            composable("tips") { TipsScreen() }
            composable("more") { MoreScreen() }
            composable("session/{sid}") { e ->
                val sid = e.arguments?.getString("sid").orEmpty()
                if (Content.byId.containsKey(sid)) SessionScreen(sid, appNav, inTab = false) else NotFound(appNav)
            }
            composable(
                "task/{sid}/{day}/{taskId}",
                arguments = listOf(navArgument("day") { type = NavType.IntType }),
            ) { e ->
                val sid = e.arguments?.getString("sid").orEmpty()
                val day = e.arguments?.getInt("day") ?: 1
                val taskId = e.arguments?.getString("taskId").orEmpty()
                val close = { if (nav.currentBackStackEntry?.id == e.id) nav.popBackStack() }
                if (Content.byId.containsKey(sid)) TaskHost(sid, day, taskId, onClose = { close() }) else NotFound(appNav)
            }
            composable(
                "charreview/{sid}?day={day}",
                arguments = listOf(navArgument("day") { type = NavType.IntType; defaultValue = 0 }),
            ) { e ->
                val s = Content.byId[e.arguments?.getString("sid").orEmpty()]
                val day = remember(s) { (e.arguments?.getInt("day") ?: 0).takeIf { it in 1..7 } ?: s?.let { Plan.currentDay(it) } ?: 1 }
                if (s == null) NotFound(appNav) else Column(Modifier.fillMaxSize()) {
                    TopAppBar(
                        title = { Text("Mặt chữ · Tuần ${s.no}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        navigationIcon = { BackGlyph { appNav.back() } },
                    )
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        CharReview(s, Modifier.fillMaxSize(), onWritten = { ch ->
                            val ds = Store.day(s.id, day)
                            if (ds.chars[ch] != true) { ds.chars[ch] = true; Store.changed() }
                        })
                    }
                }
            }
        }
    }
}

/** Nút quay lại (mũi tên) trên thanh tiêu đề */
@Composable
internal fun BackGlyph(onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text("←", fontSize = 22.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun NotFound(nav: AppNav) {
    BackHandler { nav.back() }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Không tìm thấy nội dung này.", style = MaterialTheme.typography.titleMedium)
        Muted("Có thể dữ liệu giáo trình đã thay đổi.")
        TextButton(onClick = { nav.back() }) { Text("← Quay lại") }
    }
}
