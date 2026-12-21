package app.hoctienghoa.dailoan.plan

import app.hoctienghoa.dailoan.core.TestData
import app.hoctienghoa.dailoan.data.Content
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class QuizGenTest {
    @Before fun setUp() { TestData.load(); TestData.resetState(); QuizGen.rnd = Random(42) }

    private fun q(tokens: List<String>) = Question(type = "order", tokens = tokens, ansH = tokens.joinToString(""), ansP = "", ansVi = "")

    @Test fun orderOkTimeSwap() {
        val x = q(listOf("我", "今天", "很", "忙"))
        assertTrue(QuizGen.orderOk(x, listOf("我", "今天", "很", "忙")))
        assertTrue(QuizGen.orderOk(x, listOf("今天", "我", "很", "忙")))
        assertTrue(QuizGen.orderOk(x, listOf("今", "天我", "很忙")))   // so chuỗi ghép
        assertFalse(QuizGen.orderOk(x, listOf("我", "很", "今天", "忙")))
        val y = q(listOf("我", "很", "忙"))
        assertFalse(QuizGen.orderOk(y, listOf("很", "我", "忙")))
    }

    @Test fun tokenize() {
        assertEquals(listOf("我", "今天", "很", "忙"), QuizGen.tokenize("我今天很忙。"))
        assertEquals(listOf("你", "叫", "什麼", "名字"), QuizGen.tokenize("你叫什麼名字？"))
        assertEquals(listOf("我", "有", "3", "個"), QuizGen.tokenize("我有3個"))
    }

    @Test fun orderQuiz() {
        val s = Content.sessions.first { QuizGen.orderPoolSize(it) >= 3 }
        val qs = QuizGen.make(s, "order", 6)
        assertTrue(qs.isNotEmpty())
        qs.forEach { o ->
            assertEquals(o.tokens.indices.toSet(), o.bank.toSet())
            assertTrue(QuizGen.orderOk(o, o.tokens))
            assertTrue(o.tokens.size in 3..8)
        }
    }

    private fun checkChoice(qs: List<Question>) = qs.forEach { x ->
        if (x.type == "typepy") assertTrue(x.answerPinyinNum.isNotEmpty())
        else {
            assertTrue("${x.type} ${x.options}", x.correct in x.options.indices)
            assertEquals(x.options.size, x.options.size)
        }
    }

    @Test fun vocabQuizzes() {
        Content.sessions.forEach { s ->
            for (mode in listOf("vocab", "listen", "final", "rad")) {
                val qs = QuizGen.make(s, mode, 10)
                checkChoice(qs)
                if (mode == "listen") qs.forEach { assertEquals("listen", it.type); assertEquals(it.ansH, it.autoSpeak) }
            }
        }
        val s = Content.sessions.first { it.vocab.size >= 10 }
        val qs = QuizGen.make(s, "vocab", 10)
        assertEquals(10, qs.size)
        qs.filter { it.type == "h2vi" }.forEach { assertEquals(it.ansVi, it.options[it.correct]); assertEquals(4, it.options.size) }
        qs.filter { it.type == "vi2h" }.forEach { assertEquals(it.ansH, it.options[it.correct]) }
    }

    @Test fun charQuiz() {
        val ss = Content.sessions.filter { it.radicals.isEmpty() && it.index >= 6 && QuizGen.charQuizPoolSize(it) >= 4 }
        assertTrue(ss.isNotEmpty())
        ss.forEach { s ->
            val qs = QuizGen.make(s, "chars", 8)
            assertTrue(s.id, qs.isNotEmpty())
            qs.forEach { x ->
                assertTrue(x.type in setOf("crad", "cwhich", "cphon"))
                assertTrue("${x.type} ${x.options}", x.correct in x.options.indices)
                assertTrue(x.options.size >= 2)
            }
        }
    }

    @Test fun toneAndPairs() {
        val s = Content.sessions.first { it.toneDrill }
        val t = QuizGen.toneDrill(s)
        assertEquals(10, t.size)
        t.forEach { assertTrue(it.tone in 1..4); assertEquals(1, it.ch.length) }
        assertEquals(t.size, t.map { it.ch }.toSet().size)
        val wp = QuizGen.weekPairs(Content.sessions[0])
        val p = QuizGen.pairDrill(wp)
        assertEquals(10, p.size)
        assertEquals(10, p.map { it.pair }.toSet().size)
        p.forEach { assertTrue(it.side == 0 || it.side == 2) }
    }
}
