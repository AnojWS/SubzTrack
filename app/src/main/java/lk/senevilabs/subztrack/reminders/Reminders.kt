package lk.senevilabs.subztrack.reminders

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import lk.senevilabs.subztrack.R
import lk.senevilabs.subztrack.data.LoanRepository
import lk.senevilabs.subztrack.data.SettingsRepository
import lk.senevilabs.subztrack.data.SubscriptionRepository
import lk.senevilabs.subztrack.data.model.chargesBetween
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private const val WorkName = "payment-reminders"
private const val ChannelId = "payments"
private const val NotificationId = 1
private val ReminderTime = LocalTime.of(9, 0)

/** One notification around 9 in the morning, the day before something is due. */
@Singleton
class Reminders @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsRepository,
    private val subscriptions: SubscriptionRepository,
    private val loans: LoanRepository,
) {
    suspend fun setEnabled(enabled: Boolean) {
        settings.setReminders(enabled)
        if (enabled) schedule() else WorkManager.getInstance(context).cancelUniqueWork(WorkName)
    }

    /** The setting can outlive the schedule, for example after moving to a new phone. */
    suspend fun resume() {
        if (settings.reminders.first()) schedule()
    }

    private fun schedule() {
        val now = LocalDateTime.now()
        val today = now.with(ReminderTime)
        val next = if (now.isBefore(today)) today else today.plusDays(1)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(Duration.between(now, next).toMillis(), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WorkName, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    // areNotificationsEnabled covers the permission on Android 13 and later.
    @SuppressLint("MissingPermission")
    suspend fun notifyDue(today: LocalDate) {
        val manager = NotificationManagerCompat.from(context)
        if (!settings.reminders.first() || !manager.areNotificationsEnabled()) return

        val tomorrow = today.plusDays(1)
        val from = firstUnreminded(today, settings.remindedThrough.first())
        val charges = chargesBetween(subscriptions.subscriptions.first(), loans.loans.first(), from, tomorrow)
        val text = reminderText(charges, today)
        if (text != null) {
            manager.createNotificationChannel(
                NotificationChannelCompat.Builder(ChannelId, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                    .setName("Payment reminders")
                    .build()
            )
            val open = context.packageManager.getLaunchIntentForPackage(context.packageName)
            manager.notify(
                NotificationId,
                NotificationCompat.Builder(context, ChannelId)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(text.title)
                    .setContentText(text.body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(text.body))
                    .setContentIntent(
                        open?.let { PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE) }
                    )
                    .setAutoCancel(true)
                    .build(),
            )
        }
        settings.setRemindedThrough(tomorrow)
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun reminders(): Reminders
    }

    override suspend fun doWork(): Result {
        EntryPointAccessors.fromApplication(applicationContext, Dependencies::class.java)
            .reminders()
            .notifyDue(LocalDate.now())
        return Result.success()
    }
}
