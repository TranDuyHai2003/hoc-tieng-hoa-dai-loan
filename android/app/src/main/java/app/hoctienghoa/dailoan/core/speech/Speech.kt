package app.hoctienghoa.dailoan.core.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import app.hoctienghoa.dailoan.core.audio.ModelCurve
import app.hoctienghoa.dailoan.core.audio.PitchPoint
import app.hoctienghoa.dailoan.core.audio.PitchTracker
import app.hoctienghoa.dailoan.core.audio.Wav
import app.hoctienghoa.dailoan.state.Settings
import app.hoctienghoa.dailoan.state.Store
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/* [Agent B] Giọng đọc (TextToSpeech zh-TW), nhận dạng giọng nói (SpeechRecognizer, ưu tiên nhận dạng ngay trên máy), đường cao độ mẫu từ TTS. */

private fun settings(): Settings = try { Store.s.settings } catch (_: Throwable) { Settings() }

private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
private fun onMain(f: () -> Unit) { if (Looper.myLooper() == Looper.getMainLooper()) f() else mainHandler.post(f) }

/** Giọng Quan thoại (bỏ giọng Quảng Đông yue / zh-HK / zh-MO) */
private fun isMandarin(v: Voice): Boolean {
    val l = v.locale ?: return false
    val lang = l.language.lowercase(); val c = l.country.uppercase()
    return (lang == "zh" || lang == "cmn") && c != "HK" && c != "MO" && !v.name.lowercase().contains("yue")
}

private fun notInstalled(v: Voice) = v.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true

/** Điểm ưu tiên giọng: zh-TW > zh-CN, chạy offline, chất lượng cao, đã cài */
private fun voiceScore(v: Voice): Int {
    var s = 0
    val c = v.locale?.country?.uppercase()
    if (c == "TW") s += 100 else if (c == "CN") s += 40
    if (!v.isNetworkConnectionRequired) s += 50
    s += v.quality / 50 // QUALITY_HIGH 400 → 8, VERY_HIGH 500 → 10
    if (notInstalled(v)) s -= 1000
    return s
}

/**
 * Giọng đọc tiếng Hoa (zh-TW, dự phòng zh-CN, zh). Dùng hai phiên TextToSpeech: một để đọc, một (tạo khi cần) để
 * synthesizeToFile, nên bấm "nghe" không làm hỏng việc tạo đường cao độ mẫu đang chạy.
 */
class Tts(private val ctx: Context) {
    private val _ready = MutableStateFlow(false)
    /** true khi máy đọc đã khởi tạo xong (kể cả khi không có tiếng Hoa: xem hasChinese()) */
    val ready: StateFlow<Boolean> get() = _ready
    private val _failed = MutableStateFlow(false)
    private val ids = AtomicInteger()
    private val speaker = Eng { ok -> _failed.value = !ok; _ready.value = ok }
    private var synth: Eng? = null

