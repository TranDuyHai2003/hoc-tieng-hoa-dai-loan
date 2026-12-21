package app.hoctienghoa.dailoan.core.feedback

import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import app.hoctienghoa.dailoan.core.pinyin.Syl
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* [Agent C] Nhận xét sau mỗi lần đọc (logic thuần, không phụ thuộc Android, có test JVM):
   1) chỗ nào cao / thấp (đầu – giữa – cuối từng âm tiết, độ cao chung, biên độ);
   2) đang bị nói thành gì (thanh khác → nghe như chữ nào; âm máy nghe ra);
   3) chưa chuẩn chỗ nào (phụ âm đầu / vần / thanh, kèm mẹo đặt lưỡi);
   4) lỗi thường gặp với từ tương tự (nhãn để chọn mục trong pronunciation.json), cảnh báo biến điệu, từ tương tự để luyện.
   Đơn vị cao độ: nửa cung. */

enum class Seg(val vi: String) { START("Đầu âm"), MID("Giữa âm"), END("Cuối âm") }

/** Vùng cần tô trên đồ thị: from..to (0..1 theo độ dài đã chuẩn hoá), dir = +1 cao quá, -1 thấp quá */
data class SegMark(val from: Float, val to: Float, val dir: Int)

/** Một nhận xét cao độ. syl = chỉ số âm tiết (-1 = cả từ/câu); st = độ lệch (nửa cung, dương = cao hơn mẫu) */
data class PitchIssue(val syl: Int, val seg: Seg?, val st: Float, val text: String, val mark: SegMark?)

/** Một âm tiết chưa chuẩn. part: "init" | "fin" | "tone" | "miss"; soundId: id âm trong pronunciation.json để mở thẻ cách đặt lưỡi */
data class SylFix(val part: String, val text: String, val soundId: String?)

/** Âm tiết sai trong kết quả nhận dạng: đích → máy nghe ra, và các chỗ cần sửa */
data class SylDiag(val index: Int, val target: String, val heard: String, val fixes: List<SylFix>)

/** Từ để luyện/nghe so sánh */
data class WordRef(val h: String, val p: String, val vi: String, val why: String = "")

object SpeechFeedback {
    /* ---- mẫu thanh (giống tone.js / ToneAnalyzer), đã trừ trung bình khi dùng ---- */
    private val TPL: Map<Int, FloatArray> = mapOf(
        1 to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        2 to floatArrayOf(-2f, -2.2f, -2f, -1.4f, -0.6f, 0.4f, 1.4f, 2.4f, 3.2f, 3.8f),
        3 to floatArrayOf(-0.5f, -1.5f, -2.5f, -3.2f, -3.6f, -3.6f, -3f, -1.8f, -0.4f, 1f),
        4 to floatArrayOf(3f, 2.8f, 2.3f, 1.6f, 0.6f, -0.6f, -2f, -3.4f, -4.8f, -6f),
    )
    /** Độ cao trung bình của từng thanh so với giọng thường (như ToneAnalyzer.LEVEL) */
    val LEVEL: Map<Int, Float> = mapOf(1 to 3f, 2 to 1f, 3 to -2.5f, 4 to 0.5f)
    val NAME: Map<Int, String> = mapOf(1 to "thanh 1 (cao, phẳng)", 2 to "thanh 2 (đi lên)", 3 to "thanh 3 (trầm xuống)", 4 to "thanh 4 (rơi mạnh)", 5 to "thanh nhẹ")

    fun template(tone: Int): FloatArray = centered(TPL[tone] ?: TPL.getValue(1))
    private fun centered(a: FloatArray): FloatArray { val m = a.average().toFloat(); return FloatArray(a.size) { a[it] - m } }
    private fun FloatArray.avg(from: Int, to: Int): Float { var s = 0f; var n = 0; for (i in from until min(to, size)) { s += this[i]; n++ }; return if (n == 0) 0f else s / n }
    private fun resample(a: FloatArray, n: Int): FloatArray = if (a.size == n) a else FloatArray(n) { i ->
        val pos = i.toFloat() * (a.size - 1) / max(1, n - 1); val k = pos.toInt().coerceIn(0, max(0, a.size - 2)); val f = pos - k
        if (a.size == 1) a[0] else a[k] * (1 - f) + a[k + 1] * f
    }

