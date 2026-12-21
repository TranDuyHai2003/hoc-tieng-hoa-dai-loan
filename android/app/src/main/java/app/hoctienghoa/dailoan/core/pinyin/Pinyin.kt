package app.hoctienghoa.dailoan.core.pinyin

/* [Agent A] Port đầy đủ app/pinyin.js: số thanh → dấu thanh, pinyin → chú âm, tách âm tiết, so khớp phát âm. */

data class Syl(val init: String, val fin: String, val tone: Int, val base: String, val spell: String)

/** matched[i]: 2 đúng · 1 đúng âm sai thanh · 3 gần đúng (zh/z, -n/-ng…) · 0 sai/thiếu; heardAt[i]: âm tiết máy nghe được tại vị trí i (dấu thanh) */
data class ScoreResult(val score: Int, val matched: List<Int>, val heard: String, val heardPinyin: String, val heardAt: List<String>)

object Pinyin {
    private val TONE_MARKS = mapOf(
        'a' to "aāáǎà", 'e' to "eēéěè", 'i' to "iīíǐì", 'o' to "oōóǒò", 'u' to "uūúǔù", 'ü' to "üǖǘǚǜ",
    )
    private val INITIALS = listOf("zh", "ch", "sh", "b", "p", "m", "f", "d", "t", "n", "l", "g", "k", "h", "j", "q", "x", "r", "z", "c", "s")
    private val ZY_INIT = mapOf(
        "b" to "ㄅ", "p" to "ㄆ", "m" to "ㄇ", "f" to "ㄈ", "d" to "ㄉ", "t" to "ㄊ", "n" to "ㄋ", "l" to "ㄌ", "g" to "ㄍ", "k" to "ㄎ", "h" to "ㄏ",
        "j" to "ㄐ", "q" to "ㄑ", "x" to "ㄒ", "zh" to "ㄓ", "ch" to "ㄔ", "sh" to "ㄕ", "r" to "ㄖ", "z" to "ㄗ", "c" to "ㄘ", "s" to "ㄙ",
    )
    private val ZY_FINAL = mapOf(
        "a" to "ㄚ", "o" to "ㄛ", "e" to "ㄜ", "ê" to "ㄝ", "i" to "ㄧ", "u" to "ㄨ", "ü" to "ㄩ", "ai" to "ㄞ", "ei" to "ㄟ", "ao" to "ㄠ", "ou" to "ㄡ",
        "an" to "ㄢ", "en" to "ㄣ", "ang" to "ㄤ", "eng" to "ㄥ", "er" to "ㄦ",
        "ia" to "ㄧㄚ", "ie" to "ㄧㄝ", "iao" to "ㄧㄠ", "iu" to "ㄧㄡ", "iou" to "ㄧㄡ", "ian" to "ㄧㄢ", "in" to "ㄧㄣ", "iang" to "ㄧㄤ", "ing" to "ㄧㄥ", "iong" to "ㄩㄥ",
        "ua" to "ㄨㄚ", "uo" to "ㄨㄛ", "uai" to "ㄨㄞ", "ui" to "ㄨㄟ", "uei" to "ㄨㄟ", "uan" to "ㄨㄢ", "un" to "ㄨㄣ", "uen" to "ㄨㄣ", "uang" to "ㄨㄤ", "ueng" to "ㄨㄥ", "ong" to "ㄨㄥ",
        "üe" to "ㄩㄝ", "üan" to "ㄩㄢ", "ün" to "ㄩㄣ",
    )
    private val ZY_TONE = listOf("", "", "ˊ", "ˇ", "ˋ")
    private val SYL_RE = Regex("^([a-zü]+?)([0-5])?$")
    private val SPLIT_RE = Regex("[\\s'-]+")

