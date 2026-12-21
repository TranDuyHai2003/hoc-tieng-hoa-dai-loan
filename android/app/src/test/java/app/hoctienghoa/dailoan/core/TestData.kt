package app.hoctienghoa.dailoan.core

import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Decomp
import app.hoctienghoa.dailoan.data.Phase
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.data.Tips
import app.hoctienghoa.dailoan.state.AppState
import app.hoctienghoa.dailoan.state.Store
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Nạp giáo trình từ src/main/assets/content (không cần Android) và đặt vào Content/Store bằng reflection,
 * giống Content.load (không sửa Content.kt).
 */
object TestData {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private var loaded = false

    private fun dir(): File = listOf("src/main/assets/content", "app/src/main/assets/content", "android/app/src/main/assets/content")
        .map { File(it) }.first { File(it, "course.json").exists() }

    private fun set(obj: Any, name: String, v: Any) {
        val f = obj::class.java.getDeclaredField(name); f.isAccessible = true; f.set(obj, v)
    }

    @Synchronized fun load() {
        if (loaded) return
        val d = dir()
        fun read(n: String) = File(d, n).readText(Charsets.UTF_8)
        val phases: List<Phase> = json.decodeFromString(read("course.json"))
        val list = ArrayList<Session>()
        phases.forEach { ph -> ph.sessions.forEachIndexed { i, s -> s.phaseId = ph.id; s.phaseShort = ph.short; s.index = list.size; s.no = i + 1; list += s } }
        set(Content, "phases", phases)
        set(Content, "sessions", list)
        set(Content, "byId", list.associateBy { it.id })
        set(Content, "plan", json.decodeFromString<app.hoctienghoa.dailoan.data.Plan>(read("plan.json")))
        set(Content, "tips", json.decodeFromString<Tips>(read("tips.json")))
        set(Content, "decomp", json.decodeFromString<Decomp>(read("decomp.json")))
        val cm = HashMap<String, String>()
        read("charmap.txt").split(';').forEach { grp ->
            val i = grp.indexOf(':'); if (i < 0) return@forEach
            val pin = grp.substring(0, i); val chars = grp.substring(i + 1)
            var k = 0; while (k < chars.length) { val cp = chars.codePointAt(k); val n = Character.charCount(cp); cm[chars.substring(k, k + n)] = pin; k += n }
        }
        list.forEach { s ->
            val items = s.vocab.map { it.h to it.p } + s.sentences.map { it.h to it.p } + (s.reading?.text ?: emptyList()).map { it.h to it.p } + s.dialog.map { it.h to it.p }
            items.forEach { (h, p) ->
                val chars = Content.hanChars(h); val syl = p.trim().split(Regex("[\\s'-]+")).filter { it.isNotEmpty() }
                if (chars.size == syl.size) chars.forEachIndexed { i, c -> if (!cm.containsKey(c)) cm[c] = syl[i] }
            }
        }
        set(Content, "charmap", cm)
        set(Content, "allVocab", list.flatMap { s -> s.vocab.map { it to s.id } })
        resetState()
        loaded = true
    }

    /** Trạng thái người học mới; file lưu là file tạm */
    fun resetState() {
        val dir = kotlin.io.path.createTempDirectory("hoctienghoa-test").toFile().apply { deleteOnExit() }
        set(Store, "file", File(dir, "state.json"))
        set(Store, "s", AppState())
    }
}