    /** "2,5" (làm tròn 0,5) */
    fun fmt(st: Float): String { val v = (abs(st) * 2).roundToInt() / 2f; return if (v % 1f == 0f) v.toInt().toString() else v.toString().replace('.', ',') }

    /** Ba đoạn của một âm tiết trên trục 0..1 */
    private val SEG_RANGE = mapOf(Seg.START to (0f to 0.3f), Seg.MID to (0.3f to 0.7f), Seg.END to (0.7f to 1f))

    /** Lời khuyên riêng theo thanh, đoạn và hướng lệch (dir +1 cao quá, -1 thấp quá) */
    private fun advice(tone: Int, seg: Seg, dir: Int): Pair<String, String?> = when {
        tone == 1 && seg == Seg.START && dir < 0 -> "bắt đầu thấp quá" to "thanh 1 phải vào cao ngay từ đầu"
        tone == 1 && seg == Seg.END && dir < 0 -> "bị rơi xuống" to "giữ cao và phẳng đến hết âm"
        tone == 1 && dir < 0 -> "thấp quá" to "giữ phẳng như hát một nốt cao"
        tone == 1 && dir > 0 -> "cao vọt lên" to "giữ phẳng, đừng lên giọng"
        tone == 2 && seg == Seg.START && dir > 0 -> "bắt đầu cao quá" to "thanh 2 bắt đầu ở giữa giọng rồi mới đi lên"
        tone == 2 && seg == Seg.END && dir < 0 -> "chưa lên đủ cao" to "kéo lên dứt khoát như hỏi lại \"Hả?\""
        tone == 2 && seg == Seg.MID && dir < 0 -> "bị trũng xuống" to "đừng xuống trước (thành thanh 3), đi lên thẳng"
        tone == 3 && seg == Seg.MID && dir > 0 -> "chưa xuống đủ thấp" to "thanh 3 phải trầm xuống đáy giọng"
        tone == 3 && seg == Seg.START && dir > 0 -> "bắt đầu cao quá" to "bắt đầu thấp, không phải từ cao rơi xuống (thành thanh 4)"
        tone == 3 && seg == Seg.END && dir > 0 -> "lên lại cao quá" to "trong câu chỉ cần trầm xuống, không cần lên cao ở cuối"
        tone == 4 && seg == Seg.START && dir < 0 -> "bắt đầu thấp quá" to "thanh 4 phải bắt đầu thật cao (như thanh 1)"
        tone == 4 && seg == Seg.END && dir > 0 -> "chưa rơi xuống đủ" to "thanh 4 phải rơi hết về thấp, dứt khoát"
        tone == 4 && seg == Seg.MID && dir > 0 -> "rơi chậm quá" to "rơi một mạch từ cao xuống thấp"
        else -> (if (dir > 0) "cao quá" else "thấp quá") to null
    }