    /** "ni3" → Syl; v/u: → ü; không có số = thanh 5 */
    fun parse(syl: String): Syl? {
        val s = syl.lowercase().replace("v", "ü").replace("u:", "ü")
        val m = SYL_RE.find(s) ?: return null
        val base = m.groupValues[1]
        var tone = m.groupValues[2].takeIf { it.isNotEmpty() }?.toInt() ?: 5
        if (tone == 0) tone = 5
        var init = ""
        var fin = base
        for (ini in INITIALS) if (base.startsWith(ini)) { init = ini; fin = base.substring(ini.length); break }
        if (init.isEmpty()) {
            if (fin.startsWith("y")) {
                fin = fin.substring(1)
                fin = when {
                    fin == "u" || fin == "ue" || fin == "uan" || fin == "un" -> "ü" + fin.substring(1)
                    fin == "ong" -> "iong"
                    fin == "i" || fin == "in" || fin == "ing" -> fin
                    fin == "ou" -> "iu"
                    fin == "e" -> "ie"
                    !fin.startsWith("i") -> "i$fin"
                    else -> fin
                }
            } else if (fin.startsWith("w")) {
                fin = fin.substring(1)
                fin = when (fin) {
                    "u" -> fin
                    "ei" -> "ui"
                    "en" -> "un"
                    "eng" -> "ueng"
                    else -> "u$fin"
                }
            }
        }
        if ((init == "j" || init == "q" || init == "x") && fin.startsWith("u")) fin = "ü" + fin.substring(1)
        if ((init == "l" || init == "n") && fin == "ue") fin = "üe"
        return Syl(init, fin, tone, init + fin, base)
    }

    fun toMark(syl: String): String {
        val p = parse(syl) ?: return syl
        val s = p.spell; val t = p.tone
        if (t == 5) return s
        val target: Char = when {
            s.indexOf('a') >= 0 -> 'a'
            s.indexOf('e') >= 0 -> 'e'
            s.indexOf("ou") >= 0 -> 'o'
            else -> {
                val vowels = "aeiouü"
                var last = -1
                for (i in s.indices) if (vowels.indexOf(s[i]) >= 0) last = i
                if (last < 0) return s
                return s.substring(0, last) + TONE_MARKS.getValue(s[last])[t] + s.substring(last + 1)
            }
        }
        val i = s.indexOf(target)
        return s.substring(0, i) + TONE_MARKS.getValue(target)[t] + s.substring(i + 1)
    }

    fun toZhuyin(syl: String): String {
        val p = parse(syl) ?: return syl
        var fin = p.fin
        if (fin == "i" && p.init in setOf("zh", "ch", "sh", "r", "z", "c", "s")) fin = ""
        val zy = (ZY_INIT[p.init] ?: "") + (if (fin.isNotEmpty()) (ZY_FINAL[fin] ?: "?") else "")
        if (p.tone == 5) return "˙$zy"
        return zy + ZY_TONE[p.tone]
    }

    fun split(pin: String): List<String> = pin.trim().split(SPLIT_RE).filter { it.isNotEmpty() }
    /** "ni3 hao3" → "nǐ hǎo" */
    fun marks(pin: String): String = split(pin).joinToString(" ") { toMark(it) }
    fun zhuyin(pin: String): String = split(pin).joinToString(" ") { toZhuyin(it) }

    /** Các chữ Hán (bỏ dấu câu), giống bản web: 〇 và U+3400–U+9FFF */
    fun hanChars(str: String): List<String> {
        val out = ArrayList<String>()
        for (c in str) if (c == '\u3007' || c in '\u3400'..'\u9fff') out += c.toString()
        return out
    }

    /** Chuẩn hoá pinyin số thanh người dùng gõ: thường, bỏ khoảng trắng, ü/u:/v → v, bỏ thanh nhẹ 5/0 */
    fun normNum(s: String): String = s.lowercase().replace("ü", "v").replace("u:", "v")
        .replace(Regex("[\\s'\\-·,.]+"), "").replace("5", "").replace("0", "")

    private const val DIG = "零一二三四五六七八九"
    private fun dig(n: Long): String = DIG[n.toInt()].toString()
    private fun digits(s: String): String = s.map { DIG[it - '0'] }.joinToString("")

