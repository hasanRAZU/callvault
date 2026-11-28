
package com.callvault.app.modules.phone;

import android.content.Context;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;


public class PhoneCallStateMonitor {

    public interface CallStateListener {
        void onCallStateChanged(int state, String description);
    }

    private final Context context;
    private final CallStateListener listener;

    private TelephonyManager telephonyManager;
    private CallStateCallback callStateCallback;

    public PhoneCallStateMonitor(
            Context context,
            CallStateListener listener
    ) {
        this.context = context.getApplicationContext();
        this.listener = listener;
    }

    public void start() {

        telephonyManager = (TelephonyManager)
                context.getSystemService(Context.TELEPHONY_SERVICE);

        if (telephonyManager == null) {
            notifyState(-1, "Telephony service unavailable");
            return;
        }

        callStateCallback = new CallStateCallback();

        try {

            telephonyManager.registerTelephonyCallback(
                    context.getMainExecutor(),
                    callStateCallback
            );

        } catch (SecurityException e) {

            notifyState(-1, "Phone-state permission unavailable");
        }
    }

    private void notifyState(int state, String description) {

        if (listener != null) {
            listener.onCallStateChanged(state, description);
        }
    }

    public void stop() {

        if (telephonyManager != null
                && callStateCallback != null) {

            try {
                telephonyManager.unregisterTelephonyCallback(
                        callStateCallback
                );
            } catch (Exception ignored) {
            }
        }

        callStateCallback = null;
        telephonyManager = null;
    }

    private class CallStateCallback
            extends TelephonyCallback
            implements TelephonyCallback.CallStateListener {

        @Override
        public void onCallStateChanged(int state) {

            switch (state) {

                case TelephonyManager.CALL_STATE_RINGING:
                    notifyState(state, "Incoming call ringing");
                    break;

                case TelephonyManager.CALL_STATE_OFFHOOK:
                    notifyState(state, "Call active");
                    break;

                case TelephonyManager.CALL_STATE_IDLE:
                    notifyState(state, "No active call");
                    break;

                default:
                    notifyState(state, "Unknown call state");
                    break;
            }
        }
    }
}