    /**
     * Nhận xét cao độ cho một âm tiết đã chấm thanh.
     * pts: các điểm cao độ (nửa cung, tuyệt đối) đã căn độ dài; rel: trung bình của bạn − giọng thường (null nếu chưa biết);
     * target: thanh cần đọc; model: hình mẫu TTS đã chuẩn hoá (null = dùng mẫu thanh). Trả tối đa max nhận xét, quan trọng nhất trước.
     */
    fun toneIssues(pts: FloatArray, rel: Float?, target: Int, model: FloatArray? = null, maxIssues: Int = 3, threshold: Float = 1.5f): List<PitchIssue> {
        if (pts.size < 3 || target !in 1..4) return emptyList()
        val u = centered(resample(pts, 10))
        val m = model?.takeIf { it.size >= 3 }?.let { centered(resample(it, 10)) } ?: template(target)
        val out = ArrayList<PitchIssue>()
        /* độ cao chung so với mức của thanh */
        val lvl = LEVEL.getValue(target)
        if (rel != null) {
            val d = rel - lvl
            if (abs(d) >= 2f) out += PitchIssue(-1, null, d,
                if (d < 0) "Cả âm thấp hơn mức cần (~${fmt(d)} nửa cung dưới): " + (if (target == 1 || target == 4) "${NAME[target]} cần giọng cao hơn giọng nói thường, nâng lên." else "nâng giọng lên một chút.")
                else "Cả âm cao hơn mức cần (~${fmt(d)} nửa cung trên): " + (if (target == 3) "thanh 3 phải trầm, thấp hơn giọng nói thường." else "hạ giọng xuống một chút."),
                SegMark(0f, 1f, if (d > 0) 1 else -1))
        }
        /* từng đoạn: so hình dạng (đã bỏ chênh lệch trung bình) */
        val segs = ArrayList<PitchIssue>()
        for (seg in Seg.values()) {
            val (a, b) = when (seg) { Seg.START -> 0 to 3; Seg.MID -> 3 to 7; Seg.END -> 7 to 10 }
            val d = u.avg(a, b) - m.avg(a, b)
            if (abs(d) < threshold) continue
            val dir = if (d > 0) 1 else -1
            val (what, tip) = advice(target, seg, dir)
            val r = SEG_RANGE.getValue(seg)
            segs += PitchIssue(-1, seg, d, "${seg.vi} $what (~${fmt(d)} nửa cung ${if (d > 0) "trên" else "dưới"} mẫu)" + (tip?.let { ": $it." } ?: "."), SegMark(r.first, r.second, dir))
        }
        segs.sortByDescending { abs(it.st) }
        out += segs
        /* biên độ */
        val range = u.max() - u.min(); val mRange = m.max() - m.min()
        if (target == 1 && range > 2.5f && segs.isEmpty()) out += PitchIssue(-1, null, range, "Giọng chưa phẳng: lên xuống ${fmt(range)} nửa cung. Thanh 1 phải giữ đều.", null)
        if (target != 1 && range < 1.5f) out += PitchIssue(-1, null, -mRange, "Biên độ hẹp quá, giọng gần như phẳng (chỉ ${fmt(range)} nửa cung): ${NAME[target]} cần lên/xuống rõ, khoảng ${fmt(mRange)} nửa cung.", SegMark(0f, 1f, 0))
        else if (target != 1 && mRange > 3f && range < mRange * 0.5f && segs.isEmpty()) out += PitchIssue(-1, null, range - mRange, "Biên độ còn hẹp (${fmt(range)} so với mẫu ${fmt(mRange)} nửa cung): phóng đại thanh hơn.", null)
        return out.take(maxIssues)
    }

    /**
     * Nhận xét ngữ điệu cả câu: user/model là đường đã chuẩn hoá (cùng số điểm), bounds = ranh giới âm tiết (0..1),
     * labels = pinyin có dấu từng âm tiết, tones = thanh từng âm tiết (để thêm lời khuyên). Mẫu được dời về trung bình của bạn.
     */
    fun contourIssues(user: FloatArray, model: FloatArray, bounds: List<Float>, labels: List<String>, tones: List<Int> = emptyList(), maxIssues: Int = 3, threshold: Float = 2f): List<PitchIssue> {
        if (user.size < 6 || model.size < 6) return emptyList()
        val n = max(user.size, model.size)
        val u = resample(user, n); val m0 = resample(model, n)
        val off = u.average().toFloat() - m0.average().toFloat()
        val m = FloatArray(n) { m0[it] + off }
        val k = labels.size
        val edges: List<Float> = when {
            k >= 1 && bounds.size == k - 1 -> listOf(0f) + bounds + listOf(1f)
            k >= 1 -> (0..k).map { it.toFloat() / k }
            else -> listOf(0f, 1f)
        }
        val out = ArrayList<PitchIssue>()
        for (s in 0 until edges.size - 1) {
            val e0 = edges[s]; val e1 = edges[s + 1]; if (e1 - e0 < 0.02f) continue
            for (seg in Seg.values()) {
                val r = SEG_RANGE.getValue(seg)
                val f0 = e0 + (e1 - e0) * r.first; val f1 = e0 + (e1 - e0) * r.second
                val a = (f0 * (n - 1)).roundToInt(); val b = max(a + 1, (f1 * (n - 1)).roundToInt())
                val d = u.avg(a, b) - m.avg(a, b)
                if (abs(d) < threshold) continue
                val dir = if (d > 0) 1 else -1
                val tone = tones.getOrNull(s) ?: 0
                val (what, tip) = if (tone in 1..4) advice(tone, seg, dir) else (if (dir > 0) "cao quá" else "thấp quá") to null
                val who = if (k > 1) "Âm ${s + 1}" + (labels.getOrNull(s)?.let { " ($it)" } ?: "") + ": " else ""
                out += PitchIssue(s, seg, d, who + seg.vi.lowercase().replaceFirstChar { if (who.isEmpty()) it.uppercaseChar() else it } + " $what (~${fmt(d)} nửa cung ${if (d > 0) "trên" else "dưới"} mẫu)" + (tip?.let { ": $it." } ?: "."), SegMark(f0, f1, dir))
            }
        }
        out.sortByDescending { abs(it.st) }
        val res = ArrayList<PitchIssue>()
        val uR = u.max() - u.min(); val mR = m.max() - m.min()
        if (mR > 4f && uR < mR * 0.55f) res += PitchIssue(-1, null, uR - mR, "Giọng đều đều quá: lên xuống chỉ ${fmt(uR)} nửa cung, mẫu ${fmt(mR)}. Phóng đại lên xuống giọng như mẫu.", null)
        res += out
        return res.take(maxIssues)
    }

