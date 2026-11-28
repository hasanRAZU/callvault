
package com.callvault.app.modules;

import android.content.Context;

import com.callvault.app.modules.phone.PhoneRecordingModule;
import com.callvault.app.modules.whatsapp.WhatsAppRecordingModule;
import com.callvault.app.modules.brilliant.BrilliantRecordingModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleController {

    private final List<RecordingModule> modules =
            new ArrayList<>();

    public ModuleController(Context context) {

        Context appContext = context.getApplicationContext();

        modules.add(new PhoneRecordingModule(appContext));
        modules.add(new WhatsAppRecordingModule(appContext));
        modules.add(new BrilliantRecordingModule(appContext));
    }

    public List<RecordingModule> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public RecordingModule getModule(String id) {

        for (RecordingModule module : modules) {
            if (module.getId().equals(id)) {
                return module;
            }
        }

        return null;
    }

    public int getEnabledCount() {

        int count = 0;

        for (RecordingModule module : modules) {
            if (module.isEnabled()) {
                count++;
            }
        }

        return count;
    }
}