    /** Một phiên TextToSpeech, tự chọn ngôn ngữ/giọng theo cài đặt */
    private inner class Eng(val onReady: (Boolean) -> Unit) {
        @Volatile var tts: TextToSpeech? = null
        @Volatile var initDone = false
        @Volatile var ok = false
        @Volatile var langOk = false
        @Volatile var voices: List<Voice> = emptyList()
        var applied: String? = null
        val pending = ArrayList<() -> Unit>()
        val callbacks = ConcurrentHashMap<String, (Boolean) -> Unit>()

        init { onMain { tts = TextToSpeech(ctx.applicationContext) { st -> onMain { init(st) } } } }

        private fun init(status: Int) {
            val e = tts
            if (status == TextToSpeech.SUCCESS && e != null) {
                e.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {}
                    override fun onDone(id: String?) { finish(id, true) }
                    @Deprecated("Deprecated in Java") override fun onError(id: String?) { finish(id, false) }
                    override fun onError(id: String?, code: Int) { finish(id, false) }
                    override fun onStop(id: String?, interrupted: Boolean) { finish(id, false) }
                })
                for (loc in listOf(Locale.TAIWAN, Locale.CHINA, Locale.CHINESE)) {
                    val r = try { e.setLanguage(loc) } catch (_: Exception) { TextToSpeech.LANG_NOT_SUPPORTED }
                    if (r >= TextToSpeech.LANG_AVAILABLE) { langOk = true; break }
                }
                voices = try { e.voices?.filter(::isMandarin).orEmpty() } catch (_: Exception) { emptyList() }
                if (voices.any { !notInstalled(it) }) langOk = true
                ok = true
                apply(false)
            }
            initDone = true
            onReady(ok)
            val p = pending.toList(); pending.clear(); p.forEach { it() }
        }

        private fun finish(id: String?, success: Boolean) { if (id != null) callbacks.remove(id)?.invoke(success) }

        fun bestVoice(): Voice? {
            val want = settings().voice
            return voices.firstOrNull { it.name == want && want.isNotEmpty() } ?: voices.maxByOrNull(::voiceScore)?.takeIf { !notInstalled(it) }
        }

        /** Áp giọng và tốc độ theo cài đặt hiện tại (main thread) */
        fun apply(slow: Boolean) {
            val e = tts ?: return
            val v = bestVoice()
            if (v != null && v.name != applied) { if (try { e.setVoice(v) } catch (_: Exception) { TextToSpeech.ERROR } == TextToSpeech.SUCCESS) applied = v.name }
            val s = settings()
            e.setSpeechRate((if (slow) s.slowRate else s.rate).coerceIn(0.1f, 3f))
            e.setPitch(1f)
        }

        /** Chạy f trên main thread sau khi khởi tạo xong */
        fun whenInit(f: () -> Unit) = onMain { if (initDone) f() else pending.add(f) }
    }

    /** Chờ tối đa timeoutMs cho máy đọc sẵn sàng; false nếu lỗi/không có */
    suspend fun awaitReady(timeoutMs: Long = 5000): Boolean {
        if (_ready.value) return true
        return withTimeoutOrNull(timeoutMs) { _ready.first { it } } ?: false
    }

    /** true nếu có giọng tiếng Hoa (ưu tiên zh-TW) */
    fun hasChinese(): Boolean = _ready.value && speaker.langOk

    /** Tên các giọng Quan thoại có trên máy, zh-TW và giọng chạy offline xếp trước */
    fun voiceNames(): List<String> = speaker.voices.sortedByDescending(::voiceScore).map { it.name }

    /** Mô tả ngắn một giọng (vd "zh-TW · offline · chưa tải") để hiện trong cài đặt; null nếu không thấy */
    fun voiceLabel(name: String): String? = speaker.voices.firstOrNull { it.name == name }?.let { v ->
        listOfNotNull(v.locale?.toLanguageTag(), if (v.isNetworkConnectionRequired) "cần mạng" else "offline", if (notInstalled(v)) "chưa tải" else null).joinToString(" · ")
    }

    /** Tên giọng đang dùng (theo cài đặt, hoặc giọng tốt nhất); dùng làm khóa đệm */
    fun currentVoiceName(): String = speaker.bestVoice()?.name ?: settings().voice.ifEmpty { "default" }

    /** Đọc (ngắt câu đang đọc). onDone gọi trên main thread khi đọc xong, bị ngắt hoặc lỗi (kể cả khi không có TTS) */
    fun speak(text: String, slow: Boolean = false, onDone: (() -> Unit)? = null) {
        speaker.whenInit {
            val e = speaker.tts
            if (e == null || !speaker.ok || text.isBlank()) { onDone?.let { mainHandler.post(it) }; return@whenInit }
            speaker.apply(slow)
            val id = "s" + ids.incrementAndGet()
            if (onDone != null) speaker.callbacks[id] = { _ -> mainHandler.post(onDone) }
            val r = try { e.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) } catch (_: Exception) { TextToSpeech.ERROR }
            if (r != TextToSpeech.SUCCESS) speaker.callbacks.remove(id)?.invoke(false)
        }
    }

    fun stop() { onMain { try { speaker.tts?.stop() } catch (_: Exception) { } } }

    fun isSpeaking(): Boolean = try { speaker.tts?.isSpeaking == true } catch (_: Exception) { false }

    /**
     * Đọc ra file WAV (để đo cao độ mẫu); null nếu lỗi. Tệp mới trong cacheDir/tts/, người gọi xóa khi dùng xong.
     * Dùng phiên TTS riêng nên không bị speak() ngắt.
     */
    suspend fun synthesizeToFile(text: String, slow: Boolean = false): File? {
        if (text.isBlank() || !awaitReady() || !hasChinese()) return null
        val eng = withContext(Dispatchers.Main) { synth ?: Eng { }.also { synth = it } }
        val inited = CompletableDeferred<Boolean>()
        eng.whenInit { inited.complete(eng.ok) }
        if (withTimeoutOrNull(5000) { inited.await() } != true) return null
        val dir = File(ctx.cacheDir, "tts").apply { mkdirs() }
        val id = "f" + ids.incrementAndGet()
        val f = File(dir, "$id.wav")
        val done = CompletableDeferred<Boolean>()
        eng.callbacks[id] = { ok -> done.complete(ok) }
        val r = withContext(Dispatchers.Main) {
            eng.apply(slow)
            try { eng.tts?.synthesizeToFile(text, Bundle(), f, id) ?: TextToSpeech.ERROR } catch (_: Exception) { TextToSpeech.ERROR }
        }
        if (r != TextToSpeech.SUCCESS) { eng.callbacks.remove(id); f.delete(); return null }
        val ok = withTimeoutOrNull(20000) { done.await() } ?: false
        eng.callbacks.remove(id)
        return if (ok && f.length() > 44) f else { f.delete(); null }
    }

    fun shutdown() {
        onMain {
            for (e in listOfNotNull(speaker, synth)) { try { e.tts?.stop(); e.tts?.shutdown() } catch (_: Exception) { }; e.tts = null; e.ok = false }
            synth = null
            _ready.value = false
        }
    }
}

