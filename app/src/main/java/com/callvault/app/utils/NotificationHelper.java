package com.callvault.app.utils;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.callvault.app.R;

public class NotificationHelper {

    public static final String CHANNEL_ID =
            "callvault_phone_recording_channel";

    public static final int NOTIFICATION_ID = 1001;

    public static void createChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "CallVault Phone Service",
                    NotificationManager.IMPORTANCE_LOW
            );

            channel.setDescription(
                    "Displays the status of CallVault phone recording service"
            );

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static Notification createServiceNotification(
            Context context,
            String message
    ) {

        return new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentTitle("CallVault Phone")
                .setContentText(message)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }
}