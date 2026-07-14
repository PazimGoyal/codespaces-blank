package com.pazim.smsforwarder;

import android.content.Context;
import android.content.SharedPreferences;

public class AppSettings {
    private static final String FILE = "forwarder_settings";
    private static final String DESTINATION = "destination";
    private static final String FILTERS = "sender_filters";
    private static final String ENABLED = "enabled";

    private final SharedPreferences preferences;

    public AppSettings(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public void save(String destination, String filters, boolean enabled) {
        preferences.edit()
                .putString(DESTINATION, destination)
                .putString(FILTERS, filters)
                .putBoolean(ENABLED, enabled)
                .apply();
    }

    public String getDestination() {
        return preferences.getString(DESTINATION, "");
    }

    public String getSenderFilters() {
        return preferences.getString(FILTERS, "");
    }

    public boolean isEnabled() {
        return preferences.getBoolean(ENABLED, false);
    }
}