    /* ======================================================== âm tiết: phụ âm đầu / vần / thanh */

    private val MARKS = mapOf(
        'ā' to ('a' to 1), 'á' to ('a' to 2), 'ǎ' to ('a' to 3), 'à' to ('a' to 4), 'ē' to ('e' to 1), 'é' to ('e' to 2), 'ě' to ('e' to 3), 'è' to ('e' to 4),
        'ī' to ('i' to 1), 'í' to ('i' to 2), 'ǐ' to ('i' to 3), 'ì' to ('i' to 4), 'ō' to ('o' to 1), 'ó' to ('o' to 2), 'ǒ' to ('o' to 3), 'ò' to ('o' to 4),
        'ū' to ('u' to 1), 'ú' to ('u' to 2), 'ǔ' to ('u' to 3), 'ù' to ('u' to 4), 'ǖ' to ('ü' to 1), 'ǘ' to ('ü' to 2), 'ǚ' to ('ü' to 3), 'ǜ' to ('ü' to 4),
    )

    /** "zhī" → "zhi1", "lǜ" → "lv4"; đã là số thì giữ; không dấu = thanh 5 */
    fun markToNum(s: String): String {
        val t = s.trim().lowercase()
        if (t.isEmpty() || t.last().isDigit()) return t
        var tone = 5; val sb = StringBuilder()
        for (ch in t) { val m = MARKS[ch]; if (m != null) { sb.append(m.first); tone = m.second } else sb.append(ch) }
        return sb.toString().replace("ü", "v") + tone
    }

    fun parse(s: String): Syl? = runCatching { Pinyin.parse(markToNum(s)) }.getOrNull()
    fun mark(num: String): String = runCatching { Pinyin.toMark(num) }.getOrDefault(num)

    private val ASP = mapOf("b" to "p", "d" to "t", "g" to "k", "j" to "q", "z" to "c", "zh" to "ch")
    private val ASP_REV = ASP.entries.associate { it.value to it.key }
    private val FLAT_RETRO = mapOf("z" to "zh", "c" to "ch", "s" to "sh")
    private val RETRO_FLAT = FLAT_RETRO.entries.associate { it.value to it.key }

    /** id thẻ vần trong pronunciation.json cho một âm tiết */
    fun finalId(s: Syl): String? = when {
        s.fin == "i" && s.init in setOf("z", "c", "s") -> "-i1"
        s.fin == "i" && s.init in setOf("zh", "ch", "sh", "r") -> "-i2"
        s.fin == "ueng" -> "ong"
        s.fin == "iou" -> "iu"; s.fin == "uei" -> "ui"; s.fin == "uen" -> "un"
        s.fin.isEmpty() -> null
        else -> s.fin
    }

