package app.hoctienghoa.dailoan.core.srs

import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.state.CustomCard
import app.hoctienghoa.dailoan.state.SrsCard
import app.hoctienghoa.dailoan.state.Store

/* [Agent A] Thẻ nhớ SM-2 rút gọn, port từ app.js (cardsOf, cardsPart, grade, dueCards, retention, ivLabel). */

/** type: 'v' từ vựng, 'r' bộ thủ, 'c' thẻ tự thêm. id giống bản web: "<sid>:v<i>", "<sid>:r<i>", "c<time>" */
data class Card(val id: String, val front: String, val pinyin: String, val back: String, val hv: String = "", val note: String = "", val sid: String, val type: Char)

object Srs {
    const val DAY = 86_400_000L
    const val FORGET_DELAY = 10 * 60_000L

    /* Thẻ của toàn khoá (từ vựng + bộ thủ), dựng lại khi Content được nạp lại */
    @Volatile private var allCache: Pair<List<Session>, Map<String, Card>>? = null
    private fun allCards(): Map<String, Card> {
        val sessions = Content.sessions
        allCache?.let { if (it.first === sessions) return it.second }
        val m = LinkedHashMap<String, Card>()
        sessions.forEach { s -> cardsOf(s).forEach { m[it.id] = it } }
        allCache = sessions to m
        return m
    }
    private fun customCard(c: CustomCard) = Card(c.id, c.front, c.pinyin, c.back, c.hv, c.note, sid = "custom", type = 'c')

    fun cardsOf(s: Session): List<Card> {
        val out = ArrayList<Card>()
        s.vocab.forEachIndexed { i, v -> out += Card("${s.id}:v$i", v.h, v.p, v.vi, v.hv, v.note, s.id, 'v') }
        s.radicals.forEachIndexed { i, r -> out += Card("${s.id}:r$i", r.r, r.p, r.hv + " · " + r.vi, "", "Ví dụ: " + r.ex, s.id, 'r') }
        return out
    }

    /** part 'A' = nửa đầu từ vựng + nửa đầu bộ thủ; 'B' = phần còn lại */
    fun cardsPart(s: Session, part: Char): List<Card> {
        val all = cardsOf(s)
        val cards = all.filter { it.type == 'v' }; val half = (cards.size + 1) / 2
        val rads = all.filter { it.type == 'r' }; val rh = (rads.size + 1) / 2
        return if (part == 'A') cards.take(half) + rads.take(rh) else cards.drop(half) + rads.drop(rh)
    }

    fun card(id: String): Card? = allCards()[id] ?: Store.s.custom.firstOrNull { it.id == id }?.let { customCard(it) }

    /**
     * Trạng thái mới của thẻ sau khi chấm g (0 quên, 1 khó, 2 tốt, 3 dễ) tại thời điểm now. Hàm thuần, giống grade() của web:
     * quên → 10 phút, iv = 0; khó → iv×1.2; tốt → iv×ease (lần đầu 1 ngày); dễ → iv×ease×1.3 (lần đầu 3 ngày), ease +0.15.
     */
    fun next(c: SrsCard, g: Int, now: Long): SrsCard {
        val n = c.copy()
        val e = ease(c)
        when (g) {
            0 -> { n.iv = 0; n.lapses++; n.ease = maxOf(1.3, e - 0.2).toFloat(); n.due = now + FORGET_DELAY }
            1 -> { n.iv = maxOf(1, Math.round(c.iv * 1.2).toInt()); n.ease = maxOf(1.3, e - 0.15).toFloat(); n.due = now + n.iv * DAY }
            2 -> { n.iv = if (c.iv == 0) 1 else Math.round(c.iv * e).toInt(); n.due = now + n.iv * DAY }
            else -> { n.iv = if (c.iv == 0) 3 else Math.round(c.iv * e * 1.3).toInt(); n.ease = (e + 0.15).toFloat(); n.due = now + n.iv * DAY }
        }
        n.reps++; n.last = now
        return n
    }
    /* ease lưu dạng Float; mọi giá trị là bội của 0.05 nên làm tròn 2 chữ số để nhân giống bản web (double) */
    private fun ease(c: SrsCard): Double = Math.round(c.ease * 100.0) / 100.0

    /** Khoảng ôn kế tiếp (số ngày) nếu chấm g; g = 0 trả 0 (10 phút) */
    fun nextInterval(c: SrsCard, g: Int): Int = if (g == 0) 0 else next(c, g, 0).iv

    /** g: 0 quên, 1 khó, 2 tốt, 3 dễ. Cập nhật Store.s.srs và gọi Store.changed() */
    fun grade(id: String, g: Int) {
        val cur = Store.s.srs[id] ?: SrsCard()
        Store.s.srs[id] = next(cur, g, System.currentTimeMillis())
        Store.changed()
    }

    fun isLearned(id: String): Boolean = (Store.s.srs[id]?.reps ?: 0) > 0

    fun dueCards(): List<Card> {
        val now = System.currentTimeMillis()
        return Store.s.srs.entries.filter { it.value.due <= now }.mapNotNull { card(it.key) }
    }

    /** n thẻ hay quên nhất (nhiều lần quên nhất, rồi ease thấp nhất) */
    fun weakCards(n: Int = 15): List<Card> =
        Store.s.srs.entries.filter { card(it.key) != null }
            .sortedWith(compareByDescending<Map.Entry<String, SrsCard>> { it.value.lapses }.thenBy { it.value.ease })
            .take(n).mapNotNull { card(it.key) }

    /** Hàng đợi khối "Ôn cả tuần": toàn bộ thẻ của tuần + n thẻ hay quên nhất (không trùng) */
    fun weekReview(s: Session, n: Int = 15): List<Card> {
        val own = cardsOf(s); val ids = own.map { it.id }.toSet()
        return own + weakCards(n).filter { it.id !in ids }
    }

    fun retention(): Int? {
        var good = 0; var tot = 0
        Store.s.srs.values.forEach { tot += it.reps; good += it.reps - it.lapses }
        return if (tot > 0) Math.round(100.0 * good / tot).toInt() else null
    }

    fun ivLabel(id: String, g: Int): String {
        if (g == 0) return "10 phút"
        return nextInterval(Store.s.srs[id] ?: SrsCard(), g).toString() + " ngày"
    }

    fun addCustom(front: String, pinyin: String, back: String, hv: String): Card {
        val c = CustomCard("c" + System.currentTimeMillis(), front, pinyin, back, hv)
        Store.s.custom.add(c)
        Store.s.srs.getOrPut(c.id) { SrsCard() }
        Store.changed()
        return customCard(c)
    }

    fun removeCustom(id: String) {
        Store.s.custom.removeAll { it.id == id }
        Store.s.srs.remove(id)
        Store.changed()
    }
}
