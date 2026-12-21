package app.hoctienghoa.dailoan

import android.content.Context
import app.hoctienghoa.dailoan.core.audio.VoiceRecorder
import app.hoctienghoa.dailoan.core.speech.ModelContourCache
import app.hoctienghoa.dailoan.core.speech.Recognizer
import app.hoctienghoa.dailoan.core.speech.Tts

/** Các dịch vụ dùng chung (khởi tạo lười) */
object Graph {
    lateinit var ctx: Context; private set
    fun init(c: Context) { ctx = c.applicationContext }
    val tts: Tts by lazy { Tts(ctx) }
    val recognizer: Recognizer by lazy { Recognizer(ctx) }
    val recorder: VoiceRecorder by lazy { VoiceRecorder(ctx) }
    val modelContour: ModelContourCache by lazy { ModelContourCache(ctx, tts) }
}
