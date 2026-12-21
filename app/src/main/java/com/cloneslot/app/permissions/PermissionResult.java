package com.cloneslot.app.permissions;

import java.util.Collections;
import java.util.List;

public class PermissionResult {
    public final List<String> granted;
    public final List<String> denied;

    public PermissionResult(List<String> granted, List<String> denied) {
        this.granted = granted != null ? granted : Collections.emptyList();
        this.denied = denied != null ? denied : Collections.emptyList();
    }

    public boolean allGranted() {
        return denied.isEmpty();
    }
}
