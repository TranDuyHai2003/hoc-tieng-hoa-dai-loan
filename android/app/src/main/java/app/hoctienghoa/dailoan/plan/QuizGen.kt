package app.hoctienghoa.dailoan.plan

import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session
import kotlin.random.Random

/* [Agent A] Sinh câu hỏi: port makeQuiz, makeCharQuiz, makeOrderQuiz (tokenize, TIME_WORDS), runToneDrill, runPairDrill. */

/**
 * type: h2vi | vi2h | listen | py2h | typepy | radical | crad | cwhich | cphon | order
 * Hiển thị: promptBig (chữ Hán to) · promptText (câu hỏi / nghĩa tiếng Việt) · promptPinyin (pinyin số thanh) · autoSpeak (đọc ngay).
 * Trả lời: options + correct; typepy so P.normNum với answerPinyinNum; order: tokens (đúng), bank (thứ tự xáo), altAnswers (chuỗi khác cũng đúng).
 * Sau khi trả lời hiện ansH/ansP/ansVi, đọc ansH, và nút mở phân tích mặt chữ của panelWord (nếu có).
 * hint: dòng hướng dẫn phụ (chữ nhỏ, màu nhạt) · note: dòng phụ sau khi trả lời (ví dụ "Từ: 媽媽 · mẹ") · speakAfter: chữ đọc sau khi trả lời (rỗng = ansH).
 */
data class Question(
    val type: String,
    val promptBig: String = "", val promptText: String = "", val promptPinyin: String = "", val autoSpeak: String = "",
    val options: List<String> = emptyList(), val correct: Int = -1,
    val answerPinyinNum: String = "",
    val tokens: List<String> = emptyList(), val bank: List<Int> = emptyList(), val altAnswers: List<String> = emptyList(),
    val ansH: String, val ansP: String, val ansVi: String, val panelWord: String = "",
    val hint: String = "", val note: String = "", val speakAfter: String = "",
)
/** Câu nghe đoán thanh: chữ, pinyin số thanh, thanh đúng 1–4 */
data class ToneQ(val ch: String, val pinyin: String, val tone: Int)
/** Câu nghe phân biệt cặp âm: pair = [chữ1, pinyin1, chữ2, pinyin2, ghi chú]; side 0 hoặc 2 = chữ máy đọc */
data class PairQ(val pair: List<String>, val side: Int)

object QuizGen {
    /** Nguồn ngẫu nhiên (thay được trong kiểm thử) */
    var rnd: Random = Random.Default

    private fun <T> shuffle(a: List<T>): List<T> = a.shuffled(rnd)
    private fun <T> pick(a: List<T>, n: Int): List<T> = shuffle(a).take(maxOf(0, n))

    /* Phương án trắc nghiệm: chữ, pinyin, nghĩa */
    private data class It(val h: String, val p: String, val vi: String, val rad: Boolean = false)

    private val COMMON_RADS = "人口女子水火木土金日月心手足目言糸衣辵艸宀广門雨食馬鳥魚貝車刀力田竹米肉示石禾穴立耳虫見走足阜邑酉頁犬玉".map { it.toString() }
    val TIME_WORDS = setOf("今天", "明天", "昨天", "現在", "每天", "早上", "晚上", "下午", "上午", "中午", "週末", "今年", "明年", "去年", "最近", "後天", "前天", "以後", "以前", "剛才")

    /* ---- Bảng phân tích chữ (chardecomp) ---- */
    private fun rad(r: String): List<String>? = Content.decomp.radicals[r]
    private fun decompOk(c: String): Boolean = Content.decomp.chars[c]?.getOrNull(0)?.let { rad(it) } != null
    private fun radOf(c: String): String = Content.decomp.chars[c]!![0]
    private val radByVariant: Map<String, String> by lazy {
        val m = HashMap<String, String>()
        Content.decomp.radicals.forEach { (r, info) -> (info.getOrNull(2) ?: "").forEach { v -> val k = v.toString(); if (k !in m) m[k] = r } }
        m
    }
    private data class CompInfo(val hv: String, val vi: String, val py: String)
    private fun compInfo(ch: String): CompInfo {
        val cm = Content.charmap
        val base = if (rad(ch) != null) ch else radByVariant[ch]
        val r = base?.let { rad(it) }
        if (r != null) return CompInfo(r.getOrElse(0) { "" }, r.getOrElse(1) { "" }, cm[base] ?: "")
        val c = Content.decomp.components[ch]
        if (c != null) return CompInfo(c.getOrElse(0) { "" }, c.getOrElse(1) { "" }, c.getOrNull(2)?.takeIf { it.isNotEmpty() } ?: cm[ch] ?: "")
        return CompInfo("", "", cm[ch] ?: "")
    }
    private fun radLabelVi(r: String): String { val x = rad(r)!!; return "bộ " + x.getOrElse(0) { "" } + " (" + x.getOrElse(1) { "" } + ")" }

