package com.cloneslot.app.container;

import android.content.Context;
import android.content.SharedPreferences;
import com.cloneslot.app.apps.AddedApp;
import com.cloneslot.app.apps.AppRepository;

public class SingleInstanceManager {
    private static final String PREFS = "cloneslot_user_prefs";
    private static final String KEY_USER_ID = "clone_user_id";
    private final AppRepository repo;
    private final SharedPreferences prefs;

    public SingleInstanceManager(Context context) {
        this.repo = new AppRepository(context);
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public AddedApp getActiveSlot() {
        return repo.getTarget();
    }

    public void assignSingleSlot(AddedApp app) {
        repo.saveTarget(app);
    }

    public int getOrCreateCloneUser() {
        int saved = prefs.getInt(KEY_USER_ID, -1);
        if (saved > 0) return saved;
        String res = SuExecutor.run("pm create-user CloneSlot");
        if (res.contains("id ")) {
            try {
                String idStr = res.substring(res.indexOf("id ") + 3).trim().split("\\s+")[0];
                int id = Integer.parseInt(idStr);
                prefs.edit().putInt(KEY_USER_ID, id).apply();
                SuExecutor.run("am start-user " + id);
                return id;
            } catch (Exception ignored) {}
        }
        return -1;
    }

    public String cloneTargetApp() {
        AddedApp target = repo.getTarget();
        if (target == null) return "কোনো অ্যাপ সিলেক্ট করা হয়নি";
        int userId = getOrCreateCloneUser();
        if (userId <= 0) return "Root/User তৈরি ব্যর্থ হয়েছে";
        String out = SuExecutor.run("pm install-existing --user " + userId + " " + target.packageName);
        return out.isEmpty() ? "Done (User " + userId + ")" : out;
    }

    public boolean launchTarget(Context context) {
        AddedApp target = repo.getTarget();
        int userId = prefs.getInt(KEY_USER_ID, -1);
        if (target == null || userId <= 0) return false;
        SuExecutor.run("am start --user " + userId + " -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p " + target.packageName);
        return true;
    }
}