    /** Mẹo sửa phụ âm đầu: đích t, máy nghe ra h */
    fun initialFix(t: String, h: String): String {
        val tt = t.ifEmpty { "(không phụ âm)" }; val hh = h.ifEmpty { "(không phụ âm)" }
        return when {
            ASP[t] == h -> "Bạn đang bật hơi (nghe thành $hh), còn $tt KHÔNG bật hơi: đọc nhẹ, gọn. Thử mẩu giấy trước miệng: phải gần như đứng yên."
            ASP_REV[t] == h -> "Chưa bật hơi nên nghe thành $hh: $tt phải có luồng hơi mạnh sau tiếng bật. Thử mẩu giấy trước miệng: giấy phải bay."
            FLAT_RETRO[h] == t -> "Lưỡi chưa cong lên (nghe thành $hh): với $tt đầu lưỡi phải cong lên, chạm hoặc sát phần vòm ngay sau lợi trên."
            RETRO_FLAT[h] == t -> "Lưỡi đang cong (nghe thành $hh): $tt để lưỡi phẳng, đầu lưỡi sát mặt sau răng cửa trên."
            t in setOf("j", "q", "x") && h in setOf("zh", "ch", "sh", "z", "c", "s") -> "Nghe thành $hh: với $tt đầu lưỡi hạ xuống sau răng dưới, mặt lưỡi áp lên vòm cứng, môi kéo dẹt."
            h in setOf("j", "q", "x") && t in setOf("zh", "ch", "sh", "z", "c", "s") -> "Nghe thành $hh (mặt lưỡi): với $tt dùng ĐẦU lưỡi " + (if (t.length == 2) "cong lên sau lợi." else "phẳng, sát răng trên.")
            setOf(t, h) == setOf("n", "l") -> "Lẫn n/l: n phải cho hơi ra mũi (bịt mũi lại thì không đọc được), l để hơi thoát hai bên lưỡi."
            t == "r" -> "Nghe thành $hh: r là âm cong lưỡi mềm như sh nhưng dây thanh rung, không đọc như 'd/gi' giọng Bắc."
            t == "p" && h == "f" -> "Nghe thành f: p không phải 'ph' tiếng Việt, mà là p + luồng hơi, hai môi khép rồi bật ra."
            t == "f" && h == "h" -> "Nghe thành h: f cần môi dưới chạm răng cửa trên."
            t == "h" && (h == "k" || h == "g") -> "Nghe thành $hh: h là hơi cọ liên tục ở cuống lưỡi, không chặn rồi bật."
            t == "k" && h == "h" -> "Nghe thành h: k là cú bật gọn ở cuống lưỡi kèm hơi, không phải 'kh' cọ xát."
            else -> "Phụ âm đầu chưa đúng: cần $tt, máy nghe ra $hh."
        }
    }

    private fun nasalSwap(a: String, b: String): Boolean = (a.endsWith("n") && !a.endsWith("ng") && b == a + "g") || (b.endsWith("n") && !b.endsWith("ng") && a == b + "g")

    /** Mẹo sửa vần: đích t, máy nghe ra h */
    fun finalFix(t: String, h: String): String = when {
        nasalSwap(t, h) && t.endsWith("ng") -> "Đuôi -ng bị đọc thành -n: cuối âm thả đầu lưỡi xuống, nâng cuống lưỡi lên vòm mềm, hơi ra mũi."
        nasalSwap(t, h) -> "Đuôi -n bị đọc thành -ng: cuối âm đưa đầu lưỡi lên chạm lợi trên."
        t.startsWith("ü") && (h.startsWith("u") || h.startsWith("i")) -> "ü bị đọc thành ${h.take(1)}: lưỡi giữ như đọc i, môi tròn chu ra như u, và đứng yên suốt âm."
        t == "e" -> "Vần e đọc như 'ơ' lưỡi lùi sau, môi không tròn; không phải 'e' tiếng Việt."
        t == "ian" -> "ian đọc 'iên' (tiên), không đọc 'i-an'."
        t == "ong" || t == "iong" -> "ong gần 'ung' nhưng môi KHÔNG khép ở cuối."
        t == "i" && (h == "ü" || h == "u") -> "i bị tròn môi: kéo môi dẹt như cười."
        t == "ou" || t == "iu" -> "Vần $t có 'ô' rồi 'u', môi tròn."
        t == "ui" -> "ui đọc 'uây' (u → ê → i)."
        t == "un" -> "un đọc 'uân'."
        else -> "Vần chưa đúng: cần $t, máy nghe ra $h."
    }

