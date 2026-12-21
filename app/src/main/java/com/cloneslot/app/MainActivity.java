package com.cloneslot.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.cloneslot.app.apps.AddedApp;
import com.cloneslot.app.container.SingleInstanceManager;
import com.cloneslot.app.permissions.PermissionManager;
import com.cloneslot.app.permissions.PermissionUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private PermissionManager permissionManager;
    private SingleInstanceManager slotManager;
    private LicenseGuard licenseGuard;
    private TextView statusText;
    private boolean openedSettings = false;

    private final ActivityResultLauncher<String[]> permLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), r -> refreshStatus());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        statusText = findViewById(R.id.statusText);
        Button btnSelectApp = findViewById(R.id.btnSelectApp);
        Button btnCreateClone = findViewById(R.id.btnCreateClone);
        Button btnLaunchApp = findViewById(R.id.btnLaunchApp);
        Button btnSettings = findViewById(R.id.btnSettings);

        permissionManager = new PermissionManager(this);
        slotManager = new SingleInstanceManager(this);
        licenseGuard = new LicenseGuard();

        btnSelectApp.setOnClickListener(v -> showAppPicker());
        btnCreateClone.setOnClickListener(v -> {
            statusText.setText("Cloning via root...");
            new Thread(() -> {
                String res = slotManager.cloneTargetApp();
                runOnUiThread(() -> {
                    Toast.makeText(this, res, Toast.LENGTH_LONG).show();
                    refreshStatus();
                });
            }).start();
        });
        btnLaunchApp.setOnClickListener(v -> {
            new Thread(() -> {
                boolean ok = slotManager.launchTarget(this);
                runOnUiThread(() -> {
                    if (!ok) Toast.makeText(this, "Create clone first or grant root", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });
        btnSettings.setOnClickListener(v -> openOwnSettings());

        requestNeededPermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
        if (openedSettings) openedSettings = false;
    }

    private void showAppPicker() {
        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(mainIntent, 0);
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(pm));

        List<AddedApp> selectable = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        String myPkg = getPackageName();
        for (ResolveInfo info : apps) {
            String pkg = info.activityInfo.packageName;
            if (pkg.equals(myPkg)) continue;
            String label = info.loadLabel(pm).toString();
            selectable.add(new AddedApp(pkg, label));
            labels.add(label + " (" + pkg + ")");
        }

        if (selectable.isEmpty()) {
            Toast.makeText(this, "No launchable apps found", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("Select App for CloneSlot")
            .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                slotManager.assignSingleSlot(selectable.get(which));
                refreshStatus();
                Toast.makeText(this, "Saved: " + selectable.get(which).label, Toast.LENGTH_SHORT).show();
            })
            .show();
    }

    private String[] requiredPerms() {
        List<String> list = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 33) list.add(Manifest.permission.POST_NOTIFICATIONS);
        return list.toArray(new String[0]);
    }

    private void requestNeededPermissions() {
        List<String> missing = permissionManager.getMissingPermissions(requiredPerms());
        if (!missing.isEmpty()) permLauncher.launch(missing.toArray(new String[0]));
        else refreshStatus();
    }

    private void refreshStatus() {
        String lic = licenseGuard.isLicenseValid() ? "License: OK" : "License: Invalid";
        AddedApp active = slotManager.getActiveSlot();
        String slot = active != null ? active.label + "\n(" + active.packageName + ")" : "Empty";
        statusText.setText("CloneSlot Ready\n" + lic + "\nSlot: " + slot);
    }

    public void openOwnSettings() {
        openedSettings = true;
        PermissionUtils.openAppSettings(this, getPackageName());
    }
}