sealed interface SrEvent {
    data object Ready : SrEvent
    data object Sound : SrEvent
    data class Partial(val text: String) : SrEvent
    data class Result(val alts: List<String>) : SrEvent
    /** Không nghe ra gì (đã tự thử lại mà vẫn im lặng) */
    data object NoSpeech : SrEvent
    data class Error(val message: String) : SrEvent
}

/**
 * Nhận dạng giọng nói zh-TW. Ưu tiên nhận dạng ngay trên máy (API 31+, khi settings.preferOfflineAsr) nếu có,
 * nếu máy báo không hỗ trợ zh-TW thì tự chuyển sang bộ nhận dạng mặc định. Mọi lệnh/sự kiện trên main thread.
 */
class Recognizer(private val ctx: Context) {
    private var sr: SpeechRecognizer? = null
    private var session = 0
    private var onDeviceBroken = false
    /** Bộ mặc định báo thiếu gói offline zh-TW khi xin "ưu tiên offline" → các lần sau nghe qua mạng */
    private var offlineBroken = false
    private var stopRequested = false

    fun isAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(ctx) || (Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx))

    /** Có bộ nhận dạng chạy trên máy (không cần mạng) */
    fun hasOnDevice(): Boolean = Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)

    /**
     * Nghe một lần (tự nghe lại khi im lặng tới ~12 s). Sự kiện gửi trên main thread; kết thúc bằng đúng một trong
     * Result / NoSpeech / Error. Gọi lại ngay được (kể cả ngay sau NoSpeech): phiên cũ bị hủy, tạo bộ nhận dạng mới.
     */
    fun start(onEvent: (SrEvent) -> Unit) {
        onMain {
            destroy()
            val s = ++session
            stopRequested = false
            Run(s, onEvent, SystemClock.elapsedRealtime()).listen()
        }
    }

    /** Chốt sớm (bấm "Xong") */
    fun stop() { onMain { stopRequested = true; try { sr?.stopListening() } catch (_: Exception) { } } }

    /** Hủy, không gửi thêm sự kiện */
    fun cancel() { onMain { session++; destroy() } }

    private fun destroy() {
        val r = sr; sr = null
        if (r != null) { try { r.cancel() } catch (_: Exception) { }; try { r.destroy() } catch (_: Exception) { } }
    }

    private fun create(): Pair<SpeechRecognizer, Boolean>? {
        val wantOnDevice = settings().preferOfflineAsr && !onDeviceBroken && Build.VERSION.SDK_INT >= 31 &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)
        return try {
            if (wantOnDevice) SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx) to true
            else if (SpeechRecognizer.isRecognitionAvailable(ctx)) SpeechRecognizer.createSpeechRecognizer(ctx) to false
            else null
        } catch (_: Exception) { null }
    }

    private fun intent(onDevice: Boolean) = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-TW")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "zh-TW")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, ctx.packageName)
        if (onDevice || (settings().preferOfflineAsr && !offlineBroken)) putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        // người học nói chậm, hay ngập ngừng: chờ im lâu hơn mới chốt
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 2000L)
    }

    /** Một lần start(): có thể gồm nhiều lần nghe (nghe lại khi im lặng) */
    private inner class Run(val s: Int, val onEvent: (SrEvent) -> Unit, val t0: Long) {
        var readySent = false; var heard = false; var busyRetries = 0; var onDevice = false; var finished = false

        fun alive() = s == session && !finished
        fun emit(e: SrEvent) { if (!alive()) return; if (e is SrEvent.Result || e is SrEvent.NoSpeech || e is SrEvent.Error) { finished = true; destroy() }; onEvent(e) }

        fun listen() {
            if (!alive()) return
            destroy()
            val c = create() ?: return emit(SrEvent.Error("Máy chưa có dịch vụ nhận dạng giọng nói. Cài ứng dụng Google (hoặc Speech Services by Google) rồi thử lại."))
            val (r, od) = c; sr = r; onDevice = od
            r.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { if (!readySent) { readySent = true; emit(SrEvent.Ready) } }
                override fun onBeginningOfSpeech() { heard = true; emit(SrEvent.Sound) }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(b: Bundle?) {
                    val t = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
                    if (!t.isNullOrEmpty()) { heard = true; emit(SrEvent.Partial(t)) }
                }
                override fun onResults(b: Bundle?) {
                    val alts = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
                    if (alts.isEmpty()) onErr(SpeechRecognizer.ERROR_NO_MATCH) else emit(SrEvent.Result(alts))
                }
                override fun onError(error: Int) { onErr(error) }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            try { r.startListening(intent(od)) } catch (e: Exception) { emit(SrEvent.Error("Không bật được nhận dạng giọng nói: ${e.message ?: "lỗi"}")) }
        }

        fun onErr(code: Int) {
            if (!alive()) return
            when (code) {
                // 12 LANGUAGE_NOT_SUPPORTED, 13 LANGUAGE_UNAVAILABLE: bộ trên máy chưa có zh-TW → dùng bộ mặc định
                // bộ mặc định được xin "ưu tiên offline" mà chưa có gói → bỏ yêu cầu đó, nghe lại qua mạng
                12, 13 -> if (onDevice) { onDeviceBroken = true; mainHandler.post { listen() } }
                else if (settings().preferOfflineAsr && !offlineBroken) { offlineBroken = true; mainHandler.post { listen() } }
                else emit(SrEvent.Error(
                    "Bộ nhận dạng giọng nói của máy chưa hỗ trợ tiếng Trung (Đài Loan). Kiểm tra mạng, hoặc cài/cập nhật ứng dụng Google rồi thử lại."))
                SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                    if (!heard && !stopRequested && SystemClock.elapsedRealtime() - t0 < 12000) mainHandler.postDelayed({ listen() }, 150)
                    else emit(SrEvent.NoSpeech)
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                    if (busyRetries++ < 2) { destroy(); mainHandler.postDelayed({ listen() }, 400) }
                    else emit(SrEvent.Error("Bộ nhận dạng đang bận. Đợi vài giây rồi thử lại."))
                SpeechRecognizer.ERROR_CLIENT -> if (stopRequested) emit(SrEvent.NoSpeech) else emit(SrEvent.Error("Nhận dạng giọng nói bị gián đoạn. Thử lại."))
                else -> emit(SrEvent.Error(errorMessage(code)))
            }
        }
    }

    companion object {
        /** Lời báo lỗi tiếng Việt cho mã lỗi SpeechRecognizer */
        fun errorMessage(code: Int): String = when (code) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Chưa cho phép dùng micro. Vào Cài đặt → Ứng dụng → quyền Micro để bật."
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Không có mạng để nhận dạng giọng nói. Bật mạng, hoặc tải gói nhận dạng tiếng Trung (Đài Loan) để dùng ngoại tuyến."
            SpeechRecognizer.ERROR_AUDIO -> "Lỗi micro (có thể ứng dụng khác đang dùng micro). Thử lại."
            SpeechRecognizer.ERROR_SERVER -> "Máy chủ nhận dạng giọng nói gặp lỗi. Thử lại sau."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Bộ nhận dạng đang bận. Đợi vài giây rồi thử lại."
            10 -> "Đã gửi quá nhiều yêu cầu nhận dạng. Đợi một lúc rồi thử lại."
            11 -> "Mất kết nối với dịch vụ nhận dạng giọng nói. Thử lại."
            12, 13 -> "Máy chưa có gói nhận dạng tiếng Trung (Đài Loan). Tải gói này trong cài đặt nhận dạng giọng nói, hoặc bật mạng."
            else -> "Lỗi nhận dạng giọng nói (mã $code). Thử lại."
        }
    }
}

