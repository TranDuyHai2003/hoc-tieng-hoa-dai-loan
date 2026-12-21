package app.hoctienghoa.dailoan.core.feedback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechFeedbackTest {
    private fun line(n: Int, f: (Float) -> Float) = FloatArray(n) { f(it / (n - 1f)) }
    private val vocab = listOf(
        Triple("媽", "ma1", "mẹ"), Triple("麻", "ma2", "cây gai; tê"), Triple("馬", "ma3", "con ngựa"), Triple("罵", "ma4", "mắng"),
        Triple("八", "ba1", "tám"), Triple("怕", "pa4", "sợ"), Triple("爸爸", "ba4 ba5", "bố"), Triple("你好", "ni3 hao3", "xin chào"),
        Triple("知", "zhi1", "biết"), Triple("資", "zi1", "tư"), Triple("吃", "chi1", "ăn"),
    )

    @Test fun tone1StartTooLow() {
        /* thanh 1 nhưng 30% đầu thấp hơn 4 nửa cung rồi mới lên phẳng */
        val pts = line(40) { t -> if (t < 0.3f) 4f + t * 6f else 8f }
        val iss = SpeechFeedback.toneIssues(pts, rel = 3f, target = 1)
        val start = iss.firstOrNull { it.seg == Seg.START }
        assertNotNull("phải có nhận xét đầu âm: $iss", start)
        assertTrue(start!!.st < 0)
        assertTrue(start.text.contains("thấp quá"))
        assertTrue(start.text.contains("cao ngay từ đầu"))
        assertEquals(-1, start.mark!!.dir)
        assertEquals(0f, start.mark!!.from, 0.001f)
    }

    @Test fun tone4EndDoesNotFall() {
        /* rơi 3 nửa cung rồi đứng ngang: cuối âm chưa rơi đủ */
        val pts = line(40) { t -> if (t < 0.4f) 10f - t * 7.5f else 7f }
        val iss = SpeechFeedback.toneIssues(pts, rel = 1f, target = 4)
        val end = iss.firstOrNull { it.seg == Seg.END }
        assertNotNull("phải có nhận xét cuối âm: $iss", end)
        assertTrue(end!!.st > 0)
        assertTrue(end.text.contains("chưa rơi xuống đủ"))
        assertEquals(1, end.mark!!.dir)
    }

    @Test fun flatTone4() {
        val pts = line(40) { t -> 6f + 0.3f * t }
        val iss = SpeechFeedback.toneIssues(pts, rel = 0.5f, target = 4)
        assertTrue("phải báo giọng phẳng: $iss", iss.any { it.text.contains("gần như phẳng") })
    }

    @Test fun goodTone1HasNoIssues() {
        val pts = line(40) { 8f }
        assertTrue(SpeechFeedback.toneIssues(pts, rel = 3f, target = 1).isEmpty())
    }

    @Test fun wholeTooLow() {
        val pts = line(40) { 3f }
        val iss = SpeechFeedback.toneIssues(pts, rel = -1f, target = 1)
        assertTrue(iss.first().text.startsWith("Cả âm thấp"))
    }

    @Test fun saidTone2ForTone1() {
        val w = SpeechFeedback.soundsLike("ma", 2, vocab)
        assertEquals("麻", w!!.h)
        assertEquals("cây gai; tê", w.vi)
        val fix = SpeechFeedback.toneFix(1, 2)
        assertTrue(fix.contains("thanh 2"))
        /* chữ ngoài vocab → charmap */
        assertEquals("嗎", SpeechFeedback.soundsLike("ma", 5, vocab, mapOf("嗎" to "ma5"))!!.h)
    }

    @Test fun tone23ConfusionNote() {
        assertTrue(SpeechFeedback.toneFix(3, 2).contains("dấu hỏi"))
    }

    @Test fun diagnoseRetroflexAndAspiration() {
        val d = SpeechFeedback.diagnose(listOf("zhi1", "ba4", "ni3"), listOf(3, 0, 2), listOf("zī", "pà", "nǐ"))
        assertEquals(2, d.size)
        assertEquals("zhī", d[0].target)
        val f0 = d[0].fixes.single()
        assertEquals("init", f0.part); assertEquals("zh", f0.soundId)
        assertTrue(f0.text.contains("cong"))
        val f1 = d[1].fixes.single()
        assertEquals("init", f1.part); assertTrue(f1.text.contains("giấy"))
    }

    @Test fun diagnoseFinalAndMissing() {
        val d = SpeechFeedback.diagnose(listOf("peng2", "you5"), listOf(3, 0), listOf("pén", ""))
        assertEquals("fin", d[0].fixes.single().part)
        assertTrue(d[0].fixes.single().text.contains("-ng"))
        assertEquals("miss", d[1].fixes.single().part)
    }

    @Test fun markToNum() {
        assertEquals("zhi1", SpeechFeedback.markToNum("zhī"))
        assertEquals("lv4", SpeechFeedback.markToNum("lǜ"))
        assertEquals("ma5", SpeechFeedback.markToNum("ma"))
    }

    @Test fun sandhi() {
        assertTrue(SpeechFeedback.sandhiNotes("你好", "ni3 hao3").any { it.contains("Hai thanh 3") && it.contains("ní") })
        assertTrue(SpeechFeedback.sandhiNotes("我很好", "wo3 hen3 hao3").any { it.contains("wó hěn") })
        assertTrue(SpeechFeedback.sandhiNotes("不是", "bu4 shi4").any { it.contains("bú") })
        assertTrue(SpeechFeedback.sandhiNotes("一個", "yi1 ge5").any { it.contains("yí") })
        assertTrue(SpeechFeedback.sandhiNotes("一天", "yi1 tian1").any { it.contains("yì") })
        assertTrue(SpeechFeedback.sandhiNotes("我們", "wo3 men5").any { it.contains("nửa") })
        assertTrue(SpeechFeedback.sandhiNotes("媽", "ma1").isEmpty())
    }

    @Test fun similarWords() {
        val s = SpeechFeedback.similarWords("媽", "ma1", vocab)
        assertTrue(s.size in 2..3)
        assertTrue(s.all { it.h != "媽" })
        assertTrue(s.any { it.h == "麻" || it.h == "馬" || it.h == "罵" })
        val z = SpeechFeedback.similarWords("知", "zhi1", vocab)
        assertTrue("cặp zh/z hoặc zh/ch: $z", z.any { it.h == "資" || it.h == "吃" })
        val b = SpeechFeedback.similarWords("八", "ba1", vocab)
        assertTrue("$b", b.any { it.h == "怕" && it.why.contains("bật hơi") })
    }

    @Test fun contourPerSyllable() {
        /* 2 âm tiết: âm 2 của bạn ngang trong khi mẫu rơi mạnh */
        val m = line(60) { t -> if (t < 0.5f) 8f else 8f - (t - 0.5f) * 20f }
        val u = line(60) { t -> if (t < 0.5f) 8f else 6f }
        val iss = SpeechFeedback.contourIssues(u, m, listOf(0.5f), listOf("bà", "ba"), listOf(4, 4))
        assertTrue("$iss", iss.isNotEmpty())
        assertTrue(iss.any { it.syl == 1 && it.text.startsWith("Âm 2") })
        val mk = iss.first { it.syl == 1 }.mark!!
        assertTrue(mk.from >= 0.5f)
    }

    @Test fun tags() {
        val t = SpeechFeedback.tags("知道", "zhi1 dao4")
        assertTrue("init:zh" in t); assertTrue("tone:1" in t); assertFalse("sandhi" in t)
    }

    @Test fun spokenTonesAndSandhiNotAnError() {
        assertEquals(listOf(2, 3), SpeechFeedback.spokenTones("你好", "ni3 hao3"))
        assertEquals(listOf(2, 4), SpeechFeedback.spokenTones("不是", "bu4 shi4"))
        assertEquals(listOf(4, 1), SpeechFeedback.spokenTones("一天", "yi1 tian1"))
        assertEquals(listOf(2, 5), SpeechFeedback.spokenTones("一個", "yi1 ge5"))
        /* máy nghe ní hǎo cho 你好: đúng biến điệu, không báo lỗi */
        val d = SpeechFeedback.diagnose(listOf("ni3", "hao3"), listOf(1, 2), listOf("ní", "hǎo"), SpeechFeedback.spokenTones("你好", "ni3 hao3"))
        assertTrue("$d", d.isEmpty())
    }
}
