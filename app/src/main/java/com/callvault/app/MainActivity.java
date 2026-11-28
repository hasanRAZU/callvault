
package com.callvault.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.callvault.app.modules.ModuleController;
import com.callvault.app.modules.phone.PhoneRecordingModule;
import com.callvault.app.service.RecordingService;

public class MainActivity extends AppCompatActivity {

    private Switch switchPhone;
    private Switch switchWhatsApp;
    private Switch switchOtherApps;

    private TextView txtStatus;
    private TextView txtPhoneDiagnostic;

    private ModuleController moduleController;
    private PhoneRecordingModule phoneModule;

    private ActivityResultLauncher<String> phonePermissionLauncher;
    private ActivityResultLauncher<String> microphonePermissionLauncher;

    private boolean updatingPhoneSwitch = false;


    private void setPhoneSwitchChecked(boolean checked) {

        updatingPhoneSwitch = true;
        switchPhone.setChecked(checked);
        updatingPhoneSwitch = false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        switchPhone = findViewById(R.id.switchPhone);
        switchWhatsApp = findViewById(R.id.switchWhatsApp);
        switchOtherApps = findViewById(R.id.switchOtherApps);

        txtStatus = findViewById(R.id.txtStatus);
        txtPhoneDiagnostic = findViewById(R.id.txtPhoneDiagnostic);

        moduleController = new ModuleController(this);

        phoneModule = (PhoneRecordingModule)
                moduleController.getModule("phone");

        // Phone-state permission result
        phonePermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        granted -> {

                            if (granted) {
                                requestMicrophonePermission();
                            } else {
                                disablePhoneModule();
                                Toast.makeText(
                                        this,
                                        "Phone-state permission denied",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                );

        // Microphone permission result
        microphonePermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        granted -> {

                            if (granted) {
                                startPhoneService();
                            } else {
                                disablePhoneModule();
                                Toast.makeText(
                                        this,
                                        "Microphone permission denied",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                );

        // Restore saved module states
        switchPhone.setChecked(phoneModule.isEnabled());

        switchWhatsApp.setChecked(
                moduleController.getModule("whatsapp").isEnabled()
        );

        switchOtherApps.setChecked(
                moduleController.getModule("brilliant").isEnabled()
        );

        // Phone master switch
        switchPhone.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    if (updatingPhoneSwitch) {
                        return;
                    }

                    if (isChecked) {
                        setPhoneSwitchChecked(false);
                        enablePhoneModule();
                    } else {
                        disablePhoneModule();
                    }
                }
        );


        // WhatsApp module
        switchWhatsApp.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    moduleController.getModule("whatsapp")
                            .setEnabled(isChecked);

                    updateStatus();
                }
        );

        // Brilliant module
        switchOtherApps.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    moduleController.getModule("brilliant")
                            .setEnabled(isChecked);

                    updateStatus();
                }
        );

        // Validate saved Phone module state
        if (phoneModule.isEnabled()) {

            if (!phoneModule.hasPhoneStatePermission()
                    || !hasMicrophonePermission()) {

                disablePhoneModule();
            }
        }

        updateStatus();
        updatePhoneDiagnostic();
    }

    private void enablePhoneModule() {

        if (!phoneModule.hasPhoneStatePermission()) {

            phonePermissionLauncher.launch(
                    Manifest.permission.READ_PHONE_STATE
            );

            return;
        }

        requestMicrophonePermission();
    }

    private void requestMicrophonePermission() {

        if (!hasMicrophonePermission()) {

            microphonePermissionLauncher.launch(
                    Manifest.permission.RECORD_AUDIO
            );

            return;
        }

        startPhoneService();
    }

    private boolean hasMicrophonePermission() {

        return ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void startPhoneService() {

        try {

            Intent intent = new Intent(
                    MainActivity.this,
                    RecordingService.class
            );

            intent.setAction(RecordingService.ACTION_START);

            ContextCompat.startForegroundService(
                    MainActivity.this,
                    intent
            );

            phoneModule.setEnabled(true);
            setPhoneSwitchChecked(true);

            updateStatus();
            updatePhoneDiagnostic();

        } catch (Exception e) {

            disablePhoneModule();

            Toast.makeText(
                    this,
                    "Unable to start Phone service",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void disablePhoneModule() {

        Intent intent = new Intent(
                MainActivity.this,
                RecordingService.class
        );

        stopService(intent);

        phoneModule.setEnabled(false);
        setPhoneSwitchChecked(false);

        updateStatus();
        updatePhoneDiagnostic();
    }

    private void updateStatus() {

        int enabledCount = moduleController.getEnabledCount();

        txtStatus.setText(
                enabledCount + " modules enabled"
        );
    }

    private void updatePhoneDiagnostic() {

        txtPhoneDiagnostic.setText(
                phoneModule.getDiagnosticSummary()
        );
    }
}