@Serializable
private class CurveDto(val d: Float, val t: List<Float>, val s: List<Float?>)

/**
 * Lấy và lưu đệm đường cao độ mẫu của một câu do TTS đọc: synthesizeToFile → đọc WAV → YIN → làm mượt
 * (PitchTracker.modelCurve). Đệm trong bộ nhớ (LRU 64) và trên đĩa (filesDir/model_contours/<sha1>.json),
 * khóa theo câu + giọng + tốc độ.
 */
class ModelContourCache(private val ctx: Context, private val tts: Tts) {
    private val mem = object : LinkedHashMap<String, ModelCurve>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ModelCurve>?) = size > 64
    }
    private val lock = Mutex()
    private val dir by lazy { File(ctx.filesDir, "model_contours") }
    private val json = Json { ignoreUnknownKeys = true }

    /** null nếu không có TTS tiếng Hoa hoặc đo không ra cao độ. slow: dùng tốc độ đọc chậm */
    suspend fun get(text: String): ModelCurve? = get(text, false)

    suspend fun get(text: String, slow: Boolean): ModelCurve? {
        val t = text.trim(); if (t.isEmpty()) return null
        if (!tts.awaitReady() || !tts.hasChinese()) return null
        val s = settings()
        val key = sha1("$t|${tts.currentVoiceName()}|${if (slow) s.slowRate else s.rate}|v1")
        synchronized(mem) { mem[key] }?.let { return it }
        return lock.withLock {
            synchronized(mem) { mem[key] }?.let { return@withLock it }
            val f = File(dir, "$key.json")
            val disk = withContext(Dispatchers.IO) {
                if (!f.exists()) null else try {
                    val d = json.decodeFromString<CurveDto>(f.readText())
                    ModelCurve(d.t.indices.map { PitchPoint(d.t[it], d.s.getOrNull(it)) }, d.d)
                } catch (_: Exception) { null }
            }
            val curve = disk ?: run {
                val wav = tts.synthesizeToFile(t, slow) ?: return@withLock null
                val c = withContext(Dispatchers.Default) {
                    try { val (x, sr) = Wav.read(wav); PitchTracker.modelCurve(x, sr) } catch (_: Exception) { null } finally { wav.delete() }
                } ?: return@withLock null
                withContext(Dispatchers.IO) {
                    try {
                        dir.mkdirs()
                        f.writeText(json.encodeToString(CurveDto.serializer(), CurveDto(c.durationMs, c.points.map { it.tMs }, c.points.map { it.st })))
                    } catch (_: Exception) { }
                }
                c
            }
            synchronized(mem) { mem[key] = curve }
            curve
        }
    }

    private fun sha1(s: String): String = MessageDigest.getInstance("SHA-1").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
}
