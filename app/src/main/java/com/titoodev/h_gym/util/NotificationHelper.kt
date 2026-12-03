package com.titoodev.h_gym.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.titoodev.h_gym.R

object NotificationHelper {
    const val CHANNEL_WORKOUT_REMINDER = "channel_workout_reminder"
    const val CHANNEL_HYDRATION_REMINDER = "channel_hydration_reminder"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val workoutChannel = NotificationChannel(
                CHANNEL_WORKOUT_REMINDER,
                "Recordatorios de Entrenamiento",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones locales para recordar tus sesiones de entrenamiento agendadas"
            }

            val hydrationChannel = NotificationChannel(
                CHANNEL_HYDRATION_REMINDER,
                "Recordatorios de Nutrición e Hidratación",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificaciones locales para recordar la hidratación y registro de comidas"
            }

            notificationManager.createNotificationChannel(workoutChannel)
            notificationManager.createNotificationChannel(hydrationChannel)
        }
    }

    fun sendWorkoutReminder(context: Context, title: String, message: String) {
        createNotificationChannels(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, CHANNEL_WORKOUT_REMINDER)
            .setSmallIcon(R.drawable.ic_hgym_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}
