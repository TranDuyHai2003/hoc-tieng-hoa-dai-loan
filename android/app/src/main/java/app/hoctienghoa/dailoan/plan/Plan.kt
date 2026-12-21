package app.hoctienghoa.dailoan.plan

import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.data.PracticeItem
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.state.DayState
import app.hoctienghoa.dailoan.state.Store

/* [Agent A] Port daySpec/dayDone/currentDay/isPassed/isUnlocked/itemsOf/speakCount từ app.js (bản mới nhất). */

enum class Block { CARDS, LEARN, WORDS, SPEAK, QUIZ, TONE, SELF, LISTEN_ALL, PAIRS }

/** mode: CARDS: due|new|weak · QUIZ: vocab|listen|final|rad|chars|order. part: 'A'/'B'. kind: loại câu của SPEAK. field: tên trường điểm trong DayState */
data class TaskArg(
    val mode: String = "", val part: Char = 'A', val kind: String = "", val min: Int = 0, val target: Int = 0,
    val n: Int = 0, val field: String = "", val recall: Boolean = false, val short: Boolean = false,
)
data class Task(val id: String, val label: String, val prog: Int, val target: Int, val block: Block, val arg: TaskArg) { val done: Boolean get() = prog >= target }
data class DaySpec(val d: Int, val title: String, val mins: Int, val tasks: List<Task>, val done: Boolean)

object Plan {
    val DAY_NAMES = listOf("", "Ngày 1", "Ngày 2", "Ngày 3", "Ngày 4", "Ngày 5", "Thứ 7", "Chủ nhật")

    /** kind: dlg | dlg2 | drill | sent | read | vocA | vocB | voc | all (giống itemsOf của web, cùng key) */
    fun itemsOf(s: Session, kind: String): List<PracticeItem> {
        var items = ArrayList<PracticeItem>()
        val vocab = s.vocab.mapIndexed { i, x -> PracticeItem("v$i", x.h, x.p, x.vi, note = x.note, hv = x.hv) }
        val half = (vocab.size + 1) / 2
        val all = kind == "all"
        if (kind == "dlg" || all) s.dialog.forEachIndexed { i, d -> items += PracticeItem("d$i", d.h, d.p, d.vi, who = d.who) }
        if (kind == "dlg2" || all) s.dialog2.forEachIndexed { i, d -> items += PracticeItem("e$i", d.h, d.p, d.vi, who = d.who) }
        if (kind == "drill" || all) s.drills.forEachIndexed { i, d ->
            d.slots.forEachIndexed { k, slot ->
                val parts = slot.h.split('，'); val pp = slot.p.split('，'); val vis = slot.vi.split(", ")
                var h = d.pattern; var p = d.py; var vi = d.vi
                parts.forEachIndexed { j, x ->
                    h = h.replaceFirst("{}", x)
                    p = p.replaceFirst("{}", pp.getOrElse(j) { "" }.trim())
                    vi = vi.replaceFirst("___", vis.getOrNull(j)?.takeIf { it.isNotEmpty() } ?: slot.vi)
                }
                items += PracticeItem("x${i}_$k", h, p, vi, note = "Mẫu: " + d.pattern + " (" + d.vi + ")")
            }
        }
        if (kind == "sent" || all) s.sentences.forEachIndexed { i, x -> items += PracticeItem("s$i", x.h, x.p, x.vi, note = x.note) }
        if (kind == "read" || all) s.reading?.text?.forEachIndexed { i, x -> items += PracticeItem("r$i", x.h, x.p, x.vi) }
        if (kind == "vocA") items = ArrayList(vocab.take(half))
        if (kind == "vocB") items = ArrayList(vocab.drop(half))
        if (kind == "voc" || all) items.addAll(vocab)
        return items
    }

    fun speakCount(ds: DayState, items: List<PracticeItem>, min: Int): Int =
        items.count { (ds.speak[it.key] ?: 0) >= min || ds.manual[it.key] == true }

    /* Chữ mới của tuần theo phần (để ghi trong nhãn nhiệm vụ học từ) */
    private fun newCharCount(s: Session, part: Char): Int = runCatching { CourseIndex.get().newCharsOf(s.id, part).size }.getOrDefault(0)

