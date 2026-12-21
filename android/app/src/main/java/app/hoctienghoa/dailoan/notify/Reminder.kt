package app.hoctienghoa.dailoan.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.hoctienghoa.dailoan.MainActivity
import app.hoctienghoa.dailoan.R
import app.hoctienghoa.dailoan.core.srs.Srs
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.state.Store
import java.util.Calendar
import java.util.concurrent.TimeUnit

/* Nhắc học hằng ngày: một việc định kỳ 24 giờ (WorkManager), chạy vào giờ đã chọn. Chỉ hiện thông báo khi hôm nay chưa học. */
object Reminder {
    const val CHANNEL = "nhac_hoc"
    private const val WORK = "daily_reminder"
    private const val PREFS = "reminder"
    private const val NOTIF_ID = 1001

    /** Đặt lại lịch nếu cài đặt nhắc học đã đổi (gọi khi mở app và mỗi khi đổi cài đặt). force = luôn đặt lại */
    fun sync(ctx: Context, force: Boolean = false) {
        val st = Store.s.settings
        val wm = WorkManager.getInstance(ctx)
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!st.reminderOn) {
            wm.cancelUniqueWork(WORK)
            prefs.edit().remove("sig").apply()
            return
        }
        val sig = "${st.reminderHour}:${st.reminderMinute}"
        val changed = force || prefs.getString("sig", null) != sig
        val req = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayUntil(st.reminderHour, st.reminderMinute), TimeUnit.MILLISECONDS)
            .addTag(WORK)
            .build()
        wm.enqueueUniquePeriodicWork(WORK, if (changed) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP, req)
        prefs.edit().putString("sig", sig).apply()
    }

    /** Số mili giây tới lần hh:mm kế tiếp */
    fun delayUntil(hour: Int, minute: Int, now: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= now + 30_000L) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis - now
    }

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL) != null) return
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Nhắc học", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Nhắc học mỗi ngày vào giờ bạn chọn, chỉ khi hôm nay bạn chưa học"
        })
    }

    fun canNotify(ctx: Context): Boolean =
        (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(ctx).areNotificationsEnabled()

    /** Hiện thông báo nhắc học nếu hôm nay chưa học. Trả true nếu đã hiện */
    fun showIfNeeded(ctx: Context, ignoreStudied: Boolean = false): Boolean {
        Store.load(ctx)
        val st = Store.s.settings
        if (!ignoreStudied && (!st.reminderOn || Store.s.log[Store.today()] != null)) return false
        if (!canNotify(ctx)) return false
        ensureChannel(ctx)
        val streak = Store.streak()
        val due = runCatching { Content.load(ctx); Srs.dueCards().size }.getOrDefault(0)
        val title = if (streak > 0) "🔥 Chuỗi $streak ngày sắp mất!" else "📚 Đến giờ học tiếng Hoa rồi"
        val text = buildString {
            append(if (streak > 0) "Học vài phút hôm nay để giữ chuỗi $streak ngày." else "Chỉ 20–30 phút mỗi ngày, đều đặn hơn học dồn.")
            if (due > 0) append(" Có $due thẻ đến hạn ôn.")
        }
        val pi = PendingIntent.getActivity(
            ctx, 0,
            // như mở từ màn hình chính: đưa app đang chạy lên trước, không tạo lại
            Intent(ctx, MainActivity::class.java).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("from_reminder", true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        return runCatching { NotificationManagerCompat.from(ctx).notify(NOTIF_ID, n); true }.getOrDefault(false)
    }

    /** Ẩn thông báo nhắc (khi đã học) */
    fun cancelShown(ctx: Context) { NotificationManagerCompat.from(ctx).cancel(NOTIF_ID) }
}

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        runCatching { Reminder.showIfNeeded(applicationContext) }
        return Result.success()
    }
}
