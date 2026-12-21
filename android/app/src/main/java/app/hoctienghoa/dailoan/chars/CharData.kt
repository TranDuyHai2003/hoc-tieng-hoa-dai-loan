package app.hoctienghoa.dailoan.chars

import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.data.Vocab
import java.text.Normalizer

/* [Agent D] Port phần phân tích mặt chữ của app.js: CHAR_HV, NEW_CHARS, CHAR_FIRST, CHAR_PY, hvRule, charFamilies, familyTip, weekPairs, charInfo. */

data class FirstUse(val sid: String, val word: String, val vi: String) {
    /** Chữ chính của từ (bỏ phần "/ ..." hoặc "(...)") */
    val head: String get() = word.split(' ', '/', '(', '（').first()
}
data class CompInfo(val ch: String, val hv: String, val vi: String, val py: String, val isRadical: Boolean, val phonetic: Boolean = false)
data class CharInfo(val ch: String, val radical: CompInfo?, val radicalVariants: String, val comps: List<CompInfo>, val hint: String, val py: String) {
    /** Có thành phần gợi âm (chữ hình thanh) */
    val hasPhonetic: Boolean get() = comps.any { it.phonetic }
}
data class Families(val byRadical: List<Pair<String, List<String>>>, val phonetic: List<Triple<String, String, List<String>>>)

object CharData {
    /* ---------- Bảng tính một lần (lười) từ từ vựng toàn khoá ---------- */
    private class Tables(
        val hv: Map<String, String>,
        val py: Map<String, String>,
        val first: Map<String, FirstUse>,
        val newA: Map<String, List<String>>,
        val newB: Map<String, List<String>>,
        val radByVariant: Map<String, String>,
    )

    private val splitRe = Regex("[\\s'-]+")
    private val wsRe = Regex("\\s+")
    private val badHv = Regex("[/()]")

    private fun splitPy(p: String): List<String> = p.trim().split(splitRe).filter { it.isNotEmpty() }
    private fun headOf(h: String): String = h.split(' ', '/', '(', '（').first()

    private val t: Tables by lazy {
        val hv = HashMap<String, String>(); val py = HashMap<String, String>(); val first = LinkedHashMap<String, FirstUse>()
        val newA = HashMap<String, List<String>>(); val newB = HashMap<String, List<String>>()
        val seen = HashSet<String>()
        Content.sessions.forEach { s ->
            val half = (s.vocab.size + 1) / 2
            val a = ArrayList<String>(); val b = ArrayList<String>()
            s.vocab.forEachIndexed { i, v ->
                val chars = Content.hanChars(headOf(v.h))
                val hvs = v.hv.trim().split(wsRe)
                val syl = splitPy(v.p)
                if (syl.size == chars.size) chars.forEachIndexed { k, c -> if (c !in py) py[c] = syl[k] }
                if (hvs.size == chars.size) chars.forEachIndexed { k, c -> if (c !in hv && hvs[k].isNotEmpty() && !badHv.containsMatchIn(hvs[k])) hv[c] = hvs[k].lowercase() }
                chars.forEach { c -> if (seen.add(c)) { first[c] = FirstUse(s.id, v.h, v.vi); (if (i < half) a else b) += c } }
            }
            newA[s.id] = a; newB[s.id] = b
        }
        val rbv = HashMap<String, String>()
        Content.decomp.radicals.forEach { (r, v) -> val vars = v.getOrNull(2).orEmpty(); Content.hanChars(vars).forEach { x -> if (x !in rbv) rbv[x] = r } }
        Tables(hv, py, first, newA, newB, rbv)
    }

    /** Chữ lần đầu xuất hiện ở tuần sid, chia theo nửa từ vựng A/B. part khác 'A'/'B' = cả tuần */
    fun newChars(sid: String, part: Char): List<String> = when (part) {
        'A' -> t.newA[sid].orEmpty()
        'B' -> t.newB[sid].orEmpty()
        else -> t.newA[sid].orEmpty() + t.newB[sid].orEmpty()
    }
    /** Tất cả chữ mới của tuần (A rồi B) */
    fun newCharsAll(sid: String): List<String> = newChars(sid, '*')
    fun firstUse(ch: String): FirstUse? = t.first[ch]
    /** Tất cả chữ có trong từ vựng khoá học, theo thứ tự xuất hiện lần đầu */
    fun courseChars(): List<String> = t.first.keys.toList()
    /** Âm Hán Việt (chữ thường), "" nếu chưa biết */
    fun hv(ch: String): String = t.hv[ch] ?: ""
    /** Pinyin số thanh theo từ vựng khoá học, rồi bảng charmap */
    fun py(ch: String): String = t.py[ch] ?: Content.charmap[ch] ?: ""