    fun daySpec(s: Session, d: Int): DaySpec {
        val ds = Store.day(s.id, d)
        val due = Srs.dueCards().size
        val sp = Store.s.settings.speakPass; val qp = Store.s.settings.quizPass
        val t = ArrayList<Task>()

        fun review() = t.add(Task("review", if (due > 0) "Ôn $due thẻ đến hạn" else "Ôn thẻ đến hạn (hôm nay không có thẻ nào)",
            if (ds.review || due == 0) 1 else 0, 1, Block.CARDS, TaskArg(mode = "due")))
        fun learn(part: Char) {
            val cs = Srs.cardsPart(s, part)
            val done = cs.count { (Store.s.srs[it.id]?.reps ?: 0) > 0 }
            val nv = itemsOf(s, if (part == 'A') "vocA" else "vocB").size
            val nc = newCharCount(s, part)
            if (cs.isNotEmpty()) t.add(Task("learn$part",
                "Học " + (if (nv > 0) "$nv từ mới" else "${cs.size} bộ thủ") + " (phần " + (if (part == 'A') "1" else "2") + "): từng từ một, nghe, Hán Việt, " +
                    (if (nc > 0) "mặt chữ $nc chữ mới, " else "") + "đọc to, rồi nhớ lại bằng thẻ",
                done, cs.size, Block.WORDS, TaskArg(part = part)))
        }
        fun speak(kind: String, label: String, ratio: Double, min: Int, fixed: Int = 0, recall: Boolean = false): Boolean {
            val items = itemsOf(s, kind); if (items.isEmpty()) return false
            val target = if (fixed > 0) fixed else maxOf(1, Math.ceil(items.size * ratio).toInt())
            t.add(Task("speak" + kind + (if (recall) "R" else ""),
                label.replace("{n}", items.size.toString()).replace("{t}", target.toString()).replace("{p}", min.toString()),
                minOf(target, speakCount(ds, items, min)), target, Block.SPEAK, TaskArg(kind = kind, min = min, target = target, recall = recall)))
            return true
        }
        fun quiz(mode: String, n: Int, label: String, field: String, min: Int) {
            val v = ds.field(field)
            t.add(Task("quiz$mode", "$label (cao nhất: $v%)", if (v >= min) 1 else 0, 1, Block.QUIZ, TaskArg(mode = mode, n = n, field = field, min = min)))
        }
        fun charQuiz() {
            if (s.radicals.isNotEmpty() || s.index < 6 || QuizGen.charQuizPool(s).size < 4) return
            quiz("chars", 8, "Kiểm tra mặt chữ 8 câu (bộ thủ, phần gợi âm, chữ theo bộ), đạt ≥ 75%", "charq", 75)
        }
        fun order() {
            val n = minOf(6, QuizGen.orderPoolSize(s)); if (n < 3) return
            quiz("order", n, "Sắp xếp từ thành câu ($n câu, luyện trật tự từ khác tiếng Việt), đạt ≥ $qp%", "order", qp)
        }
        fun pairs() {
            if (s.phaseId != "p0" && s.phaseId != "p1") return
            t.add(Task("pairs", "Nghe phân biệt 10 cặp âm người Việt hay lẫn (ưu tiên cặp của tuần này), đúng ≥ 8/10 (cao nhất: ${ds.pairs}/10)",
                if (ds.pairs >= 8) 1 else 0, 1, Block.PAIRS, TaskArg()))
        }
        fun self(label: String, short: Boolean) = t.add(Task("self", label, if (ds.self) 1 else 0, 1, Block.SELF, TaskArg(short = short)))
        fun listenAll(label: String, target: Int) = t.add(Task("listenAll", label, minOf(target, ds.listenAll), target, Block.LISTEN_ALL, TaskArg()))

        val title: String; val mins: Int
        when (d) {
            1 -> {
                title = "Mở bài, từ mới phần 1 và mẫu câu"; mins = 30
                review()
                t.add(Task("seen", "Mở bài: mục tiêu tuần, mẹo cho người Việt và lý thuyết (3–5 phút)", if (ds.seen) 1 else 0, 1, Block.LEARN, TaskArg(part = 'A')))
                learn('A')
                speak("sent", "Mẫu câu: nghe & nhại {n} câu, ≥{p} điểm cho ít nhất {t} câu", 0.6, sp)
                self("Nói 1 câu của riêng bạn với từ vừa học (ghi âm hoặc nhận dạng)", true)
            }
            2 -> {
                title = "Từ mới phần 2 và hội thoại"; mins = 30
                review(); learn('B')
                if (!speak("dlg", "Hội thoại: nghe cả đoạn không nhìn chữ, rồi nhại {n} câu, ≥{p} điểm cho ít nhất {t} câu", 0.6, sp))
                    if (!speak("read", "Bài đọc: nghe cả bài không nhìn chữ, rồi đọc to {n} câu, ≥{p} điểm cho ít nhất {t} câu", 0.6, sp))
                        speak("voc", "Đọc {n} từ vựng, chấm ≥{p} cho ít nhất {t} từ", 0.6, sp)
                if (s.dialog.isNotEmpty()) t.add(Task("shadow", "Nhại cả hội thoại 1 lượt (máy đọc, bạn nhại trong chỗ nghỉ)",
                    minOf(1, ds.shadow), 1, Block.SPEAK, TaskArg(kind = "dlg", min = sp, target = 0)))
            }
            3 -> {
                title = "Ngữ pháp và mẫu câu"; mins = 30
                review()
                quiz("vocab", 10, "Kiểm tra 10 câu từ vựng, đạt ≥ $qp%", "quiz", qp)
                if (!speak("drill", "Luyện mẫu câu thay thế: đọc {n} câu, ≥{p} điểm cho ít nhất {t} câu", 0.6, sp))
                    speak("all", "Chấm điểm ≥{p} cho {t} câu bất kỳ trong bài", 0.0, 80, 3)
                order()
                if (s.toneDrill) t.add(Task("tone", "Nghe đoán thanh điệu 10 lần, đúng ≥ 70% (cao nhất: ${ds.tone}%)",
                    if (ds.tone >= 70) 1 else 0, 1, Block.TONE, TaskArg()))
            }
            4 -> {
                title = "Nghe hiểu và đọc"; mins = 25
                review()
                quiz("listen", 10, "Nghe hiểu 10 câu (nghe rồi chọn nghĩa), đạt ≥ $qp%", "listen", qp)
                val hasD2 = speak("dlg2", "Hội thoại 2: nghe cả đoạn không nhìn chữ, rồi nhại {n} câu, ≥{p} điểm cho ít nhất {t} câu", 0.6, sp)
                if (!speak("read", "Bài đọc: nghe cả bài không nhìn chữ, rồi đọc to {n} câu, ≥{p} điểm cho ít nhất {t} câu", if (hasD2) 0.4 else 0.6, sp) && !hasD2)
                    speak("voc", "Đọc lại {n} từ vựng, ≥{p} điểm cho ít nhất {t} từ", 0.6, sp)
                if (s.radicals.isNotEmpty()) quiz("rad", 10, "Kiểm tra 10 bộ thủ, đạt ≥ $qp%", "rad", qp)
                charQuiz()
            }
            5 -> {
                title = "Tổng kết tuần"; mins = 30
                review()
                quiz("final", 15, "Kiểm tra tổng hợp 15 câu, đạt ≥ $qp%", "quiz", qp)
                if (!speak("sent", "Dịch nói: nhìn nghĩa tiếng Việt, tự nói câu tiếng Hoa ({n} câu), ≥{p} điểm cho ít nhất {t} câu", 0.5, sp, 0, recall = true))
                    speak("voc", "Dịch nói: nhìn nghĩa, nói từ tiếng Hoa ({n} từ), ≥{p} điểm cho ít nhất {t} từ", 0.5, sp, 0, recall = true)
                self("Tự dùng: ghi âm 1 phút theo đề bài tuần này", false)
            }
            6 -> {
                title = "Ôn cả tuần"; mins = 20
                review()
                t.add(Task("weak", "Ôn lại toàn bộ ${Srs.cardsOf(s).size} thẻ của tuần + 15 thẻ hay quên nhất", if (ds.weak) 1 else 0, 1, Block.CARDS, TaskArg(mode = "weak")))
                speak("all", "Đọc to lại, chấm ≥{p} cho {t} câu bất kỳ", 0.0, sp, 5)
                listenAll("Nghe cả hội thoại / bài đọc 1 lượt không nhìn chữ", 1)
                pairs()
            }
            else -> {
                title = "Nhẹ nhàng, 5 phút"; mins = 5
                review()
                listenAll("Nghe cả bài 2 lượt cho quen tai (không cần nhìn chữ)", 2)
            }
        }
        val all = t.all { it.done }
        if (all && !ds.completed) { ds.completed = true; Store.changed() }
        return DaySpec(d, title, mins, t, all || ds.completed)
    }