    /* ================= Kiểm tra từ vựng / nghe / tổng hợp / bộ thủ ================= */
    fun make(s: Session, mode: String, n: Int): List<Question> {
        if (mode == "chars") return makeCharQuiz(s, n)
        if (mode == "order") return makeOrderQuiz(s, n)
        val cm = Content.charmap
        val own = s.vocab.map { It(it.h, it.p, it.vi) }
        val rads = s.radicals.map { It(it.r.split(Regex("[\\s/(]"))[0], it.p, it.hv + " · " + it.vi, rad = true) }
        val pool = when (mode) { "rad" -> rads; "final" -> own + rads; else -> own }
        val others = Content.allVocab.filter { it.second != s.id }.map { It(it.first.h, it.first.p, it.first.vi) }
        return pick(pool, minOf(n, pool.size)).map { it ->
            val types = (if (it.rad) listOf("h2vi") else if (mode == "listen") listOf("listen") else listOf("h2vi", "vi2h", "listen", "py2h", "typepy")).toMutableList()
            var radChar: String? = null
            if (!it.rad && (mode == "final" || mode == "vocab") && s.index >= 8) {
                radChar = Pinyin.hanChars(it.h).firstOrNull { c -> decompOk(c) }
                if (radChar != null) types += "radical"
            }
            val type = types[rnd.nextInt(types.size)]
            if (type == "typepy") return@map Question(
                type = type, promptBig = it.h, promptText = it.vi,
                hint = "Gõ pinyin kèm số thanh, ví dụ ni3 hao3 (ü gõ là v). Tự nhớ ra âm đọc khó hơn chọn đáp án, nhưng nhớ lâu hơn nhiều.",
                answerPinyinNum = it.p, ansH = it.h, ansP = it.p, ansVi = it.vi, panelWord = it.h,
            )
            if (type == "radical") {
                val rc = radChar!!
                val rid = radOf(rc)
                fun mk(r: String) = It(r, cm[r] ?: "", radLabelVi(r))
                val good = mk(rid)
                val dis = pick(COMMON_RADS.filter { r -> r != rid && rad(r) != null }, 3).map { r -> mk(r) }
                val opts = shuffle(listOf(good) + dis)
                return@map Question(
                    type = type, promptBig = rc, promptText = "Chữ $rc (trong từ ${it.h}) thuộc bộ thủ nào?",
                    options = opts.map { o -> o.h + " · " + o.vi }, correct = opts.indexOf(good),
                    ansH = good.h, ansP = good.p, ansVi = good.vi, panelWord = it.h,
                    note = "Từ: ${it.h} · ${it.vi}", speakAfter = it.h,
                )
            }
            var distract = pick((if (it.rad) rads else own).filter { x -> x.h != it.h && x.vi != it.vi }, 3)
            if (distract.size < 3) distract = distract + pick(others.filter { x -> x.h != it.h }, 3 - distract.size)
            val opts = shuffle(listOf(it) + distract)
            val correct = opts.indexOf(it)
            val base = Question(type = type, options = emptyList(), correct = correct, ansH = it.h, ansP = it.p, ansVi = it.vi)
            when (type) {
                "h2vi" -> base.copy(promptBig = it.h, promptText = "Nghĩa là gì?", options = opts.map { o -> o.vi }, panelWord = it.h)
                "vi2h" -> base.copy(promptText = it.vi, hint = "Chữ nào?", options = opts.map { o -> o.h })
                "py2h" -> base.copy(promptPinyin = it.p, promptText = "Pinyin này là chữ nào?", options = opts.map { o -> o.h + " · " + o.vi }, panelWord = it.h)
                else -> base.copy(
                    autoSpeak = it.h, promptText = "Bạn nghe thấy từ nào?",
                    options = opts.map { o -> if (mode == "listen") o.vi else o.h + " · " + o.vi },
                )
            }
        }
    }

    /* ================= Kiểm tra mặt chữ ================= */
    internal fun charQuizPool(s: Session): List<String> {
        val idx = CourseIndex.get()
        val pool = idx.newCharsOf(s.id).filter { decompOk(it) }.toMutableList()
        if (pool.size < 8) s.vocab.forEach { v -> Pinyin.hanChars(v.h).forEach { c -> if (decompOk(c) && c !in pool) pool += c } }
        if (pool.size < 8 && s.index > 0) {
            val pr = Content.sessions[s.index - 1]
            idx.newCharsOf(pr.id).forEach { c -> if (decompOk(c) && c !in pool) pool += c }
        }
        return pool
    }
    fun charQuizPoolSize(s: Session): Int = charQuizPool(s).size

