package app.hoctienghoa.dailoan.core

import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.state.SrsCard
import app.hoctienghoa.dailoan.state.Store
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SrsTest {
    @Before fun setUp() { TestData.load(); TestData.resetState() }

    private val now = 1_000_000_000_000L
    private val day = Srs.DAY

    @Test fun goodProgression() {
        var c = SrsCard()
        c = Srs.next(c, 2, now); assertEquals(1, c.iv); assertEquals(now + day, c.due)
        c = Srs.next(c, 2, now); assertEquals(3, c.iv)   // round(1 × 2.5)
        c = Srs.next(c, 2, now); assertEquals(8, c.iv)   // round(3 × 2.5)
        c = Srs.next(c, 2, now); assertEquals(20, c.iv)
        assertEquals(4, c.reps); assertEquals(0, c.lapses); assertEquals(2.5f, c.ease, 1e-6f)
    }

    @Test fun easyHardForget() {
        var e = Srs.next(SrsCard(), 3, now)
        assertEquals(3, e.iv); assertEquals(2.65f, e.ease, 1e-5f)
        e = Srs.next(e, 3, now); assertEquals(10, e.iv)          // round(3 × 2.65 × 1.3) = round(10.335)
        val h = Srs.next(SrsCard(iv = 10), 1, now)
        assertEquals(12, h.iv); assertEquals(2.35f, h.ease, 1e-5f)
        assertEquals(1, Srs.next(SrsCard(), 1, now).iv)
        val f = Srs.next(SrsCard(iv = 20, ease = 1.4f), 0, now)
        assertEquals(0, f.iv); assertEquals(1, f.lapses); assertEquals(1.3f, f.ease, 1e-5f)
        assertEquals(now + 10 * 60_000L, f.due)
        /* sau khi quên, "Tốt" bắt đầu lại 1 ngày */
        assertEquals(1, Srs.next(f, 2, now).iv)
        /* ease sau nhiều lần khó: 2.5 → 2.35 → 2.2; iv 10 × 2.2 = 22 */
        var k = SrsCard(iv = 10)
        k = Srs.next(k, 1, now); k = Srs.next(k, 1, now)
        assertEquals(2.2f, k.ease, 1e-5f)
        assertEquals(Math.round(k.iv * 2.2).toInt(), Srs.next(k, 2, now).iv)
    }

    @Test fun gradeAndDue() {
        val s = Content.sessions[0]
        val cards = Srs.cardsOf(s)
        assertTrue(cards.isNotEmpty())
        assertEquals("${s.id}:v0", cards[0].id)
        val id = cards[0].id
        assertNotNull(Srs.card(id))
        assertFalse(Srs.isLearned(id))
        assertEquals("1 ngày", Srs.ivLabel(id, 2)); assertEquals("3 ngày", Srs.ivLabel(id, 3)); assertEquals("10 phút", Srs.ivLabel(id, 0))
        Srs.grade(id, 0)
        assertTrue(Srs.isLearned(id))
        assertTrue(Srs.dueCards().none { it.id == id })   // đến hạn sau 10 phút
        Store.s.srs[id]!!.due = 0
        assertTrue(Srs.dueCards().any { it.id == id })
        assertEquals(0, Srs.retention())
        Srs.grade(id, 2)
        assertEquals(50, Srs.retention())
        assertEquals(id, Srs.weakCards(1).first().id)
    }

    @Test fun parts() {
        val s = Content.sessions.first { it.radicals.isNotEmpty() && it.vocab.isNotEmpty() }
        val a = Srs.cardsPart(s, 'A'); val b = Srs.cardsPart(s, 'B')
        assertEquals(Srs.cardsOf(s).size, a.size + b.size)
        assertEquals((s.vocab.size + 1) / 2, a.count { it.type == 'v' })
    }

    @Test fun customCards() {
        assertNull(Srs.retention())
        val c = Srs.addCustom("書", "shu1", "sách", "thư")
        assertEquals('c', c.type)
        assertEquals("sách", Srs.card(c.id)!!.back)
        assertTrue(Srs.dueCards().any { it.id == c.id })
        Srs.removeCustom(c.id)
        assertNull(Srs.card(c.id))
        assertTrue(Store.s.srs[c.id] == null)
    }
}
