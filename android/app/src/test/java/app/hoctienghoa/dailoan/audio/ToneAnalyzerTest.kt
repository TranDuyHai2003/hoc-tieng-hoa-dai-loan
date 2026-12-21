package app.hoctienghoa.dailoan.audio

import app.hoctienghoa.dailoan.core.audio.PitchPoint
import app.hoctienghoa.dailoan.core.audio.PitchTracker
import app.hoctienghoa.dailoan.core.audio.ToneAnalyzer
import app.hoctienghoa.dailoan.core.audio.Wav
import app.hoctienghoa.dailoan.state.PitchRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.log2

class ToneAnalyzerTest {
    private val tones = listOf("1" to 1, "2" to 2, "3" to 3, "3b" to 3, "4" to 4)
    private val voices = listOf(110.0, 220.0)

    private data class Cond(val name: String, val snr: Double, val vib: Double, val scale: Double)
    private val conds = listOf(Cond("clean", 35.0, 0.0, 1.0), Cond("noise", 15.0, 0.0, 1.0), Cond("vibrato", 25.0, 0.4, 1.0), Cond("narrow", 25.0, 0.0, 0.7))

    @Test fun correctToneGradesAtLeast75AndWrongAtMost65() {
        val fails = ArrayList<String>()
        for ((tn, tone) in tones) for (hz in voices) for (c in conds) {
            if (tn == "1" && c.name == "narrow") continue
            val x = Synth.voice(tn, baseHz = hz, snrDb = c.snr, vibrato = c.vib, scale = c.scale, seed = hz.toInt() + tone)
            val r = ToneAnalyzer.analyze(x, 16000, null)
            if (r == null) { fails += "$tn@$hz/${c.name}: null"; continue }
            val g = ToneAnalyzer.grade(r, tone)
            if (g < 75) fails += "$tn@$hz/${c.name}: own grade $g (heard ${r.tone}, dist=${r.dist})"
            for (other in 1..4) if (other != tone) {
                val go = ToneAnalyzer.grade(r, other)
                // đọc hẹp giọng: tone.js cố ý cho "gần đúng" (70) khi hình dạng mơ hồ, chỉ trong trường hợp near() đúng
                val limit = if (c.name == "narrow" && ToneAnalyzer.near(r, other)) 70 else 65
                if (go > limit) fails += "$tn@$hz/${c.name}: target $other graded $go"
            }
            assertTrue(ToneAnalyzer.feedback(r, tone).isNotBlank())
        }
        assertTrue(fails.joinToString("\n"), fails.isEmpty())
    }

    @Test fun otherSampleRates() {
        for (sr in intArrayOf(22050, 24000, 44100, 48000)) for ((tn, tone) in tones) {
            val r = ToneAnalyzer.analyze(Synth.voice(tn, sr = sr, baseHz = 180.0), sr, null)
            assertNotNull("$tn@$sr", r); assertEquals("$tn@$sr", tone, r!!.tone)
        }
    }

    @Test fun silenceAndTooShortGiveNull() {
        assertNull(ToneAnalyzer.analyze(FloatArray(16000), 16000, null))
        assertNull(ToneAnalyzer.analyze(Synth.voice("1", voiceMs = 60), 16000, null))
    }

    @Test fun heightReferenceAffectsTone1() {
        val x = Synth.voice("1", baseHz = 120.0)
        val r0 = ToneAnalyzer.analyze(x, 16000, null)!!
        // giọng thường cao hơn hẳn → thanh 1 bị đọc thấp: khoảng cách thanh 1 tăng và có lời nhắc nâng giọng
        val r1 = ToneAnalyzer.analyze(x, 16000, r0.mean + 3f)!!
        assertTrue(r1.dist[1]!! > r0.dist[1]!! + 0.9f)
        assertEquals(-3f, r1.rel!!, 0.01f)
        val low = ToneAnalyzer.analyze(x, 16000, r0.mean + 0.2f)!!
        assertEquals(1, low.tone)
        assertTrue(ToneAnalyzer.feedback(low, 1).contains("chưa đủ cao"))
    }

