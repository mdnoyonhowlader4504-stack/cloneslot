package com.cloneslot.app.permissions;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

public class PermissionManager {
    private final Context appContext;

    public PermissionManager(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public List<String> getMissingPermissions(String[] permissions) {
        List<String> missing = new ArrayList<>();
        if (permissions == null) return missing;
        for (String p : permissions) {
            if (!PermissionUtils.isGranted(appContext, p)) {
                missing.add(p);
            }
        }
        return missing;
    }
}