    private fun makeCharQuiz(s: Session, n0: Int): List<Question> {
        val idx = CourseIndex.get(); val cm = Content.charmap
        val pool = shuffle(charQuizPool(s))
        val qs = ArrayList<Question>()
        val learned = idx.charFirst.filter { (c, f) -> (Content.byId[f.sid]?.index ?: Int.MAX_VALUE) <= s.index && decompOk(c) }.keys.toList()
        fun radObj(r: String) = It(r, cm[r] ?: "", radLabelVi(r))
        var n = n0; var i = 0
        while (i < n && pool.isNotEmpty()) {
            val c = pool[i % pool.size]; i++
            val d = Content.decomp.chars[c]!!; val rid = d[0]; val f = idx.charFirst[c]
            val wordVi = if (f != null) "trong từ ${f.word} (${f.vi})" else ""
            val comps = d.getOrElse(1) { "" }.split('+').filter { it.isNotEmpty() }
            val ph = comps.firstOrNull { it.endsWith("*") }
            val types = if (rid == c) mutableListOf() else mutableListOf("crad", "cwhich")
            if (ph != null && comps.size >= 2 && compInfo(ph.removeSuffix("*")).hv.isNotEmpty()) { types += "cphon"; types += "cphon" }
            if (types.isEmpty()) { n++; if (n > 40) break; continue }
            val note = if (wordVi.isNotEmpty()) "Từ: $c · $wordVi" else ""
            when (types[rnd.nextInt(types.size)]) {
                "crad" -> {
                    val good = radObj(rid)
                    val opts = shuffle(listOf(good) + pick(COMMON_RADS.filter { it != rid && rad(it) != null }, 3).map { radObj(it) })
                    qs += Question(
                        type = "crad", promptBig = c, promptText = "Chữ $c thuộc bộ thủ nào?",
                        options = opts.map { it.h + " · " + it.vi }, correct = opts.indexOf(good),
                        ansH = good.h, ansP = good.p, ansVi = good.vi, panelWord = c, note = note, speakAfter = c,
                    )
                }
                "cwhich" -> {
                    val r = rad(rid)!!
                    val good = It(c, idx.charPy[c] ?: cm[c] ?: "", "bộ " + rid + " " + r.getOrElse(0) { "" } + " (" + r.getOrElse(1) { "" } + ")")
                    val others = pick(learned.filter { o -> radOf(o) != rid && o != c }, 3).map { o -> It(o, idx.charPy[o] ?: cm[o] ?: "", "") }
                    val opts = shuffle(listOf(good) + others)
                    qs += Question(
                        type = "cwhich", promptText = "Chữ nào thuộc bộ $rid ${r.getOrElse(0) { "" }}?", hint = "Nghĩa của bộ: " + r.getOrElse(1) { "" },
                        options = opts.map { it.h }, correct = opts.indexOf(good),
                        ansH = good.h, ansP = good.p, ansVi = good.vi, panelWord = c, note = note, speakAfter = c,
                    )
                }
                else -> {
                    fun mkc(x: String): It { val ci = compInfo(x); return It(x, ci.py, ci.hv + (if (ci.vi.isNotEmpty()) " (" + ci.vi + ")" else "")) }
                    val phc = ph!!.removeSuffix("*")
                    val good = mkc(phc)
                    val wrong = comps.filter { it != ph }.map { it.replace("*", "") }
                    val extra = pick(Content.decomp.components.keys.filter { x -> x != phc && x !in wrong && Content.decomp.components[x]?.getOrNull(0)?.isNotEmpty() == true }, 3 - minOf(3, wrong.size))
                    val opts = shuffle((listOf(good) + (wrong.take(3) + extra).map { mkc(it) }).take(4))
                    val py = idx.charPy[c] ?: cm[c] ?: ""
                    qs += Question(
                        type = "cphon", promptBig = c, promptPinyin = py, promptText = "Phần nào trong chữ này gợi âm đọc?",
                        hint = idx.charHv[c]?.let { "Hán Việt: $it" } ?: "",
                        options = opts.map { it.h + " · " + it.vi }, correct = opts.indexOfFirst { it === good },
                        ansH = good.h, ansP = good.p, ansVi = good.vi + " → gợi âm cho " + c, panelWord = c, note = note, speakAfter = c,
                    )
                }
            }
        }
        return qs
    }

    /* ================= Sắp xếp câu ================= */
    private val PUNCT = Regex("[，。？！、：；「」『』（）,.?!:;\"'“”…—\\s~～]")
    private val LATIN = Regex("[A-Za-z0-9\\-]")
    /** Tách câu thành từ theo kho từ vựng (khớp dài nhất 4→2 chữ), chữ Latin/số liền nhau là một từ */
    fun tokenize(str: String): List<String> {
        val ws = CourseIndex.get().wordSet
        val t = str.replace(PUNCT, "")
        val out = ArrayList<String>(); var i = 0
        while (i < t.length) {
            if (LATIN.matches(t[i].toString())) {
                var j = i; while (j < t.length && LATIN.matches(t[j].toString())) j++
                out += t.substring(i, j); i = j; continue
            }
            var hit = 1
            for (l in 4 downTo 2) if (t.substring(i, minOf(t.length, i + l)) in ws) { hit = l; break }
            out += t.substring(i, minOf(t.length, i + hit)); i += hit
        }
        return out
    }