    /** Mô tả khi đọc sai thanh */
    fun toneFix(target: Int, said: Int): String {
        val base = "Đọc thành ${NAME[said] ?: "thanh $said"} thay vì ${NAME[target] ?: "thanh $target"}."
        val extra = when (setOf(target, said)) {
            setOf(2, 3) -> " Người Việt hay lẫn thanh 2 và thanh 3 (giống dấu sắc / dấu hỏi). Thanh 3 xuống thấp trước, thanh 2 đi lên thẳng từ giữa giọng."
            setOf(1, 4) -> " Thanh 1 giữ cao và phẳng tới hết; thanh 4 bắt đầu cao rồi rơi mạnh."
            setOf(1, 5) -> " Thanh 1 phải cao và đủ dài, không nhẹ lướt qua."
            setOf(3, 4) -> " Thanh 3 bắt đầu thấp, thanh 4 bắt đầu cao."
            setOf(1, 2) -> " Thanh 1 giữ phẳng; thanh 2 mới đi lên."
            setOf(1, 3) -> " Thanh 1 cao hơn giọng thường; thanh 3 thấp hơn."
            else -> ""
        }
        return base + extra
    }

    /**
     * Chẩn đoán từng âm tiết từ kết quả nhận dạng. targets: pinyin số của câu mẫu; matched/heardAt: từ Pinyin.score.
     * Chỉ trả những âm tiết chưa đúng hoàn toàn.
     */
    fun diagnose(targets: List<String>, matched: List<Int>, heardAt: List<String>, spoken: List<Int>? = null): List<SylDiag> {
        val out = ArrayList<SylDiag>()
        targets.forEachIndexed { i, tp ->
            val code = matched.getOrElse(i) { 0 }
            if (code == 2) return@forEachIndexed
            val t = runCatching { Pinyin.parse(tp) }.getOrNull() ?: return@forEachIndexed
            val heardRaw = heardAt.getOrNull(i).orEmpty()
            val h = heardRaw.takeIf { it.isNotBlank() }?.let { parse(it) }
            val fixes = ArrayList<SylFix>()
            if (h == null) {
                fixes += SylFix("miss", "Máy không nghe ra âm này: nghe 🐢 chậm rồi đọc rõ, tách từng âm tiết.", t.init.ifEmpty { null } ?: finalId(t))
            } else {
                if (t.init != h.init) fixes += SylFix("init", initialFix(t.init, h.init), t.init.ifEmpty { null })
                if (t.fin != h.fin && !(t.fin == "i" && h.fin == "i")) fixes += SylFix("fin", finalFix(t.fin, h.fin), finalId(t))
                /* thanh nghe được đúng bằng thanh sau biến điệu (你好 → ní) thì không phải lỗi */
                val okTone = h.tone == t.tone || h.tone == spoken?.getOrNull(i)
                if (!okTone && !(t.tone == 5 || h.tone == 5)) fixes += SylFix("tone", toneFix(spoken?.getOrNull(i)?.takeIf { it in 1..4 } ?: t.tone, h.tone), null)
                if (fixes.isEmpty() && !okTone) fixes += SylFix("tone", toneFix(t.tone, h.tone), null)
                if (fixes.isEmpty()) return@forEachIndexed
            }
            out += SylDiag(i, mark(tp), heardRaw.ifBlank { "—" }, fixes)
        }
        return out
    }

    /* ======================================================== nghe như / từ tương tự / lỗi thường gặp */

    /**
     * Đọc base với thanh said thì nghe như chữ nào: ưu tiên từ 1 chữ trong vocab (có nghĩa), sau đó bảng charmap (chữ → pinyin số).
     */
    fun soundsLike(base: String, said: Int, vocab: List<Triple<String, String, String>>, charmap: Map<String, String> = emptyMap()): WordRef? {
        val b = base.replace("v", "ü")
        fun hit(p: String): Boolean { val s = Pinyin.split(p); if (s.size != 1) return false; val y = Pinyin.parse(s[0]) ?: return false; return y.base == b && y.tone == said }
        vocab.firstOrNull { (h, p, _) -> h.codePointCount(0, h.length) == 1 && hit(p) }?.let { return WordRef(it.first, it.second.trim(), it.third) }
        charmap.entries.firstOrNull { hit(it.value) }?.let { return WordRef(it.key, it.value.trim(), "") }
        return null
    }