    /** Số → chữ Hán (máy nhận dạng hay trả "3個" thay vì "三個") */
    fun numHan(n: Long): String {
        if (n < 0) return n.toString()
        if (n < 10) return dig(n)
        if (n < 20) return "十" + (if (n % 10 != 0L) dig(n % 10) else "")
        if (n < 100) return dig(n / 10) + "十" + (if (n % 10 != 0L) dig(n % 10) else "")
        if (n < 1000) {
            val r = n % 100
            return dig(n / 100) + "百" + (if (r != 0L) (if (r < 10) "零" + dig(r) else (if (r < 20) "一" else "") + numHan(r)) else "")
        }
        if (n < 10000) {
            val q = n % 1000
            return dig(n / 1000) + "千" + (if (q != 0L) (if (q < 100) "零" else "") + numHan(q) else "")
        }
        return digits(n.toString())
    }

    private val TIME_RE = Regex("(\\d{1,2})[:：](\\d{2})")
    private val YEAR_RE = Regex("(\\d{4})年")
    private val NUM_RE = Regex("\\d+")

    /** Chuẩn hoá chuỗi nhận dạng: giờ 3:30 → 三點半, năm đọc từng số, số → chữ Hán, 2 → 兩 khi câu đích dùng 兩 */
    fun normHeard(heard: String, targetHanzi: String): String {
        val t = targetHanzi
        return heard
            .replace(TIME_RE) { m ->
                val h = m.groupValues[1].toLong(); val mi = m.groupValues[2].toLong()
                numHan(h) + "點" + (if (mi == 30L && t.contains('半')) "半" else if (mi != 0L) numHan(mi) + (if (t.contains('分')) "分" else "") else "")
            }
            .replace(YEAR_RE) { m -> digits(m.groupValues[1]) + "年" }
            .replace(NUM_RE) { m ->
                val d = m.value
                var s = if (d.length > 4) digits(d) else numHan(d.toLong())
                if (d == "2" && t.contains('兩') && !t.contains('二')) s = "兩"
                s
            }
    }

    /* Âm tiết dùng khi so khớp (đích hoặc máy nghe). raw: pinyin gốc của chữ máy nghe được */
    private class S(val init: String?, val fin: String?, val tone: Int, val base: String, val ch: String?, val raw: String?)

    private class Edit(val dist: Double, val matched: BooleanArray, val near: BooleanArray, val toneOk: BooleanArray, val pair: IntArray)

