
package com.callvault.app.modules.phone;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.TelephonyManager;

import androidx.core.content.ContextCompat;

import com.callvault.app.modules.BaseRecordingModule;

public class PhoneRecordingModule extends BaseRecordingModule {

    private final Context context;

    public PhoneRecordingModule(Context context) {
        super(context, "phone", "Phone Calls");
        this.context = context.getApplicationContext();
    }

    public boolean hasPhoneStatePermission() {
        return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED;
    }

    public boolean hasMicrophonePermission() {
        return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED;
    }

    public boolean hasTelephonyFeature() {
        return context.getPackageManager().hasSystemFeature(
                PackageManager.FEATURE_TELEPHONY
        );
    }

    public boolean isTelephonyAvailable() {
        return context.getSystemService(
                Context.TELEPHONY_SERVICE
        ) instanceof TelephonyManager;
    }

    public String getDiagnosticSummary() {

        if (!hasTelephonyFeature()) {
            return "No telephony hardware feature detected.";
        }

        if (!isTelephonyAvailable()) {
            return "Telephony service unavailable.";
        }

        if (!hasPhoneStatePermission()) {
            return "Phone-state permission not granted.";
        }

        return "Phone-state permission granted. " +
                "Call-audio recording capability remains unverified.";
    }
}
