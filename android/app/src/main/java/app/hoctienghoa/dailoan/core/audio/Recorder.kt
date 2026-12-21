package app.hoctienghoa.dailoan.core.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.AudioEffect
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import kotlin.math.max
import kotlin.math.sqrt

/* [Agent B] Ghi âm AudioRecord 16 kHz mono cho đo cao độ (không bật lọc ồn/AGC vì chúng làm méo cao độ). */

/**
 * Ghi âm 16 kHz mono bằng AudioRecord (nguồn VOICE_RECOGNITION, dự phòng MIC). autoStop: tự dừng khi đã nói rồi im ~0,7 s.
 * Hủy collect = dừng (không có Done). Chỉ một bản ghi một lúc.
 */
class VoiceRecorder(private val ctx: Context) {
    @Volatile private var stopReq = false

    /**
     * Thứ tự sự kiện: Pitch/Level liên tục (Pitch = điểm MỚI, tự nối), Started sau ~0,2 s đo ồn nền, Voice khi nghe tiếng lần đầu,
     * cuối cùng Done (hoặc Error). Chạy trên Dispatchers.IO; AudioRecord luôn được giải phóng.
     */
    fun record(maxMs: Long = 5000, autoStop: Boolean = true): Flow<RecEvent> = flow {
        stopReq = false
        if (ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            emit(RecEvent.Error(MSG_PERM)); return@flow
        }
        val opened = try { open() } catch (e: SecurityException) { emit(RecEvent.Error(MSG_PERM)); return@flow }
        if (opened == null) { emit(RecEvent.Error("Không mở được micro. Có thể ứng dụng khác đang dùng micro, hãy thử lại.")); return@flow }
        val (rec, isFloat) = opened
        val effects = disableEffects(rec.audioSessionId)
        try {
            try { rec.startRecording() } catch (e: SecurityException) { emit(RecEvent.Error(MSG_PERM)); return@flow }
            if (rec.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                emit(RecEvent.Error("Micro đang bận (ứng dụng khác đang ghi âm hoặc gọi điện). Hãy thử lại.")); return@flow
            }
            val block = SR / 20 // 50 ms
            val fb = FloatArray(block); val sb = if (isFloat) null else ShortArray(block)
            var all = FloatArray(SR * 2); var total = 0
            val live = PitchTracker.Live(SR)
            var n = 0; var floor = 0f; var voiceAt = -1; var quietMs = 0f; var voicedRun = 0
            val maxSamples = maxMs * SR / 1000
            while (true) {
                val got = if (isFloat) rec.read(fb, 0, block, AudioRecord.READ_BLOCKING)
                else rec.read(sb!!, 0, block).also { c -> for (i in 0 until max(0, c)) fb[i] = sb[i] / 32768f }
                if (got < 0) { emit(RecEvent.Error("Lỗi đọc micro (mã $got). Hãy thử lại.")); return@flow }
                if (got == 0) { if (stopReq) break else continue }
                val c = if (got == block) fb.copyOf() else fb.copyOf(got)
                if (total + got > all.size) all = all.copyOf(max(all.size * 2, total + got))
                System.arraycopy(c, 0, all, total, got); total += got
                var sum = 0.0; for (v in c) sum += v * v
                val rms = sqrt(sum / got).toFloat(); val blockMs = 1000f * got / SR
                n++
                val pts = live.push(c)
                var blockVoiced = 0
                for (p in pts) if (p.st != null) { blockVoiced++; voicedRun++ } else voicedRun = 0
                if (pts.isNotEmpty()) emit(RecEvent.Pitch(pts))
                if (n <= 4) {
                    floor = (floor * (n - 1) + rms) / n
                    if (n == 4) emit(RecEvent.Started)
                } else {
                    emit(RecEvent.Level(rms))
                    val on = max(0.012f, floor * 3); val off = max(0.006f, floor * 1.8f)
                    // ngoài ngưỡng độ to như bản web, nhận thêm tiếng nói nhỏ có cao độ rõ (micro Android không có AGC nên nhỏ hơn)
                    if (voiceAt < 0 && (rms > on || (voicedRun >= 8 && rms > max(0.003f, floor * 2)))) { voiceAt = n; emit(RecEvent.Voice) }
                    if (voiceAt >= 0 && autoStop) {
                        quietMs = if (rms < off && blockVoiced == 0) quietMs + blockMs else 0f
                        if (quietMs > 700 && n - voiceAt > 3) break
                    }
                }
                if (stopReq || total >= maxSamples) break
            }
            try { rec.stop() } catch (_: Exception) { }
            val samples = all.copyOf(total)
            val wav = try { File(ctx.cacheDir, "rec/last.wav").also { Wav.write(it, samples, SR, normalize = true) } } catch (_: Exception) { null }
            emit(RecEvent.Done(samples, SR, voiceAt < 0, wav))
        } finally {
            try { if (rec.recordingState == AudioRecord.RECORDSTATE_RECORDING) rec.stop() } catch (_: Exception) { }
            rec.release()
            effects.forEach { try { it.release() } catch (_: Exception) { } }
        }
    }.flowOn(Dispatchers.IO)

    /** Dừng sớm (bấm "Xong"): vẫn phát Done với phần đã ghi */
    fun stop() { stopReq = true }

    @SuppressLint("MissingPermission")
    private fun open(): Pair<AudioRecord, Boolean>? {
        for (src in intArrayOf(MediaRecorder.AudioSource.VOICE_RECOGNITION, MediaRecorder.AudioSource.MIC)) {
            for (enc in intArrayOf(AudioFormat.ENCODING_PCM_FLOAT, AudioFormat.ENCODING_PCM_16BIT)) {
                val min = AudioRecord.getMinBufferSize(SR, AudioFormat.CHANNEL_IN_MONO, enc)
                if (min <= 0) continue
                val bytes = if (enc == AudioFormat.ENCODING_PCM_FLOAT) 4 else 2
                val r = try { AudioRecord(src, SR, AudioFormat.CHANNEL_IN_MONO, enc, max(min * 2, SR / 5 * bytes)) }
                catch (e: SecurityException) { throw e } catch (_: Exception) { null } ?: continue
                if (r.state == AudioRecord.STATE_INITIALIZED) return r to (enc == AudioFormat.ENCODING_PCM_FLOAT)
                r.release()
            }
        }
        return null
    }

    /** Một số máy tự gắn lọc ồn/AGC/khử vọng vào phiên ghi: tắt đi (giữ handle tới khi ghi xong) */
    private fun disableEffects(session: Int): List<AudioEffect> {
        val out = ArrayList<AudioEffect>()
        fun take(e: AudioEffect?) { if (e != null) { try { if (e.enabled) e.enabled = false } catch (_: Exception) { }; out.add(e) } }
        try { if (NoiseSuppressor.isAvailable()) take(NoiseSuppressor.create(session)) } catch (_: Exception) { }
        try { if (AutomaticGainControl.isAvailable()) take(AutomaticGainControl.create(session)) } catch (_: Exception) { }
        try { if (AcousticEchoCanceler.isAvailable()) take(AcousticEchoCanceler.create(session)) } catch (_: Exception) { }
        return out
    }

    companion object {
        const val SR = 16000
        const val MSG_PERM = "Chưa cho phép dùng micro. Vào Cài đặt → Ứng dụng → quyền Micro để bật, rồi thử lại."
    }
}