    private val CONFUSE_INIT = mapOf(
        "b" to "p", "p" to "b", "d" to "t", "t" to "d", "g" to "k", "k" to "g", "j" to "q", "q" to "j", "z" to "c", "c" to "z", "zh" to "ch", "ch" to "zh",
        "s" to "sh", "sh" to "s", "x" to "s", "n" to "l", "l" to "n", "r" to "l", "f" to "h", "h" to "f",
    )
    private val CONFUSE_FIN = mapOf("an" to "ang", "ang" to "an", "en" to "eng", "eng" to "en", "in" to "ing", "ing" to "in", "ü" to "u", "u" to "ü", "ian" to "iang", "iang" to "ian", "uan" to "uang", "uang" to "uan")
    private val RETRO_PAIR = mapOf("zh" to "z", "z" to "zh", "ch" to "c", "c" to "ch", "sh" to "s")

    /**
     * Từ tương tự để luyện: cùng âm khác thanh, cặp phụ âm dễ lẫn (bật hơi, cong/phẳng lưỡi, n/l…), cặp vần (-n/-ng, u/ü).
     * vocab: (chữ, pinyin số, nghĩa). Trả tối đa max từ, không trùng chữ mẫu.
     */
    fun similarWords(hanzi: String, pinyin: String, vocab: List<Triple<String, String, String>>, maxWords: Int = 3): List<WordRef> {
        val syls = Pinyin.split(pinyin).mapNotNull { runCatching { Pinyin.parse(it) }.getOrNull() }
        if (syls.isEmpty()) return emptyList()
        data class V(val h: String, val p: String, val vi: String, val s: List<Syl>)
        val pool = vocab.mapNotNull { (h, p, vi) ->
            if (h == hanzi) return@mapNotNull null
            val s = Pinyin.split(p).mapNotNull { runCatching { Pinyin.parse(it) }.getOrNull() }
            if (s.isEmpty()) null else V(h, p, vi, s)
        }.distinctBy { it.h }
        val out = LinkedHashMap<String, WordRef>()
        fun add(v: V, why: String) { if (out.size < maxWords && !out.containsKey(v.h)) out[v.h] = WordRef(v.h, v.p, v.vi, why) }
        val single = syls.size == 1
        for ((i, t) in syls.withIndex()) {
            val sameLen = pool.filter { it.s.size == syls.size }
            /* cùng âm khác thanh (ở vị trí i, các âm khác giống hệt) */
            sameLen.firstOrNull { v -> v.s.indices.all { k -> if (k == i) v.s[k].base == t.base && v.s[k].tone != t.tone else v.s[k].base == syls[k].base && v.s[k].tone == syls[k].tone } }
                ?.let { add(it, "cùng âm, khác thanh: ${NAME[it.s[i].tone] ?: ""}") }
            if (single) pool.filter { it.s.size == 1 && it.s[0].base == t.base && it.s[0].tone != t.tone }.take(2).forEach { add(it, "cùng âm, khác thanh") }
            /* cặp phụ âm dễ lẫn */
            CONFUSE_INIT[t.init]?.let { alt ->
                val why = when { ASP[t.init] == alt || ASP_REV[t.init] == alt -> "$alt / ${t.init}: khác bật hơi"; RETRO_PAIR[t.init] == alt -> "$alt / ${t.init}: lưỡi cong / phẳng"; else -> "$alt / ${t.init} dễ lẫn" }
                pool.firstOrNull { v -> v.s.size == 1 && v.s[0].init == alt && v.s[0].fin == t.fin }?.let { add(it, why) }
                    ?: pool.firstOrNull { v -> v.s.size == syls.size && v.s[i].init == alt && v.s[i].fin == t.fin }?.let { add(it, why) }
            }
            CONFUSE_FIN[t.fin]?.let { alt ->
                pool.firstOrNull { v -> v.s.size == 1 && v.s[0].init == t.init && v.s[0].fin == alt }?.let { add(it, "vần ${t.fin} / $alt dễ lẫn") }
            }
            if (out.size >= maxWords) break
        }
        return out.values.toList()
    }