    /** Ngày đã xong thì giữ là xong (kể cả khi lịch có thêm nhiệm vụ mới). Ngày cũ chưa có cờ: nếu đã học sang ngày sau thì coi như xong */
    fun dayDone(s: Session, d: Int): Boolean {
        if (daySpec(s, d).done) return true
        if (!Store.s.settings.strict) return false
        val st = Store.sess(s.id)
        for (k in d + 1..7) {
            val x = st.days[k]
            if (x != null && x.hasActivity()) { Store.day(s.id, d).completed = true; Store.changed(); return true }
        }
        return false
    }

    fun currentDay(s: Session): Int { for (d in 1..7) if (!dayDone(s, d)) return d; return 7 }

    fun isPassed(s: Session): Boolean {
        val st = Store.sess(s.id)
        if (st.passed) return true
        for (d in 1..7) if (!dayDone(s, d)) return false
        st.passed = true; st.passedAt = System.currentTimeMillis(); Store.changed()
        return true
    }

    /** Gọi sau mỗi lần ghi điểm; trả true nếu tuần vừa hoàn thành (để chúc mừng) */
    fun recheckPass(s: Session): Boolean {
        val st = Store.sess(s.id)
        return !st.passed && isPassed(s)
    }

    fun isUnlocked(s: Session): Boolean {
        if (!Store.s.settings.strict) return true
        if (s.index == 0) return true
        return isPassed(Content.sessions[s.index - 1])
    }

    fun isDayUnlocked(s: Session, d: Int): Boolean {
        if (!Store.s.settings.strict) return true
        if (d == 1) return true
        return dayDone(s, d - 1)
    }

    fun nextSession(): Session = Content.sessions.firstOrNull { !isPassed(it) } ?: Content.sessions.last()
}
