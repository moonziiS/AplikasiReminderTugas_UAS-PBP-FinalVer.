package com.app.reminder.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.app.reminder.TaskManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.app.reminder.MainActivity
import com.app.reminder.R

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent?
    ) {

        val taskManager = TaskManager(context)
        val allTasks = taskManager.getAllTasks()
        val formatter = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.ENGLISH
        )

        val today = formatter.format(
            Calendar.getInstance().time
        )

        val todayTasks = allTasks.filter {
            !it.selesai &&
                    it.deadline.equals(
                        today,
                        ignoreCase = true
                    )
        }

        if (todayTasks.isEmpty()) {
            return
        }

        val message = buildString {
            append("Ada ")
            append(todayTasks.size)
            append(" tugas yang harus diselesaikan hari ini.\n\n")

            todayTasks.forEach {
                append("• ")
                append(it.judul)
                append(" (")
                append(it.matkul)
                append(")\n\n")

            }
        }

        val channelId = "task_reminder"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Task Reminder",
                NotificationManager.IMPORTANCE_HIGH
            )

            val manager = context.getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(
            context,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            channelId
        )
            .setSmallIcon(R.mipmap.logo)
            .setContentTitle("🔔 Deadline Hari Ini")
            .setContentText("Ada ${todayTasks.size} tugas.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        if (
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat
                .from(context)
                .notify(
                    100,
                    notification
                )
        }
    }
}