    /* Khoảng cách chỉnh sửa trên mảng âm tiết; cost 0 (khớp), 0.5 (gần đúng), 1 (sai) */
    private fun editDistance(a: List<S>, b: List<S>, cost: (S, S) -> Double): Edit {
        val m = a.size; val n = b.size
        val dp = Array(m + 1) { DoubleArray(n + 1) }
        for (i in 0..m) dp[i][0] = i.toDouble()
        for (j in 1..n) dp[0][j] = j.toDouble()
        for (i in 1..m) for (j in 1..n) {
            dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost(a[i - 1], b[j - 1]))
        }
        val matched = BooleanArray(m); val near = BooleanArray(m); val toneOk = BooleanArray(m); val pair = IntArray(m) { -1 }
        var i = m; var j = n
        while (i > 0 && j > 0) {
            val c = cost(a[i - 1], b[j - 1])
            if (dp[i][j] == dp[i - 1][j - 1] + c && c < 1) {
                if (c == 0.0) matched[i - 1] = true else near[i - 1] = true
                val x = a[i - 1]; val y = b[j - 1]
                toneOk[i - 1] = x.tone == y.tone || x.tone == 5 || (x.ch != null && x.ch == y.ch)
                pair[i - 1] = j - 1; i--; j--
            } else if (dp[i][j] == dp[i - 1][j - 1] + 1) { pair[i - 1] = j - 1; i--; j-- }
            else if (dp[i][j] == dp[i - 1][j] + 1) i--
            else j--
        }
        return Edit(dp[m][n], matched, near, toneOk, pair)
    }

    /* Cặp âm người Việt hay lẫn: máy nghe ra âm "gần đúng" thì vẫn cho nửa điểm */
    private val NEAR_INIT = mapOf("zh" to "z", "z" to "zh", "ch" to "c", "c" to "ch", "sh" to "s", "s" to "sh", "n" to "l", "l" to "n")
    private val NEAR_FIN = mapOf(
        "an" to "ang", "ang" to "an", "en" to "eng", "eng" to "en", "in" to "ing", "ing" to "in",
        "ian" to "iang", "iang" to "ian", "uan" to "uang", "uang" to "uan", "ü" to "u", "u" to "ü",
    )
    private fun nearBase(x: S, y: S): Boolean {
        if (x.fin.isNullOrEmpty() || y.fin.isNullOrEmpty()) return false
        if (x.fin == y.fin && x.init != null && NEAR_INIT[x.init] == y.init) return true
        if (x.init == y.init && NEAR_FIN[x.fin] == y.fin) return true
        return false
    }

    /**
     * Chấm điểm phát âm: hanzi/pinyin là câu đích, heard là chuỗi nhận dạng, charmap: chữ → pinyin số thanh.
     * Chữ khớp luôn được tính; thanh nhẹ dễ dãi; cặp gần (zh/z, -n/-ng…) tính nửa điểm (mã 3).
     */
    fun score(hanzi: String, pinyin: String, heard: String, charmap: Map<String, String>): ScoreResult {
        val h = normHeard(heard, hanzi)
        val tChars = hanChars(hanzi)
        val parsed = split(pinyin).map { parse(it) }
        val sameLen = tChars.size == parsed.size
        val hChars = hanChars(h)
        if (hChars.joinToString("") == tChars.joinToString("")) {
            return ScoreResult(100, parsed.map { 2 }, h, pinyin, emptyList())
        }
        val hSyl = hChars.map { c ->
            val pin = charmap[c]
            val p = pin?.let { parse(it) }
            if (pin == null || p == null) S(null, null, 0, c, c, if (pin == null) c else pin)
            else S(p.init, p.fin, p.tone, p.base, c, pin)
        }
        val tSyl = parsed.mapIndexed { i, p ->
            if (p == null) S(null, null, 0, "?", null, null)
            else S(p.init, p.fin, p.tone, p.base, if (sameLen) tChars[i] else null, null)
        }
        fun eq(x: S, y: S) = (x.ch != null && x.ch == y.ch) || x.base == y.base
        val cost = { x: S, y: S -> if (eq(x, y)) 0.0 else if (nearBase(x, y)) 0.5 else 1.0 }
        val r = editDistance(tSyl, hSyl, cost)
        val n = maxOf(tSyl.size, hSyl.size, 1)
        var toneHit = 0.0
        for (i in tSyl.indices) {
            if (r.toneOk[i] && r.matched[i]) toneHit += 1.0
            if (r.toneOk[i] && r.near[i]) toneHit += 0.5
        }
        var sc = Math.round(70 * (1 - r.dist / n) + 30 * (toneHit / maxOf(1, tSyl.size))).toInt()
        if (sc < 0) sc = 0
        fun shown(p: S): String = if (p.raw != null) toMark(p.raw) else p.base
        return ScoreResult(
            score = sc,
            matched = tSyl.indices.map { i -> if (r.matched[i]) (if (r.toneOk[i]) 2 else 1) else if (r.near[i]) 3 else 0 },
            heard = h,
            heardPinyin = hSyl.joinToString(" ") { shown(it) },
            heardAt = tSyl.indices.map { i -> val j = r.pair[i]; if (j >= 0 && j < hSyl.size) shown(hSyl[j]) else "" },
        )
    }

    /** Thanh 1–4 nếu pinyin là đúng 1 âm tiết có thanh 1–4 (và đúng 1 chữ Hán), ngược lại 0 */
    fun singleTone(hanzi: String, pinyin: String): Int {
        val cs = hanChars(hanzi); val sy = split(pinyin)
        if (cs.size != 1 || sy.size != 1) return 0
        val p = parse(sy[0]) ?: return 0
        return if (p.tone in 1..4) p.tone else 0
    }
}
