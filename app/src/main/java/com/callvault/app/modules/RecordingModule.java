
package com.callvault.app.modules;

public interface RecordingModule {

    String getId();

    String getName();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    boolean isSupported();

    String getStatus();
}