    /* ---------- Phân tích chữ (chardecomp) ---------- */
    fun compInfo(ch: String): CompInfo {
        val rads = Content.decomp.radicals
        val base = if (rads.containsKey(ch)) ch else t.radByVariant[ch]
        val r = base?.let { rads[it] }
        if (base != null && r != null) return CompInfo(ch, r.getOrElse(0) { "" }, r.getOrElse(1) { "" }, Content.charmap[base] ?: "", isRadical = true)
        val c = Content.decomp.components[ch]
        if (c != null) return CompInfo(ch, c.getOrElse(0) { "" }, c.getOrElse(1) { "" }, c.getOrNull(2)?.takeIf { it.isNotEmpty() } ?: Content.charmap[ch] ?: "", isRadical = false)
        return CompInfo(ch, "", "", Content.charmap[ch] ?: "", isRadical = false)
    }

    private val infoCache = HashMap<String, CharInfo?>()
    fun info(ch: String): CharInfo? = synchronized(infoCache) {
        infoCache.getOrPut(ch) {
            val d = Content.decomp.chars[ch] ?: return@getOrPut null
            val rid = d.getOrElse(0) { "" }
            val r = Content.decomp.radicals[rid]
            val rad = if (r != null) CompInfo(rid, r.getOrElse(0) { "" }, r.getOrElse(1) { "" }, Content.charmap[rid] ?: "", isRadical = true) else null
            val spec = d.getOrElse(1) { "" }
            val comps = if (spec.isEmpty()) emptyList() else spec.split('+').filter { it.isNotEmpty() }.map { x ->
                val ph = x.endsWith("*"); compInfo(x.replace("*", "")).copy(phonetic = ph)
            }
            CharInfo(ch, rad, r?.getOrNull(2).orEmpty(), comps, d.getOrElse(2) { "" }, Content.charmap[ch] ?: "")
        }
    }

    /** Có bộ thủ hợp lệ trong bảng bộ thủ (dùng cho bài kiểm tra mặt chữ) */
    fun hasRadical(ch: String): Boolean = Content.decomp.chars[ch]?.getOrNull(0)?.let { Content.decomp.radicals.containsKey(it) } == true

    /* ---------- Quy luật Hán Việt → pinyin ---------- */
    private val markTone: Map<Char, Int> = buildMap {
        "āēīōūǖĀĒĪŌŪǕ".forEach { put(it, 1) }; "áéíóúǘÁÉÍÓÚǗ".forEach { put(it, 2) }
        "ǎěǐǒǔǚǍĚǏǑǓǙ".forEach { put(it, 3) }; "àèìòùǜÀÈÌÒÙǛ".forEach { put(it, 4) }
    }
    private val initRe = Regex("^(zh|ch|sh|[bpmfdtnlgkhjqxrzcs])")

    /** Thanh (1..5) và phụ âm đầu pinyin của một âm tiết (số thanh hoặc có dấu) */
    private fun parsePin(pin: String): Pair<Int, String>? {
        val p = pin.trim().lowercase()
        if (p.isEmpty()) return null
        val viaLib = runCatching { Pinyin.parse(p) }.getOrNull()
        val tone = viaLib?.tone ?: run {
            val d = p.lastOrNull()
            when {
                d != null && d in '0'..'5' -> if (d == '0') 5 else d - '0'
                else -> p.firstNotNullOfOrNull { markTone[it] } ?: 5
            }
        }
        val plain = p.filter { it.isLetter() }
        val init = viaLib?.init ?: initRe.find(plain)?.value ?: ""
        return tone to init
    }

