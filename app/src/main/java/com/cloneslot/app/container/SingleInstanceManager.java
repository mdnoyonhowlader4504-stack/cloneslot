package com.cloneslot.app.container;

import android.content.Context;
import android.content.Intent;
import com.cloneslot.app.apps.AddedApp;
import com.cloneslot.app.apps.AppRepository;

public class SingleInstanceManager {
    private final AppRepository repo;

    public SingleInstanceManager(Context context) {
        this.repo = new AppRepository(context);
    }

    public AddedApp getActiveSlot() {
        return repo.getTarget();
    }

    public void assignSingleSlot(AddedApp app) {
        repo.saveTarget(app);
    }

    public boolean launchTarget(Context context) {
        AddedApp target = repo.getTarget();
        if (target == null) return false;
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(target.packageName);
        if (intent == null) return false;
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        return true;
    }
}
