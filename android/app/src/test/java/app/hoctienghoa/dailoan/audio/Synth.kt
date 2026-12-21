package app.hoctienghoa.dailoan.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** Tín hiệu tổng hợp giống giọng (chuỗi hài kiểu xung thanh môn) với đường cao độ theo thanh điệu, ồn và rung giọng */
object Synth {
    /** Đường cao độ (nửa cung so với giọng gốc) theo thời gian chuẩn hóa u ∈ [0,1] */
    fun shape(tone: String): (Double) -> Double = when (tone) {
        "1" -> { u -> 2.5 - 0.3 * u }
        "2" -> { u -> if (u < 0.25) -1.5 - 0.6 * (u / 0.25) else -2.1 + 6.1 * ((u - 0.25) / 0.75).pow(1.3) }
        "3" -> { u -> if (u < 0.6) -1 - 4 * sin(u / 0.6 * PI / 2) else -5 + 3 * (1 - cos((u - 0.6) / 0.4 * PI / 2)) }
        "3b" -> { u -> -1 - 4 * (1 - (1 - u) * (1 - u)) }
        "4" -> { u -> 3 - 9 * u.pow(1.4) }
        "flat" -> { _ -> 0.0 }
        "4inv" -> { u -> -(3 - 9 * u.pow(1.4)) }
        "2inv" -> { u -> -(if (u < 0.25) -1.5 - 0.6 * (u / 0.25) else -2.1 + 6.1 * ((u - 0.25) / 0.75).pow(1.3)) }
        "3inv" -> { u -> -(if (u < 0.6) -1 - 4 * sin(u / 0.6 * PI / 2) else -5 + 3 * (1 - cos((u - 0.6) / 0.4 * PI / 2))) }
        else -> error(tone)
    }

    /**
     * sr: tần số mẫu; baseHz: giọng gốc; voiceMs: độ dài phần hữu thanh; padMs: lặng trước/sau;
     * snrDb: ồn trắng; vibrato: biên độ rung (nửa cung, 5,5 Hz); scale: nhân biên độ đường cao độ
     */
    fun voice(
        tone: String, sr: Int = 16000, baseHz: Double = 120.0, voiceMs: Int = 500, padMs: Int = 200,
        snrDb: Double = 25.0, vibrato: Double = 0.0, scale: Double = 1.0, amp: Double = 0.3, seed: Int = 1,
    ): FloatArray {
        val rnd = Random(seed)
        val f = shape(tone)
        val nv = sr * voiceMs / 1000; val np = sr * padMs / 1000
        val out = FloatArray(nv + 2 * np)
        var phase = 0.0
        val noiseAmp = amp / sqrt(2.0) / 10.0.pow(snrDb / 20)
        val att = sr * 30 / 1000; val rel = sr * 60 / 1000
        var jit = 0.0
        for (i in 0 until nv) {
            val u = i.toDouble() / nv; val t = i.toDouble() / sr
            jit = 0.995 * jit + 0.02 * (rnd.nextDouble() - 0.5)
            val st = f(u) * scale + vibrato * sin(2 * PI * 5.5 * t) + jit
            val f0 = baseHz * 2.0.pow(st / 12)
            phase += 2 * PI * f0 / sr
            var s = 0.0; var k = 1
            while (k * f0 < minOf(4000.0, sr / 2.0 - 200)) {
                // hài giảm dần ~ -12 dB/octave, hơi nhấn quanh 700 Hz (formant /a/)
                val fk = k * f0
                val g = 1.0 / k.toDouble().pow(1.2) * (1 + 1.5 * kotlin.math.exp(-((fk - 700) / 300).pow(2)))
                s += g * sin(k * phase); k++
            }
            val env = minOf(1.0, i.toDouble() / att, (nv - i).toDouble() / rel)
            out[np + i] = (amp * 0.5 * s * env).toFloat()
        }
        for (i in out.indices) out[i] += (noiseAmp * gauss(rnd)).toFloat()
        return out
    }

    private fun gauss(r: Random): Double { val u = r.nextDouble().coerceAtLeast(1e-12); return sqrt(-2 * ln(u)) * cos(2 * PI * r.nextDouble()) }
}