    fun hvRule(hv: String, pin: String): String {
        if (hv.isBlank() || pin.isBlank()) return ""
        val (ptone, pinit) = parsePin(pin) ?: return ""
        if (ptone !in 1..5) return ""
        val d = Normalizer.normalize(hv, Normalizer.Form.NFD)
        val tone = when {
            d.contains('\u0300') -> "huyền"; d.contains('\u0309') -> "hỏi"; d.contains('\u0303') -> "ngã"
            d.contains('\u0301') -> "sắc"; d.contains('\u0323') -> "nặng"; else -> "ngang"
        }
        val noMarks = d.replace(Regex("[\\u0300-\\u036f]"), "")
        val stop = Regex("(p|t|c|ch)$").containsMatchIn(noMarks)
        val plain0 = Normalizer.normalize(d.replace(Regex("[\\u0300\\u0301\\u0303\\u0309\\u0323]"), ""), Normalizer.Form.NFC).lowercase()
        val sonor = Regex("^(m|n|l|v|d)").containsMatchIn(plain0) && !plain0.startsWith("đ")
        val expect = when (tone) {
            "ngang" -> if (sonor) listOf(2) else listOf(1)
            "huyền" -> listOf(2)
            "hỏi", "ngã" -> listOf(3)
            else -> if (stop) listOf(2, 4) else listOf(4)
        }
        val sb = StringBuilder("Dấu ").append(tone)
        if (tone == "ngang" && sonor) sb.append(" với phụ âm m/n/nh/ng/l/v/d")
        if (stop) sb.append(" (vần -p/-t/-c)")
        sb.append(" → thường thanh ").append(expect.joinToString(" hoặc ")).append("; chữ này thanh ").append(ptone)
        sb.append(if (ptone in expect) " ✓ đúng quy luật." else " ✗ ngoại lệ, nhớ riêng.")
        /* phụ âm đầu Hán Việt: bỏ dấu thanh nhưng giữ chữ đ */
        val m = Regex("^(ngh|ng|nh|ph|kh|th|tr|ch|gi|qu|đ|[bcdghklmnprstvx])").find(plain0)
        val hvInit = m?.value ?: ""
        val rule = runCatching { Content.tips.hanviet.initials }.getOrDefault(emptyList())
            .firstOrNull { it.isNotEmpty() && it[0].replace(Regex("\\s*\\(.*\\)"), "") == hvInit }
        if (rule != null && rule.size > 1) {
            val allowed = rule[1].split('/').map { it.trim() }
            val init = pinit.ifEmpty { pin.trim().lowercase().take(1).takeIf { it == "w" || it == "y" } ?: "" }
            if (init in allowed) sb.append(" Phụ âm HV \"").append(hvInit).append("\" → pinyin ").append(rule[1]).append(" ✓.")
        }
        return sb.toString()
    }

    /* ---------- Nhóm chữ: cùng bộ thủ, và "họ chữ" cùng phần gợi âm ---------- */
    private val famCache = HashMap<String, Families>()
    fun families(chars: List<String>, uptoIndex: Int?): Families = synchronized(famCache) {
        famCache.getOrPut(chars.joinToString("") + "|" + uptoIndex) { computeFamilies(chars, uptoIndex) }
    }

    private fun computeFamilies(chars: List<String>, uptoIndex: Int?): Families {
        val dc = Content.decomp.chars; val rads = Content.decomp.radicals
        val byRad = LinkedHashMap<String, MutableList<String>>()
        chars.forEach { c -> val r = dc[c]?.getOrNull(0); if (r != null && rads.containsKey(r)) byRad.getOrPut(r) { mutableListOf() } += c }
        val radGroups = byRad.filter { it.value.size >= 2 }.map { it.key to it.value.toList() }
        val fam = ArrayList<Triple<String, String, List<String>>>()
        chars.forEach { c ->
            val spec = dc[c]?.getOrNull(1); if (spec.isNullOrEmpty()) return@forEach
            spec.split('+').forEach { x ->
                if (!x.endsWith("*")) return@forEach
                val ph = x.replace("*", "")
                val kin = dc.keys.filter { o ->
                    if (o == c) return@filter false
                    val f = t.first[o]
                    if (uptoIndex != null && f != null && (Content.byId[f.sid]?.index ?: 0) > uptoIndex) return@filter false
                    dc[o]?.getOrNull(1).orEmpty().split('+').any { it.replace("*", "") == ph } || o == ph
                }
                if (kin.isNotEmpty()) fam += Triple(c, ph, kin.take(5))
            }
        }
        return Families(radGroups, fam)
    }

