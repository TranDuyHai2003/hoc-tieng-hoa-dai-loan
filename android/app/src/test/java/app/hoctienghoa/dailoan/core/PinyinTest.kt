package app.hoctienghoa.dailoan.core

import app.hoctienghoa.dailoan.core.pinyin.Pinyin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PinyinTest {
    @Test fun parseBasics() {
        val p = Pinyin.parse("ni3")!!
        assertEquals("n", p.init); assertEquals("i", p.fin); assertEquals(3, p.tone); assertEquals("ni", p.base)
        assertEquals(5, Pinyin.parse("ma")!!.tone)
        assertEquals(5, Pinyin.parse("ma0")!!.tone)
        assertEquals("ü", Pinyin.parse("lv4")!!.fin)
        assertEquals("ü", Pinyin.parse("lu:4")!!.fin)
        assertEquals("üe", Pinyin.parse("xue2")!!.fin)
        assertEquals("ü", Pinyin.parse("ju3")!!.fin)
        assertEquals("ü", Pinyin.parse("yu2")!!.fin)
        assertEquals("üan", Pinyin.parse("yuan2")!!.fin)
        assertEquals("ui", Pinyin.parse("wei4")!!.fin)
        assertEquals("ia", Pinyin.parse("ya1")!!.fin)
        assertEquals("iu", Pinyin.parse("you3")!!.fin)
        assertEquals("iong", Pinyin.parse("yong4")!!.fin)
        assertEquals("zh", Pinyin.parse("zhong1")!!.init)
        assertEquals("üe", Pinyin.parse("lue4")!!.fin)
        assertNull(Pinyin.parse("你"))
        assertEquals(listOf("ni3", "hao3"), Pinyin.split(" ni3 hao3 "))
        assertEquals(listOf("xi1", "an1"), Pinyin.split("xi1'an1"))
    }

    @Test fun toneMarks() {
        assertEquals("nǐ hǎo", Pinyin.marks("ni3 hao3"))
        assertEquals("liú", Pinyin.toMark("liu2"))
        assertEquals("guì", Pinyin.toMark("gui4"))
        assertEquals("lǜ", Pinyin.toMark("lv4"))
        assertEquals("zhōu", Pinyin.toMark("zhou1"))
        assertEquals("xué", Pinyin.toMark("xue2"))
        assertEquals("ma", Pinyin.toMark("ma5"))
        assertEquals("你", Pinyin.toMark("你"))
    }

    @Test fun zhuyin() {
        assertEquals("ㄋㄧˇ ㄏㄠˇ", Pinyin.zhuyin("ni3 hao3"))
        assertEquals("ㄓ", Pinyin.toZhuyin("zhi1"))
        assertEquals("ㄕˋ", Pinyin.toZhuyin("shi4"))
        assertEquals("˙ㄇㄚ", Pinyin.toZhuyin("ma5"))
        assertEquals("ㄒㄩㄝˊ", Pinyin.toZhuyin("xue2"))
        assertEquals("ㄩˊ", Pinyin.toZhuyin("yu2"))
        assertEquals("ㄨㄛˇ", Pinyin.toZhuyin("wo3"))
        assertEquals("ㄓㄨㄥ", Pinyin.toZhuyin("zhong1"))
    }

    @Test fun numbers() {
        assertEquals("五", Pinyin.numHan(5))
        assertEquals("十", Pinyin.numHan(10))
        assertEquals("十五", Pinyin.numHan(15))
        assertEquals("二十", Pinyin.numHan(20))
        assertEquals("九十九", Pinyin.numHan(99))
        assertEquals("一百", Pinyin.numHan(100))
        assertEquals("一百零五", Pinyin.numHan(105))
        assertEquals("一百一十五", Pinyin.numHan(115))
        assertEquals("三百二十", Pinyin.numHan(320))
        assertEquals("二千零五", Pinyin.numHan(2005))
        assertEquals("一千二百三十四", Pinyin.numHan(1234))
        assertEquals("一二三四五", Pinyin.numHan(12345))
    }

    @Test fun normHeard() {
        assertEquals("三個", Pinyin.normHeard("3個", "三個"))
        assertEquals("兩個", Pinyin.normHeard("2個", "兩個"))
        assertEquals("二十二個", Pinyin.normHeard("22個", "二十二個"))
        assertEquals("二", Pinyin.normHeard("2", "一二三"))
        assertEquals("三點半", Pinyin.normHeard("3:30", "三點半"))
        assertEquals("三點三十", Pinyin.normHeard("3:30", "三點三十"))
        assertEquals("十點十五分", Pinyin.normHeard("10：15", "十點十五分"))
        assertEquals("八點", Pinyin.normHeard("8:00", "八點"))
        assertEquals("二零二四年", Pinyin.normHeard("2024年", "二零二四年"))
        assertEquals("一二三四五六", Pinyin.normHeard("123456", ""))
        assertEquals("一百塊", Pinyin.normHeard("100塊", "一百塊"))
    }

    private val cm = mapOf(
        "你" to "ni3", "好" to "hao3", "是" to "shi4", "四" to "si4", "我" to "wo3", "老" to "lao3", "師" to "shi1",
        "媽" to "ma1", "馬" to "ma3", "嗎" to "ma5", "藍" to "lan2", "南" to "nan2", "星" to "xing1", "心" to "xin1",
    )

    @Test fun scoreExact() {
        val r = Pinyin.score("你好", "ni3 hao3", "你好", cm)
        assertEquals(100, r.score); assertEquals(listOf(2, 2), r.matched)
        val r2 = Pinyin.score("你好！", "ni3 hao3", "你好。", cm)
        assertEquals(100, r2.score)
    }

    @Test fun scoreNearPair() {
        val r = Pinyin.score("是", "shi4", "四", cm)
        assertEquals(listOf(3), r.matched)
        assertEquals(50, r.score)
        assertEquals(listOf("sì"), r.heardAt)
        val s = Pinyin.score("我是老師", "wo3 shi4 lao3 shi1", "我四老師", cm)
        assertEquals(listOf(2, 3, 2, 2), s.matched)
        assertEquals(88, s.score)
        assertEquals("wǒ sì lǎo shī", s.heardPinyin)
        /* n/l */
        assertEquals(listOf(3), Pinyin.score("藍", "lan2", "南", cm).matched)
        /* in/ing */
        assertEquals(listOf(3), Pinyin.score("星", "xing1", "心", cm).matched)
    }

    @Test fun scoreWrongTone() {
        val r = Pinyin.score("媽", "ma1", "馬", cm)
        assertEquals(listOf(1), r.matched); assertEquals(70, r.score)
        /* thanh nhẹ được dễ dãi */
        val n = Pinyin.score("嗎", "ma5", "馬", cm)
        assertEquals(listOf(2), n.matched); assertEquals(100, n.score)
    }

    @Test fun scoreMissingAndWrong() {
        val r = Pinyin.score("你好", "ni3 hao3", "你", cm)
        assertEquals(listOf(2, 0), r.matched)
        assertEquals(50, r.score)
        val w = Pinyin.score("你好", "ni3 hao3", "", cm)
        assertEquals(0, w.score)
        assertTrue(w.matched.all { it == 0 })
    }

    @Test fun singleTone() {
        assertEquals(1, Pinyin.singleTone("媽", "ma1"))
        assertEquals(0, Pinyin.singleTone("嗎", "ma5"))
        assertEquals(0, Pinyin.singleTone("你好", "ni3 hao3"))
    }

    @Test fun normNum() {
        assertEquals("ni3hao3", Pinyin.normNum("Ni3 hao3"))
        assertEquals("lv4", Pinyin.normNum("lü4"))
        assertEquals("lv4", Pinyin.normNum("lu:4"))
        assertEquals("mama", Pinyin.normNum("ma5 ma0"))
    }
}
