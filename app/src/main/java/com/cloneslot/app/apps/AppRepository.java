package com.cloneslot.app.apps;

import android.content.Context;
import android.content.SharedPreferences;

public class AppRepository {
    private static final String PREFS = "cloneslot_app_repo";
    private static final String KEY_PKG = "target_pkg";
    private static final String KEY_LABEL = "target_label";
    private final SharedPreferences prefs;

    public AppRepository(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveTarget(AddedApp app) {
        prefs.edit().putString(KEY_PKG, app.packageName).putString(KEY_LABEL, app.label).apply();
    }

    public AddedApp getTarget() {
        String pkg = prefs.getString(KEY_PKG, null);
        if (pkg == null || pkg.isEmpty()) return null;
        return new AddedApp(pkg, prefs.getString(KEY_LABEL, pkg));
    }
}
