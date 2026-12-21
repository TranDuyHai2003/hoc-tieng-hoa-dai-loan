package app.hoctienghoa.dailoan.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/* ===== Nội dung giáo trình, xuất từ các file .js trong thư mục app bằng tools/export_android.js (thư mục assets/content) ===== */

@Serializable data class Theory(val t: String, val b: String)
@Serializable data class Vocab(val h: String, val p: String, val vi: String, val hv: String = "", val note: String = "") {
    /** Chữ chính của từ (bỏ phần "/ ..." hoặc "(...)") */
    val word: String get() = h.split(' ', '/', '(', '（').first()
}
@Serializable data class Sentence(val h: String, val p: String, val vi: String, val note: String = "")
@Serializable data class DialogLine(val who: String, val h: String, val p: String, val vi: String)
@Serializable data class ReadingLine(val h: String, val p: String, val vi: String)
@Serializable data class Reading(val title: String, val text: List<ReadingLine>)
@Serializable data class DrillSlot(val h: String, val p: String, val vi: String)
/** pattern chứa "{}" (nhiều chỗ trống thì slot.h/slot.p tách bằng '，', slot.vi tách bằng ', '); vi chứa "___" */
@Serializable data class Drill(val pattern: String, val py: String, val vi: String, val slots: List<DrillSlot>)
@Serializable data class Radical(val r: String, val p: String, val hv: String, val vi: String, val ex: String)

@Serializable
data class Session(
    val id: String, val title: String, val mins: Int = 30, val goal: String = "", val focus: String = "",
    val theory: List<Theory> = emptyList(), val vocab: List<Vocab> = emptyList(), val sentences: List<Sentence> = emptyList(),
    val dialog: List<DialogLine> = emptyList(), val dialog2: List<DialogLine> = emptyList(), val reading: Reading? = null,
    val drills: List<Drill> = emptyList(), val radicals: List<Radical> = emptyList(),
    val selfUse: String = "", val toneDrill: Boolean = false, val milestone: Boolean = false,
) {
    /* Gán sau khi nạp */
    @kotlinx.serialization.Transient var phaseId: String = ""
    @kotlinx.serialization.Transient var phaseShort: String = ""
    @kotlinx.serialization.Transient var index: Int = 0   // vị trí trong toàn khoá (0..48)
    @kotlinx.serialization.Transient var no: Int = 0      // số tuần trong giai đoạn (1..)
}

@Serializable data class Phase(val id: String, val short: String, val title: String, val desc: String, val sessions: List<Session>)

/* Lộ trình (roadmap.js) */
@Serializable data class Unit(val t: String, val weeks: Int = 1, val s: List<String> = emptyList(), val book: String = "", val note: String = "", val extra: String = "")
@Serializable data class PlanPhase(val id: String, val weeks: Int, val hours: Int, val level: String, val words: String, val textbook: String, val milestone: String = "", val units: List<Unit>)
@Serializable data class Plan(val weeklyHours: Double = 3.5, val week: List<List<String>>, val phases: List<PlanPhase>)

/* Mẹo (tips.js) */
@Serializable data class TipSection(val t: String, val rows: List<List<String>>)
@Serializable data class TitledText(val t: String, val b: String)
@Serializable data class HanViet(val intro: String, val initials: List<List<String>>, val finals: List<List<String>>, val tones: List<List<String>>, val falseFriends: List<List<String>>)
@Serializable data class TaiwanTips(val intro: String, val words: List<List<String>>, val manners: List<String>)
@Serializable
data class Tips(
    val pron: List<TipSection>, val pairs: List<List<String>>, /* [chữ1, pinyin1, chữ2, pinyin2, ghi chú] */
    val hanviet: HanViet, val taiwan: TaiwanTips, val study: List<TitledText>, val daily: List<String>, val week: Map<String, String> = emptyMap(),
)

/* Phân tích mặt chữ (chardecomp.js): radicals {bộ: [HV, nghĩa, biến thể]}, components {thành phần: [HV, nghĩa, pinyin]},
   chars {chữ: [bộ thủ, "a+b*" (* = phần gợi âm), gợi ý nhớ]} */
@Serializable data class Decomp(val radicals: Map<String, List<String>>, val components: Map<String, List<String>>, val chars: Map<String, List<String>>)

object Content {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    lateinit var phases: List<Phase>; private set
    lateinit var sessions: List<Session>; private set
    lateinit var byId: Map<String, Session>; private set
    lateinit var plan: Plan; private set
    lateinit var tips: Tips; private set
    lateinit var decomp: Decomp; private set
    /** chữ → pinyin số thanh (ưu tiên cách đọc trong giáo trình) */
    lateinit var charmap: Map<String, String>; private set
    /** Từ vựng toàn khoá kèm id tuần */
    lateinit var allVocab: List<Pair<Vocab, String>>; private set
    @Volatile private var loaded = false

    fun load(ctx: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            fun read(name: String) = ctx.assets.open("content/$name").bufferedReader(Charsets.UTF_8).use { it.readText() }
            phases = json.decodeFromString(read("course.json"))
            val list = ArrayList<Session>()
            phases.forEach { ph -> ph.sessions.forEachIndexed { i, s -> s.phaseId = ph.id; s.phaseShort = ph.short; s.index = list.size; s.no = i + 1; list += s } }
            sessions = list; byId = list.associateBy { it.id }
            plan = json.decodeFromString(read("plan.json"))
            tips = json.decodeFromString(read("tips.json"))
            decomp = json.decodeFromString(read("decomp.json"))
            val cm = HashMap<String, String>(24000)
            read("charmap.txt").split(';').forEach { grp ->
                val i = grp.indexOf(':'); if (i < 0) return@forEach
                val pin = grp.substring(0, i); val chars = grp.substring(i + 1)
                var k = 0; while (k < chars.length) { val cp = chars.codePointAt(k); val n = Character.charCount(cp); cm[chars.substring(k, k + n)] = pin; k += n }
            }
            /* như bản web: cách đọc trong giáo trình chỉ điền khi bảng chưa có */
            sessions.forEach { s ->
                val items = s.vocab.map { it.h to it.p } + s.sentences.map { it.h to it.p } + (s.reading?.text ?: emptyList()).map { it.h to it.p } + s.dialog.map { it.h to it.p }
                items.forEach { (h, p) ->
                    val chars = hanChars(h); val syl = p.trim().split(Regex("[\\s'-]+")).filter { it.isNotEmpty() }
                    if (chars.size == syl.size) chars.forEachIndexed { i, c -> if (!cm.containsKey(c)) cm[c] = syl[i] }
                }
            }
            charmap = cm
            allVocab = sessions.flatMap { s -> s.vocab.map { it to s.id } }
            loaded = true
        }
    }

    /** Các chữ Hán (bỏ dấu câu), tách theo code point */
    fun hanChars(s: String): List<String> {
        val out = ArrayList<String>(); var i = 0
        while (i < s.length) { val cp = s.codePointAt(i); val n = Character.charCount(cp); if (cp == 0x3007 || cp in 0x3400..0x9FFF || cp in 0x20000..0x2FFFF || cp in 0xF900..0xFAFF) out += s.substring(i, i + n); i += n }
        return out
    }
}

/** Một câu/từ để nghe, nhại, chấm điểm (key dùng để lưu điểm, giống bản web: v0, s1, d2, e3, x0_1, r4) */
@Serializable
data class PracticeItem(val key: String, val hanzi: String, val pinyin: String, val vi: String = "", val who: String = "", val note: String = "", val hv: String = "")

@Suppress("unused") private typealias Raw = JsonElement
