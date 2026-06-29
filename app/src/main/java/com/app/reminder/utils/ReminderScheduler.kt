package com.app.reminder.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.app.reminder.receiver.ReminderReceiver
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderScheduler(
    private val context: Context
) {

    fun schedule(deadline: String) {

        val formatter = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.ENGLISH
        )

        val deadlineDate = formatter.parse(deadline) ?: return

        val deadlineCalendar = Calendar.getInstance()
        deadlineCalendar.time = deadlineDate

        val todayCalendar = Calendar.getInstance()

        val triggerTime: Long

        if (
            deadlineCalendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR) &&
            deadlineCalendar.get(Calendar.DAY_OF_YEAR) == todayCalendar.get(Calendar.DAY_OF_YEAR)
        ) {

            // Demo UAS
            triggerTime = System.currentTimeMillis() + 30_000L

        } else {

            deadlineCalendar.set(
                Calendar.HOUR_OF_DAY,
                8
            )

            deadlineCalendar.set(
                Calendar.MINUTE,
                0
            )

            deadlineCalendar.set(
                Calendar.SECOND,
                0
            )

            triggerTime = deadlineCalendar.timeInMillis
        }

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

}