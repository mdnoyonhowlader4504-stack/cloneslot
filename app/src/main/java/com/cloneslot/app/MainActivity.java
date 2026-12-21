package com.cloneslot.app;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.cloneslot.app.container.SingleInstanceManager;
import com.cloneslot.app.permissions.PermissionManager;
import com.cloneslot.app.permissions.PermissionUtils;
import java.util.ArrayList;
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
        permissionManager = new PermissionManager(this);
        slotManager = new SingleInstanceManager(this);
        licenseGuard = new LicenseGuard();
        requestNeededPermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
        if (openedSettings) openedSettings = false;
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
        String slot = slotManager.getActiveSlot() != null ? slotManager.getActiveSlot().packageName : "Empty";
        statusText.setText("CloneSlot Ready\n" + lic + "\nSlot: " + slot);
    }

    public void openOwnSettings() {
        openedSettings = true;
        PermissionUtils.openAppSettings(this, getPackageName());
    }
}
