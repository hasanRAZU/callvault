
package com.callvault.app.modules;

import android.content.Context;
import android.content.SharedPreferences;

public abstract class BaseRecordingModule
        implements RecordingModule {

    private final SharedPreferences prefs;
    private final String moduleId;
    private final String moduleName;

    protected BaseRecordingModule(
            Context context,
            String moduleId,
            String moduleName) {

        this.moduleId = moduleId;
        this.moduleName = moduleName;

        prefs = context.getApplicationContext()
                .getSharedPreferences(
                        "CallVaultModules",
                        Context.MODE_PRIVATE
                );
    }

    @Override
    public String getId() {
        return moduleId;
    }

    @Override
    public String getName() {
        return moduleName;
    }

    @Override
    public boolean isEnabled() {
        return prefs.getBoolean(moduleId, false);
    }

    @Override
    public void setEnabled(boolean enabled) {
        prefs.edit()
                .putBoolean(moduleId, enabled)
                .apply();
    }

    @Override
    public boolean isSupported() {
        return false;
    }

    @Override
    public String getStatus() {
        if (!isEnabled()) {
            return "Disabled";
        }

        if (!isSupported()) {
            return "Enabled · Capability not verified";
        }

        return "Enabled";
    }
}
