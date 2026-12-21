package app.hoctienghoa.dailoan.audio

import app.hoctienghoa.dailoan.core.audio.ContourCompare
import app.hoctienghoa.dailoan.core.audio.ModelCurve
import app.hoctienghoa.dailoan.core.audio.PitchPoint
import app.hoctienghoa.dailoan.core.audio.PitchTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContourCompareTest {
    /** Mẫu: giọng nữ 24 kHz (giống TTS) */
    private fun model(tone: String): ModelCurve = PitchTracker.modelCurve(Synth.voice(tone, sr = 24000, baseHz = 230.0, snrDb = 45.0, voiceMs = 450), 24000)!!

    /** Người học: giọng nam 16 kHz, đo bằng Live như khi ghi âm */
    private fun user(tone: String, scale: Double = 1.0, vib: Double = 0.0, snr: Double = 22.0, ms: Int = 600, seed: Int = 7): List<PitchPoint> {
        val x = Synth.voice(tone, baseHz = 115.0, voiceMs = ms, scale = scale, vibrato = vib, snrDb = snr, seed = seed)
        val live = PitchTracker.Live(16000); val out = ArrayList<PitchPoint>()
        var i = 0; while (i < x.size) { val n = minOf(800, x.size - i); out += live.push(x.copyOfRange(i, i + n)); i += n }
        return out
    }

    private val scores = StringBuilder()
    private fun sim(u: String, m: String, scale: Double = 1.0, vib: Double = 0.0, ms: Int = 600): Int =
        ContourCompare.similarity(user(u, scale, vib, ms = ms), model(m)).also { scores.append("$u~$m(x$scale,vib$vib,${ms}ms)=$it\n") }

    @Test fun modelCurveStartsAtZeroAndSpansVoicedPart() {
        val m = model("4")
        assertEquals(0f, m.points.first().tMs, 0.01f)
        assertNotNull(m.points.first().st); assertNotNull(m.points.last().st)
        assertTrue("dur ${m.durationMs}", m.durationMs in 330f..470f)
        assertTrue(m.points.first().st!! - m.points.last().st!! > 5f)
    }

    @Test fun matchingContoursScoreAbove85() {
        for (t in listOf("1", "2", "3", "4")) {
            assertTrue("$t\n$scores", sim(t, t) > 85)
            assertTrue("$t\n$scores", sim(t, t, vib = 0.3, ms = 800) > 85)
        }
        for (t in listOf("2", "3", "4")) assertTrue("$t narrow\n$scores", sim(t, t, scale = 0.6) > 80)
    }

    @Test fun invertedContoursScoreBelow40() {
        assertTrue(scores.toString(), sim("4inv", "4") < 40)
        assertTrue(scores.toString(), sim("2inv", "2") < 40)
        assertTrue(scores.toString(), sim("3inv", "3") < 40)
        assertTrue(scores.toString(), sim("2", "4") < 40)
        assertTrue(scores.toString(), sim("4", "2") < 40)
    }

    @Test fun flatVsMovingIsMiddling() {
        for ((u, m) in listOf("flat" to "4", "flat" to "2", "flat" to "3", "4" to "1", "2" to "1")) {
            val s = sim(u, m)
            assertTrue("$u vs $m = $s\n$scores", s in 40..60)
        }
    }

    @Test fun normalizeIsKeyInvariantAndInterpolatesGaps() {
        val pts = (0 until 40).map { PitchPoint(it * 10f, if (it in 15..18) null else 5f + it * 0.1f) }
        val a = ContourCompare.normalize(pts, 20)
        val b = ContourCompare.normalize(pts.map { PitchPoint(it.tMs, it.st?.plus(7f)) }, 20)
        for (i in a.indices) assertEquals(a[i], b[i], 1e-4f)
        assertEquals(0f, a.average().toFloat(), 1e-4f)
        for (i in 1 until a.size) assertTrue(a[i] > a[i - 1])
        assertEquals(0, ContourCompare.similarity(listOf(PitchPoint(0f, null)), model("1")))
    }
}