    /** Nhãn đặc điểm của câu để chọn mục "lỗi thường gặp" (khớp trường tags trong pronunciation.json) */
    fun tags(hanzi: String, pinyin: String): Set<String> {
        val syls = Pinyin.split(pinyin).mapNotNull { runCatching { Pinyin.parse(it) }.getOrNull() }
        val out = HashSet<String>()
        syls.forEach { s ->
            if (s.init.isNotEmpty()) out += "init:" + s.init
            out += "fin:" + s.fin
            out += "tone:" + s.tone
        }
        if (sandhiNotes(hanzi, pinyin).isNotEmpty()) out += "sandhi"
        return out
    }

    private fun han(s: String): List<String> {
        val out = ArrayList<String>(); var i = 0
        while (i < s.length) { val cp = s.codePointAt(i); val n = Character.charCount(cp); if (cp == 0x3007 || cp in 0x3400..0x9FFF || cp in 0x20000..0x2FFFF || cp in 0xF900..0xFAFF) out += s.substring(i, i + n); i += n }
        return out
    }

    /** Thanh thực khi nói của từng âm tiết sau biến điệu: 3+3 → 2+3 (cả chuỗi 3 liền: các chữ trước chữ cuối đều → 2), 不 + 4 → 2, 一 + 4/5 → 2, 一 + 1/2/3 → 4 */
    fun spokenTones(hanzi: String, pinyin: String): List<Int> {
        val sy = Pinyin.split(pinyin)
        val t = sy.map { runCatching { Pinyin.parse(it) }.getOrNull()?.tone ?: 5 }.toMutableList()
        val cs = han(hanzi); val aligned = cs.size == sy.size
        val orig = t.toList()
        for (i in 0 until t.size - 1) {
            val ch = if (aligned) cs[i] else ""
            val next = orig[i + 1]
            when {
                ch == "不" && next == 4 -> t[i] = 2
                ch == "一" && (i == 0 || cs.getOrNull(i - 1) != "第") && orig[i] == 1 -> t[i] = if (next == 4 || next == 5) 2 else if (next in 1..3) 4 else 1
                orig[i] == 3 && next == 3 -> t[i] = 2
            }
        }
        return t
    }

    /** Cảnh báo biến điệu trong câu (3+3, 不, 一, nửa thanh 3) */
    fun sandhiNotes(hanzi: String, pinyin: String): List<String> {
        val sy = Pinyin.split(pinyin)
        val ps = sy.map { runCatching { Pinyin.parse(it) }.getOrNull() }
        val cs = han(hanzi)
        val aligned = cs.size == sy.size
        val out = LinkedHashSet<String>()
        for (i in 0 until ps.size - 1) {
            val a = ps[i] ?: continue; val b = ps[i + 1] ?: continue
            val ch = if (aligned) cs[i] else ""
            val pair = if (aligned) cs[i] + cs[i + 1] else ""
            when {
                ch == "不" && b.tone == 4 -> out += "不 trước thanh 4 đọc bú: $pair → bú ${mark(sy[i + 1])}."
                ch == "一" && b.tone == 4 && (i == 0 || cs.getOrNull(i - 1) != "第") -> out += "一 trước thanh 4 đọc yí: $pair → yí ${mark(sy[i + 1])}."
                ch == "一" && b.tone in 1..3 && (i == 0 || cs.getOrNull(i - 1) != "第") -> out += "一 trước thanh 1, 2, 3 đọc yì: $pair → yì ${mark(sy[i + 1])}."
                ch == "一" && b.tone == 5 -> out += "一 trước 個 (đọc nhẹ) đọc yí: $pair → yí ge."
                a.tone == 3 && b.tone == 3 -> out += "Hai thanh 3 liền nhau${if (pair.isNotEmpty()) " ($pair)" else ""}: chữ đầu đọc thành thanh 2 → ${mark(a.spell + "2")} ${mark(sy[i + 1])}."
                a.tone == 3 && b.tone in setOf(1, 2, 4, 5) -> out += "Thanh 3 đứng trước thanh khác${if (ch.isNotEmpty()) " ($ch)" else ""} chỉ đọc nửa đầu: trầm thấp, không lên lại."
            }
        }
        return out.toList().take(3)
    }
}
