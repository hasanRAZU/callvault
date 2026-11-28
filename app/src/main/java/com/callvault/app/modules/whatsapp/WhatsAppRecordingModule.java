
package com.callvault.app.modules.whatsapp;

import android.content.Context;

import com.callvault.app.modules.BaseRecordingModule;

public class WhatsAppRecordingModule
        extends BaseRecordingModule {

    public WhatsAppRecordingModule(Context context) {
        super(
                context,
                "whatsapp",
                "WhatsApp"
        );
    }
}
