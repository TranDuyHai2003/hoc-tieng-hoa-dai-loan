package app.hoctienghoa.dailoan.ui.pron

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/* [Agent C] Nội dung tab Phát âm: assets/content/pronunciation.json (pinyin dạng số thanh, ü viết v, thanh nhẹ = 5). */

/** Môi nhìn thẳng: s = round | spread | neutral, k = mức độ 0..1, o = độ mở miệng 0 (khép) .. 1 (mở to), ld = răng trên chạm môi dưới (f) */
@Serializable data class LipState(val s: String = "neutral", val k: Float = 1f, val o: Float = 0.3f, val ld: Boolean = false)

@Serializable data class PronEx(val h: String, val p: String, val vi: String = "")

/** Một âm (thanh mẫu hoặc vận mẫu). m: chuỗi tư thế cho MouthDiagram (xem MouthPoses); air: stop|affricate|fric|nasal|lateral|approx|vowel */
@Serializable
data class PronSound(
    val id: String, val py: String, val zy: String = "", val ipa: String = "",
    val m: List<String> = emptyList(), val air: String = "", val asp: Boolean = false, val voiced: Boolean? = null,
    /** vị trí lưỡi · môi · bật hơi · dây thanh */
    val tongue: String = "", val lips: String = "", val breath: String = "", val voice: String = "",
    /** so với tiếng Việt · lỗi người Việt · ghi chú Đài Loan · cách viết */
    val vi: String = "", val mistake: String = "", val tw: String = "", val spell: String = "", val tip: String = "",
    /** chữ Hán để nghe tên âm (ví dụ 玻 cho ㄅ); trống thì dùng ví dụ đầu */
    val say: String = "",
    val ex: List<PronEx> = emptyList(), val pair: List<PronEx> = emptyList(), val pairNote: String = "",
    /** trạng thái môi theo từng bước của m (bắt đầu → kết thúc); trống thì suy ra từ tư thế */
    val lip: List<LipState> = emptyList(),
) {
    val airflow: Airflow get() = when (air) {
        "stop" -> Airflow.STOP; "affricate" -> Airflow.AFFRICATE; "fric" -> Airflow.FRICATIVE; "nasal" -> Airflow.NASAL
        "lateral" -> Airflow.LATERAL; "approx" -> Airflow.APPROX; "vowel" -> Airflow.VOWEL; else -> Airflow.NONE
    }
    /** vần kết thúc bằng -n/-ng: luồng hơi ra mũi ở cuối */
    val nasalEnd: Boolean get() = m.lastOrNull() in setOf("n", "ng", "alveolar_nasal", "velar_nasal")
}

@Serializable data class PronGroup(val id: String, val title: String, val place: String = "", val intro: String = "", val sounds: List<PronSound>)

@Serializable
data class PronTone(
    val tone: Int, val name: String, val mark: String, val zy: String, val chao: String, val shape: String,
    val how: String, val vi: String, val mistake: String = "", val tw: String = "", val ex: List<PronEx> = emptyList(),
)

/** p: pinyin như viết (thanh gốc); say: pinyin như đọc (sau biến điệu) */
@Serializable data class SandhiEx(val h: String, val p: String, val say: String, val vi: String = "")

/** tones/spoken: dãy thanh để vẽ (1..4, 5 = nhẹ, 6 = nửa thanh 3) */
@Serializable
data class PronSandhi(val id: String, val title: String, val tones: List<Int>, val spoken: List<Int>, val rule: String, val how: String = "", val tw: String = "", val ex: List<SandhiEx> = emptyList())

@Serializable data class PronMistake(val t: String, val b: String, val fix: String = "", val ex: List<PronEx> = emptyList(), val id: String = "", val tags: List<String> = emptyList())

@Serializable
data class PronData(
    val version: Int = 1, val intro: String = "",
    val tonesIntro: String = "", val initialsIntro: String = "", val finalsIntro: String = "", val sandhiIntro: String = "", val mistakesIntro: String = "", val zhuyin: String = "",
    val tones: List<PronTone> = emptyList(), val initials: List<PronGroup> = emptyList(), val finals: List<PronGroup> = emptyList(),
    val sandhi: List<PronSandhi> = emptyList(), val mistakes: List<PronMistake> = emptyList(),
)

object PronContent {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    @Volatile private var cached: PronData? = null

    /** Nạp (một lần) từ assets; gọi trên luồng nền */
    fun load(ctx: Context): PronData {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val text = ctx.assets.open("content/pronunciation.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            return json.decodeFromString(PronData.serializer(), text).also { cached = it }
        }
    }

    /** Tìm một âm theo id (ví dụ "zh", "ü") để nơi khác mở thẳng thẻ chi tiết */
    fun sound(ctx: Context, id: String): PronSound? = load(ctx).let { d -> (d.initials + d.finals).flatMap { it.sounds }.firstOrNull { it.id == id } }
}
