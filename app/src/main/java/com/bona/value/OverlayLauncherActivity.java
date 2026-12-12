package com.bona.value;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

public class OverlayLauncherActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,
                    "Allow BONA Value to display over other apps, then tap its Quick Settings tile again.",
                    Toast.LENGTH_LONG).show();
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            try { startActivity(permission); } catch (Exception ignored) {}
            finish();
            return;
        }

        try {
            startService(new Intent(this, FloatingPanelService.class));
        } catch (Exception e) {
            Toast.makeText(this, "BONA Volume could not start. Please reopen the tile.",
                    Toast.LENGTH_LONG).show();
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