    private val tipCache = HashMap<String, String?>()
    fun familyTip(s: Session): String? = synchronized(tipCache) {
        if (tipCache.containsKey(s.id)) return@synchronized tipCache[s.id]
        val f = families(newCharsAll(s.id), s.index)
        val rads = Content.decomp.radicals
        val tip = when {
            f.phonetic.isNotEmpty() -> { val x = f.phonetic[0]; "Chữ ${x.first} có phần gợi âm ${x.second}, giống ${x.third.joinToString(", ")} bạn đã gặp. Nhớ theo \"họ chữ\" như vậy, mỗi chữ mới chỉ còn là một bộ thủ ghép vào." }
            f.byRadical.isNotEmpty() -> { val g = f.byRadical[0]; val r = rads[g.first].orEmpty(); "Tuần này có ${g.second.size} chữ cùng bộ ${g.first} ${r.getOrElse(0) { "" }} (${r.getOrElse(1) { "" }}): ${g.second.joinToString(" ")}. Nhìn bộ là đoán được nhóm nghĩa." }
            else -> null
        }
        tipCache[s.id] = tip; tip
    }

    /** Cặp âm dễ lẫn (TIPS.pairs) có chữ xuất hiện trong nội dung tuần */
    private val pairCache = HashMap<String, List<List<String>>>()
    fun weekPairs(s: Session): List<List<String>> = synchronized(pairCache) {
        pairCache.getOrPut(s.id) {
            val sb = StringBuilder()
            s.vocab.forEach { sb.append(it.h).append(it.p).append(it.vi).append(it.hv).append(it.note) }
            s.sentences.forEach { sb.append(it.h).append(it.p).append(it.vi).append(it.note) }
            (s.dialog + s.dialog2).forEach { sb.append(it.h).append(it.p).append(it.vi) }
            s.reading?.let { r -> sb.append(r.title); r.text.forEach { sb.append(it.h).append(it.p).append(it.vi) } }
            s.drills.forEach { d -> sb.append(d.pattern).append(d.py).append(d.vi); d.slots.forEach { sb.append(it.h).append(it.p).append(it.vi) } }
            val txt = sb.toString()
            runCatching { Content.tips.pairs }.getOrDefault(emptyList()).filter { p ->
                (p.getOrNull(0)?.let { it.isNotEmpty() && txt.contains(it) } == true) || (p.getOrNull(2)?.let { it.isNotEmpty() && txt.contains(it) } == true)
            }
        }
    }

    /* ---------- Tiện ích cho giao diện ---------- */
    /** Cách đọc của từng chữ theo đúng ngữ cảnh từ (便 trong 便宜 là pián); rỗng nếu không khớp số âm tiết */
    fun contextSyllables(word: String): List<String> {
        val chars = Content.hanChars(word)
        val ent = Content.allVocab.firstOrNull { headOf(it.first.h) == word }?.first ?: return emptyList()
        val syl = splitPy(ent.p)
        return if (syl.size == chars.size) syl else emptyList()
    }

    /** Từ khác trong khoá có chứa chữ ch, xếp theo tuần học */
    fun related(ch: String, exclude: String = "", limit: Int = 6): List<Pair<Vocab, String>> =
        Content.allVocab.filter { (v, _) -> v.h != exclude && headOf(v.h) != exclude && ch in Content.hanChars(v.h) }
            .sortedBy { Content.byId[it.second]?.index ?: 0 }.distinctBy { headOf(it.first.h) }.take(limit)

    /** Chữ mà thứ tự nét chuẩn Đài Loan (教育部) khác dữ liệu Make Me a Hanzi (chuẩn Đại lục) */
    private val twDiffCore = setOf("必", "火")
    fun twStrokeOrderDiffers(ch: String): Boolean {
        if (ch in twDiffCore) return true
        val spec = Content.decomp.chars[ch]?.getOrNull(1).orEmpty()
        return spec.split('+').any { it.replace("*", "") in twDiffCore }
    }
}
