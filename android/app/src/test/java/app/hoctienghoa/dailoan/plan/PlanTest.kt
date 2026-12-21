package app.hoctienghoa.dailoan.plan

import app.hoctienghoa.dailoan.core.TestData
import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.state.Store
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PlanTest {
    @Before fun setUp() { TestData.load(); TestData.resetState() }

    @Test fun itemsKeys() {
        val s = Content.sessions.first { it.drills.isNotEmpty() && it.dialog.isNotEmpty() }
        val all = Plan.itemsOf(s, "all")
        assertTrue(all.any { it.key == "d0" })
        assertTrue(all.any { it.key == "x0_0" })
        assertTrue(all.any { it.key == "v0" })
        val drill = Plan.itemsOf(s, "drill")
        assertTrue(drill.none { it.hanzi.contains("{}") || it.pinyin.contains("{}") })
        val a = Plan.itemsOf(s, "vocA"); val b = Plan.itemsOf(s, "vocB")
        assertEquals(s.vocab.size, a.size + b.size)
        assertEquals((s.vocab.size + 1) / 2, a.size)
    }

    @Test fun day1Fresh() {
        val s = Content.sessions[0]
        val spec = Plan.daySpec(s, 1)
        assertEquals("review", spec.tasks[0].id)
        assertTrue(spec.tasks[0].done)          // chưa có thẻ đến hạn
        assertTrue(spec.tasks.any { it.id == "seen" && it.block == Block.LEARN })
        assertTrue(spec.tasks.any { it.id == "learnA" && it.block == Block.WORDS && it.arg.part == 'A' })
        assertTrue(spec.tasks.any { it.id == "self" && it.arg.short })
        assertFalse(spec.done)
        assertEquals(1, Plan.currentDay(s))
        assertFalse(Plan.isDayUnlocked(s, 2))
        assertFalse(Plan.isUnlocked(Content.sessions[1]))
        assertEquals(s, Plan.nextSession())
        Store.s.settings.strict = false
        assertTrue(Plan.isDayUnlocked(s, 3)); assertTrue(Plan.isUnlocked(Content.sessions[5]))
    }

    @Test fun completeDay1Latches() {
        val s = Content.sessions.first { it.sentences.isNotEmpty() && it.vocab.isNotEmpty() }
        val ds = Store.day(s.id, 1)
        ds.seen = true; ds.self = true
        Srs.cardsPart(s, 'A').forEach { Srs.grade(it.id, 3) }
        Plan.itemsOf(s, "sent").forEach { ds.speak[it.key] = 90 }
        val spec = Plan.daySpec(s, 1)
        assertTrue(spec.tasks.joinToString { it.id + ":" + it.prog + "/" + it.target }, spec.done)
        assertTrue(ds.completed)
        /* xoá điểm: ngày vẫn giữ là xong nhờ cờ completed */
        ds.speak.clear()
        assertTrue(Plan.daySpec(s, 1).done)
        assertTrue(Plan.dayDone(s, 1))
        assertEquals(2, Plan.currentDay(s))
    }

    @Test fun laterActivityMarksEarlierDayDone() {
        val s = Content.sessions[2]
        Store.day(s.id, 3).quiz = 50
        assertTrue(Plan.dayDone(s, 1))
        assertTrue(Store.day(s.id, 1).completed)
        Store.s.settings.strict = false
        assertFalse(Plan.dayDone(s, 4))
    }

    @Test fun passAndUnlock() {
        val s = Content.sessions[0]
        for (d in 1..7) Store.day(s.id, d).completed = true
        assertTrue(Plan.recheckPass(s))
        assertFalse(Plan.recheckPass(s))   // chỉ báo một lần
        assertTrue(Plan.isPassed(s))
        assertTrue(Plan.isUnlocked(Content.sessions[1]))
        assertEquals(Content.sessions[1], Plan.nextSession())
    }

    @Test fun thresholdsFromSettings() {
        val s = Content.sessions.first { it.vocab.isNotEmpty() }
        Store.s.settings.quizPass = 60
        Store.day(s.id, 3).quiz = 65
        val q = Plan.daySpec(s, 3).tasks.first { it.id == "quizvocab" }
        assertTrue(q.done); assertEquals(60, q.arg.min); assertEquals("quiz", q.arg.field); assertEquals(Block.QUIZ, q.block)
        Store.s.settings.quizPass = 80
        assertFalse(Plan.daySpec(s, 3).tasks.first { it.id == "quizvocab" }.done)
    }

    @Test fun everyDayOfEveryWeekBuilds() {
        Content.sessions.forEach { s ->
            for (d in 1..7) {
                val spec = Plan.daySpec(s, d)
                assertTrue("${s.id} d$d", spec.tasks.isNotEmpty())
                spec.tasks.filter { it.block == Block.SPEAK && it.id.startsWith("speak") }.forEach { assertTrue(it.target > 0) }
            }
            val d5 = Plan.daySpec(s, 5)
            if (s.vocab.isNotEmpty() || s.sentences.isNotEmpty()) assertTrue(s.id, d5.tasks.any { it.arg.recall })
        }
    }
}