    private data class OrderItem(val h: String, val p: String, val vi: String, val tokens: List<String>)
    private fun orderPool(s: Session): List<OrderItem> {
        val seen = HashSet<String>()
        val src = s.sentences.map { Triple(it.h, it.p, it.vi) } + s.dialog.map { Triple(it.h, it.p, it.vi) } + s.dialog2.map { Triple(it.h, it.p, it.vi) }
        return src.map { OrderItem(it.first, it.second, it.third, tokenize(it.first)) }.filter { x ->
            if (x.h in seen || x.tokens.size < 3 || x.tokens.size > 8) return@filter false
            seen += x.h
            x.tokens.any { it != x.tokens[0] }
        }
    }
    fun orderPoolSize(s: Session): Int = orderPool(s).size

    /** Câu trả lời khác cũng đúng: từ chỉ thời gian đứng trước hoặc sau chủ ngữ (我今天很忙 = 今天我很忙) */
    private fun timeSwap(tokens: List<String>): String? {
        if (tokens.size > 2 && (tokens[0] in TIME_WORDS || tokens[1] in TIME_WORDS)) {
            val t = tokens.toMutableList(); val x = t[0]; t[0] = t[1]; t[1] = x
            return t.joinToString("")
        }
        return null
    }

    private fun makeOrderQuiz(s: Session, n: Int): List<Question> = pick(orderPool(s), n).map { x ->
        val idx = x.tokens.indices.toList()
        var sh: List<Int>; var tries = 0
        do { sh = shuffle(idx); tries++ } while (tries < 8 && sh.joinToString("") { x.tokens[it] } == x.tokens.joinToString(""))
        Question(
            type = "order", promptText = x.vi,
            hint = "Chạm các từ theo đúng thứ tự tiếng Hoa. Chạm từ trong ô trên để bỏ.",
            tokens = x.tokens, bank = sh, altAnswers = listOfNotNull(timeSwap(x.tokens)),
            ansH = x.h, ansP = x.p, ansVi = x.vi,
        )
    }

    /** Kiểm tra đáp án sắp xếp câu */
    fun orderOk(q: Question, answer: List<String>): Boolean {
        val a = answer.joinToString("")
        if (a == q.tokens.joinToString("")) return true
        if (timeSwap(q.tokens) == a) return true
        return q.altAnswers.contains(a)
    }

    /* ================= Nghe đoán thanh điệu ================= */
    fun toneDrill(s: Session, n: Int = 10): List<ToneQ> {
        val chars = ArrayList<ToneQ>(); val seen = HashSet<String>()
        Plan.itemsOf(s, "all").forEach { it ->
            val cs = Pinyin.hanChars(it.hanzi); val sy = Pinyin.split(it.pinyin)
            cs.forEachIndexed { k, c ->
                val p = Pinyin.parse(sy.getOrElse(k) { "" })
                if (p != null && p.tone in 1..4 && seen.add(c)) chars += ToneQ(c, sy[k], p.tone)
            }
        }
        return pick(chars, n)
    }

    /* ================= Nghe phân biệt cặp âm ================= */
    /** Cặp âm dễ lẫn (tips.pairs) có chữ xuất hiện trong nội dung tuần */
    fun weekPairs(s: Session): List<List<String>> {
        val sb = StringBuilder()
        s.vocab.forEach { sb.append(it.h).append(it.vi).append(it.hv).append(it.note) }
        s.sentences.forEach { sb.append(it.h).append(it.vi).append(it.note) }
        (s.dialog + s.dialog2).forEach { sb.append(it.who).append(it.h).append(it.vi) }
        s.reading?.let { r -> sb.append(r.title); r.text.forEach { sb.append(it.h).append(it.vi) } }
        s.drills.forEach { d -> sb.append(d.pattern).append(d.vi); d.slots.forEach { sb.append(it.h).append(it.vi) } }
        val txt = sb.toString()
        return Content.tips.pairs.filter { p -> p.size >= 3 && (txt.contains(p[0]) || txt.contains(p[2])) }
    }

    fun pairDrill(pref: List<List<String>>, n: Int = 10): List<PairQ> {
        val first = shuffle(pref).take(n)
        val qs = first + pick(Content.tips.pairs.filter { it !in first }, n - first.size)
        return qs.map { PairQ(it, if (rnd.nextDouble() < 0.5) 0 else 2) }
    }
}
