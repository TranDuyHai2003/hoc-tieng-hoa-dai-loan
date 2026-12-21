package app.hoctienghoa.dailoan.state

import kotlinx.serialization.Serializable

/* Trạng thái lưu của người học. Lớp có thể sửa trực tiếp (giống bản web); sửa xong gọi Store.changed() để giao diện cập nhật và tự lưu. */

@Serializable
data class Settings(
    var rate: Float = 0.9f,
    var slowRate: Float = 0.6f,
    var hidePinyin: Boolean = false,
    var showZhuyin: Boolean = true,
    var voice: String = "",
    var strict: Boolean = true,
    var speakPass: Int = 70,
    var quizPass: Int = 80,
    var reminderOn: Boolean = true,
    var reminderHour: Int = 20,
    var reminderMinute: Int = 0,
    var dailyGoalXp: Int = 50,
    var haptics: Boolean = true,
    var preferOfflineAsr: Boolean = true,
    var theme: String = "system", // system | light | dark
)

@Serializable
data class DayState(
    var speak: MutableMap<String, Int> = mutableMapOf(),
    var manual: MutableMap<String, Boolean> = mutableMapOf(),
    var quiz: Int = 0, var listen: Int = 0, var tone: Int = 0, var rad: Int = 0,
    var self: Boolean = false, var seen: Boolean = false, var shadow: Int = 0, var listenAll: Int = 0,
    var review: Boolean = false, var weak: Boolean = false,
    var chars: MutableMap<String, Boolean> = mutableMapOf(), var charq: Int = 0, var pairs: Int = 0, var order: Int = 0,
    var heard: MutableMap<String, Boolean> = mutableMapOf(), var wseen: MutableMap<String, Boolean> = mutableMapOf(),
    var completed: Boolean = false,
) {
    /** Điểm cao nhất của các bài kiểm tra theo tên trường (quiz, listen, rad, charq, order, tone, pairs) */
    fun field(name: String): Int = when (name) { "quiz" -> quiz; "listen" -> listen; "rad" -> rad; "charq" -> charq; "order" -> order; "tone" -> tone; "pairs" -> pairs; else -> 0 }
    fun setField(name: String, v: Int) { when (name) { "quiz" -> quiz = v; "listen" -> listen = v; "rad" -> rad = v; "charq" -> charq = v; "order" -> order = v; "tone" -> tone = v; "pairs" -> pairs = v } }
    fun hasActivity(): Boolean = completed || review || seen || quiz > 0 || listen > 0 || self || speak.isNotEmpty()
}

@Serializable
data class SessionState(
    var speak: MutableMap<String, Int> = mutableMapOf(),
    var manual: MutableMap<String, Boolean> = mutableMapOf(),
    var passed: Boolean = false,
    var passedAt: Long = 0,
    var days: MutableMap<Int, DayState> = mutableMapOf(),
)

/** Thẻ nhớ (SM-2 rút gọn) */
@Serializable data class SrsCard(var ease: Float = 2.5f, var iv: Int = 0, var due: Long = 0, var reps: Int = 0, var lapses: Int = 0, var last: Long = 0)

@Serializable data class CustomCard(val id: String, val front: String, val pinyin: String, val back: String, val hv: String = "", val note: String = "")

/** Độ cao giọng thường của người học (nửa cung so với 100 Hz), trung bình trượt */
@Serializable data class PitchRef(var sum: Float = 0f, var n: Int = 0) { val mean: Float? get() = if (n >= 6) sum / n else null }

@Serializable data class RecordingMeta(val id: Long, val file: String, val label: String, val at: Long)

@Serializable
data class AppState(
    var settings: Settings = Settings(),
    var sessions: MutableMap<String, SessionState> = mutableMapOf(),
    var srs: MutableMap<String, SrsCard> = mutableMapOf(),
    var log: MutableMap<String, Int> = mutableMapOf(),   // ngày (yyyy-M-d) → 1 nếu có học
    var xp: MutableMap<String, Int> = mutableMapOf(),    // ngày → điểm kinh nghiệm
    var current: String? = null,
    var custom: MutableList<CustomCard> = mutableListOf(),
    var pitch: PitchRef = PitchRef(),
    var recordings: MutableList<RecordingMeta> = mutableListOf(),
    var onboarded: Boolean = false,
)
