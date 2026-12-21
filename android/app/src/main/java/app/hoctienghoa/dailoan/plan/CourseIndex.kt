package app.hoctienghoa.dailoan.plan

import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session

/* [Agent A] Chỉ mục dựng từ giáo trình (giống các bảng của app.js): chữ mới mỗi tuần (NEW_CHARS), nơi chữ xuất hiện lần đầu (CHAR_FIRST),
   pinyin/Hán Việt của từng chữ (CHAR_PY, CHAR_HV), kho từ để tách câu (WORDSET). Dựng lười, dựng lại nếu Content nạp lại. */

/** Chữ xuất hiện lần đầu ở tuần sid, trong từ word (nghĩa vi) */
data class CharFirst(val sid: String, val word: String, val vi: String)

class CourseIndex private constructor(sessions: List<Session>) {
    /** sid → chữ mới phần A (nửa đầu từ vựng) và phần B */
    val newChars: Map<String, Pair<List<String>, List<String>>>
    val charFirst: Map<String, CharFirst>
    val charPy: Map<String, String>
    val charHv: Map<String, String>
    val wordSet: Set<String>

    init {
        val nc = HashMap<String, Pair<List<String>, List<String>>>()
        val first = HashMap<String, CharFirst>(); val py = HashMap<String, String>(); val hvm = HashMap<String, String>()
        val splitRe = Regex("[\\s/(]")
        val slashParen = Regex("[/()]")
        sessions.forEach { s ->
            val half = (s.vocab.size + 1) / 2
            val a = ArrayList<String>(); val b = ArrayList<String>()
            s.vocab.forEachIndexed { i, v ->
                val chars = Pinyin.hanChars(v.h.split(splitRe)[0])
                val hv = v.hv.trim().split(Regex("\\s+"))
                val syl = Pinyin.split(v.p)
                if (syl.size == chars.size) chars.forEachIndexed { k, c -> if (c !in py) py[c] = syl[k] }
                if (hv.size == chars.size) chars.forEachIndexed { k, c -> if (c !in hvm && hv[k].isNotEmpty() && !slashParen.containsMatchIn(hv[k])) hvm[c] = hv[k].lowercase() }
                chars.forEach { c -> if (c !in first) { first[c] = CharFirst(s.id, v.h, v.vi); (if (i < half) a else b) += c } }
            }
            nc[s.id] = a to b
        }
        newChars = nc; charFirst = first; charPy = py; charHv = hvm

        val ws = HashSet<String>()
        val wRe = Regex("[\\s/(（]")
        sessions.forEach { s -> s.vocab.forEach { v -> v.h.split(wRe).forEach { w -> val h = Pinyin.hanChars(w).joinToString(""); if (h.length in 2..4 && h == w) ws += h } } }
        ws += listOf("什麼", "怎麼", "為什麼", "哪裡", "這裡", "那裡", "這個", "那個", "我們", "你們", "他們", "可以", "已經", "因為", "所以", "但是", "還是", "或是", "如果", "一起", "一點", "一下", "一些", "多少", "時候", "的時候", "以後", "以前", "現在", "今天", "明天", "昨天", "每天", "非常", "比較", "應該", "需要", "知道", "喜歡", "覺得", "先生", "小姐", "不要", "沒有", "不是", "對不起", "謝謝", "請問")
        wordSet = ws
    }

    /** Chữ mới của tuần: part 'A', 'B', hoặc ký tự khác = cả tuần */
    fun newCharsOf(sid: String, part: Char = ' '): List<String> {
        val p = newChars[sid] ?: return emptyList()
        return when (part) { 'A' -> p.first; 'B' -> p.second; else -> p.first + p.second }
    }

    companion object {
        @Volatile private var cache: Pair<List<Session>, CourseIndex>? = null
        fun get(): CourseIndex {
            val sessions = Content.sessions
            cache?.let { if (it.first === sessions) return it.second }
            return CourseIndex(sessions).also { cache = sessions to it }
        }
    }
}
