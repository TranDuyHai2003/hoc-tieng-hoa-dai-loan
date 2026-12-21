package app.hoctienghoa.dailoan.ui.blocks

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.hoctienghoa.dailoan.core.srs.Card
import app.hoctienghoa.dailoan.data.Session
import app.hoctienghoa.dailoan.plan.Block
import app.hoctienghoa.dailoan.plan.Plan
import app.hoctienghoa.dailoan.plan.Task

/* [Agent E2] Các khối nhiệm vụ trong một ngày học (port blockLearn, blockWords, blockCards/runFlashcards, blockSpeak, blockQuiz/runQuiz, blockTone, blockPairs, blockSelf, blockListenAll). */

/** Mở khối nhiệm vụ của ngày (toàn màn hình, có ✕ và thanh tiến độ). onClose: về danh sách nhiệm vụ */
@Composable
fun TaskBlock(s: Session, day: Int, task: Task, onClose: () -> Unit) {
    /* Khối "Mở bài" xong thì chuyển thẳng sang khối học từ mới như bản web */
    var cur by remember(s.id, day, task.id) { mutableStateOf(task) }
    BackHandler(onBack = { stopSpeaking(); onClose() })
    DisposableEffect(Unit) { onDispose { stopSpeaking() } }
    key(cur.id) {
        when (cur.block) {
            Block.CARDS -> CardsBlock(s, day, cur, onClose)
            Block.LEARN -> LearnBlock(s, day, onClose, onNext = { t -> cur = t }, nextTask = {
                Plan.daySpec(s, day).tasks.firstOrNull { it.block == Block.WORDS && !it.done }
            })
            Block.WORDS -> WordsBlock(s, day, cur, onClose)
            Block.SPEAK -> if (cur.id == "shadow" || (cur.arg.target == 0 && cur.arg.kind == "dlg" && s.dialog.isNotEmpty())) ShadowBlock(s, day, onClose, onClose)
                else SpeakBlock(s, day, cur, onClose)
            Block.QUIZ -> QuizBlock(s, day, cur, onClose)
            Block.TONE -> ToneBlock(s, day, cur, onClose)
            Block.PAIRS -> PairsBlock(s, day, cur, onClose)
            Block.SELF -> SelfBlock(s, day, cur, onClose)
            Block.LISTEN_ALL -> ListenAllBlock(s, day, cur, onClose)
        }
    }
}

/**
 * Lượt thẻ nhớ (dùng cả ở tab Ôn thẻ). Thẻ "Quên" quay lại cuối lượt. Hết lượt hiện "🎉 Xong" + nút Tiếp tục → onDone.
 * Hàng đợi chỉ đọc lần đầu (tính lại danh sách ở nơi gọi không làm mất vị trí).
 * showEnd = false: gọi onDone ngay khi hết thẻ (không hiện màn xong). onProgress(đã chấm, tổng hiện tại).
 */
@Composable
fun Flashcards(queue: List<Card>, onDone: () -> Unit) {
    FlashcardsStandalone(queue, onDone, Modifier, showEnd = true, onProgress = null)
}

/** Như trên, thêm tuỳ chọn (onDone vẫn là tham số cuối để gọi kiểu trailing lambda) */
@Composable
fun Flashcards(queue: List<Card>, modifier: Modifier, showEnd: Boolean = true, onProgress: ((Int, Int) -> Unit)? = null, onDone: () -> Unit) {
    FlashcardsStandalone(queue, onDone, modifier, showEnd, onProgress)
}

/** Nghe phân biệt cặp âm 10 câu; pref = cặp ưu tiên (của tuần); onDone(số câu đúng) gọi khi hiện kết quả (có nút Làm lại) */
@Composable
fun PairDrill(pref: List<List<String>>, onDone: (Int) -> Unit) {
    PairDrillStandalone(pref, onDone, Modifier)
}