    @Test fun pitchIsSemitonesRelativeTo100Hz() {
        val x = Synth.voice("flat", baseHz = 200.0, snrDb = 40.0)
        val v = PitchTracker.track(x, 16000).mapNotNull { it.st }
        assertTrue(v.size > 30)
        val med = v.sorted()[v.size / 2]
        assertEquals(12.0, med.toDouble(), 0.3)
        assertEquals(12 * log2(150.0 / 100), 7.02, 0.01)
    }

    @Test fun liveMatchesBatchAndReturnsOnlyNewPoints() {
        val x = Synth.voice("4", baseHz = 150.0, voiceMs = 600)
        val live = PitchTracker.Live(16000)
        val all = ArrayList<PitchPoint>()
        var i = 0; var calls = 0
        while (i < x.size) { val n = minOf(800, x.size - i); all += live.push(x.copyOfRange(i, i + n)); i += n; calls++ }
        val batch = PitchTracker.track(x, 16000)
        // tăng dần, cách đều 10 ms, không trùng
        for (k in 1 until all.size) assertEquals(10f, all[k].tMs - all[k - 1].tMs, 0.01f)
        assertTrue(abs(all.size - batch.size) <= 2)
        var cmp = 0; var close = 0
        for (k in 0 until minOf(all.size, batch.size)) {
            val a = all[k].st; val b = batch[k].st
            if (a != null && b != null) { cmp++; if (abs(a - b) < 0.3f) close++ }
        }
        assertTrue("compared $cmp", cmp > 40)
        assertTrue("close $close/$cmp", close >= cmp * 0.95)
    }

    @Test fun liveIsFastEnough() {
        val x = Synth.voice("2", voiceMs = 5000, padMs = 0)
        val live = PitchTracker.Live(16000)
        repeat(2) { live.push(x.copyOfRange(0, 16000)) } // khởi động JIT
        val t0 = System.nanoTime()
        val l2 = PitchTracker.Live(16000)
        var i = 0; while (i < x.size) { val n = minOf(800, x.size - i); l2.push(x.copyOfRange(i, i + n)); i += n }
        val ms = (System.nanoTime() - t0) / 1e6
        assertTrue("5 s audio took $ms ms", ms < 1500)
    }

    @Test fun wavRoundTripAndRobustHeader() {
        val x = Synth.voice("3", sr = 22050, baseHz = 200.0)
        val f = File.createTempFile("tone", ".wav"); f.deleteOnExit()
        Wav.write(f, x, 22050)
        val (y, sr) = Wav.read(f)
        assertEquals(22050, sr); assertEquals(x.size, y.size)
        for (k in x.indices step 97) assertEquals(x[k], y[k], 1e-4f)

        // stereo 24-bit, khối LIST trước data, kích thước data = 0xFFFFFFFF (luồng)
        val n = 1000; val bb = ByteBuffer.allocate(12 + 8 + 16 + 8 + 6 + 8 + n * 6).order(ByteOrder.LITTLE_ENDIAN)
        bb.put("RIFF".toByteArray()); bb.putInt(-1); bb.put("WAVE".toByteArray())
        bb.put("fmt ".toByteArray()); bb.putInt(16); bb.putShort(1); bb.putShort(2); bb.putInt(24000); bb.putInt(24000 * 6); bb.putShort(6); bb.putShort(24)
        bb.put("LIST".toByteArray()); bb.putInt(5); bb.put(byteArrayOf(1, 2, 3, 4, 5, 0))
        bb.put("data".toByteArray()); bb.putInt(-1)
        for (k in 0 until n) { val v = (k % 100 - 50) * 100000; repeat(2) { bb.put((v and 0xFF).toByte()); bb.put((v shr 8 and 0xFF).toByte()); bb.put((v shr 16).toByte()) } }
        val (z, sr2) = Wav.decode(bb.array())
        assertEquals(24000, sr2); assertEquals(n, z.size)
        assertEquals(((3 % 100 - 50) * 100000) / 8388608f, z[3], 1e-6f)
    }

    @Test fun learnVoiceKeepsSlidingMean() {
        val p = PitchRef()
        repeat(40) { ToneAnalyzer.learnVoice(p, 5f) }
        assertEquals(29 + 1, p.n); assertEquals(5f, p.mean!!, 0.001f)
    }
}
