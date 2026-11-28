
package com.callvault.app.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.telephony.TelephonyManager;

import androidx.core.app.ServiceCompat;

import com.callvault.app.modules.phone.PhoneCallStateMonitor;
import com.callvault.app.utils.NotificationHelper;

public class RecordingService extends Service {

    public static final String ACTION_START =
            "com.callvault.app.action.START_PHONE_SERVICE";

    public static final String ACTION_STOP =
            "com.callvault.app.action.STOP_PHONE_SERVICE";

    private PhoneCallStateMonitor callStateMonitor;

    private String currentStatus =
            "Phone monitoring enabled";

    @Override
    public void onCreate() {
        super.onCreate();

        NotificationHelper.createChannel(this);
    }

    @Override
    public int onStartCommand(
            Intent intent,
            int flags,
            int startId
    ) {

        if (intent == null) {
            stopServiceNow();
            return START_NOT_STICKY;
        }

        String action = intent.getAction();

        if (ACTION_STOP.equals(action)) {

            stopServiceNow();
            return START_NOT_STICKY;
        }

        if (ACTION_START.equals(action)) {

            startForeground(
                    NotificationHelper.NOTIFICATION_ID,
                    NotificationHelper.createServiceNotification(
                            this,
                            currentStatus
                    )
            );

            startCallMonitoring();

            return START_STICKY;
        }

        stopServiceNow();
        return START_NOT_STICKY;
    }

    private void startCallMonitoring() {

        if (callStateMonitor != null) {
            return;
        }

        callStateMonitor = new PhoneCallStateMonitor(
                this,
                (state, description) -> {

                    currentStatus = description;
                    updateNotification(description);
                }
        );

        callStateMonitor.start();
    }

    private void updateNotification(String message) {

        android.app.NotificationManager manager =
                getSystemService(
                        android.app.NotificationManager.class
                );

        if (manager != null) {

            manager.notify(
                    NotificationHelper.NOTIFICATION_ID,
                    NotificationHelper.createServiceNotification(
                            this,
                            message
                    )
            );
        }
    }

    private void stopServiceNow() {

        if (callStateMonitor != null) {

            callStateMonitor.stop();
            callStateMonitor = null;
        }

        ServiceCompat.stopForeground(
                this,
                ServiceCompat.STOP_FOREGROUND_REMOVE
        );

        stopSelf();
    }

    @Override
    public void onDestroy() {

        if (callStateMonitor != null) {
            callStateMonitor.stop();
            callStateMonitor = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
