package app.hoctienghoa.dailoan.state

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Calendar

/**
 * Kho trạng thái duy nhất. Đọc: Store.s (có thể sửa trực tiếp). Sau khi sửa gọi Store.changed().
 * Trong Compose: `val rev by Store.rev.collectAsState()` rồi đọc Store.s; mỗi lần changed() rev tăng → vẽ lại.
 */
object Store {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var saveJob: Job? = null
    private lateinit var file: File
    lateinit var s: AppState; private set
    private val _rev = MutableStateFlow(0)
    val rev: StateFlow<Int> = _rev

    fun load(ctx: Context) {
        if (::s.isInitialized) return
        file = File(ctx.filesDir, "state.json")
        s = runCatching { json.decodeFromString<AppState>(file.readText()) }.getOrNull()
            ?: runCatching { json.decodeFromString<AppState>(File(ctx.filesDir, "state.json.bak").readText()) }.getOrNull()
            ?: AppState()
    }

    /** Báo đã sửa trạng thái: vẽ lại giao diện và lưu (gộp nhiều lần sửa trong 400 ms) */
    fun changed() {
        _rev.value = _rev.value + 1
        saveJob?.cancel()
        saveJob = scope.launch { delay(400); saveNow() }
    }

    @Synchronized fun saveNow() {
        val text = json.encodeToString(AppState.serializer(), s)
        val tmp = File(file.parentFile, "state.json.tmp")
        tmp.writeText(text)
        if (file.exists()) file.copyTo(File(file.parentFile, "state.json.bak"), overwrite = true)
        tmp.renameTo(file)
    }

    fun exportJson(): String = json.encodeToString(AppState.serializer(), s)
    fun importJson(text: String) { s = json.decodeFromString(AppState.serializer(), text); changed() }
    fun reset() { s = AppState(); changed() }

    /* ---- tiện ích ---- */
    fun sess(id: String): SessionState = s.sessions.getOrPut(id) { SessionState() }
    fun day(sid: String, d: Int): DayState = sess(sid).days.getOrPut(d) { DayState() }

    fun today(t: Long = System.currentTimeMillis()): String {
        val c = Calendar.getInstance().apply { timeInMillis = t }
        return "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}-${c.get(Calendar.DAY_OF_MONTH)}"
    }
    /** Ghi nhận có học hôm nay và cộng điểm kinh nghiệm */
    fun logActivity(xp: Int = 0) {
        val t = today(); s.log[t] = 1
        if (xp > 0) s.xp[t] = (s.xp[t] ?: 0) + xp
        changed()
    }
    fun xpToday(): Int = s.xp[today()] ?: 0
    fun streak(): Int {
        var n = 0; var t = System.currentTimeMillis()
        if (s.log[today(t)] == null) t -= 86_400_000L
        while (s.log[today(t)] != null) { n++; t -= 86_400_000L }
        return n
    }
}
